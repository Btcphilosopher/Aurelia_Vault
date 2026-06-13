package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IdentityEntity
import com.example.data.SigningLogEntity
import com.example.ui.theme.*
import com.example.viewmodel.VaultViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val identity by viewModel.identity.collectAsState()
    val logs by viewModel.signingLogs.collectAsState()
    val isUnlocked by viewModel.isUnlocked.collectAsState()
    val feedback by viewModel.scanFeedback.collectAsState()

    val credentials by viewModel.credentials.collectAsState()
    val services by viewModel.connectedServices.collectAsState()
    val documents by viewModel.documents.collectAsState()

    val context = LocalContext.current

    // Trigger toast if cryptographic feedback occurs (biometrics, encryption status changes)
    LaunchedEffect(feedback) {
        feedback?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearFeedback()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureGraphite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SYSTEM TELEMETRY HEADER
        item {
            TelemetryHeaderSection(
                identity = identity,
                isUnlocked = isUnlocked,
                onLockClick = { viewModel.lockVault() },
                onUnlockClick = { viewModel.unlockVault(true) }
            )
        }

        // BIOMETRIC OVERLAY IF LOCKED
        if (!isUnlocked) {
            item {
                SecurityLockoutPanel(
                    onScanSuccess = { viewModel.unlockVault(true) },
                    onScanFail = { viewModel.unlockVault(false) }
                )
            }
        } else {
            // UNLOCKED CONTENT
            item {
                StatsGridSection(
                    credsCount = credentials.size,
                    servicesCount = services.size,
                    logsCount = logs.size,
                    docsCount = documents.size
                )
            }

            // SOVEREIGN IDENTITY COMPONENT
            item {
                IdentityCardComponent(
                    identity = identity,
                    onGenerateGenesis = { level -> viewModel.createSovereignIdentity(level) },
                    onRotateKeys = { viewModel.resetVault() },
                    context = context
                )
            }

            // RECOVERY SECURITY WORDS
            if (identity != null) {
                item {
                    MnemonicSection(recoveryPhrase = identity!!.recoveryPhrase)
                }

                item {
                    HardwareModuleSelector(
                        currentLevel = identity!!.securityLevel,
                        onSelectLevel = { newLevel ->
                            viewModel.createSovereignIdentity(newLevel)
                        }
                    )
                }
            }

            // DEVICE TRUST NETWORK
            item {
                DeviceTrustNetworkSection()
            }

            // AUDIT & SIGNING ACTIVITY HISTORY LOGS
            item {
                AuditLogsSection(logs = logs)
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun TelemetryHeaderSection(
    identity: IdentityEntity?,
    isUnlocked: Boolean,
    onLockClick: () -> Unit,
    onUnlockClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (isUnlocked) TelemetryGreen.copy(alpha = alphaPulse) else TelemetryCrimson.copy(
                                    alpha = alphaPulse
                                )
                            )
                    )
                    Text(
                        text = if (isUnlocked) "DECRYPTER SLOTS SEALED" else "VAULT LOCKED",
                        color = if (isUnlocked) TelemetryGreen else TelemetryCrimson,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Button(
                    onClick = if (isUnlocked) onLockClick else onUnlockClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isUnlocked) DeepNavy else TelemetryAmber,
                        contentColor = if (isUnlocked) PaleBrass else PureGraphite
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(28.dp)
                        .testTag("vault_toggle_lock")
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = "Lock",
                        modifier = Modifier.size(14.dp),
                        tint = if (isUnlocked) BrassGold else PureGraphite
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isUnlocked) "LOCK VAULT" else "BIOMETRIC UNLOCK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Divider(color = MediumGraphite)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "NETWORK GATEWAY", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = "AURELIA_BROWSER_CONNECTED",
                        color = TelemetryCyan,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "SIGNING ENGINES", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = if (identity != null) "secp256r1 ECC" else "NULL",
                        color = PaleBrass,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun SecurityLockoutPanel(
    onScanSuccess: () -> Unit,
    onScanFail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TelemetryCrimson.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = LightGraphite)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "Fingerprint scanning req",
                modifier = Modifier
                    .size(64.dp)
                    .clickable { onScanSuccess() },
                tint = TelemetryAmber
            )

            Text(
                text = "BIOMETRIC SENSOR VERIFICATION MANDATORY",
                color = PaleBrass,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace
            )

            Text(
                text = "The cryptographic keys are stored securely inside the hardware-backed secure storage. Approve scanning with simulated fingerprint sensor to decrypt.",
                color = Color.Gray,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onScanSuccess,
                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryGreen, contentColor = PureGraphite),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("PASS SCAN (MATCH)", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onScanFail,
                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryCrimson, contentColor = Color.White),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("FAIL SCAN (ERROR)", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatsGridSection(
    credsCount: Int,
    servicesCount: Int,
    logsCount: Int,
    docsCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatBox(label = "CREDENTIALS", count = credsCount.toString(), color = BrassGold, modifier = Modifier.weight(1f))
        StatBox(label = "SITES GRANTED", count = servicesCount.toString(), color = TelemetryCyan, modifier = Modifier.weight(1f))
        StatBox(label = "SIGN LOGS", count = logsCount.toString(), color = TelemetryGreen, modifier = Modifier.weight(1f))
        StatBox(label = "SEALED DOCS", count = docsCount.toString(), color = TelemetryAmber, modifier = Modifier.weight(1f))
    }
}

@Composable
fun StatBox(
    label: String,
    count: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .border(1.dp, MediumGraphite, RoundedCornerShape(8.dp))
            .background(GridCellBg)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = count, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = label, color = Color.Gray, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun IdentityCardComponent(
    identity: IdentityEntity?,
    onGenerateGenesis: (String) -> Unit,
    onRotateKeys: () -> Unit,
    context: Context
) {
    var showRotationConfirm by remember { mutableStateOf(false) }

    val isIdentityCreated = identity != null
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isIdentityCreated) {
                    Modifier.border(1.dp, NavyBorder, RoundedCornerShape(12.dp))
                } else {
                    Modifier.border(1.dp, BrassGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                }
            ),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isIdentityCreated) {
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(DeepNavy, DarkNavy)
                        )
                    } else {
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(LightGraphite, LightGraphite)
                        )
                    }
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.VpnKey, contentDescription = "Sovereign Key", tint = BrassGold, modifier = Modifier.size(20.dp))
                    Text(
                        text = "SOVEREIGN CRYPTO IDENTITY",
                        color = BrassGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (identity != null) {
                    Text(
                        text = "SECURE PINNED",
                        color = TelemetryGreen,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .border(1.dp, TelemetryGreen, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Divider(color = MediumGraphite)

            if (identity == null) {
                // Identity setup state
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Genesis Identity Slot Empty",
                        color = PaleBrass,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Initialize the sovereign client identity. Aurelia Vault will generate a local Elliptic-Curve private key (secp256r1 ECDSA) backed by device hardware sandbox variables.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        overflow = TextOverflow.Ellipsis
                    )

                    Button(
                        onClick = { onGenerateGenesis("FIDO2_TPM") },
                        colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = PureGraphite),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("genesis_creation_button")
                    ) {
                        Text("GENERATE SOVEREIGN GENESIS KEYS", fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            } else {
                // Identity displayed state
                var revealPrivate by remember { mutableStateOf(false) }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // ID Hash (DID)
                    Text(text = "CLIENT IDENTITY ID (DID)", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureGraphite, RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = identity.identityId,
                            color = TelemetryCyan,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy DID",
                            tint = BrassGold,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Sovereign DID", identity.identityId)
                                    clipboard.setPrimaryClip(clip)
                                    Toast
                                        .makeText(context, "Sovereign DID copied", Toast.LENGTH_SHORT)
                                        .show()
                                }
                        )
                    }

                    // Public Key Base64
                    Text(text = "PUBLIC ENCRYPTION KEY (ECC_SECP256R1)", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureGraphite, RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = identity.publicKey,
                            color = PaleBrass,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Private signing key display
                    Text(text = "PRIVATE SIGNING KEY (RESTRICTED ACCESS)", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PureGraphite, RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (revealPrivate) identity.privateKey else "••••••••••••••••••••••••••••••••••••••••••••••••••••",
                            color = if (revealPrivate) TelemetryGreen else Color.Gray,
                            fontSize = if (revealPrivate) 9.sp else 12.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { revealPrivate = !revealPrivate },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (revealPrivate) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Reveal Key",
                                tint = BrassGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Hard security metrics
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SecurityKeyMetricField(label = "HARDWARE", value = if (identity.isHardwareBacked) "TPM SECURITY" else "SANDBOXED")
                        SecurityKeyMetricField(label = "LEVEL", value = identity.securityLevel)
                        SecurityKeyMetricField(label = "BIOMETRICS", value = "ENFORCED (AES)")
                    }

                    Divider(color = MediumGraphite, modifier = Modifier.padding(vertical = 4.dp))

                    if (!showRotationConfirm) {
                        OutlinedButton(
                            onClick = { showRotationConfirm = true },
                            border = BorderStroke(1.dp, TelemetryCrimson),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryCrimson),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("WIPE & ROTATE KEYS (OVERRIDE)", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .border(1.dp, TelemetryCrimson.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .background(TelemetryCrimson.copy(alpha = 0.05f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "CRITICAL: This wipes all credentials, keys, linked services, and documents permanently. Are you sure you wish to initiate Security Override?",
                                color = TelemetryCrimson,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onRotateKeys()
                                        showRotationConfirm = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryCrimson, contentColor = Color.White),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("CONFIRM DESTRUCT", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                Button(
                                    onClick = { showRotationConfirm = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = PaleBrass),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("CANCEL", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityKeyMetricField(label: String, value: String) {
    Column {
        Text(text = label, color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
        Text(text = value, color = PaleBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun MnemonicSection(recoveryPhrase: String) {
    val words = recoveryPhrase.split(" ")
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.Shield, contentDescription = "Shield", tint = TelemetryAmber, modifier = Modifier.size(18.dp))
                Text(
                    text = "12-WORD IDENTITY RECOVERY PHRASE",
                    color = TelemetryAmber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = "Write these secret words down in order. If your physical device burns or resets, these words recover your sovereign keypair on standard FIDO2 client specifications.",
                color = Color.Gray,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )

            // Grid Layout for words
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (j in 0 until 3) {
                            val idx = i * 3 + j
                            if (idx < words.size) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(PureGraphite, RoundedCornerShape(4.dp))
                                        .border(1.dp, MediumGraphite, RoundedCornerShape(4.dp))
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}.",
                                        color = TelemetryCyan,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.width(18.dp)
                                    )
                                    Text(
                                        text = words[idx],
                                        color = PaleBrass,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HardwareModuleSelector(
    currentLevel: String,
    onSelectLevel: (String) -> Unit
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
            Text(
                text = "HARDWARE AUTHENTICATION SECURITY LAYER",
                color = PaleBrass,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("STANDARD", "Soft Sandbox"),
                    Pair("FIDO2_TPM", "TPM Hardware"),
                    Pair("SECURE_ENCLAVE", "T6 Enclave")
                ).forEach { (level, subtitle) ->
                    val isSelected = currentLevel == level
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) DeepNavy else PureGraphite)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) BrassGold else MediumGraphite,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { onSelectLevel(level) }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = level.replace("_", "\n"),
                                color = if (isSelected) BrassGold else Color.Gray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                color = if (isSelected) PaleBrass else Color.DarkGray,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceTrustNetworkSection() {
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.SettingsInputAntenna, contentDescription = "Trust network", tint = TelemetryCyan, modifier = Modifier.size(18.dp))
                    Text(
                        text = "TRUSTED DEVICE SYNCHRONISATION",
                        color = TelemetryCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    text = "PEER STATUS: REPEATER ACTIVE",
                    color = TelemetryGreen,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = "These active device terminals act as co-signing authorities. Signing challenges can be routed to or delegated by peer tokens.",
                color = Color.Gray,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )

            // Device list simulator
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DeviceNodeRow(name = "Aurelia Sovereign Phone (This Node)", status = "Primary Online", active = true)
                DeviceNodeRow(name = "Sophia's Pro Laptop Node", status = "Co-Signer Online", active = true)
                DeviceNodeRow(name = "Private Cloud Gateway Node", status = "Cloud Backup Synced", active = true, isBackup = true)
            }
        }
    }
}

@Composable
fun DeviceNodeRow(name: String, status: String, active: Boolean, isBackup: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PureGraphite, RoundedCornerShape(6.dp))
            .border(1.dp, MediumGraphite, RoundedCornerShape(6.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
                imageVector = if (isBackup) Icons.Default.CloudQueue else Icons.Default.Laptop,
                contentDescription = null,
                tint = if (active) TelemetryCyan else Color.Gray,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(text = name, color = PaleBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = status, color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            }
        }

        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (active) TelemetryGreen else TelemetryCrimson)
        )
    }
}

@Composable
fun AuditLogsSection(logs: List<SigningLogEntity>) {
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.History, contentDescription = "History", tint = TelemetryGreen, modifier = Modifier.size(18.dp))
                    Text(
                        text = "SECURE TELEMETRY & AUDIT LOG",
                        color = TelemetryGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Text(
                    text = "REAL-TIME LOGGING",
                    color = Color.Gray,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No Cryptographic activities recorded", color = Color.DarkGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    logs.take(5).forEach { log ->
                        AuditLogRow(log = log)
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogRow(log: SigningLogEntity) {
    val dateStr = remember(log.timestamp) {
        val sdf = SimpleDateFormat("HH:mm:ss (MM-dd)", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PureGraphite, RoundedCornerShape(4.dp))
            .border(
                width = 1.dp,
                color = if (log.status == "DENIED") TelemetryCrimson.copy(alpha = 0.3f) else MediumGraphite,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = log.actionType,
                    color = when (log.actionType) {
                        "IDENTITY_CREATED", "REGISTRATION" -> TelemetryCyan
                        "TX_SIGN" -> TelemetryAmber
                        "DOC_SIGN" -> BrassGold
                        else -> TelemetryGreen
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "•",
                    color = Color.DarkGray,
                    fontSize = 10.sp
                )
                Text(
                    text = log.serviceName,
                    color = PaleBrass,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = log.details,
                color = Color.Gray,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "SIGNATURE: ${log.signatureDigest}",
                color = Color.DarkGray,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text(
                text = log.status,
                color = if (log.status == "APPROVED") TelemetryGreen else TelemetryCrimson,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateStr,
                color = Color.DarkGray,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
