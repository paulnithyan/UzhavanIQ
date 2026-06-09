package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush

// Light Agri-Tech Color Scheme (Modern Premium Agri-tech Brand Colors)
val SeedForestGreen = Color(0xFF104A26)      // Premium Dark Emerald Forest
val AgriEmerald = Color(0xFF1B8A43)          // Vibrant Tech-Green Accent
val LightOrganicSage = Color(0xFF52C478)     // Minty Glowing Green
val OrganicGold = Color(0xFFE5A910)          // Soft Harvest-Gold
val RichBrownEarth = Color(0xFF6D4C41)       // Warm Mud Clay

// Dark Agri-Tech Color Scheme (Deep Organic Obsidian tones for premium feel)
val DarkBackgroundGreen = Color(0xFF050B07)  // Obsidian Forest Green Deep-Dark
val DarkSurfaceGreen = Color(0xFF0D1811)     // Deep Surface Green
val DarkPrimaryGreen = Color(0xFF52C478)     // Glowing Mint
val DarkSecondaryAccent = Color(0xFF98E2B2)  // Soft Pastel Green
val DarkTertiarySandy = Color(0xFFE2C0B5)    // Earth Sand

// Beautiful custom status & glassmorphism accents
val MarketGreen = Color(0xFF1B8A43)          // High Demand Active Green
val MarketYellow = Color(0xFFE5A910)         // Stable gold
val MarketRed = Color(0xFFD84315)            // Oversupply alert red
val CardBackgroundLight = Color(0xFFF1F8E9)  // Healthy sage card bg

// Glassmorphism constants
val GlassBorderLight = Color(0x33FFFFFF)
val GlassBorderDark = Color(0x1A000000)

// Preconditioned Premium Gradient Builders!
val AgriGradientLight = Brush.verticalGradient(
    colors = listOf(Color(0xFFE8F5E9), Color(0xFFF5FDF6), Color(0xFFFFFFFF))
)

val AgriGradientDark = Brush.verticalGradient(
    colors = listOf(Color(0xFF08120A), Color(0xFF050B07))
)

val GlowGreenGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF1B8A43), Color(0xFF52C478))
)

val WarmAlertGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFFFF9C4), Color(0xFFFFF176))
)
