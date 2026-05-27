package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.AdminGateScreen
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.PortfolioScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioApp(viewModel: PortfolioViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val isAuthorized by viewModel.isTokenValidated.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "fauziyasin.app",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = "Developer Hub",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.secondary,
                                    letterSpacing = 1.sp
                                )
                            )
                        }

                        // Connected indicator
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAuthorized) MaterialTheme.colorScheme.primaryContainer 
                                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            color = if (isAuthorized) MaterialTheme.colorScheme.primary 
                                                    else MaterialTheme.colorScheme.outline,
                                            shape = androidx.compose.foundation.shape.CircleShape
                                        )
                                )
                                Text(
                                    text = if (isAuthorized) "Secured" else "Guest",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("app_navigation_bar")
            ) {
                // Portfolio Tab button
                NavigationBarItem(
                    selected = currentTab == "portfolio",
                    onClick = { viewModel.setCurrentTab("portfolio") },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Portfolio Icon") },
                    label = { Text("Portfolio") },
                    modifier = Modifier.testTag("nav_portfolio_btn")
                )

                // Contact form Tab button
                NavigationBarItem(
                    selected = currentTab == "contact",
                    onClick = { viewModel.setCurrentTab("contact") },
                    icon = { Icon(Icons.Default.Email, contentDescription = "Contact Mail Icon") },
                    label = { Text("Inquire") },
                    modifier = Modifier.testTag("nav_contact_btn")
                )

                // Admin gateway portal button (Changes visual representation depending on Auth state)
                val isGateTabSelected = currentTab == "admin_gate" || currentTab == "admin_portal"
                NavigationBarItem(
                    selected = isGateTabSelected,
                    onClick = {
                        if (isAuthorized) {
                            viewModel.setCurrentTab("admin_portal")
                        } else {
                            viewModel.setCurrentTab("admin_gate")
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (isAuthorized) Icons.Default.Settings else Icons.Default.Lock,
                            contentDescription = "Workspace secure Gate Icon"
                        )
                    },
                    label = { Text(if (isAuthorized) "Console" else "Unlock Portal") },
                    modifier = Modifier.testTag("nav_admin_btn")
                )
            }
        }
    ) { innerPadding ->
        // Crossfade animation to render screens seamlessly with no visual lag
        Crossfade(
            targetState = currentTab,
            modifier = Modifier.fillMaxSize(),
            label = "ScreenTransitions"
        ) { tabState ->
            when (tabState) {
                "portfolio" -> PortfolioScreen(viewModel = viewModel, innerPadding = innerPadding)
                "contact" -> ContactScreen(viewModel = viewModel, innerPadding = innerPadding)
                "admin_gate" -> AdminGateScreen(viewModel = viewModel, innerPadding = innerPadding)
                "admin_portal" -> {
                    // Safety check: if they somehow navigated here without auth, render gate instead
                    if (isAuthorized) {
                        AdminPortalScreen(viewModel = viewModel, innerPadding = innerPadding)
                    } else {
                        AdminGateScreen(viewModel = viewModel, innerPadding = innerPadding)
                    }
                }
            }
        }
    }
}
