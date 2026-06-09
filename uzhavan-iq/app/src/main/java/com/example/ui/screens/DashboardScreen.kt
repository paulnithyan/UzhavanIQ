package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CropPrice
import com.example.data.model.MarketAlert
import com.example.ui.viewmodel.UzhavanViewModel

@Composable
fun DashboardScreen(
    viewModel: UzhavanViewModel,
    onNavigateToPrices: () -> Unit,
    onNavigateToAssistant: () -> Unit,
    onNavigateToBuyers: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val user by viewModel.userState.collectAsState()
    val rawPrices by viewModel.allPrices.collectAsState()
    val alerts by viewModel.allAlerts.collectAsState()
    val buyers by viewModel.allBuyers.collectAsState()
    val preferredLang = user?.preferredLanguage ?: "Tamil"
    val isTamil = preferredLang == "Tamil"

    val scrollState = rememberScrollState()

    // Bouncing Animation for Voice Mic Button
    val infiniteTransition = rememberInfiniteTransition(label = "bouncing_mic")
    val voicePulseScaleTransform by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val isDark = isSystemInDarkTheme()
    val bgGradient = if (isDark) com.example.ui.theme.AgriGradientDark else com.example.ui.theme.AgriGradientLight

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
    ) {
        // Core Top App Bar with direct User Profile action and notifications
        Card(
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = com.example.ui.theme.GlowGreenGradient,
                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onNavigateToProfile() }
                    ) {
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "${if (isTamil) "அன்புடன்" else "Hello"}, ${user?.name ?: "Farmer"}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "${user?.role ?: "Farmer"} | ${user?.district ?: "Theni"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Language Toggle Pill Button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f))
                                .clickable { viewModel.toggleLanguage() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("language_toggle_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = "Switch Language",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isTamil) "English" else "தமிழ்",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = onNavigateToNotifications,
                            modifier = Modifier.testTag("notification_button")
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                                val unreadAlerts = alerts.size
                                if (unreadAlerts > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(Color.Red, shape = CircleShape)
                                            .align(Alignment.TopEnd),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = unreadAlerts.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SCROLLING NEWS TICKER
        PriceTickerMarquee(rawPrices = rawPrices, isTamil = isTamil)

        // Main body content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Weather Overview Banner (Highly localized for farmers)
            WeatherWarningCard(district = user?.district ?: "Theni", isTamil = isTamil)

            // Dynamic Alert Banner Ribbon (If any)
            alerts.firstOrNull { !it.isRead }?.let { activeAlert ->
                AlertRibbonCard(alert = activeAlert, isTamil = isTamil, onDismiss = onNavigateToNotifications)
            }

            // Market Price Mini Table / Carousels
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "இன்றைய சந்தை நிலவரம்" else "Today's Crop Prices",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onNavigateToPrices) {
                        Text(
                            text = if (isTamil) "மேலும் பார்க்க" else "See All",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Beautiful scrolling trending cards
                val distinctCrops = listOf("Cardamom", "Pepper", "Coconut", "Banana")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(distinctCrops) { cropName ->
                        val cropList = rawPrices.filter { it.cropNameEn.equals(cropName, ignoreCase = true) }
                        if (cropList.isNotEmpty()) {
                            val mainPrice = cropList.first()
                            TrendCropCard(crop = mainPrice, isTamil = isTamil, onClick = onNavigateToPrices)
                        }
                    }
                }
            }

            // TAMIL AI VOICE ASSISTANT BANNER CARD (Glassmorphic with dynamic glowing accents)
            Card(
                onClick = onNavigateToAssistant,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0x1F2E7D32) else Color(0x122E7D32)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = if (isDark) Color(0x33FFFFFF) else Color(0x261B8A43)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_voice_assistant_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTamil) "தமிழ் AI குரல் உதவி" else "Tamil AI Voice Assistant",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isTamil) "சந்தையின் தேவை மற்றும் பயிர் விலைகளை குரல் மூலம் கேட்கலாம்." else "Ask market demand and prices effortlessly using your voice in Tamil.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Pulse bouncy mic circle representing audio integration
                    Box(
                        modifier = Modifier
                            .size(56.dp * voicePulseScaleTransform)
                            .background(MaterialTheme.colorScheme.primary, shape = CircleShape)
                            .clickable { onNavigateToAssistant() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Voice Search Mic",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Market Demand Heatmap Preview
            Card(
                onClick = onNavigateToMap,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isTamil) "சந்தை தேவை வரைபடம்" else "Market Demand Heatmap",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Simulated Map Graphic previewing TN regions loading green blocks
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE2EFE0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Draw abstract shape representing TN outline
                            val path = Path().apply {
                                moveTo(size.width * 0.3f, size.height * 0.1f)
                                cubicTo(
                                    size.width * 0.6f, size.height * 0.05f,
                                    size.width * 0.8f, size.height * 0.4f,
                                    size.width * 0.7f, size.height * 0.8f
                                )
                                lineTo(size.width * 0.4f, size.height * 0.9f)
                                lineTo(size.width * 0.2f, size.height * 0.6f)
                                close()
                            }
                            drawPath(
                                path = path,
                                color = Color(0xFFA5D6A7).copy(alpha = 0.5f)
                            )

                            // High demand green signals
                            drawCircle(color = Color(0xFF2E7D32), radius = 18f, center = Offset(size.width * 0.45f, size.height * 0.45f))
                            drawCircle(color = Color(0xFF2E7D32).copy(alpha = 0.3f), radius = 34f, center = Offset(size.width * 0.45f, size.height * 0.45f))

                            // Stable yellow
                            drawCircle(color = Color(0xFFFBC02D), radius = 14f, center = Offset(size.width * 0.65f, size.height * 0.3f))

                            // Oversupply red
                            drawCircle(color = Color(0xFFC62828), radius = 12f, center = Offset(size.width * 0.35f, size.height * 0.7f))
                        }

                        // Label
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .background(Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isTamil) "தேனி - ஏலக்காய்: அதிக தேவை" else "Theni - Cardamom: High Demand",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }

            // Nearby Exporters / Buyers Directory Quick View
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "அருகிலுள்ள வியாபாரிகள்" else "Wholesale Buyers Nearby",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onNavigateToBuyers) {
                        Text(text = if (isTamil) "மேலும்" else "View All")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Shows first 2 buyers in compact cards
                buyers.take(2).forEach { buyer ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        onClick = onNavigateToBuyers,
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (buyer.isExporter) Icons.Filled.Business else Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isTamil) buyer.companyTa else buyer.companyEn,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "${if (isTamil) "தேவை" else "Needs"}: ${if (isTamil) buyer.cropsRequiredTa else buyer.cropsRequiredEn}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun PriceTickerMarquee(rawPrices: List<CropPrice>, isTamil: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(brush = com.example.ui.theme.WarmAlertGradient)
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (rawPrices.isEmpty()) {
                Text(
                    text = if (isTamil) "சந்தை விலைகள் புதுப்பிக்கப்படுகின்றன..." else "Prices syncing...",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            } else {
                val tickerItems = rawPrices.map { price ->
                    val cropName = if (isTamil) price.cropNameTa else price.cropNameEn
                    val districtName = if (isTamil) price.districtTa else price.districtEn
                    val deltaSign = if (price.trend == "UP") "▲" else if (price.trend == "DOWN") "▼" else "●"
                    
                    "$cropName - $districtName: ₹${price.pricePerKg.toInt()}/kg ($deltaSign ${price.changePercent}%)"
                }

                // Concatenate the items twice to enable seamless looping text
                val tickerText = (tickerItems + tickerItems).joinToString("   |   ")

                Text(
                    text = tickerText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.basicMarquee()
                )
            }
        }
    }
}

@Composable
fun WeatherWarningCard(district: String, isTamil: Boolean) {
    val isDark = isSystemInDarkTheme()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0x1F2E7D32) else Color(0xB3FFFFFF)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isDark) Color(0x1A2E7D32) else Color(0x221B8A43)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Weather icon custom background
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color(0xFFFFF9C4), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.WbSunny,
                    contentDescription = "Weather",
                    tint = Color(0xFFFBC02D),
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$district, TN",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "34°C",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (isTamil) "வெப்பமான வானிலை: மிளகு மற்றும் கொப்பரையை உலர்த்த சிறந்த நாள். மாலையில் லேசான மழை பெய்யலாம்." 
                           else "Sunny weather: Excellent day for drying Pepper & Copra. Chance of mild evening showers.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AlertRibbonCard(alert: MarketAlert, isTamil: Boolean, onDismiss: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFCDD2).copy(alpha = 0.6f) // High attention soft red alert box
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDismiss() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = "Alert",
                tint = Color(0xFFC62828),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isTamil) alert.titleTa else alert.titleEn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF1A0C0E)
                )
                Text(
                    text = if (isTamil) alert.descriptionTa else alert.descriptionEn,
                    fontSize = 11.sp,
                    color = Color(0xFF3E272B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFC62828)
            )
        }
    }
}

@Composable
fun TrendCropCard(crop: CropPrice, isTamil: Boolean, onClick: () -> Unit) {
    val isDark = isSystemInDarkTheme()
    val deltaColor = if (crop.trend == "UP") Color(0xFF1B8A43) else if (crop.trend == "DOWN") Color(0xFFD84315) else Color.Gray
    val backColor = if (crop.trend == "UP") Color(0x1A1B8A43) else if (crop.trend == "DOWN") Color(0x1AD84315) else Color(0x1A757575)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0x4D0D1811) else Color(0xE6FFFFFF)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isDark) Color(0x1A52C478) else Color(0x1A1B8A43)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .width(140.dp)
            .height(150.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTamil) crop.cropNameTa else crop.cropNameEn,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Box(
                    modifier = Modifier
                        .background(backColor, shape = CircleShape)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = if (crop.trend == "UP") Icons.Filled.TrendingUp 
                                      else if (crop.trend == "DOWN") Icons.Filled.TrendingDown 
                                      else Icons.Filled.TrendingFlat,
                        contentDescription = null,
                        tint = deltaColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = "₹${crop.pricePerKg.toInt()}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Per Kg",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Beautiful mini canvas sparkline chart showing price trajectory beautifully!
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                val path = Path()
                val isUp = crop.trend == "UP"
                
                if (isUp) {
                    path.moveTo(0f, size.height * 0.8f)
                    path.quadraticTo(size.width * 0.3f, size.height * 0.6f, size.width * 0.6f, size.height * 0.3f)
                    path.lineTo(size.width, size.height * 0.1f)
                } else {
                    path.moveTo(0f, size.height * 0.2f)
                    path.quadraticTo(size.width * 0.4f, size.height * 0.4f, size.width * 0.7f, size.height * 0.7f)
                    path.lineTo(size.width, size.height * 0.9f)
                }

                drawPath(
                    path = path,
                    color = deltaColor,
                    style = Stroke(width = 4f)
                )
            }
        }
    }
}
