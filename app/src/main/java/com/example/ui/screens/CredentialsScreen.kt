package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CredentialEntity
import com.example.ui.theme.*
import com.example.viewmodel.VaultViewModel
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CredentialsScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val credentials by viewModel.credentials.collectAsState()
    val identity by viewModel.identity.collectAsState()

    var selectedCredential by remember { mutableStateOf<CredentialEntity?>(null) }
    var showAddCredentialDialog by remember { mutableStateOf(false) }

    // On startup or change, select first credential as default for focus if available
    LaunchedEffect(credentials) {
        if (selectedCredential == null && credentials.isNotEmpty()) {
            selectedCredential = credentials.first()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureGraphite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP CARD EXPLAINER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = LightGraphite)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.FolderShared, contentDescription = "", tint = BrassGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "SOVEREIGN CREDENTIAL WALLET",
                            color = BrassGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "Verifiable Credentials reside purely in your physical partition. Unlike centralized passports, they are sealed by official cryptographic keys and can be selectively disclosed to peer sites.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Button(
                        onClick = { showAddCredentialDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = PaleBrass),
                        border = BorderStroke(1.dp, BrassGold),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .testTag("add_credential_trigger")
                    ) {
                        Icon(imageVector = Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ENGRAVE NEW CREDENTIAL", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // WALLET ITEMS SELECT PANEL
        item {
            Text(
                text = "ACTIVE SECURE VAULT PASSES",
                color = Color.Gray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        if (credentials.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(LightGraphite, RoundedCornerShape(12.dp))
                        .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No credentials saved. Tap ENGRAVE above to issue.", color = Color.Gray, fontSize = 12.sp)
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    credentials.forEach { cred ->
                        val isSelected = selectedCredential?.id == cred.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) DeepNavy else LightGraphite)
                                .border(
                                    1.dp,
                                    if (isSelected) BrassGold else MediumGraphite,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedCredential = cred }
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = when (cred.type) {
                                        "Sovereign Passport" -> Icons.Default.Public
                                        "Driver's License" -> Icons.Default.DirectionsCar
                                        "Professional Credential" -> Icons.Default.CardMembership
                                        else -> Icons.Default.WorkspacePremium
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) BrassGold else Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = cred.type,
                                    color = if (isSelected) PaleBrass else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = cred.issuer.substringBefore(" "),
                                    color = Color.DarkGray,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // FOCUSED CREDENTIAL DETAILS & ACTIVE SELECTIVE DISCLOSURE
        selectedCredential?.let { cred ->
            item {
                CredentialDetailsComponent(
                    credential = cred,
                    identityDid = identity?.identityId ?: "did:aurelia:uninitialized",
                    onDelete = {
                        viewModel.deleteCredential(cred.id)
                        selectedCredential = null
                    }
                )
            }

            item {
                SelectiveDisclosureSimulator(credential = cred, identityDid = identity?.identityId ?: "did:aurelia:uninitialized")
            }
        }
    }

    // MODAL SHEET TO CREATE A NEW VERIFIABLE CREDENTIAL
    if (showAddCredentialDialog) {
        AddCredentialSheet(
            onDismiss = { showAddCredentialDialog = false },
            onSave = { type, title, issuer, claims ->
                val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val issue = formatter.format(Date())
                val cal = Calendar.getInstance()
                cal.add(Calendar.YEAR, 5)
                val expiry = formatter.format(cal.time)

                val content = claims.entries.joinToString(", ") { "${it.key}: ${it.value}" }
                viewModel.addCredential(
                    CredentialEntity(
                        type = type,
                        title = title,
                        issuer = issuer,
                        valueDetails = content,
                        issueDate = issue,
                        expiryDate = expiry
                    )
                )
                showAddCredentialDialog = false
            }
        )
    }
}

@Composable
fun CredentialDetailsComponent(
    credential: CredentialEntity,
    identityDid: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = LightGraphite)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "CURRENTLY SELECTED PASS", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(text = credential.title, color = PaleBrass, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(onClick = onDelete) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete from wallet", tint = TelemetryCrimson, modifier = Modifier.size(18.dp))
                }
            }

            Divider(color = MediumGraphite)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "ISSUER AUTHORITY", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(text = credential.issuer, color = TelemetryCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "W3C STANDARD STATUS", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(modifier = Modifier.size(6.dp).background(TelemetryGreen, RoundedCornerShape(3.dp)))
                        Text(text = "ACTIVE VERIFIED", color = TelemetryGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // Render claims key-values
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureGraphite, RoundedCornerShape(6.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "RAW CRYPTOGRAPHIC CLAIMS BLOCK", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                val claims = credential.valueDetails.split(", ")
                claims.forEach { claim ->
                    val pair = claim.split(": ")
                    if (pair.size >= 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = pair[0], color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text(text = pair[1], color = PaleBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SecurityKeyMetricField(label = "ISSUED", value = credential.issueDate)
                SecurityKeyMetricField(label = "OFFICIAL EXPIRE", value = credential.expiryDate)
                SecurityKeyMetricField(label = "DID ANCHOR", value = identityDid.take(16) + "...")
            }
        }
    }
}

@Composable
fun SelectiveDisclosureSimulator(
    credential: CredentialEntity,
    identityDid: String
) {
    // Read the claims format
    val claimsMap = remember(credential.valueDetails) {
        credential.valueDetails.split(", ").mapNotNull {
            val p = it.split(": ")
            if (p.size >= 2) p[0] to p[1] else null
        }.toMap()
    }

    var discloseName by remember { mutableStateOf(true) }
    var discloseIssuerToggle by remember { mutableStateOf(true) }
    var forceZeroKnowledgeAge by remember { mutableStateOf(false) }
    var forceZeroKnowledgeResidency by remember { mutableStateOf(false) }

    var disclosureProofBytes by remember { mutableStateOf<String?>(null) }
    var proofClaimOutput by remember { mutableStateOf<String>("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TelemetryGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = LightGraphite)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = "", tint = TelemetryGreen, modifier = Modifier.size(18.dp))
                Text(
                    text = "SELECTIVE DISCLOSURE PROOF PROTOCOL",
                    color = TelemetryGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = "Simulate presenting details to a website. Toggle sliders to exclude sensitive variables, or convert them to zero-disclosure binary assertions (e.g., proving Over-18, omitting birthdates).",
                color = Color.Gray,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )

            Divider(color = MediumGraphite)

            // Select Toggles
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Name Toggle
                DisclosureOptionRow(
                    label = "Disclose Holder Full Name",
                    active = discloseName,
                    onToggle = { discloseName = it }
                )

                // Issuer toggle
                DisclosureOptionRow(
                    label = "Disclose Issuer Authority Cert",
                    active = discloseIssuerToggle,
                    onToggle = { discloseIssuerToggle = it }
                )

                // Zero knowledge options if fields are available in credential claims
                val hasAge = claimsMap.keys.any { it.contains("Age") || it.contains("Over 18") }
                if (hasAge) {
                    DisclosureOptionRow(
                        label = "Zero-Knowledge Age Verification (OVER 18 = TRUE)",
                        active = forceZeroKnowledgeAge,
                        onToggle = { forceZeroKnowledgeAge = it }
                    )
                }

                val hasResidency = claimsMap.keys.any { it.contains("Region") || it.contains("Address") }
                if (hasResidency) {
                    DisclosureOptionRow(
                        label = "Zero-Knowledge Region Residency (EU RESIDENT = TRUE)",
                        active = forceZeroKnowledgeResidency,
                        onToggle = { forceZeroKnowledgeResidency = it }
                    )
                }
            }

            Button(
                onClick = {
                    // Simulates constructing a zero knowledge proof / cryptographic hash
                    val itemsToDisclose = mutableListOf<String>()
                    if (discloseName) {
                        itemsToDisclose.add("Holder: ${claimsMap["First Name"] ?: ""} ${claimsMap["Last Name"] ?: ""}")
                    }
                    if (discloseIssuerToggle) {
                        itemsToDisclose.add("Issuer: ${credential.issuer}")
                    }
                    if (forceZeroKnowledgeAge) {
                        itemsToDisclose.add("Sovereign_Proof[AgeChecked]: over_18=TRUE (Exact birth year hidden)")
                    } else if (claimsMap["Over 18"] != null) {
                        itemsToDisclose.add("AgeChecked: over_18=${claimsMap["Over 18"]}")
                    }
                    if (forceZeroKnowledgeResidency) {
                        itemsToDisclose.add("Sovereign_Proof[ResidencyChecked]: is_eu_resident=TRUE (Exact address hidden)")
                    } else if (claimsMap["Region"] != null) {
                        itemsToDisclose.add("ResidencyChecked: region=${claimsMap["Region"]}")
                    }

                    val disclosureExpression = itemsToDisclose.joinToString(";")
                    val salt = UUID.randomUUID().toString().take(6)
                    val digestInput = "$disclosureExpression|$identityDid|$salt"

                    val digest = MessageDigest.getInstance("SHA-256").digest(digestInput.toByteArray())
                    val proofHex = "zkproof_0x" + digest.fold("") { s, it -> s + "%02x".format(it) }

                    disclosureProofBytes = proofHex
                    proofClaimOutput = if (itemsToDisclose.isEmpty()) "Empty Claim Set" else itemsToDisclose.joinToString("\n")
                },
                colors = ButtonDefaults.buttonColors(containerColor = TelemetryGreen, contentColor = PureGraphite),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_proof_button")
            ) {
                Text("SEAL DISCLOSURE MATRICES & PROVE", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }

            AnimatedVisibility(visible = disclosureProofBytes != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PureGraphite, RoundedCornerShape(6.dp))
                        .border(1.dp, TelemetryGreen.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "TRANSMITTED PAYLOAD TO CONSUMER", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = proofClaimOutput,
                        color = PaleBrass,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "PROOF DIGITAL CERTIFICATE HASH (FIDO2)", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = disclosureProofBytes ?: "",
                        color = TelemetryCyan,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DisclosureOptionRow(
    label: String,
    active: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = PaleBrass, fontSize = 11.sp)
        Switch(
            checked = active,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TelemetryGreen,
                checkedTrackColor = DeepNavy,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = PureGraphite
            ),
            modifier = Modifier.scale(0.8f)
        )
    }
}

@Composable
fun AddCredentialSheet(
    onDismiss: () -> Unit,
    onSave: (type: String, title: String, issuer: String, claims: Map<String, String>) -> Unit
) {
    var selectedType by remember { mutableStateOf("Professional Credential") }
    var title by remember { mutableStateOf("") }
    var issuer by remember { mutableStateOf("Decentralized Autonomous Issuer Corp") }

    var claimKey1 by remember { mutableStateOf("Holder") }
    var claimValue1 by remember { mutableStateOf("") }
    var claimKey2 by remember { mutableStateOf("Credential Level") }
    var claimValue2 by remember { mutableStateOf("Aurelia-X") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "ENGRAVE VERIFIABLE CREDENTIAL",
                color = BrassGold,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select Credential Archetype", color = Color.Gray, fontSize = 11.sp)
                val options = listOf("Sovereign Passport", "Driver's License", "Professional Credential")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEach { opt ->
                        val isSelected = selectedType == opt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isSelected) DeepNavy else PureGraphite, RoundedCornerShape(4.dp))
                                .border(1.dp, if (isSelected) BrassGold else Color.DarkGray, RoundedCornerShape(4.dp))
                                .clickable { selectedType = opt }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                opt.replace(" ", "\n"),
                                color = if (isSelected) BrassGold else Color.Gray,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Credential Title") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrassGold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("cred_title_input")
                )

                OutlinedTextField(
                    value = issuer,
                    onValueChange = { issuer = it },
                    label = { Text("Official Issuer") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrassGold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("cred_issuer_input")
                )

                Text("Engrave Custom claims properties", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = claimKey1,
                        onValueChange = { claimKey1 = it },
                        label = { Text("Name Column") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TelemetryCyan, unfocusedBorderColor = Color.DarkGray)
                    )
                    OutlinedTextField(
                        value = claimValue1,
                        onValueChange = { claimValue1 = it },
                        label = { Text("Claim Value") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TelemetryCyan, unfocusedBorderColor = Color.DarkGray)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = claimKey2,
                        onValueChange = { claimKey2 = it },
                        label = { Text("Detail Category") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TelemetryCyan, unfocusedBorderColor = Color.DarkGray)
                    )
                    OutlinedTextField(
                        value = claimValue2,
                        onValueChange = { claimValue2 = it },
                        label = { Text("Value Code") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TelemetryCyan, unfocusedBorderColor = Color.DarkGray)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotEmpty()) {
                        val map = mutableMapOf<String, String>()
                        if (claimValue1.isNotEmpty()) map[claimKey1] = claimValue1
                        if (claimValue2.isNotEmpty()) map[claimKey2] = claimValue2
                        onSave(selectedType, title, issuer, map)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = PureGraphite),
                modifier = Modifier.testTag("save_cred_button")
            ) {
                Text("ENGRAVE PASS", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PureGraphite, contentColor = Color.Gray)
            ) {
                Text("CANCEL")
            }
        },
        containerColor = LightGraphite
    )
}


