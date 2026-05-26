package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Picture
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Team
import com.example.data.model.Tournament
import com.example.ui.theme.*

// Esports skewed container shapes
val AngledBadgeShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, 0f)
    lineTo(w - 12f, 0f)
    lineTo(w, h)
    lineTo(12f, h)
    close()
}

val AngledRowShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(10f, 0f)
    lineTo(w, 0f)
    lineTo(w - 10f, h)
    lineTo(0f, h)
    close()
}

val HeaderSkewShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w - 24f, h)
    lineTo(24f, h)
    close()
}

@Composable
fun LeaderboardView(
    tournament: Tournament,
    teams: List<Team>,
    modifier: Modifier = Modifier,
    picture: Picture? = null // Optional: to record drawing into an off-screen Picture for HD capture
) {
    // Sort teams by total points descending, resolving ties with Booyahs and then Kills
    val sortedTeams = remember(teams) {
        teams.sortedWith(
            compareByDescending<Team> { it.totalPoints }
                .thenByDescending { it.booyahCount }
                .thenByDescending { it.killPoints }
        )
    }

    val primaryColor = remember(tournament.primaryColorHex) {
        try {
            Color(android.graphics.Color.parseColor(tournament.primaryColorHex))
        } catch (e: Exception) {
            NeonPink
        }
    }

    val recordingModifier = if (picture != null) {
        Modifier.drawWithCache {
            val width = size.width.toInt()
            val height = size.height.toInt()
            onDrawWithContent {
                if (width > 0 && height > 0) {
                    try {
                        val pictureCanvas = androidx.compose.ui.graphics.Canvas(
                            picture.beginRecording(width, height)
                        )
                        // Redirection trick: briefly point the drawContext to our pictureCanvas
                        pictureCanvas.nativeCanvas.drawColor(android.graphics.Color.BLACK)
                        val originalCanvas = drawContext.canvas
                        drawContext.canvas = pictureCanvas
                        drawContent()
                        drawContext.canvas = originalCanvas
                        picture.endRecording()

                        // Draw the finished picture into the screen canvas
                        drawIntoCanvas { canvas ->
                            canvas.nativeCanvas.drawPicture(picture)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        drawContent()
                    }
                } else {
                    drawContent()
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(recordingModifier)
            .background(DeepBlack)
    ) {
        // 1. Custom Background Image Layer
        if (!tournament.backgroundUri.isNullOrEmpty()) {
            AsyncImage(
                model = tournament.backgroundUri,
                contentDescription = "Tournament Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.35f
            )
        }

        // 2. Futuristic grid lines canvas (esports background grid overlay)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellCount = 15
            val strokeColor = primaryColor.copy(alpha = 0.04f)
            val w = size.width
            val h = size.height
            // Horizontal gridlines
            for (i in 0..cellCount) {
                val y = (h / cellCount) * i
                drawLine(strokeColor, start = androidx.compose.ui.geometry.Offset(0f, y), end = androidx.compose.ui.geometry.Offset(w, y), strokeWidth = 1f)
            }
            // Vertical gridlines
            for (i in 0..cellCount) {
                val x = (w / cellCount) * i
                drawLine(strokeColor, start = androidx.compose.ui.geometry.Offset(x, 0f), end = androidx.compose.ui.geometry.Offset(x, h), strokeWidth = 1f)
            }
        }

        // 3. Cyber neon edge glow overlay (glowing pink linear gradient top & bottom)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.15f),
                            Color.Transparent,
                            Color.Transparent,
                            primaryColor.copy(alpha = 0.12f)
                        )
                    )
                )
        )

        // 4. Scoreboard Content Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // A. High Density Header block matching the requested theme
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "TOURNAMENT HUB",
                            color = primaryColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tournament.title.uppercase(),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            style = androidx.compose.ui.text.TextStyle(
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Skewed date/weeks details badge on top right
                    Box(
                        modifier = Modifier
                            .clip(AngledBadgeShape)
                            .background(primaryColor)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tournament.dateText.uppercase(),
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Text(
                                text = "TOTAL TEAMS",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "${teams.size}/20",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column {
                            Text(
                                text = "MAP ROTATION",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "BERMUDA",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Live pulse blinking light
                    Row(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(primaryColor, shape = androidx.compose.foundation.shape.CircleShape)
                        )
                        Text(
                            text = "LIVE PREVIEW",
                            color = primaryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                // Separation Line underneath header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(primaryColor.copy(alpha = 0.2f))
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // B. Scoreboard Column Headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RK",
                    color = primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "TEAM NAME",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1.0f),
                    letterSpacing = 1.sp
                )
                Text(
                    text = "MP",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(28.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "BY",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(28.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "PLACE",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(42.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "KILLS",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(42.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "TOTAL",
                    color = primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.width(50.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // C. Leaderboard Rows Matrix
            if (sortedTeams.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "No Teams",
                            tint = BorderGrey,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NO TEAMS REGISTERED YET",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Add teams in the dashboard config",
                            color = Color.DarkGray,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    sortedTeams.take(20).forEachIndexed { index, team ->
                        val initialRankPosition = index + 1
                        // Use manual rank override if specified, else use points sorted order
                        val currentRank = team.manualRank ?: initialRankPosition

                        // Rank design styling based on position
                        val rankColor = when (currentRank) {
                            1 -> GoldAccent
                            2 -> SilverAccent
                            3 -> BronzeAccent
                            else -> primaryColor.copy(alpha = 0.7f)
                        }

                        val rowBgBrush = if (currentRank == 1) {
                            Brush.horizontalGradient(
                                colors = listOf(
                                    primaryColor.copy(alpha = 0.16f),
                                    CardGreyBg,
                                    CardGreyBg
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    CardGreyBg.copy(alpha = 0.9f),
                                    CardGreyBg
                                )
                            )
                        }

                        val borderBarColor = if (currentRank == 1) primaryColor else Color.White.copy(alpha = 0.15f)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(AngledRowShape)
                                .background(rowBgBrush)
                                .border(
                                    width = if (currentRank == 1) 1.dp else 0.5.dp,
                                    color = if (currentRank == 1) primaryColor.copy(alpha = 0.4f) else BorderGrey.copy(alpha = 0.2f),
                                    shape = AngledRowShape
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left border line accent matching theme: border-l-2 border-pink-500
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .background(borderBarColor)
                            )

                            // 1. Rank & sub decoration line
                            Column(
                                modifier = Modifier.width(36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = String.format("%02d", currentRank),
                                    color = if (currentRank <= 3) rankColor else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center
                                )
                                if (currentRank <= 3) {
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(10.dp)
                                            .height(1.5.dp)
                                            .background(rankColor)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // 2. Team Logo Badge
                            PresetEsportsLogo(
                                presetIndex = team.logoPresetIndex,
                                logoUriString = team.logoUriString,
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(vertical = 1.dp),
                                glow = (currentRank == 1)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // 3. Team Name
                            Text(
                                text = team.name.uppercase(),
                                color = if (currentRank == 1) primaryColor else Color.White,
                                fontSize = 12.sp,
                                fontWeight = if (currentRank == 1) FontWeight.Black else FontWeight.Bold,
                                modifier = Modifier.weight(1.0f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // 4. Matches Played (MP)
                            Text(
                                text = team.matchesPlayed.toString(),
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(28.dp),
                                textAlign = TextAlign.Center
                            )

                            // 5. Booyah Count (BY)
                            Text(
                                text = team.booyahCount.toString(),
                                color = if (team.booyahCount > 0) GoldAccent else Color.LightGray.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(28.dp),
                                textAlign = TextAlign.Center
                            )

                            // 6. Placement Points
                            Text(
                                text = team.placementPoints.toString(),
                                color = Color.LightGray.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(42.dp),
                                textAlign = TextAlign.Center
                            )

                            // 7. Kill Points
                            Text(
                                text = team.killPoints.toString(),
                                color = Color.LightGray.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(42.dp),
                                textAlign = TextAlign.Center
                            )

                            // 8. Total Points
                            Box(
                                modifier = Modifier
                                    .width(50.dp)
                                    .fillMaxHeight()
                                    .background(primaryColor.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = team.totalPoints.toString(),
                                    color = rankColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // D. Esports Scoreboard Footer branding (adds extreme visual credibility)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FREE FIRE ESPORTS OVERLAY",
                    color = Color.DarkGray,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Canvas(
                    modifier = Modifier
                        .width(40.dp)
                        .height(3.dp)
                ) {
                    val p = Path()
                    p.moveTo(0f, size.height)
                    p.lineTo(size.width * 0.4f, 0f)
                    p.lineTo(size.width, 0f)
                    p.lineTo(size.width * 0.6f, size.height)
                    p.close()
                    drawPath(p, primaryColor)
                }
                Text(
                    text = "STATS RECORDED LIVE",
                    color = Color.DarkGray,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}
