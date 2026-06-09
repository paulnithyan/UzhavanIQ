package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.UzhavanViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: UzhavanViewModel,
    onComplete: () -> Unit
) {
    val username by viewModel.usernameInput.collectAsState()
    val userPhone by viewModel.userPhoneInput.collectAsState()
    val userDistrict by viewModel.userDistrictInput.collectAsState()
    val userRole by viewModel.userRoleInput.collectAsState()
    val selectedCrops by viewModel.selectedOnboardingCrops.collectAsState()
    val farmSize by viewModel.farmSizeInput.collectAsState()
    val preferredLang by viewModel.preferredOnboardingLang.collectAsState()

    val isTamil = preferredLang == "Tamil"

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (androidx.compose.foundation.isSystemInDarkTheme()) {
                    com.example.ui.theme.AgriGradientDark
                } else {
                    com.example.ui.theme.AgriGradientLight
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Logo & Title
            Icon(
                imageVector = Icons.Filled.Grass,
                contentDescription = "Uzhavan Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "உழவன் IQ",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Text(
                text = "UZHAVAN IQ",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Language Selector Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "மொழி / Language" else "Language / மொழி",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row {
                        FilterChip(
                            selected = isTamil,
                            onClick = { viewModel.preferredOnboardingLang.value = "Tamil" },
                            label = { Text("தமிழ்") },
                            leadingIcon = {
                                if (isTamil) Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(
                            selected = !isTamil,
                            onClick = { viewModel.preferredOnboardingLang.value = "English" },
                            label = { Text("English") },
                            leadingIcon = {
                                if (!isTamil) Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Onboarding Form Header
            Text(
                text = if (isTamil) "விவரங்களை பதிவு செய்யவும்" else "Register Your Details",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Inputs
            OutlinedTextField(
                value = username,
                onValueChange = { viewModel.usernameInput.value = it },
                label = { Text(if (isTamil) "பெயர்" else "Your Name") },
                placeholder = { Text(if (isTamil) "உங்களது பெயரை உள்ளிடவும்" else "Enter your name") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = userPhone,
                onValueChange = { viewModel.userPhoneInput.value = it },
                label = { Text(if (isTamil) "கைபேசி எண் (OTP)" else "Mobile Number (OTP)") },
                placeholder = { Text("+91 XXXXX XXXXX") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phone_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // District Dropdown setup
            val districts = listOf("Theni", "Coimbatore", "Nilgiris", "Trichy", "Salem", "Dindigul", "Erode", "Thanjavur")
            var expandedDistrict by remember { mutableStateOf(false) }

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = userDistrict,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isTamil) "மாவட்டம்" else "District") },
                    leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                    trailingIcon = { 
                        IconButton(onClick = { expandedDistrict = !expandedDistrict }) {
                            Icon(
                                imageVector = if (expandedDistrict) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                                contentDescription = "Toggle Dropdown"
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedDistrict = !expandedDistrict },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                DropdownMenu(
                    expanded = expandedDistrict,
                    onDismissRequest = { expandedDistrict = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    districts.forEach { district ->
                        DropdownMenuItem(
                            text = { Text(district) },
                            onClick = {
                                viewModel.userDistrictInput.value = district
                                expandedDistrict = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Role selection
            Text(
                text = if (isTamil) "உங்களது பங்கு" else "Your Role",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val roles = listOf("Farmer", "Trader", "Exporter", "Transporter")
            val roleTranslations = mapOf(
                "Farmer" to "விவசாயி (Farmer)",
                "Trader" to "வியாபாரி (Trader)",
                "Exporter" to "ஏற்றுமதியாளர் (Exporter)",
                "Transporter" to "போக்குவரத்து (Transporter)"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roles.take(2).forEach { role ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clickable { viewModel.userRoleInput.value = role },
                        shape = RoundedCornerShape(12.dp),
                        border = if (userRole == role) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        colors = CardDefaults.cardColors(
                            containerColor = if (userRole == role) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isTamil) roleTranslations[role] ?: role else role,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = if (userRole == role) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roles.drop(2).forEach { role ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clickable { viewModel.userRoleInput.value = role },
                        shape = RoundedCornerShape(12.dp),
                        border = if (userRole == role) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                        colors = CardDefaults.cardColors(
                            containerColor = if (userRole == role) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isTamil) roleTranslations[role] ?: role else role,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = if (userRole == role) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Farm size for Farmers
            AnimatedVisibility(
                visible = userRole == "Farmer",
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    OutlinedTextField(
                        value = farmSize,
                        onValueChange = { viewModel.farmSizeInput.value = it },
                        label = { Text(if (isTamil) "விவசாய நிலத்தின் அளவு (ஏக்கர்)" else "Farm Size (in Acres)") },
                        leadingIcon = { Icon(Icons.Filled.Landscape, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Crops selection
            Text(
                text = if (isTamil) "கையாளும் பயிர்கள் (பலவற்றை தேர்வு செய்யலாம்)" else "Interests / Crops Handled",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val availableCrops = listOf(
                "Cardamom" to "ஏலக்காய் (Spice)",
                "Pepper" to "மிளகு (Spice)",
                "Coconut" to "தேங்காய் (Oilseed)",
                "Banana" to "வாழை (Fruit)"
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableCrops.forEach { (cropEn, cropTa) ->
                    val isSelected = selectedCrops.contains(cropEn)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            )
                            .clickable { viewModel.toggleOnboardingCrop(cropEn) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (cropEn) {
                                    "Cardamom" -> Icons.Filled.Spa
                                    "Pepper" -> Icons.Filled.ScatterPlot
                                    "Coconut" -> Icons.Filled.Cloud
                                    else -> Icons.Filled.Eco
                                },
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (isTamil) cropTa else cropEn,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { viewModel.toggleOnboardingCrop(cropEn) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(35.dp))

            // Register Button
            Button(
                onClick = {
                    viewModel.registerUser()
                    onComplete()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("submit_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTamil) "உள்நுழைக" else "Get Started / Log In",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Filled.ArrowForward, contentDescription = null)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
