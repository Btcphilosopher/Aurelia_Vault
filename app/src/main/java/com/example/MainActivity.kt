package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.VaultViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: VaultViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: VaultViewModel
) {
    var activeTab by remember { mutableStateOf("dashboard") }
    val identity by viewModel.identity.collectAsState()
    val isUnlocked by viewModel.isUnlocked.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(PureGraphite),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureGraphite)
                    .border(width = 0.5.dp, color = MediumGraphite)
                    .statusBarsPadding()
                    .padding(top = 10.dp, start = 16.dp, end = 16.dp, bottom = 10.dp)
            ) {
                // ROW 1: TELEMETRY STATUS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (identity != null && isUnlocked) TelemetryGreen else TelemetryAmber)
                        )
                        Text(
                            text = "SOVEREIGN ACTIVE",
                            color = BrassGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = "ENCLAVE V2.5 // 0xAF92...7B1C",
                        color = Color.Gray,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // ROW 2: BRAND & ACTIONS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AURELIA",
                            fontWeight = FontWeight.Light,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            fontSize = 20.sp,
                            color = Color.White,
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "VAULT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = BrassGold,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.resetVault() },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("action_reset_global")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Vault database",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            VaultBottomNavigation(
                activeTab = activeTab,
                onTabSelect = { activeTab = it }
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureGraphite)
                .padding(innerPadding)
        ) {
            // Animated content transitions for smoother state swaps
            Crossfade(targetState = activeTab, label = "ScreenTransition") { tab ->
                when (tab) {
                    "dashboard" -> DashboardScreen(viewModel = viewModel)
                    "credentials" -> CredentialsScreen(viewModel = viewModel)
                    "signing" -> SigningScreen(viewModel = viewModel)
                    "services" -> ConnectedServicesScreen(viewModel = viewModel)
                    "sandbox" -> SandboxScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun VaultBottomNavigation(
    activeTab: String,
    onTabSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PureGraphite)
            .border(width = 0.5.dp, color = MediumGraphite)
            .navigationBarsPadding()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavigationTabItem(
            route = "dashboard",
            label = "TELEMETRY",
            icon = Icons.Default.Analytics,
            isActive = activeTab == "dashboard",
            onSelect = onTabSelect
        )
        NavigationTabItem(
            route = "credentials",
            label = "WALLET",
            icon = Icons.Default.AccountBalanceWallet,
            isActive = activeTab == "credentials",
            onSelect = onTabSelect
        )
        NavigationTabItem(
            route = "signing",
            label = "SIGNER",
            icon = Icons.Default.Draw,
            isActive = activeTab == "signing",
            onSelect = onTabSelect
        )
        NavigationTabItem(
            route = "services",
            label = "SITES",
            icon = Icons.Default.Lan,
            isActive = activeTab == "services",
            onSelect = onTabSelect
        )
        NavigationTabItem(
            route = "sandbox",
            label = "SANDBOX",
            icon = Icons.Default.Code,
            isActive = activeTab == "sandbox",
            onSelect = onTabSelect
        )
    }
}

@Composable
fun NavigationTabItem(
    route: String,
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    onSelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable { onSelect(route) }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("nav_tab_$route"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(2.dp)
                    .background(if (isActive) BrassGold else Color.Transparent)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) BrassGold else Color.Gray,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = if (isActive) PaleBrass else Color.DarkGray,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
        }
    }
}
