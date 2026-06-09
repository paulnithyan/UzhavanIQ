package com.example.ui.screens.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CropPrice
import com.example.ui.viewmodel.UzhavanViewModel
import kotlinx.coroutines.launch

@Composable
fun SimulatedApiDashboard(
    viewModel: UzhavanViewModel,
    isTamil: Boolean,
    isDark: Boolean
) {
    val coroutineScope = rememberCoroutineScope()
    val apiPrices by viewModel.apiPricesState.collectAsState()
    val isFetching by viewModel.isApiFetching.collectAsState()
    val status by viewModel.apiResponseStatus.collectAsState()
    val latency by viewModel.apiResponseLatency.collectAsState()
    val serverTime by viewModel.apiResponseServerTime.collectAsState()

    var dashboardFilter by remember { mutableStateOf("All") }

    // Floating animation for the API status indicator pulse
    val infiniteTransition = rememberInfiniteTransition(label = "api_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Automatically trigger the first simulated API call on landing if state is empty
    LaunchedEffect(Unit) {
        if (apiPrices.isEmpty() && !isFetching) {
            viewModel.fetchLivePricesFromApi()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sim_api_dashboard_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // MAIN SYSTEM API CONTROL HEADER PANEL
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0x3300E676) else Color(0x1400E676)
                ),
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (isDark) Color(0x4D00E676) else Color(0x8D00E676)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // API Status Metrics & Connection Indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        color = if (isFetching) Color.Yellow else if (status == 200) Color(0xFF00E676) else Color.Red,
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    )
                            )
                            Text(
                                text = if (isFetching) {
                                    if (isTamil) "ஏபிஐ அழைப்பு செயல்படுகிறது..." else "Simulating API query..."
                                } else if (status == 200) {
                                    "HTTP 200 OK"
                                } else {
                                    if (isTamil) "தொடர்பு இல்லை" else "Disconnected (offline)"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Sync button to save to SQLite database
                        if (apiPrices.isNotEmpty() && !isFetching) {
                            Button(
                                onClick = {
                                    viewModel.syncApiPricesToLocalRoom()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (isTamil) "சந்தை தகவல்கள் உள்ளூர் சேமிப்பகத்தில் ஒத்திசைக்கப்பட்டன!" else "Database updated with fetched API prices!"
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(34.dp)
                                    .testTag("api_sync_db_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isTamil) "தரவுத்தளத்தில் சேமி" else "Sync to DB",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Network info stats block (Simulated JSON responses)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isTamil) "ஏபிஐ வேகம்" else "API Latency",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = if (isFetching) "--" else "${latency ?: 1200} ms",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = if (isTamil) "பதிவுகள் எண்ணிக்கை" else "Total Records",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = if (isFetching) "--" else "${apiPrices.size} Districts",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = if (isTamil) "இணைப்பு நேரம்" else "Server Time",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = if (isFetching || serverTime.isBlank()) "Connecting..." else serverTime.substringBefore(" "),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Fetch button
                    Button(
                        onClick = { viewModel.fetchLivePricesFromApi() },
                        enabled = !isFetching,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("api_query_refresh_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) Color(0xFF00E676) else Color(0xFF1B8A43)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isFetching) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isTamil) "சந்தைகளைத் தொடர்பு கொள்கிறது..." else "Calling Live District endpoints...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudSync,
                                    contentDescription = "Refresh API"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isTamil) "ஏபிஐ மூலம் நேரடி விலை விவரம் பெறு" else "Query Simulated API Feed",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // FILTER CARDS row for Simulated API
            val filterCropsList = listOf("All", "Cardamom", "Pepper", "Coconut", "Banana", "Turmeric", "Rice (Paddy)")
            val translationTags = mapOf(
                "All" to "அனைத்தும்",
                "Cardamom" to "ஏலக்காய்",
                "Pepper" to "மிளகு",
                "Coconut" to "தேங்காய்",
                "Banana" to "வாழை",
                "Turmeric" to "மஞ்சள்",
                "Rice (Paddy)" to "நெல்"
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filterCropsList) { item ->
                    val isSelected = dashboardFilter == item
                    FilterChip(
                        selected = isSelected,
                        onClick = { dashboardFilter = item },
                        label = {
                            Text(
                                text = if (isTamil) translationTags[item] ?: item else item,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier.testTag("api_filter_$item")
                    )
                }
            }

            // MAIN LISTING CONTAINER WITH ANIMATION EXPRESSED
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (isFetching) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isTamil) "தரவுகள் சேகரிக்கப்படுகின்றன..." else "Connecting to Tamil Nadu telemetry aggregators...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (apiPrices.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (isTamil) "தரவுகள் எதுவும் இல்லை. ஏபிஐ பொத்தானை அழுத்தவும்." else "No live pricing data cached. Press the Query API button above.",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val filteredApiList = if (dashboardFilter == "All") {
                        apiPrices
                    } else {
                        apiPrices.filter { it.cropNameEn.equals(dashboardFilter, ignoreCase = true) }
                    }

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredApiList) { cropPrice ->
                            ApiPriceRowCard(
                                cropPrice = cropPrice,
                                isTamil = isTamil,
                                isDark = isDark
                            )
                        }

                        // REST Console simulator output displaying JSON payload preview
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) Color(0xFF1E1E1E) else Color(0xFFF5F5F5)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 24.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isTamil) "ஏபிஐ கன்சோல் வெளியீடு (JSON Payload)" else "API Live Console (JSON Payload)",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (isDark) Color(0xFF00FF00) else Color(0xFF1B8A43)
                                        )
                                        Text(
                                            text = "HTTP/1.1 200 OK",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFF00C853)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = """
                                            {
                                              "status": 200,
                                              "count": ${filteredApiList.size},
                                              "latency": "${latency ?: 1200}ms",
                                              "server_time": "$serverTime",
                                              "results": [
                                                ${filteredApiList.take(2).joinToString(",\n    ") { 
                                                    """{"crop": "${it.cropNameEn}", "district": "${it.districtEn}", "price": ${it.pricePerKg}, "trend": "${it.trend}"}""" 
                                                }}
                                                ${if (filteredApiList.size > 2) ",\n    ... [truncated ${filteredApiList.size - 2} items]" else ""}
                                              ]
                                            }
                                        """.trimIndent(),
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isDark) Color(0xFFE0E0E0) else Color(0xFF333333),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
fun ApiPriceRowCard(
    cropPrice: CropPrice,
    isTamil: Boolean,
    isDark: Boolean
) {
    val isUp = cropPrice.trend == "UP"
    val isDown = cropPrice.trend == "DOWN"
    val trendColor = if (isUp) Color(0xFF00C853) else if (isDown) Color(0xFFD50000) else Color(0xFFFFAB00)
    
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("api_price_card_${cropPrice.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isTamil) cropPrice.cropNameTa else cropPrice.cropNameEn,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Live API Feed",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isTamil) cropPrice.districtTa else cropPrice.districtEn,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${if (isTamil) "அதிகம்" else "High"}: ₹${cropPrice.highPrice.toInt()} • ${if (isTamil) "குறைவு" else "Low"}: ₹${cropPrice.lowPrice.toInt()}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "₹${cropPrice.pricePerKg}/Kg",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isUp) Icons.Default.TrendingUp else if (isDown) Icons.Default.TrendingDown else Icons.Default.TrendingFlat,
                        contentDescription = null,
                        tint = trendColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${if (isUp) "+" else ""}${cropPrice.changePercent}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = trendColor
                    )
                }
            }
        }
    }
}
