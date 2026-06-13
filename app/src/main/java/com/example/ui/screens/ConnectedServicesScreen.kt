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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectedServiceEntity
import com.example.ui.theme.*
import com.example.viewmodel.VaultViewModel

@Composable
fun ConnectedServicesScreen(
    viewModel: VaultViewModel,
    modifier: Modifier = Modifier
) {
    val services by viewModel.connectedServices.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureGraphite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SUMMARY EXPLAINER CARD
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = LightGraphite)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.Public, contentDescription = "", tint = BrassGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "APPROVED WEBSITES & INTEGRATIONS",
                            color = BrassGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "Review standard browser permissions and active challenge histories granted within the AURELIA Web ecosystem. Revoking a website immediately formats and rotates their unique cryptographic identity challenge key.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // CONNECTED LIST HEADER
        item {
            Text(
                text = "APPROVED SERVICE CHANNELS (${services.size})",
                color = TelemetryCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        if (services.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(LightGraphite, RoundedCornerShape(12.dp))
                        .border(1.dp, MediumGraphite, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.CloudOff, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(32.dp))
                        Text("No active web integrations permitted.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(services) { svc ->
                ConnectedServiceRow(
                    service = svc,
                    onRevokeClick = { viewModel.revokeService(svc.id) }
                )
            }
        }
    }
}

@Composable
fun ConnectedServiceRow(
    service: ConnectedServiceEntity,
    onRevokeClick: () -> Unit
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = TelemetryCyan, modifier = Modifier.size(20.dp))
                    Column {
                        Text(text = service.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = service.url, color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Button(
                    onClick = onRevokeClick,
                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryCrimson.copy(alpha = 0.1f), contentColor = TelemetryCrimson),
                    border = BorderStroke(1.dp, TelemetryCrimson),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("revoke_service_btn_${service.id}")
                ) {
                    Text("REVOKE KEYS", fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }

            Divider(color = MediumGraphite)

            // Permissions list chips
            Text(text = "CLIENT COMPACT PERMISSION CLAIMS", color = Color.Gray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                service.permissionFlags.split(",").forEach { flag ->
                    Box(
                        modifier = Modifier
                            .background(DeepNavy, RoundedCornerShape(4.dp))
                            .border(1.dp, DarkBrass, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = flag.trim(),
                            color = PaleBrass,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "GRANTED CO-SIGN TIME", color = Color.DarkGray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(text = service.connectedDate, color = PaleBrass, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "ACCUMULATED CHALLENGES", color = Color.DarkGray, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "${service.requestCount} CHALLENGES SIGNED", color = TelemetryGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
