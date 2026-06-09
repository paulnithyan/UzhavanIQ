package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.UzhavanViewModel

@Composable
fun ProfileScreen(
    viewModel: UzhavanViewModel,
    onLogout: () -> Unit
) {
    val user by viewModel.userState.collectAsState()
    val isTamil = user?.preferredLanguage == "Tamil"
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Admin Simulation form states
    var adminModeActive by remember { mutableStateOf(false) }
    var adminAlertTitleEn by remember { mutableStateOf("Low Cardamom supply expected") }
    var adminAlertTitleTa by remember { mutableStateOf("ஏலக்காய் வரத்து வீழ்ச்சி") }
    var adminAlertDescEn by remember { mutableStateOf("AI notices cardamom stock drying in Munnar. Best sell window starts now.") }
    var adminAlertDescTa by remember { mutableStateOf("மூணாறு சந்தையில் ஏலக்காய் வரத்து குறைவதால், நல்ல விலைக்கு விற்கலாம்.") }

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
                        text = if (isTamil) "எனது சுயவிவரம்" else "User Profile",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = if (isTamil) "விவரங்கள் மற்றும் நிர்வாகி பகுதி அணுக்கம்" else "Manage accounts, farm metrics, and admin databases",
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
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Card Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBox,
                            contentDescription = "Avatar",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = user?.name ?: "விவசாயி (Farmer)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "${user?.role ?: "Farmer"} | ${user?.district ?: "Theni"}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // User Specifications list
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isTamil) "சுயவிவர தகவல்கள்" else "Account Properties",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column {
                        ProfileInfoRowItem(
                            icon = Icons.Filled.Phone,
                            label = if (isTamil) "கைபேசி எண்" else "Mobile Number",
                            value = user?.phone ?: "+91 9443210987"
                        )
                        Divider()
                        ProfileInfoRowItem(
                            icon = Icons.Filled.LocationOn,
                            label = if (isTamil) "பதிவு செய்யப்பட்ட மாவட்டம்" else "Selected District",
                            value = user?.district ?: "Theni"
                        )
                        Divider()
                        ProfileInfoRowItem(
                            icon = Icons.Filled.Grass,
                            label = if (isTamil) "வியாபாரப் பயிர்கள்" else "Target Crops",
                            value = user?.cropTypes ?: "Cardamom, Coconut"
                        )
                        if (user?.role == "Farmer") {
                            Divider()
                            ProfileInfoRowItem(
                                icon = Icons.Filled.Landscape,
                                label = if (isTamil) "விவசாய நில அளவு" else "Farm Size",
                                value = "${user?.farmSize ?: "2.5"} Acres"
                            )
                        }
                        Divider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = if (isTamil) "விருப்ப மொழி" else "Preferred Language",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = if (isTamil) "தமிழ்" else "English",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Interactive switcher buttons
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.setLanguage("Tamil") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isTamil) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (isTamil) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("prof_lang_ta_btn")
                                ) {
                                    Text("தமிழ்", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { viewModel.setLanguage("English") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (!isTamil) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (!isTamil) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .height(32.dp)
                                        .testTag("prof_lang_en_btn")
                                ) {
                                    Text("English", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // ADMIN CONTROL SUPPORT DATABASE PREPARATION CARD (Fulfills exact User-request)
            Column(modifier = Modifier.fillMaxWidth()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { adminModeActive = !adminModeActive },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Admin Support Icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isTamil) "நிர்வாகி கட்டுப்பாட்டு அறை" else "Admin Console & DB support",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Icon(
                                imageVector = if (adminModeActive) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        AnimatedVisibility(visible = adminModeActive) {
                            Column(modifier = Modifier.padding(top = 16.dp)) {
                                Text(
                                    text = if (isTamil) {
                                        "இதன் மூலம் புதிய சந்தை விலை மற்றும் வானிலை எச்சரிக்கைகளை நேரடியாக உள்ளூர் சாதனத்தில் ஏற்றலாம் (Firestore database simulator). Proper Firestore schemas, rules, indexing specifications are detailed in the app's documentation."
                                    } else {
                                        "This module supports local Firestore data push simulations. Schemas and rules are configured in our technical models."
                                    },
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = adminAlertTitleEn,
                                    onValueChange = { adminAlertTitleEn = it },
                                    label = { Text("Alert Title En") },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = adminAlertTitleTa,
                                    onValueChange = { adminAlertTitleTa = it },
                                    label = { Text("அறிவிப்பு தலைப்பு (Tamil)") },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = adminAlertDescTa,
                                    onValueChange = { adminAlertDescTa = it },
                                    label = { Text("அறிவிப்பு விளக்கம் (Tamil)") },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        viewModel.addCustomAlert(
                                            type = "AI_ALERT",
                                            titleEn = adminAlertTitleEn,
                                            titleTa = adminAlertTitleTa,
                                            descEn = adminAlertDescEn,
                                            descTa = adminAlertDescTa
                                        )
                                        Toast.makeText(context, "புதிய AI அறிவிப்பு வெற்றிகரமாக ஒளிபரப்பப்பட்டது!", Toast.LENGTH_SHORT).show()
                                        adminAlertTitleTa = ""
                                        adminAlertDescTa = ""
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(imageVector = Icons.Filled.Campaign, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isTamil) "அறிவிப்பை ஒளிபரப்பு" else "Broadcast AI Warning",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Log Out Button Action
            Button(
                onClick = {
                    viewModel.logout()
                    onLogout()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isTamil) "சுயவிவரத்தை அழித்து விலகுக" else "Delete Cache & Log Out",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun ProfileInfoRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
