package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.FileExporter
import com.example.data.VoiceCharacter
import com.example.data.VoiceData
import com.example.data.database.TtsHistoryItem
import com.example.ui.viewmodel.VoxViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: VoxViewModel,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val apiKey by viewModel.apiKey.collectAsState()
    
    // UI state controllers
    var currentTab by remember { mutableStateOf(0) } // 0 = Créer, 1 = Historique
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showVoicePickerDialog by remember { mutableStateOf(false) }

    // Double Back Press handler
    var backPressTime by remember { mutableStateOf(0L) }
    BackHandler {
        val now = System.currentTimeMillis()
        if (now - backPressTime < 2000) {
            onExitApp()
        } else {
            backPressTime = now
            Toast.makeText(context, "Appuyez à nouveau pour quitter", Toast.LENGTH_SHORT).show()
        }
    }

    // Dynamic Gradient Background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1E0E32), // Deep Violet
                        Color(0xFF0F172A), // Dark Slate
                        Color(0xFF0D0A21)  // Almost Black
                    )
                )
            )
    ) {
        // Overlay a soft decorative glowing pink/blue circle
        Box(
            modifier = Modifier
                .offset(x = (-100).dp, y = (-50).dp)
                .size(300.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFEC4899).copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = 100.dp)
                .size(350.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF3B82F6).copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            containerColor = Color.Transparent,
            topBar = {
                VoxTopBar(
                    onSettingsClick = { showSettingsDialog = true },
                    apiKeySet = apiKey.isNotEmpty()
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (apiKey.isEmpty()) {
                    // Lock screen / onboarding to paste API Key
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ApiKeyPromptScreen(
                            onSaveKey = { key ->
                                viewModel.updateApiKey(key)
                                Toast.makeText(context, "Clé API Gemini configurée !", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                } else {
                    // Full Application UI
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Animated Segmented Controls (Créer vs Historique)
                        GlassTabs(
                            selectedTab = currentTab,
                            onTabSelected = { currentTab = it }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(modifier = Modifier.weight(1f)) {
                            if (currentTab == 0) {
                                // Generation Screen
                                VoiceCreatorTab(
                                    viewModel = viewModel,
                                    onSelectVoiceClick = { showVoicePickerDialog = true }
                                )
                            } else {
                                // History Screen
                                LibraryTab(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }

        // Settings Dialog (Modifying / deleting API Key)
        if (showSettingsDialog) {
            SettingsDialog(
                currentKey = apiKey,
                onDismiss = { showSettingsDialog = false },
                onSave = { newKey ->
                    viewModel.updateApiKey(newKey)
                    showSettingsDialog = false
                    Toast.makeText(context, "Clé API mise à jour !", Toast.LENGTH_SHORT).show()
                },
                onDelete = {
                    viewModel.clearApiKey()
                    showSettingsDialog = false
                    Toast.makeText(context, "Clé API supprimée.", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Voice Picker Dialog
        if (showVoicePickerDialog) {
            val selectedVoiceName by viewModel.selectedVoiceName.collectAsState()
            VoicePickerDialog(
                currentSelected = selectedVoiceName,
                onDismiss = { showVoicePickerDialog = false },
                onSelect = { voice ->
                    viewModel.updateSelectedVoice(voice.name)
                    showVoicePickerDialog = false
                }
            )
        }
    }
}

// TOP APP BAR
@Composable
fun VoxTopBar(
    onSettingsClick: () -> Unit,
    apiKeySet: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Vox Gemini logo",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Vox Gemini",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "TTS hyper-réaliste",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        // Action Settings Icon with custom glow border
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(
                    BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    RoundedCornerShape(12.dp)
                )
                .clickable { onSettingsClick() }
                .testTag("settings_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Paramètres",
                tint = if (apiKeySet) Color.White else Color(0xFFFBBF24), // Yellow indicator if not set
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// SEGMENTED GLASS TABS
@Composable
fun GlassTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(
                BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                RoundedCornerShape(16.dp)
            )
            .padding(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Tab 1: Créer
            val weight1 by animateFloatAsState(targetValue = if (selectedTab == 0) 1.1f else 1.0f)
            Box(
                modifier = Modifier
                    .weight(weight1)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (selectedTab == 0) {
                            Modifier.background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF8B5CF6).copy(alpha = 0.4f),
                                        Color(0xFFEC4899).copy(alpha = 0.4f)
                                    )
                                )
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onTabSelected(0) }
                    .testTag("tab_create"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = if (selectedTab == 0) Color.White else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Création Vocale",
                        color = if (selectedTab == 0) Color.White else Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Tab 2: Historique
            val weight2 by animateFloatAsState(targetValue = if (selectedTab == 1) 1.1f else 1.0f)
            Box(
                modifier = Modifier
                    .weight(weight2)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (selectedTab == 1) {
                            Modifier.background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF8B5CF6).copy(alpha = 0.4f),
                                        Color(0xFFEC4899).copy(alpha = 0.4f)
                                    )
                                )
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onTabSelected(1) }
                    .testTag("tab_history"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = if (selectedTab == 1) Color.White else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bibliothèque",
                        color = if (selectedTab == 1) Color.White else Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// GLASS CARD COMPONENT
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderAlpha: Float = 0.15f,
    bgAlpha: Float = 0.08f,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = bgAlpha)
        ),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = borderAlpha + 0.1f),
                    Color.White.copy(alpha = borderAlpha - 0.05f)
                )
            )
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            content()
        }
    }
}

// -------------------------------------------------------------
// CREATOR SCREEN
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceCreatorTab(
    viewModel: VoxViewModel,
    onSelectVoiceClick: () -> Unit
) {
    val textInput by viewModel.textInput.collectAsState()
    val selectedVoiceName by viewModel.selectedVoiceName.collectAsState()
    val pitch by viewModel.pitch.collectAsState()
    val speed by viewModel.speed.collectAsState()
    val stylePrompt by viewModel.stylePrompt.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val generationError by viewModel.generationError.collectAsState()

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Resolve current selected voice metadata
    val currentVoice = remember(selectedVoiceName) {
        VoiceData.voices.find { it.name == selectedVoiceName } ?: VoiceData.voices[0]
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Step 1: Text entry with character limit and insertion tags
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saisie du Texte",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${textInput.length}/5000",
                    color = if (textInput.length > 4500) Color(0xFFEF4444) else Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Light
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Text Area Input with frosted border
            OutlinedTextField(
                value = textInput,
                onValueChange = { if (it.length <= 5000) viewModel.updateTextInput(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .testTag("speech_text_input"),
                placeholder = {
                    Text(
                        "Tapez ou collez votre texte ici...",
                        color = Color.White.copy(alpha = 0.35f),
                        fontSize = 14.sp
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 14.sp),
                maxLines = 8,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFEC4899).copy(alpha = 0.5f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color.Black.copy(alpha = 0.15f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Audio Expression Tag chips: French terms requested in spec
            Text(
                text = "Tags expressifs (cliquez pour insérer) :",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("[rire]", "[chuchotement]", "[pause]").forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
                            .clickable {
                                // Simple tag insertion
                                viewModel.updateTextInput(textInput + " " + tag + " ")
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("tag_chip_${tag.replace("[", "").replace("]", "")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tag,
                            color = Color(0xFFF472B6), // Light Pink accent
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Step 2: Voice Customization details
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Personnalisation de la Voix",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Selection Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), RoundedCornerShape(16.dp))
                    .clickable { onSelectVoiceClick() }
                    .padding(14.dp)
                    .testTag("select_voice_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(currentVoice.genderColorHex))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Personnage : ${currentVoice.name}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "(${currentVoice.gender})",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Changer",
                        color = Color(0xFF8B5CF6),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF8B5CF6),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Quick description preview of character
            Text(
                text = currentVoice.description,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(14.dp))

            // Sliders for Pitch and Speed
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hauteur Tonale (Pitch) : ${String.format("%.1fx", pitch)}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                if (pitch != 1.0f) {
                    Text(
                        text = "Réinitialiser",
                        color = Color(0xFF8B5CF6),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.updatePitch(1.0f) }
                    )
                }
            }
            Slider(
                value = pitch,
                onValueChange = { viewModel.updatePitch(it) },
                valueRange = 0.5f..2.0f,
                modifier = Modifier.testTag("pitch_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFEC4899),
                    activeTrackColor = Color(0xFF8B5CF6),
                    inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vitesse (Speed) : ${String.format("%.1fx", speed)}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                if (speed != 1.0f) {
                    Text(
                        text = "Réinitialiser",
                        color = Color(0xFF8B5CF6),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { viewModel.updateSpeed(1.0f) }
                    )
                }
            }
            Slider(
                value = speed,
                onValueChange = { viewModel.updateSpeed(it) },
                valueRange = 0.5f..2.0f,
                modifier = Modifier.testTag("speed_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFEC4899),
                    activeTrackColor = Color(0xFF8B5CF6),
                    inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(12.dp))

            // Step 2.4: Stylistic prompt parameter (Text prompt describing style)
            Text(
                text = "Prompt de style (Optionnel)",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = stylePrompt,
                onValueChange = { viewModel.updateStylePrompt(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("style_prompt_input"),
                placeholder = {
                    Text(
                        "Ex: Douce et posée, narratrice de livre audio...",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 13.sp
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 13.sp),
                maxLines = 1,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF8B5CF6).copy(alpha = 0.4f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                    focusedContainerColor = Color.Black.copy(alpha = 0.15f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Error message panel
        if (generationError != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF7F1D1D).copy(alpha = 0.4f))
                    .border(BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = 0.3f)), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Erreur",
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Erreur de génération",
                            color = Color(0xFFF87171),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = generationError ?: "",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Light
                        )
                    }
                    IconButton(
                        onClick = { viewModel.clearGenerationError() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Effacer",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // STEP 3: GENERATE SPEECH TRIGGER BUTTON
        Button(
            onClick = {
                keyboardController?.hide()
                viewModel.generateSpeech()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("generate_button"),
            enabled = !isGenerating,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.White.copy(alpha = 0.04f)
            ),
            contentPadding = ButtonDefaults.ContentPadding,
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (isGenerating) {
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF8B5CF6).copy(alpha = 0.2f),
                                    Color(0xFFEC4899).copy(alpha = 0.2f)
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6))
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isGenerating) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Génération de l'audio en cours...",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Générer la voix hyper-réaliste",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// LIBRARY & HISTORY TAB
// -------------------------------------------------------------
@Composable
fun LibraryTab(viewModel: VoxViewModel) {
    val historyItems by viewModel.historyItems.collectAsState()
    val playingItemId by viewModel.playingItemId.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val playbackProgress by viewModel.playbackProgress.collectAsState()
    val currentPositionText by viewModel.currentPositionText.collectAsState()
    val totalDurationText by viewModel.totalDurationText.collectAsState()

    val context = LocalContext.current

    if (historyItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Aucun fichier généré",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Allez dans l'onglet 'Création Vocale' pour concevoir vos premiers audios hyper-réalistes.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historique (${historyItems.size} fichiers)",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Tout effacer",
                    color = Color(0xFFEF4444),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { viewModel.clearAllHistory() }
                        .testTag("clear_all_history")
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(historyItems, key = { it.id }) { item ->
                    val isCurrent = playingItemId == item.id
                    HistoryItemCard(
                        item = item,
                        isCurrent = isCurrent,
                        isPlaying = isPlaying && isCurrent,
                        playbackProgress = if (isCurrent) playbackProgress else 0f,
                        currentPositionText = if (isCurrent) currentPositionText else "00:00",
                        totalDurationText = if (isCurrent) totalDurationText else formatMs(item.durationMs),
                        onPlayPauseClick = { viewModel.togglePlayPause(item) },
                        onSeek = { viewModel.seekTo(it) },
                        onDownloadClick = {
                            val savedUri = FileExporter.exportToDownloads(
                                context = context,
                                sourceFilePath = item.filePath,
                                customName = "VoxGemini_${item.voiceName}_${item.id}.wav"
                            )
                            if (savedUri != null) {
                                Toast.makeText(context, "Fichier sauvegardé dans Downloads/VoxGemini !", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Erreur lors de la sauvegarde du fichier.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDeleteClick = { viewModel.deleteHistoryItem(item) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    item: TtsHistoryItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    playbackProgress: Float,
    currentPositionText: String,
    totalDurationText: String,
    onPlayPauseClick: () -> Unit,
    onSeek: (Float) -> Unit,
    onDownloadClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateText = remember(item.timestamp) {
        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
        sdf.format(Date(item.timestamp))
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_item_${item.id}"),
        bgAlpha = if (isCurrent) 0.12f else 0.06f,
        borderAlpha = if (isCurrent) 0.3f else 0.12f
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row: Voice + Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                Color(
                                    when (item.voiceGender) {
                                        "Féminine" -> 0xFFEC4899
                                        "Masculine" -> 0xFF3B82F6
                                        else -> 0xFF10B981
                                    }
                                )
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.voiceName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(${item.voiceGender})",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = dateText,
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Speech Text Preview
            Text(
                text = item.text,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tuning Settings metadata row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetadataBadge(label = "Pitch", value = "${item.pitch}x")
                MetadataBadge(label = "Vitesse", value = "${item.speed}x")
                MetadataBadge(label = "Durée", value = formatMs(item.durationMs))
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = Color.White.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(10.dp))

            // Playing & Controlling Widget Area
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play Pause Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrent) Color(0xFFEC4899) else Color.White.copy(alpha = 0.08f)
                        )
                        .clickable { onPlayPauseClick() }
                        .testTag("play_pause_button_${item.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Lire/Pause",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Custom Linear Slider or static line
                if (isCurrent) {
                    Column(modifier = Modifier.weight(1f)) {
                        Slider(
                            value = playbackProgress,
                            onValueChange = { onSeek(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .testTag("playback_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFEC4899),
                                activeTrackColor = Color(0xFFEC4899),
                                inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = currentPositionText,
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                            Text(
                                text = totalDurationText,
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                        }
                    }
                } else {
                    // Dormant track visualization
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(Color.White.copy(alpha = 0.1f))
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Action download / delete triggers
                IconButton(
                    onClick = { onDownloadClick() },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("download_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Télécharger",
                        tint = Color(0xFF10B981), // Emerald
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = { onDeleteClick() },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_button_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer",
                        tint = Color(0xFFEF4444), // Red
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MetadataBadge(label: String, value: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$label: ",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Light
            )
            Text(
                text = value,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// -------------------------------------------------------------
// ONBOARDING & API KEY SCREEN
// -------------------------------------------------------------
@Composable
fun ApiKeyPromptScreen(
    onSaveKey: (String) -> Unit
) {
    var rawKeyInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 450.dp)
            .testTag("api_key_prompt_card")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFBBF24), Color(0xFFD97706))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Clé API Gemini Requise",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Pour générer une synthèse vocale de haute qualité, Vox Gemini utilise le modèle d'interactions tts de l'API Google Gemini.\n\nSaisissez votre clé API ci-dessous. Elle sera chiffrée de manière sécurisée directement sur votre appareil.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Light
            )

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = rawKeyInput,
                onValueChange = { rawKeyInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("api_key_input_field"),
                placeholder = {
                    Text(
                        "AIzaSy...",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 14.sp
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 14.sp),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { keyboardController?.hide() }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFEC4899),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                    focusedContainerColor = Color.Black.copy(alpha = 0.2f),
                    unfocusedContainerColor = Color.Black.copy(alpha = 0.08f)
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (rawKeyInput.trim().isNotEmpty()) {
                        keyboardController?.hide()
                        onSaveKey(rawKeyInput.trim())
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_api_key_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(12.dp),
                contentPadding = ButtonDefaults.ContentPadding,
                enabled = rawKeyInput.trim().isNotEmpty()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (rawKeyInput.trim().isEmpty()) {
                                Brush.linearGradient(colors = listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.1f)))
                            } else {
                                Brush.linearGradient(colors = listOf(Color(0xFFEC4899), Color(0xFF8B5CF6)))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Enregistrer la clé",
                        color = if (rawKeyInput.trim().isEmpty()) Color.White.copy(alpha = 0.4f) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// DIALOGS
// -------------------------------------------------------------

// SETTINGS DIALOG
@Composable
fun SettingsDialog(
    currentKey: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onDelete: () -> Unit
) {
    var keyInput by remember { mutableStateOf(currentKey) }
    var revealKey by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1E112D))
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(28.dp))
                .padding(22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Paramètres de la clé API",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fermer",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Votre clé d'authentification API Google Gemini :",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_api_key_input"),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 13.sp),
                    singleLine = true,
                    visualTransformation = if (revealKey) PasswordVisualTransformation() else PasswordVisualTransformation(), // Keep masked by default for security
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFEC4899),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedContainerColor = Color.Black.copy(alpha = 0.15f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Delete & Save Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDelete,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("delete_key_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7F1D1D).copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Supprimer", color = Color(0xFFF87171), fontSize = 13.sp)
                    }

                    Button(
                        onClick = { if (keyInput.trim().isNotEmpty()) onSave(keyInput.trim()) },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("save_key_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        shape = RoundedCornerShape(10.dp),
                        enabled = keyInput.trim().isNotEmpty()
                    ) {
                        Text("Enregistrer", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// VOICE PICKER DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoicePickerDialog(
    currentSelected: String,
    onDismiss: () -> Unit,
    onSelect: (VoiceCharacter) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedGenderFilter by remember { mutableStateOf("Tous") } // Tous, Féminine, Masculine, Neutre

    val filteredVoices = remember(searchQuery, selectedGenderFilter) {
        VoiceData.voices.filter { voice ->
            val matchesQuery = voice.name.contains(searchQuery, ignoreCase = true) ||
                    voice.description.contains(searchQuery, ignoreCase = true)
            val matchesGender = selectedGenderFilter == "Tous" || voice.gender == selectedGenderFilter
            matchesQuery && matchesGender
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1E112D))
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)), RoundedCornerShape(28.dp))
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sélectionner une Voix",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${filteredVoices.size} personnages disponibles",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fermer",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_search_input"),
                    placeholder = {
                        Text("Rechercher un personnage (ex: Kore)...", color = Color.White.copy(alpha = 0.3f), fontSize = 13.sp)
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontSize = 13.sp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF8B5CF6),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedContainerColor = Color.Black.copy(alpha = 0.15f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Gender Filters (Tous, Féminine, Masculine, Neutre)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Tous", "Féminine", "Masculine", "Neutre").forEach { filter ->
                        val isSelected = selectedGenderFilter == filter
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) Color(0xFF8B5CF6) else Color.White.copy(alpha = 0.05f)
                                )
                                .clickable { selectedGenderFilter = filter }
                                .padding(vertical = 8.dp)
                                .testTag("filter_gender_$filter"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter,
                                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color.White.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable List of Voice Characters
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredVoices) { voice ->
                        val isSelected = voice.name == currentSelected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) Color.White.copy(alpha = 0.08f) else Color.Transparent
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFFEC4899).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.04f)
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelect(voice) }
                                .padding(12.dp)
                                .testTag("voice_item_${voice.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular indicator with dot
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEC4899))
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = voice.name,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // Gender Tag Badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(voice.genderColorHex).copy(alpha = 0.15f))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = voice.gender,
                                            color = Color(voice.genderColorHex),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = voice.description,
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Utility formatting duration helper
private fun formatMs(ms: Long): String {
    val totalSecs = ms / 1000
    val mins = totalSecs / 60
    val secs = totalSecs % 60
    return String.format("%02d:%02d", mins, secs)
}
