package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MarketAlert
import com.example.ui.viewmodel.UzhavanViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotificationsScreen(
    viewModel: UzhavanViewModel
) {
    val alerts by viewModel.allAlerts.collectAsState()
    val user by viewModel.userState.collectAsState()
    val isTamil = user?.preferredLanguage == "Tamil"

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
                        text = if (isTamil) "சந்தை அறிவிப்புகள்" else "Market Alerts & Warnings",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = if (isTamil) "விலை மாற்றம் மற்றும் வானிலை எச்சரிக்கைகள்" else "Today's weather advisories and AI pricing indicators",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
            }
        }
    ) { innerPadding ->
        if (alerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsNone,
                        contentDescription = "Empty Alerts icon",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isTamil) "அறிவிப்புகள் எதுவும் இல்லை." else "Your inbox is clear of alerts.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
            ) {
                items(alerts) { alert ->
                    AlertRowCard(
                        alert = alert,
                        isTamil = isTamil,
                        onMarkRead = { viewModel.markAlertAsSaved(alert.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun AlertRowCard(
    alert: MarketAlert,
    isTamil: Boolean,
    onMarkRead: () -> Unit
) {
    val alertColor = when (alert.type) {
        "WEATHER_ALERT" -> Color(0xFFC62828) // Strong warning red
        "AI_ALERT" -> Color(0xFF1E5D30)     // Premium dark crop green
        else -> Color(0xFFFBC02D)            // Yellow for price indices
    }

    val alertBg = when (alert.type) {
        "WEATHER_ALERT" -> Color(0xFFFFEBEE)
        "AI_ALERT" -> Color(0xFFE8F5E9)
        else -> Color(0xFFFFFDE7)
    }

    val alertIcon = when (alert.type) {
        "WEATHER_ALERT" -> Icons.Filled.Thunderstorm
        "AI_ALERT" -> Icons.Filled.AutoAwesome
        else -> Icons.Filled.TrendingUp
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (alert.isRead) MaterialTheme.colorScheme.surface else alertBg
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (alert.isRead) 1.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("alert_row_card_${alert.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = alertIcon,
                contentDescription = alert.type,
                tint = if (alert.isRead) MaterialTheme.colorScheme.outline else alertColor,
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        color = (if (alert.isRead) MaterialTheme.colorScheme.surfaceVariant else alertColor).copy(alpha = 0.12f),
                        shape = CircleShape
                    )
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) alert.titleTa else alert.titleEn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (alert.isRead) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                    )

                    // Human relatable dates conversion
                    val timeString = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(alert.timestamp))
                    Text(
                        text = timeString,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (isTamil) alert.descriptionTa else alert.descriptionEn,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = if (alert.isRead) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!alert.isRead) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isTamil) "கண்டேன் / Mark Read" else "Acknowledge Alert",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = alertColor,
                        modifier = Modifier
                            .clickable { onMarkRead() }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
