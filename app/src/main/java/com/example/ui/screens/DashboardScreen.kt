package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Team
import com.example.ui.components.PRESET_LOGOS
import com.example.ui.components.PresetEsportsLogo
import com.example.ui.theme.*
import com.example.ui.viewmodel.ScoreboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ScoreboardViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTournament by viewModel.currentTournament.collectAsStateWithLifecycle()
    val teams by viewModel.currentTeams.collectAsStateWithLifecycle()

    var showEditTournamentDialog by remember { mutableStateOf(false) }
    var showTeamDialog by remember { mutableStateOf(false) }
    var editingTeam by remember { mutableStateOf<Team?>(null) }

    // Roster input fields
    var teamName by remember { mutableStateOf("") }
    var mpText by remember { mutableStateOf("0") }
    var byText by remember { mutableStateOf("0") }
    var placementText by remember { mutableStateOf("0") }
    var killText by remember { mutableStateOf("0") }
    var logoPresetIndex by remember { mutableStateOf(0) }
    var logoUriString by remember { mutableStateOf<String?>(null) }

    // Tournament configuration inputs
    var tourTitle by remember { mutableStateOf("") }
    var tourSubtext by remember { mutableStateOf("") }
    var tourColor by remember { mutableStateOf("#FF005F") }
    var tourBgUri by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentTournament) {
        currentTournament?.let {
            tourTitle = it.title
            tourSubtext = it.dateText
            tourColor = it.primaryColorHex
            tourBgUri = it.backgroundUri
        }
    }

    // Launch pickers for background and logo
    val bgImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            tourBgUri = uri.toString()
            viewModel.updateTournamentTitleAndDate(tourTitle, tourSubtext, tourColor, uri.toString())
        }
    }

    val teamLogoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            logoUriString = uri.toString()
        }
    }

    val highlightColor = remember(tourColor) {
        try {
            Color(android.graphics.Color.parseColor(tourColor))
        } catch (e: Exception) {
            NeonPink
        }
    }

    // Sort preview matching active ranking algorithm, resolving sequential rows for editing convenience
    val sortedTeamsList = remember(teams) {
        teams.sortedWith(
            compareByDescending<Team> { it.totalPoints }
                .thenByDescending { it.booyahCount }
                .thenByDescending { it.killPoints }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ADMIN CONTROL ROOM",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 1.5.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlack,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { showEditTournamentDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "Modify Tournament Header",
                            tint = highlightColor
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DeepBlack, DarkGreyBg)
                    )
                )
        ) {
            // Neon accent border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, highlightColor, Color.Transparent)
                        )
                    )
            )

            // Current Tournament Info card
            currentTournament?.let { tournament ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardGreyBg.copy(alpha = 0.8f))
                        .border(1.dp, BorderGrey, RoundedCornerShape(10.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.0f)) {
                        Text(
                            text = tournament.title.uppercase(),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tournament.dateText.uppercase(),
                            color = highlightColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PhotoLibrary,
                                contentDescription = "Background status",
                                tint = if (tournament.backgroundUri != null) highlightColor else Color.DarkGray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (tournament.backgroundUri != null) "Custom Background Loaded" else "Default Dark Grid Background",
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = onNavigateToExport,
                        colors = ButtonDefaults.buttonColors(containerColor = highlightColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .shadow(6.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Tv, contentDescription = "Live Preview")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PREVIEW", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }

            // Quick Operations Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ADD TEAM TRIGER
                Button(
                    onClick = {
                        editingTeam = null
                        teamName = ""
                        mpText = "0"
                        byText = "0"
                        placementText = "0"
                        killText = "0"
                        logoPresetIndex = teams.size % PRESET_LOGOS.size
                        logoUriString = null
                        showTeamDialog = true
                    },
                    modifier = Modifier.weight(1.0f),
                    colors = ButtonDefaults.buttonColors(containerColor = CardGreyBg),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Icon(imageVector = Icons.Filled.PersonAdd, contentDescription = "Add Team", tint = highlightColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ADD TEAM", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // AUTO RANK TRIGGER
                Button(
                    onClick = { viewModel.autoRankAllTeamsByStats() },
                    modifier = Modifier.weight(1.0f),
                    colors = ButtonDefaults.buttonColors(containerColor = CardGreyBg),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Icon(imageVector = Icons.Filled.DoubleArrow, contentDescription = "Auto Rank", tint = Color.Yellow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AUTO RANK", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // RESET ALL TRIGGER
                Button(
                    onClick = { viewModel.resetTournamentPoints() },
                    modifier = Modifier.weight(1.0f),
                    colors = ButtonDefaults.buttonColors(containerColor = CardGreyBg),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Reset stats", tint = AccentRed)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RESET ALL", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sub title list
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REGISTERED TEAMS (${teams.size} / 20)",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                if (teams.isNotEmpty()) {
                    Text(
                        text = "SHIFT LIST ORDERS TO REORDER MANUAL",
                        color = highlightColor.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Teams scrolling setup
            if (teams.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.PeopleAlt,
                            contentDescription = "No squads",
                            tint = BorderGrey,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "NO TEAMS REGISTERED YET",
                            color = Color.LightGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Click 'Add Team' to populate tournament.",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(sortedTeamsList, key = { _, item -> item.id }) { index, item ->
                        val visualRowNumber = index + 1
                        TeamDashboardRowCard(
                            team = item,
                            rowNumber = visualRowNumber,
                            themeColor = highlightColor,
                            onEdit = {
                                editingTeam = item
                                teamName = item.name
                                mpText = item.matchesPlayed.toString()
                                byText = item.booyahCount.toString()
                                placementText = item.placementPoints.toString()
                                killText = item.killPoints.toString()
                                logoPresetIndex = item.logoPresetIndex
                                logoUriString = item.logoUriString
                                showTeamDialog = true
                            },
                            onDelete = {
                                viewModel.deleteTeam(item)
                            },
                            onMoveUp = {
                                viewModel.reorderTeamRankManual(item, -1)
                            },
                            onMoveDown = {
                                viewModel.reorderTeamRankManual(item, 1)
                            }
                        )
                    }
                }
            }
        }

        // EDIT TOURNAMENT OVERLAY DIALOG (Header configurator / customization)
        if (showEditTournamentDialog) {
            AlertDialog(
                onDismissRequest = { showEditTournamentDialog = false },
                containerColor = CardGreyBg,
                shape = RoundedCornerShape(14.dp),
                title = {
                    Text(
                        text = "Customize Tournament HUD",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = tourTitle,
                            onValueChange = { tourTitle = it },
                            label = { Text("Tournament Title") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = highlightColor,
                                unfocusedBorderColor = BorderGrey,
                                focusedLabelColor = highlightColor
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = tourSubtext,
                            onValueChange = { tourSubtext = it },
                            label = { Text("Match / Day / Week Text") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = highlightColor,
                                unfocusedBorderColor = BorderGrey,
                                focusedLabelColor = highlightColor
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "CUSTOM CHAMPIONSHIP BACKGROUND",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { bgImagePickerLauncher.launch("image/*") },
                                colors = ButtonDefaults.buttonColors(containerColor = BorderGrey),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.UploadFile, contentDescription = "Add image background")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("SELECT IMAGE", fontSize = 11.sp)
                            }

                            if (tourBgUri != null) {
                                TextButton(
                                    onClick = { tourBgUri = null },
                                    colors = ButtonDefaults.textButtonColors(contentColor = AccentRed)
                                ) {
                                    Text("CLEAR BG", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Text(
                            text = "BOARD THEME COLOUR ACCENT",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        val colors = listOf(
                            "#FF005F" to NeonPink,
                            "#00FF66" to AccentGreen,
                            "#00E5FF" to AccentCyan,
                            "#xFFFF00" to GoldAccent,
                            "#FF6C00" to AccentOrange,
                            "#9D00FF" to AccentPurple
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            colors.forEach { (hex, color) ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(color)
                                        .border(
                                            width = if (tourColor == hex) 2.dp else 0.dp,
                                            color = Color.White,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable { tourColor = hex }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (tourTitle.trim().isNotEmpty()) {
                                viewModel.updateTournamentTitleAndDate(
                                    tourTitle.trim(),
                                    tourSubtext.trim(),
                                    tourColor,
                                    tourBgUri
                                )
                                showEditTournamentDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = highlightColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("SAVE CHANGES", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditTournamentDialog = false }) {
                        Text("CANCEL", color = Color.Gray)
                    }
                }
            )
        }

        // ADD / EDIT TEAM PROFILE WIZARD DIALOG
        if (showTeamDialog) {
            AlertDialog(
                onDismissRequest = { showTeamDialog = false },
                containerColor = CardGreyBg,
                shape = RoundedCornerShape(14.dp),
                title = {
                    Text(
                        text = if (editingTeam == null) "Add Tournament Squad" else "Edit Team Profile",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = teamName,
                                onValueChange = { teamName = it },
                                label = { Text("Team / Esports Name") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.LightGray,
                                    focusedBorderColor = highlightColor,
                                    unfocusedBorderColor = BorderGrey,
                                    focusedLabelColor = highlightColor
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = mpText,
                                    onValueChange = { mpText = it.filter { char -> char.isDigit() } },
                                    label = { Text("MP") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.LightGray,
                                        focusedBorderColor = highlightColor,
                                        unfocusedBorderColor = BorderGrey,
                                        focusedLabelColor = highlightColor
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = byText,
                                    onValueChange = { byText = it.filter { char -> char.isDigit() } },
                                    label = { Text("Booyah") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.LightGray,
                                        focusedBorderColor = highlightColor,
                                        unfocusedBorderColor = BorderGrey,
                                        focusedLabelColor = highlightColor
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = placementText,
                                    onValueChange = { placementText = it.filter { char -> char.isDigit() } },
                                    label = { Text("Placement Pts") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.LightGray,
                                        focusedBorderColor = highlightColor,
                                        unfocusedBorderColor = BorderGrey,
                                        focusedLabelColor = highlightColor
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = killText,
                                    onValueChange = { killText = it.filter { char -> char.isDigit() } },
                                    label = { Text("Kill Pts") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.LightGray,
                                        focusedBorderColor = highlightColor,
                                        unfocusedBorderColor = BorderGrey,
                                        focusedLabelColor = highlightColor
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            Text(
                                text = "UPLOAD CUSTOM SQUAD EMBLEM",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { teamLogoPickerLauncher.launch("image/*") },
                                    colors = ButtonDefaults.buttonColors(containerColor = BorderGrey),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.AddPhotoAlternate, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("SELECT LOGO PNG", fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                if (logoUriString != null) {
                                    TextButton(
                                        onClick = { logoUriString = null },
                                        colors = ButtonDefaults.textButtonColors(contentColor = AccentRed)
                                    ) {
                                        Text("RESET CUSTOM", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "OR CHOOSE ESPORTS VECTOR PRESET BADGES:",
                                color = Color.Gray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        item {
                            // Horizontally scrolls preset logo indexes
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DeepBlack)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Just slice and display the preset vector arrays
                                (0..11).forEach { presetIdx ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .border(
                                                width = if (logoPresetIndex == presetIdx && logoUriString == null) 2.dp else 0.dp,
                                                color = highlightColor,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                logoPresetIndex = presetIdx
                                                logoUriString = null // Prefer preset if selected
                                            }
                                            .padding(2.dp)
                                    ) {
                                        PresetEsportsLogo(
                                            presetIndex = presetIdx,
                                            logoUriString = null,
                                            modifier = Modifier.fillMaxSize(),
                                            glow = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (teamName.trim().isNotEmpty()) {
                                viewModel.addOrUpdateTeam(
                                    id = editingTeam?.id ?: 0L,
                                    name = teamName.trim(),
                                    matchesPlayed = mpText.toIntOrNull() ?: 0,
                                    booyahCount = byText.toIntOrNull() ?: 0,
                                    placementPoints = placementText.toIntOrNull() ?: 0,
                                    killPoints = killText.toIntOrNull() ?: 0,
                                    logoPresetIndex = logoPresetIndex,
                                    logoUriString = logoUriString,
                                    manualRank = editingTeam?.manualRank
                                )
                                showTeamDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = highlightColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (editingTeam == null) "REGISTER SQUAD" else "UPDATE ROSTER",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTeamDialog = false }) {
                        Text("CANCEL", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun TeamDashboardRowCard(
    team: Team,
    rowNumber: Int,
    themeColor: Color,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CardGreyBg)
            .border(0.5.dp, BorderGrey, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Quick ranking index
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(themeColor.copy(alpha = 0.15f))
                .border(1.dp, themeColor.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = rowNumber.toString(),
                color = themeColor,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        // Team custom or preset logo
        PresetEsportsLogo(
            presetIndex = team.logoPresetIndex,
            logoUriString = team.logoUriString,
            modifier = Modifier.size(32.dp),
            glow = false
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Team stats and title details
        Column(modifier = Modifier.weight(1.0f)) {
            Text(
                text = team.name.uppercase(),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "MP: ${team.matchesPlayed} • BY: ${team.booyahCount} • Plac: ${team.placementPoints} • Kills: ${team.killPoints}",
                color = Color.Gray,
                fontSize = 10.sp
            )
            Text(
                text = "Points: ${team.totalPoints}",
                color = themeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Order triggers (Up/Down) to satisfy Manual reordering requirement
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onMoveUp,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Move Squad Up",
                    tint = Color.LightGray,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onMoveDown,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Move Squad Down",
                    tint = Color.LightGray,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit statistics",
                    tint = themeColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove squad",
                    tint = AccentRed.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
