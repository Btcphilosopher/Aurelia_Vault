package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.VaultViewModel
import java.util.*

@Composable
fun SandboxScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val identity by viewModel.identity.collectAsState()

    // Interactive configuration
    var selectedReqType by remember { mutableStateOf("LOGIN") } // "LOGIN" or "DISCLOSE_VERIFY"
    var webRequester by remember { mutableStateOf("aurelia-staking.eth") }
    var challengeNonce by remember { mutableStateOf("challenge_nonce_" + UUID.randomUUID().toString().take(8)) }

    // Disclosure requests checkboxes
    var askForProfile by remember { mutableStateOf(true) }
    var askForEmail by remember { mutableStateOf(true) }
    var askForAgeVerify by remember { mutableStateOf(false) }
    var askForResidencyVerify by remember { mutableStateOf(false) }

    // Simulated modal request prompt
    var showPromptModal by remember { mutableStateOf(false) }
    var simulationResultJson by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureGraphite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SANDBOX HEADER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = LightGraphite)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.IntegrationInstructions, contentDescription = "", tint = BrassGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "AURELIA SDK & BROWSER INTEGRATION SANDBOX",
                            color = BrassGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "This environment acts as a mock client browser extension. Developers can trigger secure passwordless auth challenges and selective identity claims requests to check how the vault processes and seals proof packets.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // CONTROL CONFIGURATION
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = LightGraphite)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. CONFIGURE API DISPATCH REQUEST",
                        color = PaleBrass,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Divider(color = MediumGraphite)

                    // Request selection tab
                    Text("API Challenge Type", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Pair("LOGIN", "Passwordless FIDO2"),
                            Pair("DISCLOSE_VERIFY", "Selective DID Proof")
                        ).forEach { (type, description) ->
                            val isSelected = selectedReqType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSelected) DeepNavy else PureGraphite, RoundedCornerShape(6.dp))
                                    .border(1.dp, if (isSelected) BrassGold else Color.DarkGray, RoundedCornerShape(6.dp))
                                    .clickable { selectedReqType = type }
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = description, color = if (isSelected) BrassGold else Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(text = "API: $type", color = if (isSelected) PaleBrass else Color.DarkGray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }

                    // Input Website Origin
                    OutlinedTextField(
                        value = webRequester,
                        onValueChange = { webRequester = it },
                        label = { Text("Client Origin (Website URL)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrassGold,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("sandbox_requester_input")
                    )

                    // Input Challenge Origin
                    OutlinedTextField(
                        value = challengeNonce,
                        onValueChange = { challengeNonce = it },
                        label = { Text("Server Challenge Nonce") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrassGold,
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("sandbox_challenge_input")
                    )

                    // Conditional claims selections
                    if (selectedReqType == "DISCLOSE_VERIFY") {
                        Text(
                            text = "Claims Permissions Requested",
                            color = Color.Gray,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            DisclosureCheckerRow(label = "Primary Profile Name", checked = askForProfile, onCheckedChange = { askForProfile = it })
                            DisclosureCheckerRow(label = "Contact Email Address", checked = askForEmail, onCheckedChange = { askForEmail = it })
                            DisclosureCheckerRow(label = "Age Checked Gate (Over-18 Signature only)", checked = askForAgeVerify, onCheckedChange = { askForAgeVerify = it })
                            DisclosureCheckerRow(label = "Country Residence Checked Gate (Safe residency status)", checked = askForResidencyVerify, onCheckedChange = { askForResidencyVerify = it })
                        }
                    }

                    Button(
                        onClick = {
                            showPromptModal = true
                            simulationResultJson = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = PureGraphite),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .testTag("simulate_api_trigger")
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("DISPATCH GRAPHITE CHALLENGE", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // MOCK DIALOG / LIVE PROMPT POPUP
        if (showPromptModal) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TelemetryAmber, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = DeepNavy)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Security, contentDescription = "", tint = TelemetryAmber, modifier = Modifier.size(20.dp))
                            Text(
                                "AURELIA BROWSER: SECURE PINNED GATEWAY",
                                color = TelemetryAmber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Divider(color = MediumGraphite)

                        Text(
                            text = "Origin: $webRequester",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        if (selectedReqType == "LOGIN") {
                            Text(
                                text = "Is requesting passwordless sign-in authentication. Aurelia Vault will log you in cryptographically by signing the server nonce challenge. No data is shared.",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        } else {
                            Text(
                                text = "Is requesting verifiable cryptographic claims disclosure proof for standard assertions:",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (askForProfile) BulletDescRow("Profile Identity claims (Name, Bio)")
                                if (askForEmail) BulletDescRow("Email credential reference")
                                if (askForAgeVerify) BulletDescRow("Statutory Zero-Knowledge Proof: Over 18")
                                if (askForResidencyVerify) BulletDescRow("Statutory Zero-Knowledge Proof: Region Resident")
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        if (identity == null) {
                            Text(
                                "ERROR: Identity keys empty. Go to DASHBOARD and click Generate Genesis Keys first.",
                                color = TelemetryCrimson,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = { showPromptModal = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CLOSE")
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        // Authorize signing challenge
                                        val claims = mutableListOf<String>()
                                        if (selectedReqType == "DISCLOSE_VERIFY") {
                                            if (askForProfile) claims.add("Profile")
                                            if (askForEmail) claims.add("Email")
                                            if (askForAgeVerify) claims.add("AgeOver18")
                                            if (askForResidencyVerify) claims.add("ResidencyRegion")
                                        }

                                        viewModel.approveSigningRequest(
                                            serviceName = webRequester,
                                            details = if (selectedReqType == "LOGIN") "Signature Challenge validation" else "Claims proof disclosure",
                                            payloadToSign = "$challengeNonce|${claims.joinToString(",")}",
                                        ) { signature ->
                                            viewModel.registerNewService(
                                                name = webRequester,
                                                url = "https://$webRequester",
                                                permissions = if (claims.isNotEmpty()) claims else listOf("Profile", "EncryptionKey")
                                            )

                                            // Render complete response JSON
                                            simulationResultJson = """
{
  "client_origin": "https://$webRequester",
  "client_did": "${identity!!.identityId}",
  "fido2_response": {
    "challenge_nonce": "$challengeNonce",
    "signature_proof_digest": "$signature",
    "security_profile": "TPM_HARDWARE_BACKED_FIDO2",
    "key_slot_ecc": "${identity!!.publicKey.take(24)}..."
  },
  "disclosed_claims": {
    "profile_checked": ${askForProfile || selectedReqType == "LOGIN"},
    "email_checked": ${askForEmail && selectedReqType == "DISCLOSE_VERIFY"},
    "zero_knowledge_proofs": [
      ${if (askForAgeVerify && selectedReqType == "DISCLOSE_VERIFY") "\"age_checked_over_18=TRUE\"" else ""},
      ${if (askForResidencyVerify && selectedReqType == "DISCLOSE_VERIFY") "\"residency_is_eu=TRUE\"" else ""}
    ]
  },
  "status": "APPROVED",
  "timestamp": ${System.currentTimeMillis()}
}
                                            """.trimIndent()
                                                .replace("\n\n", "\n") // Clean formatting
                                        }
                                        showPromptModal = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryGreen, contentColor = PureGraphite),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sandbox_approve_signing")
                                ) {
                                    Text("APPROVE & SIGN", fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }

                                Button(
                                    onClick = {
                                        viewModel.denySigningRequest(webRequester, selectedReqType)
                                        simulationResultJson = """
{
  "client_origin": "https://$webRequester",
  "status": "REJECTED_BY_USER",
  "error_code": 4001,
  "timestamp": ${System.currentTimeMillis()}
}
                                        """.trimIndent()
                                        showPromptModal = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryCrimson.copy(alpha = 0.2f), contentColor = TelemetryCrimson),
                                    border = BorderStroke(1.dp, TelemetryCrimson),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("sandbox_deny_signing")
                                ) {
                                    Text("DENY CHALLENGE", fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }

        // OUTPUT JSON SCHEME
        simulationResultJson?.let { json ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TelemetryGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = LightGraphite)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(imageVector = Icons.Default.Terminal, contentDescription = "", tint = TelemetryGreen, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "WEBSITE RESPONSE PAYLOAD (JSON)",
                                    color = TelemetryGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            IconButton(onClick = { simulationResultJson = null }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            }
                        }

                        Divider(color = MediumGraphite)

                        Text(
                            text = json,
                            color = PaleBrass,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 14.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PureGraphite, RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DisclosureCheckerRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = null,
                tint = if (checked) TelemetryCyan else Color.Gray,
                modifier = Modifier.size(18.dp)
            )
            Text(text = label, color = PaleBrass, fontSize = 11.sp)
        }
    }
}

@Composable
fun BulletDescRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(4.dp)
                .background(TelemetryAmber, CircleShape)
        )
        Text(text = text, color = PaleBrass, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}
