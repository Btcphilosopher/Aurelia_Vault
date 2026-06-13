package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "identity_table")
data class IdentityEntity(
    @PrimaryKey val id: Int = 1,
    val identityId: String,
    val publicKey: String,
    val privateKey: String,
    val recoveryPhrase: String,
    val securityLevel: String, // "STANDARD" | "FIDO2_TPM" | "SECURE_ENCLAVE"
    val isBiometricsEnabled: Boolean,
    val isHardwareBacked: Boolean,
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "credentials_table")
data class CredentialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "Sovereign Passport", "Driver's License", "Professional Credential", "University Degree"
    val title: String,
    val issuer: String,
    val isVerified: Boolean = true,
    val valueDetails: String, // Comma separated key-value pairs
    val issueDate: String,
    val expiryDate: String
)

@Entity(tableName = "connected_services_table")
data class ConnectedServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val url: String,
    val permissionFlags: String, // e.g. "Profile,Email,AgeVerification,Residency"
    val connectedDate: String,
    val requestCount: Int = 0
)

@Entity(tableName = "signing_logs_table")
data class SigningLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serviceName: String,
    val actionType: String, // "WEB_LOGIN", "TX_SIGN", "DOC_SIGN", "IDENTITY_CREATED"
    val details: String,
    val signatureDigest: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String // "APPROVED", "DENIED"
)

@Entity(tableName = "documents_table")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val fileSize: String,
    val uploadDate: Long = System.currentTimeMillis(),
    val signatureDigest: String = "",
    val isSigned: Boolean = false
)
