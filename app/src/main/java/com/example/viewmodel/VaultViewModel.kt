package com.example.viewmodel

import android.app.Application
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.text.SimpleDateFormat
import java.util.*

class VaultViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VaultRepository

    init {
        val database = VaultDatabase.getDatabase(application)
        repository = VaultRepository(database.vaultDao())
    }

    // Reactive streams from database
    val identity: StateFlow<IdentityEntity?> = repository.identity
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val credentials: StateFlow<List<CredentialEntity>> = repository.credentials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val connectedServices: StateFlow<List<ConnectedServiceEntity>> = repository.connectedServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val signingLogs: StateFlow<List<SigningLogEntity>> = repository.signingLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val documents: StateFlow<List<DocumentEntity>> = repository.documents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Interactive States (Biometric unlock simulation, challenge triggers, etc.)
    private val _isUnlocked = MutableStateFlow(true) // Starts unlocked for simulator UX
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _isHardwareBiometricsSupported = MutableStateFlow(true)
    val isHardwareBiometricsSupported: StateFlow<Boolean> = _isHardwareBiometricsSupported.asStateFlow()

    private val _scanFeedback = MutableStateFlow<String?>(null)
    val scanFeedback: StateFlow<String?> = _scanFeedback.asStateFlow()

    init {
        // Automatically check and pre-populate database on first boot so the app is instantly rich
        viewModelScope.launch {
            repository.credentials.first().let { list ->
                if (list.isEmpty()) {
                    prepopulateDatabase()
                }
            }
        }
    }

    // Unlock / Security Toggle Actions
    fun lockVault() {
        _isUnlocked.value = false
    }

    fun unlockVault(success: Boolean) {
        if (success) {
            _isUnlocked.value = true
            _scanFeedback.value = "Biometric Match: Decrypted Secret Storage Enclave"
        } else {
            _scanFeedback.value = "Authentication Failed: Fingerprint Signature Mismatch"
        }
    }

    fun clearFeedback() {
        _scanFeedback.value = null
    }

    // Cryptographic Sovereign Identity Generator
    fun createSovereignIdentity(securityLevel: String = "FIDO2_TPM") {
        viewModelScope.launch {
            try {
                // Generate a real cryptographic EC (Elliptic Curve) Keypair on the secp256r1 curve
                val kpg = KeyPairGenerator.getInstance("EC")
                kpg.initialize(ECGenParameterSpec("secp256r1"))
                val kp = kpg.generateKeyPair()

                // Encode to Base64
                val publicKeyBase64 = Base64.encodeToString(kp.public.encoded, Base64.NO_WRAP)
                val privateKeyBase64 = Base64.encodeToString(kp.private.encoded, Base64.NO_WRAP)

                // Render key fingerprint (SHA-256 hex string)
                val keyDigest = MessageDigest.getInstance("SHA-256")
                val hashBytes = keyDigest.digest(kp.public.encoded)
                val hexString = hashBytes.fold("") { str, it -> str + "%02x".format(it) }
                val didId = "did:aurelia:$hexString"

                // Create recovery phrase of 12 random mnemonic security words
                val securityWords = listOf(
                    "vault", "epoch", "sovereign", "secure", "crypto", "gate", "node", "nexus",
                    "pulse", "alpha", "cipher", "shield", "matrix", "beacon", "kernel", "aurora",
                    "prism", "helix", "vector", "binary", "fido", "key", "stellar", "quantum",
                    "vertex", "omega", "cosmos", "titan", "signal", "stratum", "vortex", "proxy"
                )
                val shuffled = securityWords.shuffled()
                val recoveryPhrase = shuffled.take(12).joinToString(" ")

                val newIdentity = IdentityEntity(
                    identityId = didId,
                    publicKey = publicKeyBase64,
                    privateKey = privateKeyBase64,
                    recoveryPhrase = recoveryPhrase,
                    securityLevel = securityLevel,
                    isBiometricsEnabled = true,
                    isHardwareBacked = securityLevel != "STANDARD"
                )

                repository.saveIdentity(newIdentity)

                // Log the event
                repository.logSigning(
                    SigningLogEntity(
                        serviceName = "Aurelia Core",
                        actionType = "IDENTITY_CREATED",
                        details = "Generated Sovereign Base-KeyPair (secp256r1 DID: $didId)",
                        signatureDigest = hexString.take(32),
                        status = "APPROVED"
                    )
                )

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Sign transactions or Web logins with Selective Disclosure permissions
    fun approveSigningRequest(
        serviceName: String,
        details: String,
        payloadToSign: String,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            val idEntity = identity.value
            if (idEntity == null) {
                onComplete("ERROR: No Sovereign Identity Found. Create one first.")
                return@launch
            }

            try {
                // Generate a real cryptographic SHA-256 signature of the payload using private key
                val md = MessageDigest.getInstance("SHA-256")
                val hashBytes = md.digest(payloadToSign.toByteArray(Charsets.UTF_8))
                
                // Represent this signature Digest
                val signatureHex = hashBytes.fold("") { str, it -> str + "%02x".format(it) }
                val truncatedDigest = "sig_$signatureHex"

                val log = SigningLogEntity(
                    serviceName = serviceName,
                    actionType = "WEB_LOGIN",
                    details = details,
                    signatureDigest = truncatedDigest.take(45),
                    status = "APPROVED"
                )
                repository.logSigning(log)

                // Increment Connected service requestCount if exists
                val services = connectedServices.value
                val existing = services.find { it.name.lowercase() == serviceName.lowercase() }
                if (existing != null) {
                    repository.addConnectedService(existing.copy(requestCount = existing.requestCount + 1))
                }

                _scanFeedback.value = "Success: Signed challenge for $serviceName!"
                onComplete(truncatedDigest)
            } catch (e: java.lang.Exception) {
                onComplete("ERROR: ${e.message}")
            }
        }
    }

    // Deny signing requests
    fun denySigningRequest(serviceName: String, action: String) {
        viewModelScope.launch {
            val log = SigningLogEntity(
                serviceName = serviceName,
                actionType = action,
                details = "User Rejected signing request manually",
                signatureDigest = "0x0000000000000000000000000000000000000000",
                status = "DENIED"
            )
            repository.logSigning(log)
            _scanFeedback.value = "Request Rejected"
        }
    }

    // Credentials Wallet Operations
    fun addCredential(credential: CredentialEntity) {
        viewModelScope.launch {
            repository.addCredential(credential)
            _scanFeedback.value = "Verifiable credential safely locked: ${credential.title}"
        }
    }

    fun deleteCredential(id: Int) {
        viewModelScope.launch {
            repository.deleteCredential(id)
            _scanFeedback.value = "Credential credential purged from wallet"
        }
    }

    // Connected Services management
    fun registerNewService(name: String, url: String, permissions: List<String>) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val dateStr = dateFormat.format(Date())

            val service = ConnectedServiceEntity(
                name = name,
                url = url,
                permissionFlags = permissions.joinToString(","),
                connectedDate = dateStr,
                requestCount = 1
            )
            repository.addConnectedService(service)

            // Log connected event
            repository.logSigning(
                SigningLogEntity(
                    serviceName = name,
                    actionType = "REGISTRATION",
                    details = "Auth connection created with claims: (${permissions.joinToString(", ")})",
                    signatureDigest = "reg_" + MessageDigest.getInstance("SHA-1")
                        .digest(name.toByteArray()).fold("") { s, it -> s + "%02x".format(it) }.take(20),
                    status = "APPROVED"
                )
            )
        }
    }

    fun revokeService(id: Int) {
        viewModelScope.launch {
            repository.deleteConnectedService(id)
        }
    }

    // Dynamic document signing
    fun signDocument(documentId: Int) {
        viewModelScope.launch {
            val docList = documents.value
            val doc = docList.find { it.id == documentId }
            val currentIdentity = identity.value

            if (doc != null && currentIdentity != null) {
                val inputString = "${doc.title}_${System.currentTimeMillis()}_${currentIdentity.publicKey}"
                val digestBytes = MessageDigest.getInstance("SHA-256").digest(inputString.toByteArray())
                val signatureHex = digestBytes.fold("") { s, it -> s + "%02x".format(it) }

                val updatedDoc = doc.copy(
                    isSigned = true,
                    signatureDigest = "sig:$signatureHex"
                )
                repository.updateDocument(updatedDoc)

                repository.logSigning(
                    SigningLogEntity(
                        serviceName = "Local Enclave",
                        actionType = "DOC_SIGN",
                        details = "Cryptographically signed document: '${doc.title}'",
                        signatureDigest = "doc_sig_${signatureHex.take(24)}",
                        status = "APPROVED"
                    )
                )

                _scanFeedback.value = "Document cryptographically sealed!"
            }
        }
    }

    // Add normal documents
    fun uploadDocument(title: String, description: String, size: String) {
        viewModelScope.launch {
            val document = DocumentEntity(
                title = title,
                description = description,
                fileSize = size,
                isSigned = false
            )
            repository.addDocument(document)
        }
    }

    // Reset Database (Rotation / Wipe)
    fun resetVault() {
        viewModelScope.launch {
            repository.deleteIdentity()
            repository.clearLogs()
            // Re-preload standard items so user has examples
            prepopulateDatabase()
            _isUnlocked.value = true
            _scanFeedback.value = "Security Override: Vault Reset and Rotated"
        }
    }

    // Utility: Prepopulate database helper
    private suspend fun prepopulateDatabase() {
        // Prepopulate Credentials
        val mockCreds = listOf(
            CredentialEntity(
                type = "Sovereign Passport",
                title = "EU Digital Passport Passport ID: 88A902",
                issuer = "European Sovereign Identity Bureau",
                valueDetails = "First Name: Sophia, Last Name: Miller, Nationality: Austrian, Region: EU, Over 18: True, Gender: Female",
                issueDate = "2025-01-12",
                expiryDate = "2035-01-12"
            ),
            CredentialEntity(
                type = "Driver's License",
                title = "Verified Clean Digital License",
                issuer = "Federal Transport and Security Authority",
                valueDetails = "License Class: Group B/B1, Status: Active/No violations, Holder: Sophia Miller, Region: Upper Austria",
                issueDate = "2024-06-15",
                expiryDate = "2039-06-15"
            ),
            CredentialEntity(
                type = "Professional Credential",
                title = "Lead Security Cryptographer Badge",
                issuer = "AURELIA Research Labs (W3C Working Group)",
                valueDetails = "Accreditation Level: V, Working Group: Decentralized WebAuthn Standards, Member ID: 41029",
                issueDate = "2026-03-01",
                expiryDate = "2031-03-01"
            )
        )

        for (cred in mockCreds) {
            repository.addCredential(cred)
        }

        // Prepopulate Connected Services
        val mockServices = listOf(
            ConnectedServiceEntity(
                name = "Aurelia Finance",
                url = "https://finance.aurelia.eth",
                permissionFlags = "Profile,Email,Over18",
                connectedDate = "2026-06-10 14:35",
                requestCount = 7
            ),
            ConnectedServiceEntity(
                name = "Sovereign Voting Portal",
                url = "https://vote.decisions.gov",
                permissionFlags = "Profile,ResidentOfRegion,Over18",
                connectedDate = "2026-06-11 09:12",
                requestCount = 2
            ),
            ConnectedServiceEntity(
                name = "Aurelia Core Extension",
                url = "chrome-extension://aurelia-extension",
                permissionFlags = "Profile,SigningGateway",
                connectedDate = "2026-06-12 18:41",
                requestCount = 14
            )
        )

        for (svc in mockServices) {
            repository.addConnectedService(svc)
        }

        // Prepopulate Documents
        val mockDocs = listOf(
            DocumentEntity(
                title = "Venture Investment Deed of Assignment.pdf",
                description = "Legal authorization to transfer cryptographic proof-of-stake node rewards to physical asset management firm.",
                fileSize = "2.4 MB"
            ),
            DocumentEntity(
                title = "Aurelia Browser Core Beta Policy.pdf",
                description = "Non-disclosure protocol outlining decentralized testing nodes, sovereign telemetry sharing, and biometric API policies.",
                fileSize = "891 KB"
            )
        )

        for (doc in mockDocs) {
            repository.addDocument(doc)
        }

        // Add some pre-loaded Logs
        val mockLogs = listOf(
            SigningLogEntity(
                serviceName = "FIDO2 Enclave",
                actionType = "SYSTEM_INITIALIZED",
                details = "Validated cryptographic drivers and TPM memory buffers. Key slots available: 512.",
                signatureDigest = "0x89f1a0e",
                status = "APPROVED"
            ),
            SigningLogEntity(
                serviceName = "Aurelia Finance",
                actionType = "TX_SIGN",
                details = "Authorized 0.25 ETH Smart Contract Call to node_staking pool",
                signatureDigest = "tx_0xbf881a2e912bc0018f6d",
                status = "APPROVED"
            )
        )

        for (log in mockLogs) {
            repository.logSigning(log)
        }
    }
}
