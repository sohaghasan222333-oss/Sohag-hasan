package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.Tournament
import com.example.ui.theme.*
import com.example.ui.viewmodel.ScoreboardViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ScoreboardViewModel,
    onNavigateToDashboard: () -> Unit,
    onNavigateToExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tournaments by viewModel.allTournaments.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    // Dialog Input states
    var newTitle by remember { mutableStateOf("") }
    var newDateText by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf("#FF005F") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = "Esports Logo",
                            tint = NeonPink,
                            modifier = Modifier
                                .size(28.dp)
                                .shadow(4.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "TOURNAMENT PORTAL",
                                color = NeonPink,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                text = "COMPETE MATRIX",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlack.copy(alpha = 0.95f),
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "App Settings",
                            tint = Color.LightGray
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    newTitle = "FFWS Champions Cup"
                    newDateText = "Grand Finals | Day 1"
                    selectedColorHex = "#FF005F"
                    showCreateDialog = true
                },
                containerColor = NeonPink,
                contentColor = Color.White,
                modifier = Modifier
                    .shadow(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Create Tournament")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "NEW POINT TABLE",
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        fontSize = 13.sp
                    )
                }
            }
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
            // Neon pink horizontal separator accent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, NeonPink, Color.Transparent)
                        )
                    )
            )

            // Dynamic Esports Dashboard Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(CardGreyBg, CardGreyBg.copy(alpha = 0.6f))
                        )
                    )
                    .border(1.dp, BorderGrey, RoundedCornerShape(12.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "FREE FIRE ESPORTS".uppercase(),
                        color = NeonPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Point Table Generator",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Build professional high-definition battle royale scoreboards directly from your mobile. Add dynamic vectors, customize stats, auto-calculate rank tables, and export in full 1080p HD PNG vectors.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // Head Label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SAVED TOURNAMENT PROJECTS",
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "${tournaments.size} ACTIVE",
                    color = NeonPink,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Screen content list
            if (tournaments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardGreyBg)
                                .border(1.dp, BorderGrey, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = "Esports console",
                                tint = Color.DarkGray,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "NO PROJECTS SAVED",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the '+' button in the bottom right corner to assemble a customizable tournament dashboard.",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(tournaments, key = { it.id }) { item ->
                        TournamentProjectCard(
                            tournament = item,
                            onClick = {
                                viewModel.selectTournament(item.id)
                                onNavigateToDashboard()
                            },
                            onDelete = {
                                viewModel.deleteTournament(item)
                            }
                        )
                    }
                }
            }
        }

        // CREATE NEW TOURNAMENT DIALOG
        if (showCreateDialog) {
            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                containerColor = CardGreyBg,
                shape = RoundedCornerShape(14.dp),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = "New Point Table",
                            tint = NeonPink
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Assemble Points Matrix",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Tournament Title") },
                            placeholder = { Text("e.g. FFWS World Series") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = NeonPink,
                                unfocusedBorderColor = BorderGrey,
                                focusedLabelColor = NeonPink
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = newDateText,
                            onValueChange = { newDateText = it },
                            label = { Text("Match / Day / Subtext") },
                            placeholder = { Text("e.g. Grand Finals - Week 1 Day 2") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = NeonPink,
                                unfocusedBorderColor = BorderGrey,
                                focusedLabelColor = NeonPink
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "SELECT BOARD ACCENT COLOR",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )

                        // Color highlights selector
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
                                            width = if (selectedColorHex == hex) 2.dp else 0.dp,
                                            color = Color.White,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable { selectedColorHex = hex }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newTitle.trim().isNotEmpty()) {
                                viewModel.createNewTournament(
                                    title = newTitle.trim(),
                                    dateText = newDateText.trim().ifEmpty { "Tournament Matches" },
                                    primaryColorHex = selectedColorHex
                                )
                                showCreateDialog = false
                                onNavigateToDashboard()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("ASSEMBLE ROSTER", fontWeight = FontWeight.Black)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("CANCEL", color = Color.Gray)
                    }
                }
            )
        }

        // APPLICATION SETTINGS & COMPREHENSIVE GUIDE DIALOG
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                containerColor = CardGreyBg,
                shape = RoundedCornerShape(14.dp),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Guide",
                            tint = NeonPink
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Scoreboard manual",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "E-Sports Scoreboard Operations:",
                            color = NeonPink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        BulletPoint(text = "Add, edit, or remove up to 20 teams in the Admin Control Room.")
                        BulletPoint(text = "Ranks auto-sort by Total points descending (Resolving ties with Booyah count then Kills!).")
                        BulletPoint(text = "Shift-Ranks can be used to manually reorder rows up and down.")
                        BulletPoint(text = "Enable dynamic HD png image rendering to easily share high resolution tables to Facebook/WhatsApp directly.")
                        BulletPoint(text = "Set Custom backgrounds to customize tournament branding visually.")

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(BorderGrey)
                        )

                        Text(
                            text = "Credits: FF Esports Point Table Generator. Clean MVVM architecture design.",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showSettingsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = BorderGrey),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("UNDERSTOOD", color = Color.White)
                    }
                }
            )
        }
    }
}

@Composable
fun TournamentProjectCard(
    tournament: Tournament,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val highlightColor = remember(tournament.primaryColorHex) {
        try {
            Color(android.graphics.Color.parseColor(tournament.primaryColorHex))
        } catch (e: Exception) {
            NeonPink
        }
    }

    val dateString = remember(tournament.lastModified) {
        val formatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        formatter.format(Date(tournament.lastModified))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CardGreyBg)
            .border(0.5.dp, BorderGrey, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Futuristic color tab
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(highlightColor)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1.0f)
        ) {
            Text(
                text = tournament.title.uppercase(),
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tournament.dateText,
                color = Color.Gray,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Last Edited: $dateString",
                color = Color.DarkGray,
                fontSize = 10.sp
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Open layout button action
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Delete Tournament",
                tint = AccentRed.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun BulletPoint(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            color = NeonPink,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(16.dp)
        )
        Text(
            text = text,
            color = Color.LightGray,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
    }
}
