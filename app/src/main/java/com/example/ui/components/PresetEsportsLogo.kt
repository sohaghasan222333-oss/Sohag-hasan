package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*

// Define the 12 preset styles
data class PresetLogoStyle(
    val name: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val icon: ImageVector,
    val shapeType: Int // 0: Hexagon, 1: Shield, 2: Slanted Diamond, 3: Octagon
)

val PRESET_LOGOS = listOf(
    PresetLogoStyle("Viper Squad", AccentGreen, Color(0xFF003F1F), Icons.Filled.Whatshot, 1),
    PresetLogoStyle("Alpha Wolves", AccentCyan, Color(0xFF00223A), Icons.Filled.Pets, 0),
    PresetLogoStyle("Cyber Ronin", NeonPink, Color(0xFF3F0014), Icons.Filled.MilitaryTech, 2),
    PresetLogoStyle("Lightning Clan", AccentYellow, Color(0xFF3F3500), Icons.Filled.Bolt, 3),
    PresetLogoStyle("Phoenix Fire", AccentOrange, Color(0xFF3F1900), Icons.Filled.LocalFireDepartment, 1),
    PresetLogoStyle("Shadow Assassins", AccentPurple, Color(0xFF1D003F), Icons.Filled.Shield, 2),
    PresetLogoStyle("Glacier Sea", AccentCyan, Color(0xFF001F3F), Icons.Filled.Waves, 0),
    PresetLogoStyle("Team Champion", GoldAccent, Color(0xFF322A00), Icons.Filled.EmojiEvents, 1),
    PresetLogoStyle("Apex Racers", AccentRed, Color(0xFF3D0000), Icons.Filled.FlashOn, 3),
    PresetLogoStyle("Pulse Esports", NeonPink, Color(0xFF1D0315), Icons.Filled.SportsEsports, 0),
    PresetLogoStyle("Aero Strike", SilverAccent, Color(0xFF1A1A1A), Icons.Filled.Air, 2),
    PresetLogoStyle("Sentry Squad", AccentGreen, Color(0xFF051C0C), Icons.Filled.Radar, 1)
)

// Generates an esports hexagon path
val HexagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w, h * 0.25f)
    lineTo(w, h * 0.75f)
    lineTo(w * 0.5f, h)
    lineTo(0f, h * 0.75f)
    lineTo(0f, h * 0.25f)
    close()
}

// Generates an esports shield path
val ShieldShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w * 0.95f, h * 0.15f)
    lineTo(w * 0.90f, h * 0.70f)
    quadraticTo(w * 0.5f, h * 0.95f, w * 0.5f, h)
    quadraticTo(w * 0.5f, h * 0.95f, w * 0.10f, h * 0.70f)
    lineTo(w * 0.05f, h * 0.15f)
    close()
}

// Generates an esports slanted diamond path
val SlantedDiamondShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w * 0.95f, h * 0.40f)
    lineTo(w * 0.75f, h)
    lineTo(w * 0.05f, h * 0.60f)
    close()
}

// Generates an esports octagon path
val OctagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val corner = 0.28f
    moveTo(w * corner, 0f)
    lineTo(w * (1f - corner), 0f)
    lineTo(w, h * corner)
    lineTo(w, h * (1f - corner))
    lineTo(w * (1f - corner), h)
    lineTo(w * corner, h)
    lineTo(0f, h * (1f - corner))
    lineTo(0f, h * corner)
    close()
}

@Composable
fun PresetEsportsLogo(
    presetIndex: Int,
    logoUriString: String?,
    modifier: Modifier = Modifier,
    glow: Boolean = true
) {
    val style = PRESET_LOGOS[presetIndex.coerceIn(0, PRESET_LOGOS.lastIndex)]
    val shape = when (style.shapeType) {
        0 -> HexagonShape
        1 -> ShieldShape
        2 -> SlantedDiamondShape
        else -> OctagonShape
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (glow) 8.dp else 0.dp,
                shape = shape,
                ambientColor = style.primaryColor,
                spotColor = style.primaryColor
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!logoUriString.isNullOrEmpty()) {
            // Display User-chosen Logo Image (Local Storage or Gallery)
            AsyncImage(
                model = logoUriString,
                contentDescription = "Team Logo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(DeepBlack)
                    .border(1.5.dp, style.primaryColor, shape),
                contentScale = ContentScale.Crop
            )
        } else {
            // Display Esports Vector Badge
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(style.primaryColor, style.secondaryColor)
                        )
                    )
                    .border(2.dp, Color.White, shape),
                contentAlignment = Alignment.Center
            ) {
                // Background futuristic line mesh in logo
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = Path()
                    // Draw stylish diagonal grids inside badge
                    p.moveTo(0f, size.height * 0.2f)
                    p.lineTo(size.width, size.height * 0.8f)
                    p.moveTo(0f, size.height * 0.5f)
                    p.lineTo(size.width, size.height * 0.5f)
                    p.moveTo(0f, size.height * 0.8f)
                    p.lineTo(size.width, size.height * 0.2f)
                    drawPath(p, Color.White.copy(alpha = 0.15f))
                }

                // Main Logo Icon
                Icon(
                    imageVector = style.icon,
                    contentDescription = style.name,
                    tint = Color.White,
                    modifier = Modifier.fillMaxSize(0.55f)
                )
            }
        }
    }
}
