package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Buyer
import com.example.ui.viewmodel.UzhavanViewModel

@Composable
fun BuyerScreen(
    viewModel: UzhavanViewModel
) {
    val buyers by viewModel.filteredBuyers.collectAsState()
    val searchQuery by viewModel.buyerSearchQuery.collectAsState()
    val user by viewModel.userState.collectAsState()
    val isTamil = user?.preferredLanguage == "Tamil"

    val context = LocalContext.current

    // Trigger phone dial Intent
    fun launchPhoneDial(phone: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "தொலைபேசி அழைப்பைத் துவங்க முடியவில்லை.", Toast.LENGTH_SHORT).show()
        }
    }

    // Trigger WhatsApp deep link with template message
    fun launchWhatsApp(phone: String, buyerCompany: String) {
        try {
            val welcomeMsg = if (isTamil) {
                "வணக்கம் $buyerCompany, நான் உழவன் IQ (Uzhavan IQ) செயலி மூலம் தொடர்பு கொள்கிறேன். என்னிடம் தரமான பயிர் விளைச்சல் விற்பனைக்கு உள்ளது."
            } else {
                "Hello $buyerCompany, I am contacting you via Uzhavan IQ app. I have high-quality agricultural crops ready for selling."
            }
            val formattedMsg = Uri.encode(welcomeMsg)
            // Clean phone number from non digit chars
            val cleanPhone = phone.replace("+", "").replace(" ", "")
            val wpUrl = "https://api.whatsapp.com/send?phone=$cleanPhone&text=$formattedMsg"
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(wpUrl)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback web WhatsApp if app is not installed
            Toast.makeText(context, "வாட்ஸ்அப் செயலியைத் திறக்க முடியவில்லை.", Toast.LENGTH_SHORT).show()
        }
    }

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val bgGradient = if (isDark) com.example.ui.theme.AgriGradientDark else com.example.ui.theme.AgriGradientLight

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
                        .padding(16.dp)
                ) {
                    Text(
                        text = if (isTamil) "வியாபாரிகள் இணைப்பு" else "Buyer Connect",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = if (isTamil) "முன்னணி ஏற்றுமதியாளர்கள் மற்றும் மொத்த வியாபாரிகள் விவரம்" else "Direct communication channels with licensed exporters",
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
                .background(bgGradient)
        ) {
            // Search Input Block
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.buyerSearchQuery.value = it },
                placeholder = { Text(if (isTamil) "பயிர், பெயர் அல்லது மாவட்டம் மூலம் தேடுக..." else "Search crop, company, or district...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Icon") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("buyer_search_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.buyerSearchQuery.value = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search query")
                        }
                    }
                }
            )

            // Buyer Directory Lists
            if (buyers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.PersonSearch,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(52.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isTamil) "வியாபாரிகள் யாரும் கண்டறியப்படவில்லை." else "No buyers match this search.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(buyers) { buyer ->
                        BuyerCardItem(
                            buyer = buyer,
                            isTamil = isTamil,
                            onDial = { launchPhoneDial(buyer.phone) },
                            onWhatsApp = { launchWhatsApp(buyer.phone, buyer.companyEn) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BuyerCardItem(
    buyer: Buyer,
    isTamil: Boolean,
    onDial: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0x1F2E7D32) else Color(0xCCFFFFFF)
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isDark) Color(0x1A52C478) else Color(0x221B8A43)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Company Name & Exporter Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = if (buyer.isExporter) Icons.Filled.Business else Icons.Filled.Storefront,
                        contentDescription = "Merchant Type",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                shape = CircleShape
                            )
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isTamil) buyer.companyTa else buyer.companyEn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isTamil) buyer.nameTa else buyer.nameEn,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (buyer.isExporter) {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isTamil) "ஏற்றுமதியாளர்" else "Exporter Office",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Body specifications: Fields detailing target crops and amounts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isTamil) "தேவைப்படும் பொருட்கள்" else "Target Spices Needed :",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = if (isTamil) buyer.cropsRequiredTa else buyer.cropsRequiredEn,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isTamil) "அளவு தேவை" else "Volume Needed :",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = buyer.quantityNeeded,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Location district scope row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "District Range",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${if (isTamil) buyer.districtTa else buyer.districtEn} (${buyer.districtScope})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            // Action Communication Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Phone Call button
                Button(
                    onClick = onDial,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isTamil) "அழைக்க" else "Call Trader", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // WhatsApp message trigger button
                if (buyer.whatsAppEnabled) {
                    Button(
                        onClick = onWhatsApp,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF25D366), // WhatsApp brand green
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = if (isTamil) "வாட்ஸ்அப்" else "WhatsApp Direct", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
