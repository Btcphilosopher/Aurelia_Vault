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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DocumentEntity
import com.example.ui.theme.*
import com.example.viewmodel.VaultViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SigningScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val documents by viewModel.documents.collectAsState()
    val identity by viewModel.identity.collectAsState()

    var showUploadDialog by remember { mutableStateOf(false) }
    var selectedDocumentToSign by remember { mutableStateOf<DocumentEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureGraphite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SUMMARY HEADER
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = LightGraphite)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.Draw, contentDescription = "", tint = BrassGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "SOVEREIGN DOCUMENT SIGNING",
                            color = BrassGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "Sign agreements, declarations, and software releases with zero reliance on cloud certificate providers. Every document is stamped with SHA-256 and verified through your public decentralized identity DID.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Button(
                        onClick = { showUploadDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy, contentColor = PaleBrass),
                        border = BorderStroke(1.dp, BrassGold),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .testTag("upload_agreement_trigger")
                    ) {
                        Icon(imageVector = Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("LOAD EXTERNAL DOCUMENT", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // PENDING SIGNATURES SECTION
        val unsignedDocs = documents.filter { !it.isSigned }
        item {
            Text(
                text = "PENDING SIGNATURE (${unsignedDocs.size})",
                color = TelemetryAmber,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        if (unsignedDocs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(LightGraphite, RoundedCornerShape(12.dp))
                        .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("All documents signed and sealed.", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        } else {
            items(unsignedDocs) { doc ->
                PendingDocumentRow(
                    doc = doc,
                    hasIdentity = identity != null,
                    onSignClick = { selectedDocumentToSign = doc }
                )
            }
        }

        // SEALED ARCHIVES SECTION
        val signedDocs = documents.filter { it.isSigned }
        item {
            Text(
                text = "SECURELY CO-SIGNED LEDGER (${signedDocs.size})",
                color = TelemetryGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        if (signedDocs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No signed signatures recorded yet.", color = Color.DarkGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        } else {
            items(signedDocs) { doc ->
                SignedDocumentRow(
                    doc = doc,
                    identityDid = identity?.identityId ?: ""
                )
            }
        }
    }

    // CONFIRM PATHWAY DIALOG SHEET
    selectedDocumentToSign?.let { doc ->
        ConfirmSigningDialog(
            doc = doc,
            onDismiss = { selectedDocumentToSign = null },
            onConfirmSign = {
                viewModel.signDocument(doc.id)
                selectedDocumentToSign = null
            }
        )
    }

    // LOAD FILE DIALOG STRING INPUT
    if (showUploadDialog) {
        UploadDocumentDialog(
            onDismiss = { showUploadDialog = false },
            onUpload = { title, desc, size ->
                viewModel.uploadDocument(title, desc, size)
                showUploadDialog = false
            }
        )
    }
}

@Composable
fun PendingDocumentRow(
    doc: DocumentEntity,
    hasIdentity: Boolean,
    onSignClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MediumGraphite, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = LightGraphite)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = TelemetryAmber, modifier = Modifier.size(20.dp))
                    Column {
                        Text(text = doc.title, color = PaleBrass, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = "SIZE: ${doc.fileSize}", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Box(
                    modifier = Modifier
                        .background(TelemetryAmber.copy(alpha = 0.1f), RoundedCornerShape(3.dp))
                        .border(1.dp, TelemetryAmber, RoundedCornerShape(3.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(text = "UNSIGNED", color = TelemetryAmber, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }

            Text(
                text = doc.description,
                color = Color.Gray,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onSignClick,
                enabled = hasIdentity,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = PureGraphite,
                    disabledContainerColor = Color.DarkGray,
                    disabledContentColor = Color.Gray
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("document_sign_btn_${doc.id}")
            ) {
                if (!hasIdentity) {
                    Text("GENERATE SOVEREIGN IDENTITY FIRST (LOCKED)", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                } else {
                    Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("BIOMETRICALLY SIGN CONTRACT", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SignedDocumentRow(
    doc: DocumentEntity,
    identityDid: String
) {
    val signDateStr = remember(doc.uploadDate) {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        sdf.format(Date(doc.uploadDate))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TelemetryGreen, RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = LightGraphite)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Task, contentDescription = null, tint = TelemetryGreen, modifier = Modifier.size(20.dp))
                    Column {
                        Text(text = doc.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = "SIZE: ${doc.fileSize} • SEAL_TIME: $signDateStr", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Box(
                    modifier = Modifier
                        .background(TelemetryGreen.copy(alpha = 0.1f), RoundedCornerShape(3.dp))
                        .border(1.dp, TelemetryGreen, RoundedCornerShape(3.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(text = "SEALED", color = TelemetryGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }

            Text(
                text = doc.description,
                color = Color.Gray,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureGraphite, RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                Text(text = "AUTHENTICATED SIGNATURE METADATA", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "SIGNER: $identityDid",
                    color = TelemetryCyan,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "DIGEST: ${doc.signatureDigest}",
                    color = TelemetryGreen,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "STANDARD: FIDO2 / ED25519 COMPRESSED",
                    color = Color.DarkGray,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun ConfirmSigningDialog(
    doc: DocumentEntity,
    onDismiss: () -> Unit,
    onConfirmSign: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "CONFIRM ENCLAVE CO_SIGN",
                color = BrassGold,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Do you want to authorize Aurelia Vault to cryptographically lock the following resource file and record the transaction log permanently in the local security ledger?",
                    fontSize = 11.sp,
                    color = PaleBrass
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "RESOURCE: ${doc.title}\nFILESIZE: ${doc.fileSize}",
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = "", tint = TelemetryGreen, modifier = Modifier.size(16.dp))
                    Text(text = "Unlocks key slot under FIDO2 rules", color = TelemetryGreen, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmSign,
                colors = ButtonDefaults.buttonColors(containerColor = TelemetryGreen, contentColor = PureGraphite),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.testTag("dialog_confirm_sign_btn")
            ) {
                Text("AUTHORIZE SIGNING", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PureGraphite, contentColor = Color.Gray),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text("ABORT")
            }
        },
        containerColor = LightGraphite
    )
}

@Composable
fun UploadDocumentDialog(
    onDismiss: () -> Unit,
    onUpload: (title: String, desc: String, size: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "LOAD EXTERNAL AGREEMENT",
                color = BrassGold,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Type the title and description to load a simulated PDF/declaration into the sandbox context:", color = Color.Gray, fontSize = 11.sp)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Document Title (e.g. Terms.pdf)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrassGold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("doc_upload_title")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Legal Description / Content") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrassGold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("doc_upload_desc")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotEmpty()) {
                        val sizeCode = listOf("1.4 MB", "789 KB", "2.1 MB", "12.4 MB").shuffled().first()
                        onUpload(title, desc, sizeCode)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrassGold, contentColor = PureGraphite),
                modifier = Modifier.testTag("dialog_upload_submit_btn")
            ) {
                Text("LOAD DOCUMENT", fontWeight = FontWeight.Bold)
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
