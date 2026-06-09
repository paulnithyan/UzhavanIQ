package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CropPrice
import com.example.ui.viewmodel.UzhavanViewModel
import com.example.ui.screens.components.SimulatedApiDashboard

@Composable
fun PriceScreen(
    viewModel: UzhavanViewModel
) {
    val prices by viewModel.filteredPrices.collectAsState()
    val activeFilter by viewModel.selectedCropFilter.collectAsState()
    val user by viewModel.userState.collectAsState()
    val isTamil = user?.preferredLanguage == "Tamil"

    // Favorites trackers
    var favoriteCrops by remember { mutableStateOf(setOf("Cardamom")) }

    // Section Selector: "feed" (regular district pricing) or "analytics" (AI Market Analytics Engine)
    var activeSubTab by remember { mutableStateOf("feed") }

    // Historical rates calculation helper for Canvas graph
    val graphPrices = when (activeFilter) {
        "Cardamom" -> listOf(1850f, 1920f, 1900f, 2050f, 2150f)
        "Pepper" -> listOf(620f, 650f, 680f, 690f, 720f)
        "Coconut" -> listOf(95f, 102f, 110f, 118f, 125f)
        "Banana" -> listOf(38f, 42f, 46f, 48f, 55f)
        else -> listOf(100f, 150f, 120f, 180f, 160f)
    }

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bgGradient = if (isDark) com.example.ui.theme.AgriGradientDark else com.example.ui.theme.AgriGradientLight

    // AI States
    val aiReport by viewModel.aiMarketReport.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    // Automatic trigger for AI Market Analytics when activeFilter or sub-tab changes
    LaunchedEffect(activeFilter, activeSubTab) {
        if (activeSubTab == "analytics" && activeFilter != "All" && aiReport.isEmpty() && !isAnalyzing) {
            viewModel.fetchMarketAnalysis(activeFilter)
        }
    }

    Scaffold(
        topBar = {
            Card(
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = com.example.ui.theme.GlowGreenGradient,
                        shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(bottom = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (isTamil) "சந்தை விலை நிலவரம் • AI" else "Live Market Prices & AI",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isTamil) 
                                "தமிழ்நாடு வேளாண் சந்தை முன்கணிப்பு மற்றும் உத்திகள்" 
                            else "Tamil Nadu price prediction, demand forecasting & smart analytics",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    // Elegant M3 Tab selector inside the header card for seamless visuals
                    TabRow(
                        selectedTabIndex = when (activeSubTab) {
                            "feed" -> 0
                            "analytics" -> 1
                            else -> 2
                        },
                        containerColor = Color.Transparent,
                        contentColor = Color.White,
                        indicator = { tabPositions ->
                            if (tabPositions.isNotEmpty()) {
                                val index = when (activeSubTab) {
                                    "feed" -> 0
                                    "analytics" -> 1
                                    else -> 2
                                }
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[index]),
                                    color = Color.White,
                                    height = 3.dp
                                )
                            }
                        }
                    ) {
                        Tab(
                            selected = activeSubTab == "feed",
                            onClick = { activeSubTab = "feed" },
                            modifier = Modifier.testTag("tab_prices_feed"),
                            text = { 
                                Text(
                                    text = if (isTamil) "சந்தை" else "Market", 
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 11.sp
                                ) 
                            },
                            icon = { Icon(Icons.Filled.List, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = activeSubTab == "analytics",
                            onClick = { activeSubTab = "analytics" },
                            modifier = Modifier.testTag("tab_ai_analytics"),
                            text = { 
                                Text(
                                    text = if (isTamil) "AI முன்கணிப்பு" else "AI Predict", 
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 11.sp
                                ) 
                            },
                            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = activeSubTab == "api_dashboard",
                            onClick = { activeSubTab = "api_dashboard" },
                            modifier = Modifier.testTag("tab_api_dashboard"),
                            text = { 
                                Text(
                                    text = if (isTamil) "லைவ் ஏபிஐ" else "Live API", 
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 11.sp
                                ) 
                            },
                            icon = { Icon(Icons.Filled.CloudSync, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(bgGradient)
        ) {
            // Horizontal Crop Tags Filter Line
            val cropsList = listOf("All", "Cardamom", "Pepper", "Coconut", "Banana")
            val translationMap = mapOf(
                "All" to "அனைத்தும்",
                "Cardamom" to "ஏலக்காய்",
                "Pepper" to "மிளகு",
                "Coconut" to "தேங்காய்",
                "Banana" to "வாழை"
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cropsList) { filterItem ->
                    val isSelected = activeFilter == filterItem
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectedCropFilter.value = filterItem },
                        label = {
                            Text(
                                text = if (isTamil) translationMap[filterItem] ?: filterItem else filterItem,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("crop_filter_$filterItem")
                    )
                }
            }

            AnimatedContent(
                targetState = activeSubTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "prices_or_analytics_view"
            ) { currentTab ->
                if (currentTab == "feed") {
                    // --- EXISTING LIVE PRICES FEED WITH CANVAS CHART ---
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Historical Canvas Line Graph (shown if single crop is selected for precise visual details)
                        if (activeFilter != "All") {
                            item {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDark) Color(0x1F2E7D32) else Color(0xCCFFFFFF)
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 1.dp,
                                        color = if (isDark) Color(0x1A52C478) else Color(0x221B8A43)
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = if (isTamil) "$activeFilter - விலை வரைபடம்" else "$activeFilter Price Chronology",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp
                                                )
                                                Text(
                                                    text = if (isTamil) "கடந்த 5 வாரங்களின் சராசரி விலை மாற்று" else "Weekly averaged benchmark",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            // Mark Favorite Crop Toggle Icon
                                            IconButton(
                                                onClick = {
                                                    val currentFavs = favoriteCrops.toMutableSet()
                                                    if (currentFavs.contains(activeFilter)) {
                                                        currentFavs.remove(activeFilter)
                                                    } else {
                                                        currentFavs.add(activeFilter)
                                                    }
                                                    favoriteCrops = currentFavs
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (favoriteCrops.contains(activeFilter)) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                    tint = if (favoriteCrops.contains(activeFilter)) Color.Red else MaterialTheme.colorScheme.outline,
                                                    contentDescription = "Favorite Crop Toggle"
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Historical Line Graph Canvas
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val graphStrokeColor = if (isDark) Color(0xFF52C478) else Color(0xFF1B8A43)
                                            val graphFillColor = if (isDark) Color(0x1A52C478) else Color(0x1A1B8A43)
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val maxVal = graphPrices.maxOrNull() ?: 100f
                                                val minVal = graphPrices.minOrNull() ?: 0f
                                                val diff = (maxVal - minVal).coerceAtLeast(1f)

                                                val stepX = size.width / (graphPrices.size - 1)
                                                val path = Path()
                                                val fillPath = Path()

                                                val points = graphPrices.mapIndexed { index, price ->
                                                    val ratioY = (price - minVal) / diff
                                                    val coordY = size.height - (ratioY * size.height * 0.7f + size.height * 0.15f)
                                                    val coordX = index * stepX
                                                    Offset(coordX, coordY)
                                                }

                                                // Start path drawing
                                                points.forEachIndexed { index, point ->
                                                    if (index == 0) {
                                                        path.moveTo(point.x, point.y)
                                                        fillPath.moveTo(point.x, size.height)
                                                        fillPath.lineTo(point.x, point.y)
                                                    } else {
                                                        path.lineTo(point.x, point.y)
                                                        fillPath.lineTo(point.x, point.y)
                                                    }
                                                }

                                                if (points.isNotEmpty()) {
                                                    fillPath.lineTo(points.last().x, size.height)
                                                    fillPath.close()
                                                }

                                                // Draw smooth gradient filling area under the curve
                                                drawPath(
                                                    path = fillPath,
                                                    brush = Brush.verticalGradient(
                                                        colors = listOf(graphFillColor, Color.Transparent)
                                                    )
                                                )

                                                // Draw the main curve path line
                                                drawPath(
                                                    path = path,
                                                    color = graphStrokeColor,
                                                    style = Stroke(width = 6f)
                                                )

                                                // Draw glowing dots
                                                points.forEach { point ->
                                                    drawCircle(
                                                        color = graphStrokeColor.copy(alpha = 0.3f),
                                                        radius = 16f,
                                                        center = point
                                                    )
                                                    drawCircle(
                                                        color = graphStrokeColor,
                                                        radius = 8f,
                                                        center = point
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("May 1", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("May 8", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("May 15", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("May 22", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Today", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }

                            // AI Price Trend Analysis Card
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = "AI",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (isTamil) "AI முன்கணிப்பு பகுப்பாய்வு" else "AI Market Prediction Status",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        val recommendation = when (activeFilter) {
                                            "Cardamom" -> if (isTamil) "ஏலக்காய் தேவை அதிக வளைவு பாதையாக உள்ளது. ஏற்றுமதியாளர்கள் அதிகளவில் வாங்குவதால், அறுவடை செய்ததை உடனே விற்கவும்." else "High export demand spike. Cardamom prices are projected to hold strong. Secure deals directly with registered exporters now."
                                            "Pepper" -> if (isTamil) "மிளகு விலை சீராக உயரும் வாய்ப்புள்ளது. வியாபாரிகள் இப்போது கையிருப்புகளை அதிகரிப்பதால் அடுத்த வாரம் விற்கலாம்." else "Pepper prices face positive upward revisions. It is recommended to hold drying stocks for an extra 7 days for maximum pricing."
                                            "Coconut" -> if (isTamil) "கொப்பரை வரத்து மிகுதியாக உள்ளதால் விலை ஒரு வாரம் சீராக இருக்கும். எஃப்.பி.ஓ மூலம் கூட்டாக விற்கவும்." else "Coconut arrivals are bulky in primary markets. Joint group retail via FPOs is recommended to avoid individual transport costs."
                                            else -> if (isTamil) "வாழைப்பழ தேவைகள் முக்கிய விசேஷ நாட்களால் கூடும். உள்ளூர் வாரச்சந்தைகளில் விலையை ஒப்பிட்டு விற்கவும்." else "Banana requirements are in steady local ranges. Wholesale traders are paying higher premium rates in central Coimbatore. Speed up harvest cycles."
                                        }

                                        Text(
                                            text = recommendation,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }

                        // Title for District comparative list
                        item {
                            Text(
                                text = if (isTamil) "மாவட்ட ரீதியான சந்தை ஒப்பீடு" else "District Comparative Rates",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        // Prices Comparative List Items
                        if (prices.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (isTamil) "தரவுகள் எதுவும் இல்லை." else "No comparative price found.",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(prices) { cropPrice ->
                                PriceItemRowCard(cropPrice = cropPrice, isTamil = isTamil)
                            }
                        }

                        // Visual safety spacer
                        item { Spacer(modifier = Modifier.height(20.dp)) }
                    }
                } else if (currentTab == "analytics") {
                    // --- NEURAL AI MARKET ANALYTICS ENGINE SCREEN CANVAS ---
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (activeFilter == "All") {
                            // General predictive state overview when no single crop is selected
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = if (isTamil) "பயிரைத் தேர்வு செய்யவும்" else "Crop Selection Required",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = if (isTamil) 
                                                "மேலே உள்ள ஏலக்காய், மிளகு, தேங்காய் அல்லது வாழைப்பயிரைத் தேர்வு செய்தால், விலை கணிப்பு, தேவை முன்கணிப்பு மற்றும் செயற்கை நுண்ணறிவு பகுப்பாய்வை விரிவாகக் காணலாம்." 
                                            else "Please select an individual crop above (Cardamom, Pepper, Coconut, or Banana) to visualize district-wise price telemetry, smart AI predictions, and local Tamil Nadu demand matrices.",
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // High fidelity interactive overall stats cards
                            item {
                                Text(
                                    text = if (isTamil) "தமிழ்நாடு விலை & தேவை முன்கணிப்பு" else "TN Market Price & Demand Projections",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            val overviewCrops = listOf(
                                Triple("Cardamom", "ஏலக்காய்", "92% - Strong Demand"),
                                Triple("Pepper", "மிளகு", "85% - Stable Demand"),
                                Triple("Coconut", "தேங்காய்", "64% - High Arrivals (Slowing)"),
                                Triple("Banana", "வாழைப்பழம்", "95% - Festive Demand (Peak)")
                            )

                            items(overviewCrops) { (cropEn, cropTa, demandStr) ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectedCropFilter.value = cropEn },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 0.5.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = if (isTamil) cropTa else cropEn,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = demandStr,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                        } else {
                            // Specific Selected Crop Analytics Layout
                            
                            // 1. IS THINKING / LOADING COMPOSABLE
                            if (isAnalyzing) {
                                item {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(44.dp)
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Text(
                                                text = if (isTamil) "AI சந்தை பகுப்பாய்வு நடக்கிறது..." else "Compiling Neural Analytics & Predictions...",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = if (isTamil) "சிப்பாய்கள் மற்றும் தற்கால சந்தை விலைகளின் தரவுகள் திரட்டப்படுகின்றன" else "Synthesizing localized district market indexes & crop telemetry",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. PRICE PREDICTION TIMELINE BLOCK
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.TrendingUp,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = if (isTamil) "விலை முன்கணிப்பு காலக்கெடு" else "Price Prediction Projections",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Dynamic forecast values based on crop
                                        val forecasts = when(activeFilter) {
                                            "Cardamom" -> listOf(
                                                Triple("7 Days", "₹2,210 - ₹2,280", "Bullish (+3.5%)"),
                                                Triple("14 Days", "₹2,270 - ₹2,340", "Strong (+5.8%)"),
                                                Triple("30 Days", "₹2,350 - ₹2,420", "Exporter Spike (+9.7%)")
                                            )
                                            "Pepper" -> listOf(
                                                Triple("7 Days", "₹728 - ₹738", "Slight Growth (+1.6%)"),
                                                Triple("14 Days", "₹736 - ₹750", "Secure Upward (+3.2%)"),
                                                Triple("30 Days", "₹752 - ₹770", "Peak Season (+5.8%)")
                                            )
                                            "Coconut" -> listOf(
                                                Triple("7 Days", "₹120 - ₹124", "Stable (-0.8%)"),
                                                Triple("14 Days", "₹116 - ₹121", "Correction (-3.5%)"),
                                                Triple("30 Days", "₹122 - ₹128", "FPO Purchase (+2.0%)")
                                            )
                                            else -> listOf( // Banana
                                                Triple("7 Days", "₹58 - ₹63", "Festive Surge (+10.5%)"),
                                                Triple("14 Days", "₹64 - ₹70", "Apex Buy Rates (+25.0%)"),
                                                Triple("30 Days", "₹52 - ₹56", "Market Normalize")
                                            )
                                        }

                                        forecasts.forEachIndexed { idx, (days, priceRange, desc) ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .background(
                                                                MaterialTheme.colorScheme.primaryContainer,
                                                                CircleShape
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "${idx + 1}",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                    Text(
                                                        text = days,
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                                
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = priceRange,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = desc,
                                                        fontSize = 10.sp,
                                                        color = if (desc.contains("Correction") || desc.contains("-")) Color(0xFFC62828) else Color(0xFF2E7D32),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            if (idx < forecasts.size - 1) {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            }
                                        }
                                    }
                                }
                            }

                            // 3. DEMAND FORECAST PROGRESS METER
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        val demandPct = when(activeFilter) {
                                            "Cardamom" -> 0.92f
                                            "Pepper" -> 0.85f
                                            "Coconut" -> 0.65f
                                            else -> 0.96f
                                        }
                                        val demandLabel = when(activeFilter) {
                                            "Cardamom" -> if (isTamil) "ஏற்றுமதி வாங்குவோர் தீவிரம் (வலுவானது)" else "High Export Procurement (Strong)"
                                            "Pepper" -> if (isTamil) "ஆரோக்கியமான வணிக தேவை (சீராக உள்ளது)" else "Healthy Spice Demand (Steady)"
                                            "Coconut" -> if (isTamil) "உள்ளூர் வரத்து மிகுதியான தேவை" else "Domestic Supply Dominated"
                                            else -> if (isTamil) "பண்டிகை கால தேவை உச்சிப்புள்ளி!" else "Festive High Consumer Purchase!"
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.Assessment,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = if (isTamil) "தேவை முன்கணிப்பு" else "Demand Forecast Index",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Text(
                                                text = "${(demandPct * 100).toInt()}%",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Material 3 Styled Progress indicator
                                        LinearProgressIndicator(
                                            progress = { demandPct },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = MaterialTheme.colorScheme.secondary,
                                            trackColor = MaterialTheme.colorScheme.secondaryContainer
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = demandLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // 4. CROP TREND ANALYSIS DETAILS & SMART RECOMMENDATIONS
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = if (isTamil) "பரிந்துரைக்கப்படும் வர்த்தக நடவடிக்கை" else "Smart Trade Recommendation",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))

                                        val decision = when(activeFilter) {
                                            "Cardamom" -> Pair(
                                                if (isTamil) "விற்பனை செய்க - இலாபகரமானது" else "SELL NOW - Highly Profitable",
                                                if (isTamil) "ஏற்றுமதி நிறுவனங்கள் தேனி மற்றும் போடி மார்க்கெட்களில் தீவிரமாக கொள்முதல் செய்து வருகின்றன. தற்போதைய உயர் விலையைப் பயன்படுத்தவும்." else "Bodinayakanur buyers are bidding aggressively due to global export demand backlogs. Liquidate grade-A stocks."
                                            )
                                            "Pepper" -> Pair(
                                                if (isTamil) "கையிருப்பு வைக்கவும் (HOLD)" else "HOLD STOCK - Future Uptrend",
                                                if (isTamil) "மிளகு விலை அடுத்த சில வாரங்களில் மேலும் ₹30-₹40 உயரும் வாய்ப்பு தெளிவாக உள்ளது. மிளகை உலர்த்தி சேமிப்புக் கிடங்கில் வைக்கவும்." else "Historical monsoon arrivals drop projects higher local rates in Salem and Nilgiris soon. Retain stock in standard dry status."
                                            )
                                            "Coconut" -> Pair(
                                                if (isTamil) "கூட்டு விநியோகம் (FPO)" else "FPO ROUTE - Bulk Dispatch",
                                                if (isTamil) "தனிப்பட்ட முறையில் சந்தைக்குக் கொண்டு செல்வதைத் தவிர்த்து, பொள்ளாச்சி உழவர் உற்பத்தியாளர் சங்கம் (FPO) மூலம் ஒருங்கிணைத்து விற்கவும்." else "Arriving supply volumes in Kangeyam are depressing individual margins. Pool via Pollachi FPO for lower logistics overhead."
                                            )
                                            else -> Pair( // Banana
                                                if (isTamil) "விரைவு அறுவடை மற்றும் விற்பனை" else "QUICK HARVEST & DISPATCH",
                                                if (isTamil) "முகூர்த்த நாட்களை முன்னிட்டு திருச்சி மற்றும் கோவை மார்க்கெட்டில் செவ்வாழைகளுக்கான தேவை உச்சத்தில் உள்ளது. உடனடியாக விற்பனைக்கு அனுப்பவும்." else "Demand for elite local banana classes is peaking this wedding season in central Trichy. Accelerate harvest cycles."
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = decision.first,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = decision.second,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // 5. DISTRICT-WISE COMPONENT BREAKDOWN
                            item {
                                Text(
                                    text = if (isTamil) "முக்கிய சந்தைகளின் பகுப்பாய்வு" else "Critical Markets Breakdown",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Filtered prices for active crop
                            val cropDistPrices = prices.filter { it.cropNameEn.equals(activeFilter, ignoreCase = true) }

                            if (cropDistPrices.isEmpty()) {
                                item {
                                    Text(
                                        text = if (isTamil) "மாவட்ட விலை விவரங்கள் கிடைக்கவில்லை." else "No district pricing telemetry found.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(cropDistPrices) { rPrice ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.LocationOn,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = if (isTamil) rPrice.districtTa else rPrice.districtEn,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    Text(
                                                        text = if (isTamil) "வரத்து: நிலையானது" else "Supply status: Stable",
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "₹${rPrice.pricePerKg.toInt()}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = if (rPrice.trend == "UP") (if (isTamil) "அதிகரிப்பு" else "Surging") else (if (isTamil) "சீராக" else "Stable"),
                                                    fontSize = 9.sp,
                                                    color = if (rPrice.trend == "UP") Color(0xFF2E7D32) else Color.DarkGray,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 6. LIVE AIinsights FROM SYSTEM (GEMINI REPORT)
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDark) Color(0xFF1B2E1D) else Color(0xFFF1F8F3)
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 1.dp,
                                        color = if (isDark) Color(0x3352C478) else Color(0x331B8A43)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = if (isDark) Color(0xFF52C478) else Color(0xFF1B8A43),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = if (isTamil) "விரிவான AI சந்தை அறிக்கை" else "Deep AI Narrative Report",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = if (isDark) Color(0xFF52C478) else Color(0xFF1B8A43)
                                                )
                                            }
                                            
                                            IconButton(
                                                onClick = { viewModel.fetchMarketAnalysis(activeFilter) },
                                                enabled = !isAnalyzing,
                                                modifier = Modifier.testTag("btn_refresh_analytics")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = "Refresh live analysis",
                                                    tint = if (isDark) Color(0xFF52C478) else Color(0xFF1B8A43)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        if (aiReport.isNotEmpty()) {
                                            Text(
                                                text = aiReport,
                                                fontSize = 13.sp,
                                                lineHeight = 19.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        } else if (!isAnalyzing) {
                                            Text(
                                                text = if (isTamil) 
                                                    "பகுப்பாய்வு அறிக்கை இன்னும் பெறப்படவில்லை. 'மீண்டும் பகுப்பாய்வு செய்க' பொத்தானை அழுத்தவும்." 
                                                else "No detailed analysis report compiled yet. Click refresh to query Gemini API.",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Visual Safety margin
                            item { Spacer(modifier = Modifier.height(30.dp)) }
                        }
                    }
                } else {
                    SimulatedApiDashboard(
                        viewModel = viewModel,
                        isTamil = isTamil,
                        isDark = isDark
                    )
                }
            }
        }
    }
}

@Composable
fun PriceItemRowCard(cropPrice: CropPrice, isTamil: Boolean) {
    val isUp = cropPrice.trend == "UP"
    val isDown = cropPrice.trend == "DOWN"
    val trendColor = if (isUp) Color(0xFF2E7D32) else if (isDown) Color(0xFFC62828) else Color.DarkGray
    val backColor = if (isUp) Color(0xFFE8F5E9) else if (isDown) Color(0xFFFFEBEE) else Color(0xFFECEFF1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isTamil) cropPrice.cropNameTa else cropPrice.cropNameEn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(backColor, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${if (isUp) "+" else ""}${cropPrice.changePercent}%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = trendColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "District Location",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isTamil) cropPrice.districtTa else cropPrice.districtEn,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Price ranges summary
                Text(
                    text = "${if (isTamil) "உயர்ந்த விலை" else "High"}: ₹${cropPrice.highPrice.toInt()} • ${if (isTamil) "குறைந்த விலை" else "Low"}: ₹${cropPrice.lowPrice.toInt()}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "₹${cropPrice.pricePerKg.toInt()}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "கிலோ / Per Kg",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isUp) Icons.Filled.ArrowUpward else if (isDown) Icons.Filled.ArrowDownward else Icons.Filled.Remove,
                        contentDescription = null,
                        tint = trendColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (isTamil) {
                            if (isUp) "அதிகரிப்பு" else if (isDown) "வீழ்ச்சி" else "சீர்"
                        } else cropPrice.trend,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = trendColor
                    )
                }
            }
        }
    }
}
