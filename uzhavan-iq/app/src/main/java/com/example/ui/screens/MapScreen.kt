package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.UzhavanViewModel

data class MarketZone(
    val nameEn: String,
    val nameTa: String,
    val status: String, // HIGH, STABLE, OVERSUPPLY
    val stateColor: Color,
    val mainCropEn: String,
    val mainCropTa: String,
    val buyerCompanyEn: String,
    val buyerCompanyTa: String,
    val descriptionEn: String,
    val descriptionTa: String,
    val positionOffset: Offset // Placement coordinates in map canvas
)

@Composable
fun MapScreen(
    viewModel: UzhavanViewModel
) {
    val user by viewModel.userState.collectAsState()
    val isTamil = user?.preferredLanguage == "Tamil"

    // Set of real Tamil Nadu zones with supply parameters
    val tnZones = listOf(
        MarketZone(
            nameEn = "Theni Spices", nameTa = "தேனி வாசனைப் பொருட்கள்",
            status = "HIGH", stateColor = Color(0xFF2E7D32),
            mainCropEn = "Cardamom", mainCropTa = "ஏலக்காய்",
            buyerCompanyEn = "Vasan Agri Exporters", buyerCompanyTa = "வாசன் அக்ரி எக்ஸ்போர்ட்ஸ்",
            descriptionEn = "Unmet buyers request for export-ready cardamom.",
            descriptionTa = "ஏற்றுமதித் தரம் கொண்ட ஏலக்காய்க்கு வியாபாரிகள் தேடல்.",
            positionOffset = Offset(0.32f, 0.65f)
        ),
        MarketZone(
            nameEn = "Coimbatore (Kovai)", nameTa = "கோயம்புத்தூர் (கோவை)",
            status = "HIGH", stateColor = Color(0xFF2E7D32),
            mainCropEn = "Coconut & Banana", mainCropTa = "தேங்காய் மற்றும் வாழை",
            buyerCompanyEn = "Kovai Coconut Traders", buyerCompanyTa = "கோவை கொக்கனட் டிரேடர்ஸ்",
            descriptionEn = "High festive consumer arrivals. Spot procurement is very active.",
            descriptionTa = "விழாக்கால தேவை அதிகம். உடனடி கொள்முதல் விலை உயர்ந்தது.",
            positionOffset = Offset(0.28f, 0.45f)
        ),
        MarketZone(
            nameEn = "Kangeyam Oils", nameTa = "காங்கேயம் எண்ணெய் சந்தை",
            status = "STABLE", stateColor = Color(0xFFFBC02D),
            mainCropEn = "Copra (Dried Coconut)", mainCropTa = "கொப்பரைத் தேங்காய்",
            buyerCompanyEn = "Kangeyam Agri Mills", buyerCompanyTa = "காங்கேயம் மில்ஸ்",
            descriptionEn = "Balanced arrivals. Prices holding flat this week.",
            descriptionTa = "வரத்து சீராக உள்ளது. இந்த வாரம் விலை மாற்றமின்றி உள்ளது.",
            positionOffset = Offset(0.48f, 0.48f)
        ),
        MarketZone(
            nameEn = "Salem Farms", nameTa = "சேலம் விவசாயக் களங்கள்",
            status = "OVERSUPPLY", stateColor = Color(0xFFC62828),
            mainCropEn = "Banana (G9)", mainCropTa = "வாழைப்பழம் (G9)",
            buyerCompanyEn = "Salem Fruits Association", buyerCompanyTa = "சேலம் பழங்கள் சங்கம்",
            descriptionEn = "Excessive local harvests. Supply exceeds regional orders.",
            descriptionTa = "உள்ளூர் வாழை அறுவடை அதிகம். விலையில் வீழ்ச்சி ஏற்பட வாய்ப்பு.",
            positionOffset = Offset(0.52f, 0.35f)
        ),
        MarketZone(
            nameEn = "Tuticorin Port", nameTa = "தூத்துக்குடி துறைமுகம்",
            status = "HIGH", stateColor = Color(0xFF2E7D32),
            mainCropEn = "Pepper Spices", mainCropTa = "மிளகு",
            buyerCompanyEn = "Spices India Exporters", buyerCompanyTa = "ஸ்பைசஸ் இந்தியா எக்ஸ்போர்ட்டர்ஸ்",
            descriptionEn = "Export cargo dispatching center. Aggressive bulk purchases.",
            descriptionTa = "ஏற்றுமதி சரக்கு மையம். மொத்தமாக கொள்முதல் செய்வோர் ஆர்வம்.",
            positionOffset = Offset(0.45f, 0.85f)
        ),
        MarketZone(
            nameEn = "Thanjavur Delta", nameTa = "தஞ்சாவூர் டெல்டா",
            status = "OVERSUPPLY", stateColor = Color(0xFFC62828),
            mainCropEn = "Coconut", mainCropTa = "தேங்காய்",
            buyerCompanyEn = "Delta Agri Society", buyerCompanyTa = "டெல்டா விவசாய கூட்டுறவு சங்கம்",
            descriptionEn = "Bulk coconut supply surge due to seasonal ripening.",
            descriptionTa = "தேங்காய் வரத்து அதிகமுள்ளதால் கொப்பரையாக மாற்றுவது சிறந்தது.",
            positionOffset = Offset(0.72f, 0.52f)
        )
    )

    var selectedZone by remember { mutableStateOf(tnZones.first()) }

    Scaffold(
        topBar = {
            Card(
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (isTamil) "சந்தை தேவை வரைபடம்" else "Market Demand Map",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = if (isTamil) "தேவை மற்றும் வரத்துக் குறியீடு: தமிழ்நாடு ரீதியாக" else "High request zones vs Oversupply districts",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Interactive Heatmap Legend Row
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).background(Color(0xFF2E7D32), shape = CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isTamil) "அதிக தேவை" else "High Demand", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).background(Color(0xFFFBC02D), shape = CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isTamil) "சீரான நிலை" else "Stable", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(12.dp).background(Color(0xFFC62828), shape = CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isTamil) "அதிக வரத்து" else "Oversupply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // STUNNING ABSTRACT INTERACTIVE CANVAS MAP
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (MaterialTheme.colorScheme.primary == Color(0xFF1E5D30)) Color(0xFFE8F5E9).copy(alpha = 0.5f) else Color(0xFF131D15)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .padding(horizontal = 12.dp)
                    .testTag("interactive_map_canvas")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { }
                    ) {
                        // Drawing an abstract custom map vector path for Tamil Nadu
                        val path = Path().apply {
                            moveTo(size.width * 0.35f, size.height * 0.15f)
                            cubicTo(
                                size.width * 0.55f, size.height * 0.1f,
                                size.width * 0.8f, size.height * 0.25f,
                                size.width * 0.85f, size.height * 0.55f
                            )
                            lineTo(size.width * 0.72f, size.height * 0.65f)
                            lineTo(size.width * 0.45f, size.height * 0.9f)
                            lineTo(size.width * 0.25f, size.height * 0.72f)
                            lineTo(size.width * 0.22f, size.height * 0.48f)
                            close()
                        }
                        
                        // Fill Map Region
                        drawPath(
                            path = path,
                            color = Color(0xFFA5D6A7).copy(alpha = 0.25f)
                        )
                        // Stroke Outline
                        drawPath(
                            path = path,
                            color = Color(0xFF2E7D32).copy(alpha = 0.4f),
                            style = Stroke(width = 3f)
                        )
                    }

                    // Place Interactive Region Node Buttons on the Map Overlay
                    tnZones.forEach { zone ->
                        val isSelected = selectedZone == zone
                        Box(
                            modifier = Modifier
                                .absoluteOffset(
                                    x = (zone.positionOffset.x * 300).dp,
                                    y = (zone.positionOffset.y * 220).dp
                                )
                                .size(if (isSelected) 36.dp else 22.dp)
                                .background(
                                    zone.stateColor.copy(alpha = if (isSelected) 0.4f else 0.2f),
                                    shape = CircleShape
                                )
                                .clip(CircleShape)
                                .clickable { selectedZone = zone }
                                .padding(if (isSelected) 8.dp else 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(zone.stateColor, shape = CircleShape)
                            )
                        }
                    }

                    // Water Label Helper
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "INDIAN OCEAN / வங்காள விரிகுடா",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Blue.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // DYNAMICALLY FILTERED DETAIL BUBBLE CARD
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = if (isTamil) "தேர்வு செய்யப்பட்ட மண்டல விவரம்" else "Selected Region Analytics",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                AnimatedContent(
                    targetState = selectedZone,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "zone_switching"
                ) { zone ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationCity,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isTamil) zone.nameTa else zone.nameEn,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                val statusText = when (zone.status) {
                                    "HIGH" -> if (isTamil) "அதிக தேவை (HIGH)" else "High Demand"
                                    "STABLE" -> if (isTamil) "சீரான நிலை (STABLE)" else "Stable"
                                    else -> if (isTamil) "அதிக வரத்து (OVERSUPPLY)" else "Oversupply"
                                }

                                Box(
                                    modifier = Modifier
                                        .background(zone.stateColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = statusText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = zone.stateColor
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTamil) "முக்கிய பயிர் / Target Crops :" else "Primary Crop Focus :",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = if (isTamil) zone.mainCropTa else zone.mainCropEn,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTamil) "முக்கிய வாங்குபவர் / Leading Buyer :" else "Major Buyer Active :",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = if (isTamil) zone.buyerCompanyTa else zone.buyerCompanyEn,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 12.dp))

                            // Market analysis brief paragraph text bubble representation
                            Row {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = zone.stateColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isTamil) zone.descriptionTa else zone.descriptionEn,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Exporter and shipping hubs guide summary footer
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalShipping,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isTamil) "ஏற்றுமதி மையங்கள்: தூத்துக்குடி துறைமுகம் மற்றும் சென்னை கன்டெய்னர் வசதிகள் அதிகபட்ச கொள்முதல் செய்கின்றன."
                                   else "Export Outposts: Thoothukudi Spices Hub and Madras Harbor show elevated cargo movements with robust buy rates.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
