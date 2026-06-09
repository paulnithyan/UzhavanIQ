package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VoiceQuery
import com.example.ui.viewmodel.UzhavanViewModel
import kotlinx.coroutines.launch

@Composable
fun AssistantScreen(
    viewModel: UzhavanViewModel
) {
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isRecording by viewModel.isRecording.collectAsState()
    val isThinking by viewModel.isThinking.collectAsState()
    val user by viewModel.userState.collectAsState()
    val lastResponse by viewModel.lastVoiceResponseText.collectAsState()

    val isTamil = user?.preferredLanguage == "Tamil"
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var textInput by remember { mutableStateOf("") }
    var currentlyPlayingAlertId by remember { mutableStateOf<Long?>(null) }

    // Scroll to latest chat entry automatically
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    // Suggestions list (User-requested example phrases)
    val suggestions = listOf(
        "இன்று ஏலக்காய் விலை என்ன?" to "Cardamom Price",
        "மிளகு எங்கு நல்ல விலை?" to "Pepper Hub",
        "இன்று எந்த சந்தையில் தேவை அதிகம்?" to "High Demand",
        "export quality என்ன?" to "Export Quality"
    )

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isTamil) "தமிழ் AI குரல் உதவி" else "Tamil AI Voice Assistant",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = if (isTamil) "கேளுங்கள் - AI உடனுக்குடன் பதில் அளிக்கும்" else "Ask anything using direct Tamil speech input",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.clearChat() },
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(imageVector = Icons.Filled.DeleteSweep, contentDescription = "Clear Chat History")
                        }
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
            // Conversational Scroll Body
            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Buffer space at bottom (since reverseLayout is true, this is top of code, bottom of physical scroll area)
                item { Spacer(modifier = Modifier.height(10.dp)) }

                if (isThinking) {
                    item {
                        Card(
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                            ),
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isTamil) "சிந்திக்கிறது..." else "Thinking...",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                if (chatHistory.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isTamil) "AI குரலிடம் கேளுங்கள்" else "Start the AI Conversation",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isTamil) "ஏலக்காய், மிளகு, தேங்காய் தேவைகளை அறிய கீழே உள்ள எளிய கேள்விகளை சொடுக்கவும்." 
                                           else "Click suggestion cards or hold the mic to ask custom pricing inquiries.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(chatHistory) { conversationItem ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // User Question Card (Sent)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Card(
                                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.Transparent
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.82f)
                                        .background(
                                            brush = com.example.ui.theme.GlowGreenGradient,
                                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp)
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isTamil) "நீங்கள்" else "You",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = conversationItem.query,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // AI Assistant reply (Glassmorphic)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isDark) Color(0x331B8A43) else Color(0xCCFFFFFF)
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 1.dp,
                                        color = if (isDark) Color(0x1F52C478) else Color(0x221B8A43)
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.fillMaxWidth(0.85f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.AutoAwesome,
                                                    contentDescription = "AI response",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Uzhavan IQ AI",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            // TEXT TO SPEECH (TTS) Simulators with visual audio play buttons
                                            val isPlaying = currentlyPlayingAlertId == conversationItem.id
                                            IconButton(
                                                onClick = {
                                                    currentlyPlayingAlertId = if (isPlaying) null else conversationItem.id
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlaying) Icons.Filled.Notifications else Icons.Filled.PlayArrow,
                                                    tint = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.size(18.dp),
                                                    contentDescription = "Speak option"
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = conversationItem.reply,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        // TTS audio player simulation track
                                        AnimatedVisibility(visible = currentlyPlayingAlertId == conversationItem.id) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 8.dp)
                                                    .background(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isTamil) "குரல் ஒலிபரப்பப்படுகிறது..." else "Playing Tamil TTS voice...",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Suggestions horizontal tags
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(suggestions) { (suggestionTitle, tag) ->
                        Card(
                            onClick = { viewModel.askAssistant(suggestionTitle, isTamil) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0x1F1B8A43) else Color(0x0F1B8A43)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = if (isDark) Color(0x2652C478) else Color(0x331B8A43)
                            ),
                            modifier = Modifier.widthIn(max = 200.dp)
                        ) {
                            Text(
                                text = suggestionTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // BOTTOM CONTROL WAVEFORM AND INPUT AREA
            Card(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // LIVE MICROPHONE WAVEFORM PULSES ANIMATION (Active when recording)
                    AnimatedVisibility(
                        visible = isRecording,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = if (isTamil) "பேசுங்கள்... கவனித்துக் கொண்டிருக்கிறோம்" else "Listening... Speak in Tamil",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Canvas multi bar waveform animator
                            val infiniteTransition = rememberInfiniteTransition(label = "waveform")
                            val pulseW1 by infiniteTransition.animateFloat(
                                initialValue = 15f, targetValue = 45f,
                                animationSpec = infiniteRepeatable(tween(400, easing = LinearEasing), RepeatMode.Reverse), label = "w1"
                            )
                            val pulseW2 by infiniteTransition.animateFloat(
                                initialValue = 10f, targetValue = 60f,
                                animationSpec = infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse), label = "w2"
                            )
                            val pulseW3 by infiniteTransition.animateFloat(
                                initialValue = 25f, targetValue = 75f,
                                animationSpec = infiniteRepeatable(tween(350, easing = LinearEasing), RepeatMode.Reverse), label = "w3"
                            )
                            val pulseW4 by infiniteTransition.animateFloat(
                                initialValue = 10f, targetValue = 50f,
                                animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse), label = "w4"
                            )

                            Canvas(
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(60.dp)
                            ) {
                                val barWidth = 14f
                                val spacing = 20f
                                val midY = size.height / 2

                                // Soundwave left-to-right bar draw (Tech-Green glow)
                                val glowWaveColor = if (isDark) Color(0xFF52C478) else Color(0xFF1B8A43)
                                listOf(pulseW1, pulseW2, pulseW3, pulseW4, pulseW2, pulseW1).forEachIndexed { i, heightValue ->
                                    val startX = (i * (barWidth + spacing)) + barWidth
                                    drawRoundRect(
                                        color = glowWaveColor,
                                        topLeft = Offset(startX, midY - heightValue / 2),
                                        size = Size(barWidth, heightValue),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                        }
                    }

                    // Lower Input Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Text Entry field for keypad users
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text(if (isTamil) "தமிழ் குரல்வழியாக கேட்கவும்..." else "Type inside Tamil / English...") },
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("assistant_text_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            maxLines = 2,
                            trailingIcon = {
                                if (textInput.isNotEmpty()) {
                                    IconButton(onClick = { textInput = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear Input")
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        // Unified Voice Recording Button & Send
                        if (textInput.isNotBlank()) {
                            // Run traditional text query send button
                            FloatingActionButton(
                                onClick = {
                                    viewModel.askAssistant(textInput, isTamil)
                                    textInput = ""
                                },
                                shape = CircleShape,
                                containerColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("send_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Send,
                                    contentDescription = "Send Message",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        } else {
                            // Holding or Clicking acts as simulated STT listener
                            FloatingActionButton(
                                onClick = {
                                    if (isRecording) {
                                        viewModel.isRecording.value = false
                                    } else {
                                        // Send standard cardamom simulation Voice Trigger
                                        viewModel.sendVoiceInputSimulation("Cardamom")
                                    }
                                },
                                shape = CircleShape,
                                containerColor = if (isRecording) Color.Red else MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("mic_button")
                            ) {
                                Icon(
                                    imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                                    contentDescription = "Simulated Tamil microphone",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
