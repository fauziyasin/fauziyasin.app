package com.example.ui.screens

import android.text.format.DateUtils
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ContactMessage
import com.example.data.PortfolioProject
import com.example.ui.PortfolioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPortalScreen(
    viewModel: PortfolioViewModel,
    innerPadding: PaddingValues
) {
    // Current active sub-tab inside admin workspace: 0 -> Messages, 1 -> Project Creator, 2 -> Settings
    var activeSubTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("Inbox Logs", "Project Creator", "App Controls")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 64.dp
            )
    ) {
        // Workspace Admin Title Area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Admin icon",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Authenticated Portal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Secured with authorized Token",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary)
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.logoutAdmin() },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("admin_logout_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Secondary Tabs selector row
        TabRow(
            selectedTabIndex = activeSubTab,
            modifier = Modifier.padding(horizontal = 16.dp),
            containerColor = Color.Transparent
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = activeSubTab == index,
                    onClick = { activeSubTab = index },
                    text = { Text(title, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Multi-view states
        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            when (activeSubTab) {
                0 -> InboxSubmissionsTab(viewModel = viewModel)
                1 -> ProjectConstructorTab(viewModel = viewModel)
                2 -> AppControlsTab(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun InboxSubmissionsTab(viewModel: PortfolioViewModel) {
    val messages by viewModel.allMessages.collectAsState()
    var expandedMessageId by remember { mutableStateOf<Long?>(null) }

    if (messages.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "No emails",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your Secure Inbox is Empty",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "When recruiters or visitors fill out your contact form, submissions will populate here intact and decrypted in real-time.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp)
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Submissions Data (${messages.size} entries)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                )

                TextButton(
                    onClick = { viewModel.clearAllSubmissions() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear all messages", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Truncate Records", style = MaterialTheme.typography.labelSmall)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages) { message ->
                    val isExpanded = expandedMessageId == message.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inbox_item_${message.id}")
                            .clickable { expandedMessageId = if (isExpanded) null else message.id },
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.isRead) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Message Sender and Header info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Bullet status indicator
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (!message.isRead) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline
                                            )
                                    )
                                    Text(
                                        text = message.senderName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (!message.isRead) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }

                                Text(
                                    text = DateUtils.getRelativeTimeSpanString(
                                        message.timestamp,
                                        System.currentTimeMillis(),
                                        DateUtils.MINUTE_IN_MILLIS
                                    ).toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }

                            // Subject line
                            Text(
                                text = message.subject,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (!message.isRead) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.padding(vertical = 4.dp),
                                maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Quick truncated text preview
                            if (!isExpanded) {
                                Text(
                                    text = message.message,
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Expanded complete message view
                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    Divider(color = MaterialTheme.colorScheme.outlineVariant)

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Email address metadata rows
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        Text(text = message.senderEmail, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                                    }

                                    // Status Badge Selector
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    ) {
                                        Text("Review Status:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        listOf("Pending", "Reviewed", "Replied", "Archived").forEach { statusTag ->
                                            val isSelected = message.status == statusTag
                                            Card(
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.clickable {
                                                    viewModel.updateMessageStatus(message.id, statusTag)
                                                }
                                            ) {
                                                Text(
                                                    text = statusTag,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                        fontSize = 10.sp
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Total content
                                    Text(
                                        text = message.message,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(12.dp)
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Action subrow for message
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                         Button(
                                            onClick = { viewModel.toggleMessageRead(message) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondary
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (message.isRead) Icons.Default.Email else Icons.Default.Check,
                                                contentDescription = "Read Toggle",
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (message.isRead) "Mark Unread" else "Mark Read",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }

                                        IconButton(
                                            onClick = { viewModel.deleteMessage(message.id) },
                                            colors = IconButtonDefaults.iconButtonColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                            ),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Submission",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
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
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectConstructorTab(viewModel: PortfolioViewModel) {
    val scrollState = rememberScrollState()

    var projTitle by remember { mutableStateOf("") }
    var projDesc by remember { mutableStateOf("") }
    var projTags by remember { mutableStateOf("") }
    var projUrl by remember { mutableStateOf("") }
    var projCategory by remember { mutableStateOf("Mobile") }

    val categories = listOf("Mobile", "Web", "AI", "Open Source")
    var subSuccessState by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Append Customized Project Card",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        // Success dialog anchor banner
        AnimatedVisibility(visible = subSuccessState) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Created", tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Project Implemented Successfully", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text("Project was saved inside Room storage and added live to the public showcase board.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = projTitle,
                    onValueChange = { projTitle = it },
                    label = { Text("Project Title *") },
                    placeholder = { Text("e.g. Kotlin Canvas Composer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = projDesc,
                    onValueChange = { projDesc = it },
                    label = { Text("Description *") },
                    placeholder = { Text("Describe limits, technical stacks, or purposes of the architecture...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Category select
                Text("Category Designation *", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = projCategory == cat,
                            onClick = { projCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                OutlinedTextField(
                    value = projTags,
                    onValueChange = { projTags = it },
                    label = { Text("Technology Tags *") },
                    placeholder = { Text("Comma-separated values e.g. Kotlin, Compose, Room") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = projUrl,
                    onValueChange = { projUrl = it },
                    label = { Text("GitHub / Project URL (Optional)") },
                    placeholder = { Text("e.g. https://github.com/...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (projTitle.isNotBlank() && projDesc.isNotBlank() && projTags.isNotBlank()) {
                            viewModel.addNewProject(
                                title = projTitle,
                                description = projDesc,
                                tags = projTags,
                                url = projUrl,
                                category = projCategory
                            )
                            projTitle = ""
                            projDesc = ""
                            projTags = ""
                            projUrl = ""
                            projCategory = "Mobile"
                            subSuccessState = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("create_project_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Icon")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Insert Live Showcase Card", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sub-list of live customizable projects
        Text(
            text = "Active Portfolio Entities",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        val projectList by viewModel.allProjects.collectAsState()

        projectList.forEach { project ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(project.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(project.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }

                    IconButton(
                        onClick = { viewModel.deleteProject(project) },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove project", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun AppControlsTab(viewModel: PortfolioViewModel) {
    val scrollState = rememberScrollState()

    // Profile Settings States
    val name by viewModel.profileName.collectAsState()
    val bio by viewModel.profileBio.collectAsState()
    val subBio by viewModel.profileSubBio.collectAsState()
    val github by viewModel.profileGithub.collectAsState()
    val linkedin by viewModel.profileLinkedin.collectAsState()
    val location by viewModel.profileLocation.collectAsState()
    val authorizedToken by viewModel.authorizedToken.collectAsState()

    var inputName by remember { mutableStateOf(name) }
    var inputBio by remember { mutableStateOf(bio) }
    var inputSubBio by remember { mutableStateOf(subBio) }
    var inputGithub by remember { mutableStateOf(github) }
    var inputLinkedin by remember { mutableStateOf(linkedin) }
    var inputLocation by remember { mutableStateOf(location) }
    var inputToken by remember { mutableStateOf(authorizedToken) }

    var savedSuccessfully by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Live Customization Controls",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )

        AnimatedVisibility(visible = savedSuccessfully) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Saved", tint = MaterialTheme.colorScheme.primary)
                    Text("Portfolio configuration updated live!", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Profile details Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Public Developer Bio Cards", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = inputName,
                    onValueChange = { inputName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = inputBio,
                    onValueChange = { inputBio = it },
                    label = { Text("Professional Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = inputSubBio,
                    onValueChange = { inputSubBio = it },
                    label = { Text("Dynamic Portfolio Abstract Bio Text") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = inputLocation,
                    onValueChange = { inputLocation = it },
                    label = { Text("Localized Location Anchor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text("Social Networking Anchors", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = inputGithub,
                    onValueChange = { inputGithub = it },
                    label = { Text("GitHub Account ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = inputLinkedin,
                    onValueChange = { inputLinkedin = it },
                    label = { Text("LinkedIn URL Key ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Button(
                    onClick = {
                        viewModel.updateProfile(
                            name = inputName,
                            bio = inputBio,
                            subBio = inputSubBio,
                            github = inputGithub,
                            linkedin = inputLinkedin,
                            location = inputLocation
                        )
                        savedSuccessfully = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save Developer Identity", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Security Configuration Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Lock Credentials Config", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = "You can update the Authorized Access Token dynamically. Once modified, the system will instantly reject old tokens.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = inputToken,
                    onValueChange = { inputToken = it },
                    label = { Text("New Authorized Token Key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Button(
                    onClick = {
                        if (inputToken.isNotBlank()) {
                            viewModel.updateAdminAccessToken(inputToken)
                            savedSuccessfully = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("Modify Authorization Token", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
