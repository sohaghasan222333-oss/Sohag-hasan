package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Picture
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LeaderboardView
import com.example.ui.theme.CardGreyBg
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.NeonPink
import com.example.ui.viewmodel.ScoreboardViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    viewModel: ScoreboardViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val tournament by viewModel.currentTournament.collectAsStateWithLifecycle()
    val teams by viewModel.currentTeams.collectAsStateWithLifecycle()

    val picture = remember { Picture() }
    var isExporting by remember { mutableStateOf(false) }

    val tourColor = tournament?.primaryColorHex ?: "#FF005F"
    val highlightColor = remember(tourColor) {
        try {
            Color(android.graphics.Color.parseColor(tourColor))
        } catch (e: Exception) {
            NeonPink
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "LIVE BROADCAST HUB",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 2.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back To Control Panel",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlack,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DeepBlack)
        ) {
            // Neon top line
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

            // Dynamic Informative Hub Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardGreyBg)
                    .border(0.5.dp, highlightColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.0f)) {
                    Text(
                        text = "REAL-TIME BROADCAST ENGINE",
                        color = highlightColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Ready for HD Capture",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isExporting) {
                    CircularProgressIndicator(
                        color = highlightColor,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "1080P PRO",
                        color = Color.Green,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .border(1.dp, Color.Green, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Real-Time Live Scoreboard Frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, highlightColor, RoundedCornerShape(12.dp))
                    .shadow(12.dp)
            ) {
                tournament?.let { tour ->
                    LeaderboardView(
                        tournament = tour,
                        teams = teams,
                        picture = picture,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Control Dock at the Bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // EXPORT BUTTON
                Button(
                    onClick = {
                        isExporting = true
                        coroutineScope.launch {
                            val bitmap = capturePictureToBitmap(picture)
                            if (bitmap != null) {
                                val savedUri = saveBitmapToGallery(
                                    context = context,
                                    bitmap = bitmap,
                                    title = tournament?.title ?: "FF_Scoreboard"
                                )
                                if (savedUri != null) {
                                    Toast.makeText(context, "HD Scoreboard Saved To Gallery!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Failed To Save Image.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "Rendering Buffer Empty.", Toast.LENGTH_SHORT).show()
                            }
                            isExporting = false
                        }
                    },
                    modifier = Modifier
                        .height(50.dp)
                        .weight(1f)
                        .shadow(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = highlightColor),
                    shape = RoundedCornerShape(10.dp),
                    enabled = teams.isNotEmpty() && !isExporting
                ) {
                    Icon(imageVector = Icons.Filled.Download, contentDescription = "Export")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EXPORT PNG HD",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }

                // SHARE BUTTON
                Button(
                    onClick = {
                        isExporting = true
                        coroutineScope.launch {
                            val bitmap = capturePictureToBitmap(picture)
                            if (bitmap != null) {
                                val savedUri = saveBitmapToGallery(
                                    context = context,
                                    bitmap = bitmap,
                                    title = tournament?.title ?: "FF_Scoreboard"
                                )
                                if (savedUri != null) {
                                    shareImageUri(context, savedUri)
                                } else {
                                    Toast.makeText(context, "Failed to prep share file.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            isExporting = false
                        }
                    },
                    modifier = Modifier
                        .height(50.dp)
                        .weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CardGreyBg),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, highlightColor.copy(alpha = 0.5f)),
                    enabled = teams.isNotEmpty() && !isExporting
                ) {
                    Icon(imageVector = Icons.Filled.Share, contentDescription = "Share", tint = highlightColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SHARE PNG",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

// Convert record canvas Picture buffer to fully drawn standard Bitmap
private suspend fun capturePictureToBitmap(picture: Picture): Bitmap? {
    return withContext(Dispatchers.Default) {
        try {
            val width = picture.width
            val height = picture.height
            if (width <= 0 || height <= 0) return@withContext null
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            picture.draw(canvas)
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

// Safely persist offline image to Pictures/FFScoreboards using scoped MediaStore queries
private suspend fun saveBitmapToGallery(context: Context, bitmap: Bitmap, title: String): Uri? {
    return withContext(Dispatchers.IO) {
        val sanitizedTitle = title.replace("[^a-zA-Z0-9]".toRegex(), "_")
        val filename = "${sanitizedTitle}_Score_${System.currentTimeMillis()}.png"
        
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/FFScoreboards")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        if (imageUri != null) {
            try {
                resolver.openOutputStream(imageUri).use { out ->
                    if (out != null) {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(imageUri, contentValues, null, null)
                }
                imageUri
            } catch (e: Exception) {
                resolver.delete(imageUri, null, null)
                e.printStackTrace()
                null
            }
        } else {
            null
        }
    }
}

// Fire standard share intent to launch device overlay chooser
private fun shareImageUri(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Leaderboard Overlay"))
    } catch (e: Exception) {
        Toast.makeText(context, "Sharing unavailable at this time.", Toast.LENGTH_SHORT).show()
    }
}
