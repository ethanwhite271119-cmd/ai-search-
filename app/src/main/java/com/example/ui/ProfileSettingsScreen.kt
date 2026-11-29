package com.example.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import com.example.AppThemeMode
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.AdvancedWakeWordMatcher
import com.example.AiVoiceGender
import com.example.AiVoiceStyle
import com.example.FriendMood
import com.example.FriendPersona
import com.example.GeminiAiModel
import com.example.JarvisAssistantManager
import com.example.SearchMode

@Composable
fun ProfileSettingsScreen(
  currentUsername: String,
  currentBio: String,
  selectedAiModel: GeminiAiModel,
  selectedSearchMode: SearchMode,
  selectedTargetLanguage: String,
  supportedLanguages: List<String>,
  voiceReadAloud: Boolean,
  wakeWordEnabled: Boolean,
  customWakeWord: String,
  extraWakeWords: List<String> = emptyList(),
  wakeSensitivityLevel: Int = 3,
  notificationsEnabled: Boolean = true,
  isBackgroundRunning: Boolean = false,
  personas: List<FriendPersona> = emptyList(),
  selectedPersona: FriendPersona? = null,
  selectedMood: FriendMood = FriendMood.SOLVE,
  historyCount: Int,
  showSettingsScreen: Boolean,
  onToggleSettingsScreen: (Boolean) -> Unit,
  onSaveProfile: (String, String) -> Unit,
  onSelectAiModel: (GeminiAiModel) -> Unit,
  onSelectSearchMode: (SearchMode) -> Unit,
  onSelectTargetLanguage: (String) -> Unit,
  onToggleVoiceReadAloud: (Boolean) -> Unit,
  aiVoiceGender: AiVoiceGender = AiVoiceGender.MALE,
  aiVoiceStyle: AiVoiceStyle = AiVoiceStyle.NATURAL_GEMINI,
  onSelectAiVoiceGender: (AiVoiceGender) -> Unit = {},
  onSelectAiVoiceStyle: (AiVoiceStyle) -> Unit = {},
  onTestAiVoice: (AiVoiceGender) -> Unit = {},
  onUpdateWakeWordSettings: (Boolean, String, Int) -> Unit,
  onAddExtraWakeWord: (String) -> Unit = {},
  onRemoveExtraWakeWord: (String) -> Unit = {},
  onToggleNotifications: (Boolean) -> Unit = {},
  onToggleBackgroundService: (Boolean) -> Unit = {},
  onSelectPersona: (FriendPersona) -> Unit = {},
  onSelectMood: (FriendMood) -> Unit = {},
  onClearHistory: () -> Unit,
  isWideLayout: Boolean = false,
  selectedPlatformMode: DeviceFormFactorMode = DeviceFormFactorMode.AUTO,
  effectivePlatformMode: DeviceFormFactorMode = DeviceFormFactorMode.ANDROID_PHONE,
  onSelectPlatformMode: (DeviceFormFactorMode) -> Unit = {},
  selectedThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
  onSelectThemeMode: (AppThemeMode) -> Unit = {},
  liquidGlassBeta: Boolean = false,
  onToggleLiquidGlassBeta: (Boolean) -> Unit = {},
  aiName: String = "Gemini",
  aiNamePresets: List<String> = listOf("Gemini", "Nova", "Atlas", "Jarvis", "Aria", "Aura"),
  onUpdateAiName: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current

  var editedUsername by rememberSaveable(currentUsername) { mutableStateOf(currentUsername) }
  var editedBio by rememberSaveable(currentBio) { mutableStateOf(currentBio) }
  var editedAiName by rememberSaveable(aiName) { mutableStateOf(aiName) }
  var editedWakeWord by rememberSaveable(customWakeWord) { mutableStateOf(customWakeWord) }
  var newExtraWakeInput by rememberSaveable { mutableStateOf("") }
  var testWakePhraseInput by rememberSaveable(aiName) { mutableStateOf("Hey $aiName what is quantum computing") }
  var isDefaultAssist by remember { mutableStateOf(JarvisAssistantManager.isDefaultAssistant(context)) }
  val dynamicWakePresets = remember(aiName) { AdvancedWakeWordMatcher.buildPresetWakePhrases(aiName) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    onToggleNotifications(granted)
    if (granted) {
      JarvisAssistantManager.postAiAnswerNotification(
        context = context,
        title = "AI Search & Gemini Notifications Active",
        body = "You will now receive real-time AI Search answers and Gemini assistant alerts.",
        openJarvisTab = true,
      )
      Toast.makeText(context, "App Notifications enabled!", Toast.LENGTH_SHORT).show()
    } else {
      Toast.makeText(context, "Notification permission denied.", Toast.LENGTH_SHORT).show()
    }
  }

  BackHandler(enabled = showSettingsScreen) {
    onToggleSettingsScreen(false)
  }

  AnimatedContent(
    targetState = showSettingsScreen,
    label = "profileSettingsTransition",
    modifier = modifier.fillMaxSize(),
  ) { isSettingsOpen ->
    if (!isSettingsOpen) {
      // =========================================================================
      // MAIN PROFILE PAGE — Clean Identity Editor + Top-Right Settings Button
      // =========================================================================
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = if (isWideLayout) 1040.dp else 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Profile Top Header Row with Settings Button in Top-Right Corner
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
              Column {
                Text(
                  text = "My Profile",
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = "Tap Settings in top-right for all options",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            // TOP-RIGHT CORNER SETTINGS ICON BUTTON (Contains ALL options!)
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer,
              tonalElevation = 6.dp,
              shadowElevation = 4.dp,
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable { onToggleSettingsScreen(true) }
                .border(
                  width = 1.5.dp,
                  color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                  shape = CircleShape,
                )
                .testTag("profile_top_right_settings_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Settings,
                  contentDescription = "Open All Settings",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp),
                )
              }
            }
          }
        }

        // Profile Editing Card
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("profile_editor_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                ) {
                  Text(
                    text = editedUsername.trim().take(1).uppercase().ifEmpty { "U" },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = currentUsername,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Your username & status displayed on the Home screen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              OutlinedTextField(
                value = editedUsername,
                onValueChange = { editedUsername = it },
                label = { Text("Username (Displayed on Home Screen)") },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("profile_username_input"),
              )

              OutlinedTextField(
                value = editedBio,
                onValueChange = { editedBio = it },
                label = { Text("Status / Bio") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("profile_bio_input"),
              )

              Button(
                onClick = {
                  focusManager.clearFocus()
                  onSaveProfile(editedUsername, editedBio)
                  Toast.makeText(
                    context,
                    "Profile saved! Home screen username updated.",
                    Toast.LENGTH_SHORT,
                  ).show()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("save_profile_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Username & Profile")
              }
            }
          }
        }

        // Quick AI Assistant Name Customization Card on Profile Page
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("profile_ai_name_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(38.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Default.AutoAwesome,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Column {
                  Text(
                    text = "AI Assistant Name ($aiName)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Rename your AI across search, live voice, wake words & notifications",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                aiNamePresets.forEach { preset ->
                  val isSelected = aiName.equals(preset, ignoreCase = true)
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      editedAiName = preset
                      onUpdateAiName(preset)
                      Toast.makeText(context, "AI name updated to \"$preset\"", Toast.LENGTH_SHORT).show()
                    },
                    label = { Text(preset) },
                    leadingIcon = if (isSelected) {
                      {
                        Icon(
                          imageVector = Icons.Default.Check,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    } else null,
                    modifier = Modifier.testTag("profile_ai_name_preset_${preset.lowercase()}"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = editedAiName,
                  onValueChange = { editedAiName = it },
                  label = { Text("Custom AI Name") },
                  singleLine = true,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("profile_ai_name_input"),
                )
                Button(
                  onClick = {
                    focusManager.clearFocus()
                    val clean = editedAiName.trim().ifEmpty { "Gemini" }
                    editedAiName = clean
                    onUpdateAiName(clean)
                    Toast.makeText(context, "AI name saved: $clean", Toast.LENGTH_SHORT).show()
                  },
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.testTag("profile_save_ai_name_button"),
                ) {
                  Text("Save")
                }
              }
            }
          }
        }

        // Quick Theme Mode Selection Card
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("profile_theme_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(38.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = when (selectedThemeMode) {
                        AppThemeMode.LIGHT -> Icons.Default.LightMode
                        AppThemeMode.DARK -> Icons.Default.DarkMode
                        AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                      },
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Column {
                  Text(
                    text = "App Theme",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Theme: ${selectedThemeMode.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf(
                  Triple(AppThemeMode.SYSTEM, "System", Icons.Default.BrightnessAuto),
                  Triple(AppThemeMode.LIGHT, "Light", Icons.Default.LightMode),
                  Triple(AppThemeMode.DARK, "Dark", Icons.Default.DarkMode),
                ).forEach { (mode, label, icon) ->
                  val isSelected = mode == selectedThemeMode
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        onSelectThemeMode(mode)
                        Toast.makeText(context, "Theme set to ${mode.label}", Toast.LENGTH_SHORT).show()
                      }
                      .border(
                        width = 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp),
                      )
                      .testTag("profile_theme_${mode.id}_chip"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.Center,
                    ) {
                      Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = "Liquid Glass",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                      Text(
                        text = "BETA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Text(
                    text = "Transparent frosted glass effect for all bottom dashboards",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Switch(
                  checked = liquidGlassBeta,
                  onCheckedChange = { enabled ->
                    onToggleLiquidGlassBeta(enabled)
                    Toast.makeText(
                      context,
                      if (enabled) "Liquid Glass Beta ON — Bottom dashboards are transparent" else "Liquid Glass Beta OFF",
                      Toast.LENGTH_SHORT,
                    ).show()
                  },
                  modifier = Modifier.testTag("profile_liquid_glass_switch"),
                )
              }
            }
          }
        }

        // Quick Wake Words Control Card on Main Profile Page
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("profile_wake_words_quick_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Default.Hearing,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                  Column {
                    Text(
                      text = "Gemini Wake Words",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = if (wakeWordEnabled) {
                        "Active • Say \"$editedWakeWord\" or \"Ok Gemini\""
                      } else {
                        "Off • Toggle on to enable hands-free wake words"
                      },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                Switch(
                  checked = wakeWordEnabled,
                  onCheckedChange = { enabled ->
                    onUpdateWakeWordSettings(enabled, editedWakeWord, wakeSensitivityLevel)
                  },
                  modifier = Modifier.testTag("profile_wake_word_switch"),
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                dynamicWakePresets.forEach { preset ->
                  val isSelected = editedWakeWord.equals(preset, ignoreCase = true)
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      editedWakeWord = preset
                      onUpdateWakeWordSettings(true, preset, wakeSensitivityLevel)
                      Toast.makeText(context, "Wake word set to \"$preset\"", Toast.LENGTH_SHORT).show()
                    },
                    label = { Text(preset) },
                    leadingIcon = if (isSelected) {
                      {
                        Icon(
                          imageVector = Icons.Default.Check,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    } else null,
                  )
                }
              }

              OutlinedButton(
                onClick = { onToggleSettingsScreen(true) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("profile_open_wake_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Mic,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Customize Wake Words & Live Tester")
              }
            }
          }
        }
      }
    } else {
      // =========================================================================
      // DEDICATED ALL-IN-ONE SETTINGS SCREEN (Opened from Top-Right Corner of Profile Page)
      // Contains Assistant, Background Service, Wake Words, Gemini AI Model,
      // and Male & Female AI Voice Options!
      // =========================================================================
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = if (isWideLayout) 1040.dp else 680.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              IconButton(
                onClick = { onToggleSettingsScreen(false) },
                modifier = Modifier.testTag("close_settings_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back to Profile",
                  tint = MaterialTheme.colorScheme.onBackground,
                )
              }
              Column {
                Text(
                  text = "All Settings & Options",
                  style = MaterialTheme.typography.headlineMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = "$aiName Name, Voices, Liquid Glass, Wake Words & AI Models",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // SECTION 0: CUSTOMIZE AI ASSISTANT NAME
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("settings_ai_name_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(38.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Default.AutoAwesome,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Column {
                  Text(
                    text = "AI Assistant Name ($aiName)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Choose a preset or enter any custom name for your AI assistant",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                aiNamePresets.forEach { preset ->
                  val isSelected = aiName.equals(preset, ignoreCase = true)
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      editedAiName = preset
                      onUpdateAiName(preset)
                      Toast.makeText(context, "AI name updated to \"$preset\"", Toast.LENGTH_SHORT).show()
                    },
                    label = { Text(preset) },
                    leadingIcon = if (isSelected) {
                      {
                        Icon(
                          imageVector = Icons.Default.Check,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    } else null,
                    modifier = Modifier.testTag("settings_ai_name_preset_${preset.lowercase()}"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = editedAiName,
                  onValueChange = { editedAiName = it },
                  label = { Text("Enter Custom AI Name") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("settings_ai_name_input"),
                )
                Button(
                  onClick = {
                    focusManager.clearFocus()
                    val clean = editedAiName.trim().ifEmpty { "Gemini" }
                    editedAiName = clean
                    onUpdateAiName(clean)
                    Toast.makeText(context, "AI name saved: $clean", Toast.LENGTH_SHORT).show()
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.testTag("settings_save_ai_name_button"),
                ) {
                  Text("Save")
                }
              }
            }
          }
        }

        // SECTION 1: THEME MODE (LIGHT, DARK, SYSTEM DEFAULT)
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("settings_theme_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(38.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = when (selectedThemeMode) {
                        AppThemeMode.LIGHT -> Icons.Default.LightMode
                        AppThemeMode.DARK -> Icons.Default.DarkMode
                        AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                      },
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
                Column {
                  Text(
                    text = "App Theme & Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Active: ${selectedThemeMode.label} • Light, Dark or System Default",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

              // 3 Theme Options: Light, Dark, System Default
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val themeOptions = listOf(
                  Triple(AppThemeMode.SYSTEM, Icons.Default.BrightnessAuto, "settings_theme_system_chip"),
                  Triple(AppThemeMode.LIGHT, Icons.Default.LightMode, "settings_theme_light_chip"),
                  Triple(AppThemeMode.DARK, Icons.Default.DarkMode, "settings_theme_dark_chip"),
                )

                themeOptions.forEach { (mode, icon, testTag) ->
                  val isSelected = mode == selectedThemeMode
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) {
                      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(16.dp))
                      .clickable {
                        onSelectThemeMode(mode)
                        Toast.makeText(context, "Theme set to ${mode.label}", Toast.LENGTH_SHORT).show()
                      }
                      .border(
                        width = 1.dp,
                        color = if (isSelected) {
                          MaterialTheme.colorScheme.primary
                        } else {
                          MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        },
                        shape = RoundedCornerShape(16.dp),
                      )
                      .testTag(testTag),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                      ) {
                        Surface(
                          shape = CircleShape,
                          color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                          modifier = Modifier.size(36.dp),
                        ) {
                          Box(contentAlignment = Alignment.Center) {
                            Icon(
                              imageVector = icon,
                              contentDescription = null,
                              tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                              modifier = Modifier.size(18.dp),
                            )
                          }
                        }

                        Column {
                          Text(
                            text = mode.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                          )
                          Text(
                            text = mode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }

                      if (isSelected) {
                        Icon(
                          imageVector = Icons.Default.Check,
                          contentDescription = "Selected",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                  }
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

              // Liquid Glass (Beta) Toggle — makes all bottom dashboards transparent with frosted glass effect
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Surface(
                    shape = CircleShape,
                    color = if (liquidGlassBeta) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier.size(36.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (liquidGlassBeta) {
                          MaterialTheme.colorScheme.onPrimary
                        } else {
                          MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  Column {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        text = "Liquid Glass",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                      ) {
                        Text(
                          text = "BETA",
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.ExtraBold,
                          color = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                      }
                    }
                    Text(
                      text = if (liquidGlassBeta) {
                        "ON • All bottom dashboards & navigation bars are transparent"
                      } else {
                        "Turn on to make all bottom dashboards transparent frosted glass"
                      },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = liquidGlassBeta,
                  onCheckedChange = { enabled ->
                    onToggleLiquidGlassBeta(enabled)
                    Toast.makeText(
                      context,
                      if (enabled) "Liquid Glass (Beta) enabled" else "Liquid Glass (Beta) disabled",
                      Toast.LENGTH_SHORT,
                    ).show()
                  },
                  modifier = Modifier.testTag("settings_liquid_glass_switch"),
                )
              }
            }
          }
        }

        // SECTION 2: DEFAULT ASSISTANT, BACKGROUND SERVICE & APP NOTIFICATIONS
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("settings_assistant_background_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              // 2A. Set as Default Digital Assistant
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Default.Assistant,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                  )
                  Column {
                    Text(
                      text = "Set as Default Assistant",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = if (isDefaultAssist) {
                        "AI Search (Gemini) is your active Default Assistant"
                      } else {
                        "Launch Gemini anytime with system Assistant gesture / long-press"
                      },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                Button(
                  onClick = {
                    JarvisAssistantManager.openDefaultAssistantSettings(context)
                    isDefaultAssist = JarvisAssistantManager.isDefaultAssistant(context)
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.testTag("settings_default_assistant_button"),
                ) {
                  Text(if (isDefaultAssist) "Change" else "Set Default")
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

              // 2B. App Running in Background (24/7 Gemini Foreground Service)
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                  )
                  Column {
                    Text(
                      text = "Run App in Background (Gemini 24/7)",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = if (isBackgroundRunning) {
                        "Active • Listening for \"$editedWakeWord\" wake word in background"
                      } else {
                        "Keep Gemini active in background with persistent notification"
                      },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = isBackgroundRunning,
                  onCheckedChange = { enabled ->
                    onToggleBackgroundService(enabled)
                  },
                  modifier = Modifier.testTag("settings_background_service_switch"),
                )
              }

              OutlinedButton(
                onClick = { JarvisAssistantManager.openBackgroundBatterySettings(context) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_unrestricted_battery_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.BatteryChargingFull,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Allow Unrestricted Background Battery")
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

              // 2C. App Notifications
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                  )
                  Column {
                    Text(
                      text = "App Notifications & AI Alerts",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Show notifications for AI answers & background Gemini alerts",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = notificationsEnabled,
                  onCheckedChange = { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                      !JarvisAssistantManager.hasNotificationPermission(context)
                    ) {
                      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                      onToggleNotifications(enabled)
                      if (enabled) {
                        JarvisAssistantManager.postAiAnswerNotification(
                          context = context,
                          title = "AI Search Notifications Enabled",
                          body = "Gemini and AI Search notifications are active.",
                          openJarvisTab = false,
                        )
                      }
                    }
                  },
                  modifier = Modifier.testTag("settings_notifications_switch"),
                )
              }

              OutlinedButton(
                onClick = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !JarvisAssistantManager.hasNotificationPermission(context)
                  ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  } else {
                    JarvisAssistantManager.postAiAnswerNotification(
                      context = context,
                      title = "Gemini Live Assistant",
                      body = "Gemini is ready—tap to ask a question or start voice chat!",
                      openJarvisTab = true,
                    )
                    Toast.makeText(context, "Notification sent! Check your status bar.", Toast.LENGTH_SHORT).show()
                  }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_test_notification_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.NotificationsActive,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Test AI Notification")
              }
            }
          }
        }

        // SECTION 3: ADVANCED LEVEL WAKE WORDS ENGINE
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("settings_advanced_wake_words_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Default.Hearing,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Column {
                    Text(
                      text = "Advanced Wake Words Engine",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Multi-trigger phonetic & accent-tolerant wake detection",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = wakeWordEnabled,
                  onCheckedChange = { enabled ->
                    onUpdateWakeWordSettings(enabled, editedWakeWord, wakeSensitivityLevel)
                  },
                  modifier = Modifier.testTag("settings_wake_word_switch"),
                )
              }

              // Wake Word Sensitivity Selector
              Text(
                text = "Wake Detection Sensitivity Level",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                val levels = listOf(
                  1 to "Standard (Exact)",
                  2 to "High (Fuzzy Accent)",
                  3 to "Ultra (Instant Partial)",
                )
                levels.forEach { (level, label) ->
                  FilterChip(
                    selected = wakeSensitivityLevel == level,
                    onClick = {
                      onUpdateWakeWordSettings(wakeWordEnabled, editedWakeWord, level)
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag("settings_wake_sensitivity_$level"),
                  )
                }
              }

              // 1-Tap Google Gemini Preset Wake Words
              Text(
                text = "1-Tap Wake Word Presets",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                dynamicWakePresets.forEachIndexed { idx, preset ->
                  val isSelected = editedWakeWord.equals(preset, ignoreCase = true)
                  FilterChip(
                    selected = isSelected,
                    onClick = {
                      editedWakeWord = preset
                      onUpdateWakeWordSettings(wakeWordEnabled, preset, wakeSensitivityLevel)
                      Toast.makeText(context, "Primary wake word set to \"$preset\"", Toast.LENGTH_SHORT).show()
                    },
                    label = { Text(preset) },
                    leadingIcon = if (isSelected) {
                      {
                        Icon(
                          imageVector = Icons.Default.Check,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    } else null,
                    modifier = Modifier.testTag("settings_wake_preset_$idx"),
                  )
                }
              }

              // Primary Custom Wake Word Input
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = editedWakeWord,
                  onValueChange = { editedWakeWord = it },
                  label = { Text("Primary Wake Phrase (e.g. 'Hey Gemini')") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("settings_custom_wake_word_input"),
                )
                Button(
                  onClick = {
                    focusManager.clearFocus()
                    onUpdateWakeWordSettings(wakeWordEnabled, editedWakeWord, wakeSensitivityLevel)
                    Toast.makeText(
                      context,
                      "Primary wake word saved: \"$editedWakeWord\"",
                      Toast.LENGTH_SHORT,
                    ).show()
                  },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.testTag("save_wake_word_button"),
                ) {
                  Text("Save")
                }
              }

              // Add Additional Multi-Trigger Wake Phrases
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = newExtraWakeInput,
                  onValueChange = { newExtraWakeInput = it },
                  label = { Text("Add Extra Wake Phrase (e.g. 'Ok Gemini', 'Oye Gemini')") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("settings_add_extra_wake_input"),
                )
                IconButton(
                  onClick = {
                    val trimmed = newExtraWakeInput.trim()
                    if (trimmed.isNotEmpty()) {
                      onAddExtraWakeWord(trimmed)
                      newExtraWakeInput = ""
                      focusManager.clearFocus()
                    }
                  },
                  modifier = Modifier.testTag("settings_add_extra_wake_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Wake Phrase",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }

              // Active Multi-Trigger Wake Phrases Chips
              if (extraWakeWords.isNotEmpty()) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  extraWakeWords.forEach { phrase ->
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                      modifier = Modifier.clip(RoundedCornerShape(50)),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Default.Mic,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = phrase,
                          style = MaterialTheme.typography.labelLarge,
                          color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Icon(
                          imageVector = Icons.Default.Close,
                          contentDescription = "Remove $phrase",
                          tint = MaterialTheme.colorScheme.onPrimaryContainer,
                          modifier = Modifier
                            .size(16.dp)
                            .clickable { onRemoveExtraWakeWord(phrase) },
                        )
                      }
                    }
                  }
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

              // Interactive Wake Word Phrase Tester
              Text(
                text = "Live Wake Word Phrase Simulator",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )

              OutlinedTextField(
                value = testWakePhraseInput,
                onValueChange = { testWakePhraseInput = it },
                label = { Text("Test Spoken Phrase (e.g. 'Hey Gemini tell me a joke')") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_test_wake_phrase_input"),
              )

              val (simMatched, simCleanedCommand) = remember(
                testWakePhraseInput,
                editedWakeWord,
                extraWakeWords,
                wakeSensitivityLevel,
                aiName,
              ) {
                AdvancedWakeWordMatcher.matchWakePhrase(
                  spokenTranscript = testWakePhraseInput,
                  primaryCustomWake = editedWakeWord,
                  additionalWakes = extraWakeWords,
                  sensitivityLevel = wakeSensitivityLevel,
                  activeAiName = aiName,
                )
              }

              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (simMatched) {
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_wake_simulator_result"),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = if (simMatched) "✅ WAKE WORD DETECTED" else "⚪ NO WAKE WORD IN PHRASE",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (simMatched) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = if (simMatched) {
                      if (simCleanedCommand.isNotBlank()) {
                        "Extracted Query: \"$simCleanedCommand\""
                      } else {
                        "Standalone Wake Trigger — Opens Gemini Live Listening"
                      }
                    } else {
                      "Try starting with \"$editedWakeWord\", \"Ok Gemini\", or \"हे जेमिनी\""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        // SECTION 4: GEMINI ENGINE, SEARCH FORMAT, TRANSLATION & VOICE
        item {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp),
              )
              .testTag("profile_settings_card"),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              // Setting 1: Multi-Model AI Engine Selection (Gemini, ChatGPT, Grok, Perplexity)
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "AI Model Engine (${GeminiAiModel.entries.size} Models: Gemini • ChatGPT • Claude • Grok • Perplexity • DeepSeek • Llama)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }

                GeminiAiModel.entries.forEach { model ->
                  val isSelected = model == selectedAiModel
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    modifier = Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(14.dp))
                      .clickable { onSelectAiModel(model) }
                      .border(
                        width = 1.dp,
                        color = if (isSelected) {
                          MaterialTheme.colorScheme.primary
                        } else {
                          MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        },
                        shape = RoundedCornerShape(14.dp),
                      )
                      .testTag("settings_model_${model.name.lowercase()}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                      ) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          Text(
                            text = model.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                          )
                          Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                          ) {
                            Text(
                              text = model.providerBrand,
                              style = MaterialTheme.typography.labelSmall,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.onSecondaryContainer,
                              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                          }
                        }
                        Text(
                          text = model.subtitle,
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                      if (isSelected) {
                        Icon(
                          imageVector = Icons.Default.Check,
                          contentDescription = "Selected",
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                  }
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

              // Setting 2: Search Response Format
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "Search Answer Format",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  FilterChip(
                    selected = selectedSearchMode == SearchMode.STRUCTURED,
                    onClick = { onSelectSearchMode(SearchMode.STRUCTURED) },
                    label = { Text("Structured Brief") },
                    modifier = Modifier.testTag("settings_mode_structured"),
                  )
                  FilterChip(
                    selected = selectedSearchMode == SearchMode.STREAM,
                    onClick = { onSelectSearchMode(SearchMode.STREAM) },
                    label = { Text("Live Stream") },
                    modifier = Modifier.testTag("settings_mode_stream"),
                  )
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

              // Setting 3: Default Document Translation Language
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Translate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = "Document Scan Translation Language ($selectedTargetLanguage)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }

                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  supportedLanguages.forEach { lang ->
                    FilterChip(
                      selected = lang == selectedTargetLanguage,
                      onClick = { onSelectTargetLanguage(lang) },
                      label = { Text(lang) },
                      modifier = Modifier.testTag("settings_lang_${lang.lowercase()}"),
                    )
                  }
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

              // Setting 4: Male & Female AI Voice Read-Aloud Toggle + Voice Gender Selector
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "AI Voice Read-Aloud (Male & Female)",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Active Voice: ${aiVoiceGender.label} • Speaks answers on Home & Gemini Live",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Switch(
                    checked = voiceReadAloud,
                    onCheckedChange = onToggleVoiceReadAloud,
                    modifier = Modifier.testTag("settings_voice_switch"),
                  )
                }

                // Male AI Voice & Female AI Voice Selection Cards
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  AiVoiceGender.entries.forEach { genderOption ->
                    val isSelected = aiVoiceGender == genderOption
                    Surface(
                      shape = RoundedCornerShape(14.dp),
                      color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                      } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                      },
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                          onSelectAiVoiceGender(genderOption)
                          onTestAiVoice(genderOption)
                        }
                        .border(
                          width = 1.dp,
                          color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                          } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                          },
                          shape = RoundedCornerShape(14.dp),
                        )
                        .testTag("settings_voice_${genderOption.id}_chip"),
                    ) {
                      Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.SpaceBetween,
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                          ) {
                            Icon(
                              imageVector = Icons.Default.RecordVoiceOver,
                              contentDescription = null,
                              tint = MaterialTheme.colorScheme.primary,
                              modifier = Modifier.size(16.dp),
                            )
                            Text(
                              text = genderOption.label,
                              style = MaterialTheme.typography.titleSmall,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.onSurface,
                            )
                          }
                          if (isSelected) {
                            Icon(
                              imageVector = Icons.Default.Check,
                              contentDescription = "Selected",
                              tint = MaterialTheme.colorScheme.primary,
                              modifier = Modifier.size(16.dp),
                            )
                          }
                        }
                        Text(
                          text = genderOption.subtitle,
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }

                // AI Voice Tone & Cadence Style Presets
                Text(
                  text = "Voice Tone & Cadence Style (${aiVoiceStyle.label})",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  AiVoiceStyle.entries.chunked(2).forEach { rowStyles ->
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      rowStyles.forEach { styleOption ->
                        val isStyleSelected = aiVoiceStyle == styleOption
                        Surface(
                          shape = RoundedCornerShape(12.dp),
                          color = if (isStyleSelected) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
                          } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                          },
                          modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                              onSelectAiVoiceStyle(styleOption)
                              onTestAiVoice(aiVoiceGender)
                            }
                            .border(
                              width = 1.dp,
                              color = if (isStyleSelected) {
                                MaterialTheme.colorScheme.primary
                              } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                              },
                              shape = RoundedCornerShape(12.dp),
                            )
                            .testTag("settings_voice_style_${styleOption.id}"),
                        ) {
                          Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                          ) {
                            Text(
                              text = styleOption.label,
                              style = MaterialTheme.typography.labelLarge,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                              text = styleOption.subtitle,
                              style = MaterialTheme.typography.bodySmall,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                          }
                        }
                      }
                    }
                  }
                }

                OutlinedButton(
                  onClick = { onTestAiVoice(aiVoiceGender) },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_test_voice_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Test ${aiVoiceGender.label} (${aiVoiceStyle.label})")
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

              // Setting 5: Clear Session Data
              OutlinedButton(
                onClick = {
                  onClearHistory()
                  Toast.makeText(context, "Search & chat history cleared.", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("settings_clear_history_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.DeleteSweep,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear Search & Chat History ($historyCount saved)")
              }
            }
          }
        }
      }
    }
  }
}
