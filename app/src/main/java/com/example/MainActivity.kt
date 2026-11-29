package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AdaptiveHomeSupportingPane
import com.example.ui.AdaptiveLeftNavigationSidebar
import com.example.ui.AdaptivePlatformPrefs
import com.example.ui.AdaptivePlatformSwitcherBar
import com.example.ui.AnswerCardSection
import com.example.ui.AtmosphericBackdrop
import com.example.ui.ErrorStateCard
import com.example.ui.GeminiLiveAskOverlay
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.AppThemeMode
import com.example.ui.cleanMarkdownForSpeech
import com.example.ui.speakSpeechChunks
import com.example.ui.IosFloatingTabDock
import com.example.ui.AiCompactTypingBanner
import com.example.ui.AiTypingIndicatorCard
import com.example.ui.ProfileSettingsScreen
import com.example.ui.StreamingProgressCard
import com.example.ui.resolvePlatformSpec
import com.example.ui.configureMaleVoice
import com.example.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

  private val assistantLaunchTrigger = MutableStateFlow(0L)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Mandatory Step 1: Configure Firebase App Check with launch intent before UI or Firebase calls
    configureAppCheck(this, intent)
    JarvisAssistantManager.ensureNotificationChannels(this)
    checkAssistantIntent(intent)

    enableEdgeToEdge()
    setContent {
      val searchViewModel: SearchViewModel = viewModel()
      val context = LocalContext.current
      LaunchedEffect(Unit) {
        searchViewModel.loadProfileFromPrefs(context)
      }
      val themeMode by searchViewModel.themeMode.collectAsStateWithLifecycle()
      val liquidGlassBeta by searchViewModel.liquidGlassBeta.collectAsStateWithLifecycle()
      val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
      }
      MyApplicationTheme(darkTheme = isDark, transparentNavBar = liquidGlassBeta) {
        val trigger by assistantLaunchTrigger.collectAsStateWithLifecycle()
        AiSearchApp(
          assistantLaunchTrigger = trigger,
          searchViewModel = searchViewModel,
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    configureAppCheck(this, intent)
    checkAssistantIntent(intent)
  }

  private fun checkAssistantIntent(intent: Intent?) {
    val action = intent?.action
    val openJarvisExtra = intent?.getBooleanExtra(JarvisAssistantManager.EXTRA_OPEN_JARVIS_VOICE, false) == true
    if (
      openJarvisExtra ||
      action == Intent.ACTION_ASSIST ||
      action == Intent.ACTION_VOICE_COMMAND ||
      action == Intent.ACTION_SEARCH_LONG_PRESS
    ) {
      assistantLaunchTrigger.value = System.currentTimeMillis()
    }
  }
}

@Composable
fun rememberInternetStatus(context: Context): Boolean {
  var isOnline by remember { mutableStateOf(checkInternetConnected(context)) }
  DisposableEffect(context) {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val callback = object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        isOnline = true
      }

      override fun onLost(network: Network) {
        isOnline = checkInternetConnected(context)
      }
    }
    try {
      cm?.registerDefaultNetworkCallback(callback)
    } catch (_: Exception) {
    }
    onDispose {
      try {
        cm?.unregisterNetworkCallback(callback)
      } catch (_: Exception) {
      }
    }
  }
  return isOnline
}

private fun checkInternetConnected(context: Context): Boolean {
  val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
  val network = cm.activeNetwork ?: return false
  val caps = cm.getNetworkCapabilities(network) ?: return false
  return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun AiSearchApp(
  assistantLaunchTrigger: Long = 0L,
  searchViewModel: SearchViewModel = viewModel(),
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current

  var isProfileLoaded by remember { mutableStateOf(false) }
  LaunchedEffect(context) {
    searchViewModel.loadProfileFromPrefs(context)
    searchViewModel.startNewChat()
    isProfileLoaded = true
  }

  // Open Home with a fresh New Chat when launched as Android Default Digital Assistant or from notification
  LaunchedEffect(assistantLaunchTrigger) {
    if (assistantLaunchTrigger > 0L) {
      searchViewModel.setDestination(AppDestination.HOME)
      searchViewModel.startNewChat()
    }
  }

  val username by searchViewModel.username.collectAsStateWithLifecycle()
  val userBio by searchViewModel.userBio.collectAsStateWithLifecycle()
  val aiName by searchViewModel.aiName.collectAsStateWithLifecycle()
  val themeMode by searchViewModel.themeMode.collectAsStateWithLifecycle()
  val liquidGlassBeta by searchViewModel.liquidGlassBeta.collectAsStateWithLifecycle()
  val voiceReadAloud by searchViewModel.voiceReadAloud.collectAsStateWithLifecycle()
  val aiVoiceGender by searchViewModel.aiVoiceGender.collectAsStateWithLifecycle()
  val aiVoiceStyle by searchViewModel.aiVoiceStyle.collectAsStateWithLifecycle()
  val wakeWordEnabled by searchViewModel.wakeWordEnabled.collectAsStateWithLifecycle()
  val customWakeWord by searchViewModel.customWakeWord.collectAsStateWithLifecycle()
  val extraWakeWords by searchViewModel.extraWakeWords.collectAsStateWithLifecycle()
  val wakeSensitivityLevel by searchViewModel.wakeSensitivityLevel.collectAsStateWithLifecycle()
  val notificationsEnabled by searchViewModel.notificationsEnabled.collectAsStateWithLifecycle()
  val isBackgroundRunning by JarvisAssistantManager.isBackgroundRunning.collectAsStateWithLifecycle()
  val selectedAiModel by searchViewModel.selectedAiModel.collectAsStateWithLifecycle()
  val selectedGem by searchViewModel.selectedGem.collectAsStateWithLifecycle()
  val isDeepResearchEnabled by searchViewModel.isDeepResearchEnabled.collectAsStateWithLifecycle()
  val savedInfoMemories by searchViewModel.savedInfoMemories.collectAsStateWithLifecycle()
  val activeCanvasAnswer by searchViewModel.activeCanvasAnswer.collectAsStateWithLifecycle()
  val pinnedChatIds by searchViewModel.pinnedChatIds.collectAsStateWithLifecycle()
  val currentDestination by searchViewModel.currentDestination.collectAsStateWithLifecycle()
  val uiState by searchViewModel.uiState.collectAsStateWithLifecycle()
  val searchMode by searchViewModel.searchMode.collectAsStateWithLifecycle()
  val history by searchViewModel.history.collectAsStateWithLifecycle()
  val activeChatTurns by searchViewModel.activeChatTurns.collectAsStateWithLifecycle()

  val selectedPersona by searchViewModel.selectedPersona.collectAsStateWithLifecycle()
  val selectedMood by searchViewModel.selectedMood.collectAsStateWithLifecycle()
  val friendMessages by searchViewModel.friendMessages.collectAsStateWithLifecycle()
  val isFriendTyping by searchViewModel.isFriendTyping.collectAsStateWithLifecycle()
  val latestSpokenReply by searchViewModel.latestSpokenReply.collectAsStateWithLifecycle()

  val targetLanguage by searchViewModel.targetLanguage.collectAsStateWithLifecycle()

  var queryText by rememberSaveable { mutableStateOf("") }
  var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var attachedFileText by remember { mutableStateOf<String?>(null) }
  var attachedFileName by remember { mutableStateOf<String?>(null) }
  var showPlusUploadMenu by remember { mutableStateOf(false) }
  var showModelPickerMenu by remember { mutableStateOf(false) }
  var showProfileSettingsSubScreen by rememberSaveable { mutableStateOf(false) }
  var showHomeChatsPage by rememberSaveable { mutableStateOf(false) }
  var showLiveAskOverlay by rememberSaveable { mutableStateOf(false) }
  var startLiveAskWithCamera by rememberSaveable { mutableStateOf(false) }
  var showWakeWordsDialog by rememberSaveable { mutableStateOf(false) }
  var showSavedInfoDialog by rememberSaveable { mutableStateOf(false) }
  var selectedPlatformMode by rememberSaveable {
    mutableStateOf(AdaptivePlatformPrefs.loadMode(context))
  }

  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val coroutineScope = rememberCoroutineScope()

  BackHandler(enabled = drawerState.isOpen) {
    coroutineScope.launch { drawerState.close() }
  }

  // Home Page Male Voice TTS State
  var isHomeTtsReady by remember { mutableStateOf(false) }
  var isHomeSpeaking by remember { mutableStateOf(false) }
  var lastHomeSpokenId by remember { mutableStateOf<String?>(null) }
  var hasSpokenStartupWelcome by rememberSaveable { mutableStateOf(false) }
  var isHomeListeningMic by remember { mutableStateOf(false) }

  val homeTtsRef = remember { mutableStateOf<TextToSpeech?>(null) }
  DisposableEffect(context) {
    var engine: TextToSpeech? = null
    engine = TextToSpeech(context) { status ->
      if (status == TextToSpeech.SUCCESS) {
        engine?.let { tts ->
          configureMaleVoice(
            engine = tts,
            moodPitch = aiVoiceGender.defaultPitch,
            moodRate = aiVoiceGender.defaultRate,
            voiceGender = aiVoiceGender,
            voiceStyle = aiVoiceStyle,
          )
          tts.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
              override fun onStart(utteranceId: String?) {
                isHomeSpeaking = true
              }

              override fun onDone(utteranceId: String?) {
                isHomeSpeaking = false
              }

              @Deprecated("Deprecated in Java")
              override fun onError(utteranceId: String?) {
                isHomeSpeaking = false
              }
            }
          )
        }
        isHomeTtsReady = true
      }
    }
    homeTtsRef.value = engine
    onDispose {
      engine?.stop()
      engine?.shutdown()
      homeTtsRef.value = null
    }
  }

  // Reconfigure Home TTS voice profile whenever user switches between Male/Female AI Voice or Voice Style
  LaunchedEffect(aiVoiceGender, aiVoiceStyle, isHomeTtsReady) {
    if (isHomeTtsReady) {
      homeTtsRef.value?.let { tts ->
        configureMaleVoice(
          engine = tts,
          moodPitch = aiVoiceGender.defaultPitch,
          moodRate = aiVoiceGender.defaultRate,
          voiceGender = aiVoiceGender,
          voiceStyle = aiVoiceStyle,
        )
      }
    }
  }

  // Speak "Welcome dear" when the user opens the app
  LaunchedEffect(isHomeTtsReady, isProfileLoaded) {
    if (isHomeTtsReady && isProfileLoaded && !hasSpokenStartupWelcome) {
      hasSpokenStartupWelcome = true
      val welcomeSpeech = "Welcome dear"
      homeTtsRef.value?.let { tts ->
        configureMaleVoice(
          engine = tts,
          moodPitch = aiVoiceGender.defaultPitch,
          moodRate = aiVoiceGender.defaultRate,
          textToSpeak = welcomeSpeech,
          voiceGender = aiVoiceGender,
          voiceStyle = aiVoiceStyle,
        )
        isHomeSpeaking = true
        tts.speak(welcomeSpeech, TextToSpeech.QUEUE_FLUSH, null, "app_open_welcome_greeting")
      }
    }
  }

  // Automatically speak Home page AI Search or Gemini Live Ask answers in selected Male or Female AI Voice when ready
  LaunchedEffect(latestSpokenReply, isHomeTtsReady, voiceReadAloud, showLiveAskOverlay, currentDestination, aiVoiceGender, aiVoiceStyle) {
    val reply = latestSpokenReply
    if (
      currentDestination == AppDestination.HOME &&
      (voiceReadAloud || showLiveAskOverlay) &&
      isHomeTtsReady &&
      reply != null &&
      reply.first != lastHomeSpokenId
    ) {
      lastHomeSpokenId = reply.first
      homeTtsRef.value?.let { tts ->
        configureMaleVoice(
          engine = tts,
          moodPitch = aiVoiceGender.defaultPitch,
          moodRate = aiVoiceGender.defaultRate,
          textToSpeak = reply.second,
          voiceGender = aiVoiceGender,
          voiceStyle = aiVoiceStyle,
        )
        isHomeSpeaking = true
        speakSpeechChunks(
          engine = tts,
          text = reply.second,
          utterancePrefix = "home_reply_${reply.first}"
        )
      }
    }
  }

  // Stop Home TTS if user navigates away from Home
  LaunchedEffect(currentDestination) {
    if (currentDestination != AppDestination.HOME) {
      homeTtsRef.value?.stop()
      isHomeSpeaking = false
      showHomeChatsPage = false
    }
    if (currentDestination != AppDestination.PROFILE) {
      showProfileSettingsSubScreen = false
    }
  }

  // Home Page SpeechRecognizer for Voice Queries & Wake Words
  val homeSpeechRecognizer = remember(context) {
    if (SpeechRecognizer.isRecognitionAvailable(context)) {
      SpeechRecognizer.createSpeechRecognizer(context)
    } else {
      null
    }
  }

  DisposableEffect(homeSpeechRecognizer) {
    onDispose {
      try {
        homeSpeechRecognizer?.destroy()
      } catch (_: Exception) {
      }
    }
  }

  fun startHomeVoiceListening() {
    val recognizer = homeSpeechRecognizer
    if (recognizer == null) {
      Toast.makeText(context, "Voice recognition not available on this device.", Toast.LENGTH_SHORT).show()
      return
    }
    homeTtsRef.value?.stop()
    isHomeSpeaking = false
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(RecognizerIntent.ACTION_RECOGNIZE_SPEECH, true)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
      putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
    }
    recognizer.setRecognitionListener(
      object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
          isHomeListeningMic = true
        }

        override fun onBeginningOfSpeech() {
          isHomeListeningMic = true
        }

        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
          isHomeListeningMic = false
        }

        override fun onError(error: Int) {
          isHomeListeningMic = false
        }

        override fun onResults(results: Bundle?) {
          isHomeListeningMic = false
          val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          val spoken = matches?.firstOrNull()?.trim().orEmpty()
          if (spoken.isNotEmpty()) {
            val (triggered, cleanedQuery) = searchViewModel.matchWakeWord(spoken)
            if (triggered && cleanedQuery.isBlank() && attachedBitmap == null && attachedFileText.isNullOrBlank()) {
              queryText = ""
              focusManager.clearFocus()
              showHomeChatsPage = false
              startLiveAskWithCamera = false
              showLiveAskOverlay = true
              return
            }
            val finalQuery = if (triggered && cleanedQuery.isNotBlank()) cleanedQuery else spoken
            queryText = ""
            focusManager.clearFocus()
            showHomeChatsPage = false
            searchViewModel.submitQuery(
              rawQuery = finalQuery,
              attachedBitmap = attachedBitmap,
              attachedFileText = attachedFileText,
              attachedFileName = attachedFileName,
            )
          }
        }

        override fun onPartialResults(partialResults: Bundle?) {
          val partial = partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
          if (partial.isNotEmpty()) {
            queryText = partial
          }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
      }
    )
    try {
      recognizer.startListening(intent)
      isHomeListeningMic = true
    } catch (_: Exception) {
      isHomeListeningMic = false
    }
  }

  val homeMicPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      startHomeVoiceListening()
    } else {
      Toast.makeText(context, "Microphone permission is required for voice search.", Toast.LENGTH_SHORT).show()
    }
  }

  val isOnline = rememberInternetStatus(context)

  BackHandler(enabled = showHomeChatsPage || currentDestination != AppDestination.HOME || uiState !is SearchUiState.Idle) {
    when {
      showHomeChatsPage -> {
        showHomeChatsPage = false
      }
      currentDestination != AppDestination.HOME -> {
        searchViewModel.setDestination(AppDestination.HOME)
      }
      else -> {
        homeTtsRef.value?.stop()
        isHomeSpeaking = false
        searchViewModel.resetToHome()
      }
    }
  }

  // 1. Photo Picker Launcher
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      attachedBitmap = decodeDownscaledBitmap(context, uri, maxDimension = 1280)
      attachedFileName = resolveDisplayName(context, uri) ?: "Uploaded Photo"
      attachedFileText = null
    }
  }

  // 2. Camera Document Scan Launcher
  val cameraScanLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicturePreview()
  ) { bitmap: Bitmap? ->
    if (bitmap != null) {
      attachedBitmap = bitmap
      attachedFileName = "Scanned Document"
      attachedFileText = null
      showHomeChatsPage = false
      searchViewModel.scanAndTranslateOnHome(bitmap, queryText)
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      cameraScanLauncher.launch(null)
    } else {
      Toast.makeText(context, "Camera permission required to scan documents.", Toast.LENGTH_SHORT).show()
    }
  }

  // 3. Document / PDF / File Open Launcher
  val filePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri: Uri? ->
    if (uri != null) {
      val name = resolveDisplayName(context, uri) ?: "Document"
      val mimeType = context.contentResolver.getType(uri).orEmpty()
      attachedFileName = name
      when {
        mimeType.startsWith("image/") -> {
          attachedBitmap = decodeDownscaledBitmap(context, uri, maxDimension = 1280)
          attachedFileText = null
        }
        mimeType == "application/pdf" || name.endsWith(".pdf", ignoreCase = true) -> {
          val pdfBmp = renderFirstPdfPageToBitmap(context, uri)
          attachedBitmap = pdfBmp
          attachedFileText = if (pdfBmp == null) "Uploaded PDF Document: $name" else null
        }
        else -> {
          attachedBitmap = null
          attachedFileText = readDocumentTextSafely(context, uri)
        }
      }
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val platformSpec = remember(selectedPlatformMode, maxWidth) {
      resolvePlatformSpec(selectedPlatformMode, maxWidth)
    }

    val renderHomeSearchBar: @Composable () -> Unit = {
      HomeBottomSearchBar(
        queryText = queryText,
        onQueryChange = { queryText = it },
        activeSearchUiState = uiState,
        attachedBitmap = attachedBitmap,
        attachedFileName = attachedFileName,
        attachedFileText = attachedFileText,
        targetLanguage = targetLanguage,
        showPlusMenu = showPlusUploadMenu,
        isListeningMic = isHomeListeningMic,
        onTogglePlusMenu = { showPlusUploadMenu = it },
        onClearAttachment = {
          attachedBitmap = null
          attachedFileName = null
          attachedFileText = null
        },
        onPickPhoto = {
          showPlusUploadMenu = false
          photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        onScanCamera = {
          showPlusUploadMenu = false
          val hasCam = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
          ) == PackageManager.PERMISSION_GRANTED
          if (hasCam) {
            cameraScanLauncher.launch(null)
          } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
          }
        },
        onPickDocumentFile = {
          showPlusUploadMenu = false
          filePickerLauncher.launch(
            arrayOf("application/pdf", "text/*", "image/*")
          )
        },
        onOpenLiveTalkMood = {
          showPlusUploadMenu = false
          try {
            homeSpeechRecognizer?.stopListening()
          } catch (_: Exception) {
          }
          isHomeListeningMic = false
          showHomeChatsPage = false
          startLiveAskWithCamera = true
          showLiveAskOverlay = true
        },
        onOpenLiveAsk = { withCamera ->
          showPlusUploadMenu = false
          try {
            homeSpeechRecognizer?.stopListening()
          } catch (_: Exception) {
          }
          isHomeListeningMic = false
          showHomeChatsPage = false
          startLiveAskWithCamera = withCamera
          showLiveAskOverlay = true
        },
        onToggleVoiceMic = {
          if (isHomeListeningMic) {
            try {
              homeSpeechRecognizer?.stopListening()
            } catch (_: Exception) {
            }
            isHomeListeningMic = false
          } else {
            val hasMic = ContextCompat.checkSelfPermission(
              context,
              Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED
            if (hasMic) {
              startHomeVoiceListening()
            } else {
              homeMicPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
          }
        },
        onQuickTranslateAttachment = {
          val bmp = attachedBitmap
          showHomeChatsPage = false
          if (bmp != null) {
            focusManager.clearFocus()
            searchViewModel.scanAndTranslateOnHome(bmp, queryText)
          } else if (!attachedFileText.isNullOrBlank()) {
            focusManager.clearFocus()
            searchViewModel.submitQuery(
              rawQuery = "Translate and extract key text into $targetLanguage",
              attachedBitmap = null,
              attachedFileText = attachedFileText,
              attachedFileName = attachedFileName,
            )
          }
        },
        isDeepResearchEnabled = isDeepResearchEnabled,
        onToggleDeepResearch = {
          showPlusUploadMenu = false
          searchViewModel.toggleDeepResearch()
        },
        onInsertExtensionMention = { mentionTag ->
          showPlusUploadMenu = false
          val clean = queryText.trimEnd()
          queryText = if (clean.isEmpty() || clean == "@") {
            "$mentionTag "
          } else if (clean.endsWith("@")) {
            clean.dropLast(1) + "$mentionTag "
          } else {
            "$clean $mentionTag "
          }
        },
        onSubmitSearch = {
          val submittedQuery = queryText
          queryText = ""
          focusManager.clearFocus()
          showHomeChatsPage = false
          searchViewModel.submitQuery(
            rawQuery = submittedQuery,
            attachedBitmap = attachedBitmap,
            attachedFileText = attachedFileText,
            attachedFileName = attachedFileName,
          )
        },
        isLiquidGlassBeta = liquidGlassBeta,
        aiName = aiName,
      )
    }

    ModalNavigationDrawer(
      drawerState = drawerState,
      gesturesEnabled = !showHomeChatsPage && !platformSpec.isWideScreen,
      drawerContent = {
        ModalDrawerSheet(
          modifier = Modifier.widthIn(max = 320.dp),
          drawerContainerColor = MaterialTheme.colorScheme.surface,
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(vertical = 16.dp, horizontal = 12.dp)
              .verticalScroll(rememberScrollState()),
          ) {
            // Google Gemini Drawer Header
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      colors = listOf(
                        Color(0xFF4285F4),
                        Color(0xFF9B72CB),
                        Color(0xFFD96570),
                      )
                    )
                  ),
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
                )
              }

              Column {
                Text(
                  text = aiName,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${selectedAiModel.displayName} • ${aiVoiceGender.shortLabel}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Google Gemini "+ New chat" Pill Button in Drawer
            Button(
              onClick = {
                searchViewModel.setDestination(AppDestination.HOME)
                showHomeChatsPage = false
                queryText = ""
                attachedBitmap = null
                attachedFileName = null
                attachedFileText = null
                searchViewModel.startNewChat()
                coroutineScope.launch { drawerState.close() }
              },
              shape = RoundedCornerShape(50),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .testTag("drawer_new_chat_button"),
            ) {
              Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("New chat", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
            Spacer(modifier = Modifier.height(8.dp))

            NavigationDrawerItem(
              label = { Text("$aiName Home") },
              icon = { Icon(Icons.Default.Home, contentDescription = null) },
              selected = currentDestination == AppDestination.HOME && !showHomeChatsPage,
              onClick = {
                searchViewModel.setDestination(AppDestination.HOME)
                showHomeChatsPage = false
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier.padding(vertical = 2.dp),
            )

            NavigationDrawerItem(
              label = { Text("$aiName Live (Voice & Camera)") },
              icon = { Icon(Icons.Default.GraphicEq, contentDescription = null) },
              selected = showLiveAskOverlay,
              onClick = {
                searchViewModel.setDestination(AppDestination.HOME)
                showHomeChatsPage = false
                startLiveAskWithCamera = false
                showLiveAskOverlay = true
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier
                .padding(vertical = 2.dp)
                .testTag("drawer_live_ask_item"),
            )

            NavigationDrawerItem(
              label = {
                Column {
                  Text("Wake Words (\"$customWakeWord\")", fontWeight = FontWeight.SemiBold)
                  Text(
                    text = if (wakeWordEnabled) "Active • Say \"Hey $aiName\" or \"Ok $aiName\"" else "Paused • Tap to enable",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              },
              badge = {
                Text(
                  text = if (wakeWordEnabled) "ON" else "OFF",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (wakeWordEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              },
              icon = { Icon(Icons.Default.Hearing, contentDescription = null) },
              selected = showWakeWordsDialog,
              onClick = {
                showWakeWordsDialog = true
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier
                .padding(vertical = 2.dp)
                .testTag("drawer_wake_words_item"),
            )

            NavigationDrawerItem(
              label = { Text("Chats & Pinned (${history.size})") },
              icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null) },
              selected = showHomeChatsPage,
              onClick = {
                searchViewModel.setDestination(AppDestination.HOME)
                showHomeChatsPage = true
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier.padding(vertical = 2.dp),
            )

            NavigationDrawerItem(
              label = {
                Column {
                  Text("Deep Research Mode", fontWeight = FontWeight.SemiBold)
                  Text(
                    text = if (isDeepResearchEnabled) "Active • Multi-step analytical reports" else "Tap to enable comprehensive reports",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              },
              badge = {
                Text(
                  text = if (isDeepResearchEnabled) "ON" else "OFF",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (isDeepResearchEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              },
              icon = { Icon(Icons.Default.Search, contentDescription = null) },
              selected = isDeepResearchEnabled,
              onClick = {
                searchViewModel.toggleDeepResearch()
                searchViewModel.setDestination(AppDestination.HOME)
                showHomeChatsPage = false
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier
                .padding(vertical = 2.dp)
                .testTag("drawer_deep_research_item"),
            )

            NavigationDrawerItem(
              label = {
                Column {
                  Text("Gemini Canvas (Docs & Code)", fontWeight = FontWeight.SemiBold)
                  Text(
                    text = "Interactive writing & code workspace",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              },
              icon = { Icon(Icons.Default.Edit, contentDescription = null) },
              selected = activeCanvasAnswer != null,
              onClick = {
                val targetAnswer = activeChatTurns.lastOrNull() ?: history.firstOrNull() ?: AnswerPayload(
                  query = "Gemini Canvas Workspace",
                  headline = "Untitled Gemini Canvas Document",
                  bodyText = "Write, edit, or paste your document or code here, then use 1-tap Gemini Canvas actions below.",
                  keyTakeaways = listOf("Interactive editing", "1-tap tone & length refinement"),
                  category = "GEMINI CANVAS",
                  confidence = "Interactive Workspace",
                  relatedQuestions = emptyList(),
                  mode = SearchMode.STREAM,
                )
                searchViewModel.openInCanvas(targetAnswer)
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier
                .padding(vertical = 2.dp)
                .testTag("drawer_canvas_item"),
            )

            NavigationDrawerItem(
              label = {
                Column {
                  Text("Saved Info (${savedInfoMemories.size})", fontWeight = FontWeight.SemiBold)
                  Text(
                    text = "Preferences Gemini remembers about you",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              },
              icon = { Icon(Icons.Default.Memory, contentDescription = null) },
              selected = showSavedInfoDialog,
              onClick = {
                showSavedInfoDialog = true
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier
                .padding(vertical = 2.dp)
                .testTag("drawer_saved_info_item"),
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "GEMS",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )

            GeminiGem.entries.forEach { gem ->
              NavigationDrawerItem(
                label = {
                  Column {
                    Text(gem.title, fontWeight = FontWeight.SemiBold)
                    Text(
                      text = gem.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                },
                icon = {
                  Icon(
                    imageVector = when (gem) {
                      GeminiGem.DEFAULT -> Icons.Default.AutoAwesome
                      GeminiGem.CODING_PARTNER -> Icons.Default.Code
                      GeminiGem.BRAINSTORMER -> Icons.Default.Lightbulb
                      GeminiGem.LEARNING_COACH -> Icons.Default.School
                      GeminiGem.WRITING_EDITOR -> Icons.Default.Edit
                    },
                    contentDescription = null,
                  )
                },
                selected = selectedGem == gem,
                onClick = {
                  searchViewModel.selectGem(gem)
                  searchViewModel.setDestination(AppDestination.HOME)
                  showHomeChatsPage = false
                  coroutineScope.launch { drawerState.close() }
                },
                modifier = Modifier
                  .padding(vertical = 1.dp)
                  .testTag("drawer_gem_${gem.id}"),
              )
            }

            if (history.isNotEmpty()) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "RECENT CHATS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
              )
              history.take(5).forEach { recentChat ->
                NavigationDrawerItem(
                  label = {
                    Text(
                      text = recentChat.query,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  },
                  icon = {
                    Icon(
                      imageVector = if (recentChat.id in pinnedChatIds) Icons.Default.PushPin else Icons.AutoMirrored.Filled.Chat,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                  },
                  selected = false,
                  onClick = {
                    searchViewModel.setDestination(AppDestination.HOME)
                    showHomeChatsPage = false
                    searchViewModel.selectHistoryItem(recentChat)
                    coroutineScope.launch { drawerState.close() }
                  },
                  modifier = Modifier.padding(vertical = 1.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
            Spacer(modifier = Modifier.height(6.dp))

            NavigationDrawerItem(
              label = { Text("$aiName Settings, Name & Voice") },
              icon = { Icon(Icons.Default.Settings, contentDescription = null) },
              selected = currentDestination == AppDestination.PROFILE,
              onClick = {
                searchViewModel.setDestination(AppDestination.PROFILE)
                coroutineScope.launch { drawerState.close() }
              },
              modifier = Modifier.padding(vertical = 2.dp),
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              OutlinedButton(
                onClick = {
                  searchViewModel.setDestination(AppDestination.HOME)
                  showHomeChatsPage = false
                  queryText = ""
                  attachedBitmap = null
                  attachedFileName = null
                  attachedFileText = null
                  searchViewModel.resetToHome()
                  coroutineScope.launch { drawerState.close() }
                },
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Chat", style = MaterialTheme.typography.labelMedium)
              }

              if (history.isNotEmpty()) {
                IconButton(
                  onClick = {
                    searchViewModel.clearAllHistory()
                  },
                ) {
                  Icon(Icons.Default.DeleteSweep, contentDescription = "Clear History", tint = MaterialTheme.colorScheme.error)
                }
              }
            }
          }
        }
      }
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        AtmosphericBackdrop()

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          contentWindowInsets = WindowInsets.safeDrawing,
          containerColor = if (liquidGlassBeta) Color.Transparent else MaterialTheme.colorScheme.background,
          bottomBar = {
            if (!platformSpec.isWideScreen) {
              Column(modifier = Modifier.fillMaxWidth()) {
                // On Phone (Android / iOS), the Search Bar is right at the bottom when on HOME
                if (currentDestination == AppDestination.HOME) {
                  renderHomeSearchBar()
                }

                if (currentDestination != AppDestination.HOME) {
                  if (platformSpec.isIosAesthetic) {
                    IosFloatingTabDock(
                      currentDestination = currentDestination,
                      onSelectDestination = { searchViewModel.setDestination(it) },
                      isLiquidGlassBeta = liquidGlassBeta,
                    )
                  } else if (liquidGlassBeta) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .background(
                          Brush.verticalGradient(
                            colors = listOf(
                              Color.White.copy(alpha = 0.20f),
                              MaterialTheme.colorScheme.surface.copy(alpha = 0.12f),
                              Color.White.copy(alpha = 0.06f),
                            )
                          )
                        )
                        .border(
                          width = 1.dp,
                          brush = Brush.horizontalGradient(
                            colors = listOf(
                              Color.White.copy(alpha = 0.50f),
                              MaterialTheme.colorScheme.primary.copy(alpha = 0.40f),
                              Color.White.copy(alpha = 0.50f),
                            )
                          ),
                          shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        )
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    ) {
                      NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        modifier = Modifier.testTag("bottom_dashboard_bar"),
                      ) {
                        NavigationBarItem(
                          selected = currentDestination == AppDestination.HOME,
                          onClick = { searchViewModel.setDestination(AppDestination.HOME) },
                          icon = {
                            Icon(
                              imageVector = Icons.Default.Home,
                              contentDescription = "Home",
                            )
                          },
                          label = { Text("Home") },
                          modifier = Modifier.testTag("dashboard_home_tab"),
                        )

                        NavigationBarItem(
                          selected = currentDestination == AppDestination.PROFILE,
                          onClick = { searchViewModel.setDestination(AppDestination.PROFILE) },
                          icon = {
                            Icon(
                              imageVector = Icons.Default.Person,
                              contentDescription = "Profile",
                            )
                          },
                          label = { Text("Profile") },
                          modifier = Modifier.testTag("dashboard_profile_tab"),
                        )
                      }
                    }
                  } else {
                    NavigationBar(
                      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                      modifier = Modifier.testTag("bottom_dashboard_bar"),
                    ) {
                      NavigationBarItem(
                        selected = currentDestination == AppDestination.HOME,
                        onClick = { searchViewModel.setDestination(AppDestination.HOME) },
                        icon = {
                          Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                          )
                        },
                        label = { Text("Home") },
                        modifier = Modifier.testTag("dashboard_home_tab"),
                      )

                      NavigationBarItem(
                        selected = currentDestination == AppDestination.PROFILE,
                        onClick = { searchViewModel.setDestination(AppDestination.PROFILE) },
                        icon = {
                          Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                          )
                        },
                        label = { Text("Profile") },
                        modifier = Modifier.testTag("dashboard_profile_tab"),
                      )
                    }
                  }
                }
              }
            }
          },
        ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .imePadding(),
        ) {
          Row(modifier = Modifier.fillMaxSize()) {
            // On Tablet ("Tab") and Desktop ("Computer"), display the Left Navigation Rail / Command Sidebar
            if (platformSpec.isWideScreen) {
              AdaptiveLeftNavigationSidebar(
                currentDestination = currentDestination,
                spec = platformSpec,
                historyCount = history.size,
                isChatsOpen = showHomeChatsPage,
                isLiquidGlassBeta = liquidGlassBeta,
              onSelectDestination = { dest ->
                if (dest == AppDestination.HOME) {
                  showHomeChatsPage = false
                }
                searchViewModel.setDestination(dest)
              },
              onToggleChats = {
                searchViewModel.setDestination(AppDestination.HOME)
                showHomeChatsPage = !showHomeChatsPage
              },
              onNewSearch = {
                searchViewModel.setDestination(AppDestination.HOME)
                showHomeChatsPage = false
                queryText = ""
                attachedBitmap = null
                attachedFileName = null
                attachedFileText = null
                searchViewModel.resetToHome()
              },
            )
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            when (currentDestination) {
              AppDestination.HOME -> {
                // Top Header based on Wireframe bfbd68eb-f936-4b21-9b16-53e3564aefff:
                // - Hamburger menu icon on the left
                // - Title "AI SEARCH" near the center
                // - Two icons on the right: a settings/flower icon ("control, on/off, feature setting")
                //   and a circular avatar with a "J" representing "Jarvis (Ai)"
                Surface(
                  color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                  tonalElevation = 2.dp,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_top_header"),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    // Left: Hamburger Menu Icon
                    IconButton(
                      onClick = {
                        coroutineScope.launch {
                          if (drawerState.isClosed) drawerState.open() else drawerState.close()
                        }
                      },
                      modifier = Modifier
                        .size(48.dp)
                        .testTag("header_hamburger_menu"),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open navigation menu",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(26.dp),
                      )
                    }

                    // Center: Google Gemini Model Selector Dropdown Pill
                    Box {
                      Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                          .clip(RoundedCornerShape(50))
                          .clickable { showModelPickerMenu = true }
                          .testTag("gemini_model_selector_pill"),
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF4285F4),
                            modifier = Modifier.size(18.dp),
                          )
                          Text(
                            text = selectedAiModel.providerBrand,
                            style = MaterialTheme.typography.titleMedium.copy(
                              fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                          )
                          Text(
                            text = selectedAiModel.shortBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                          )
                          Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Select AI Model",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                          )
                        }
                      }

                      DropdownMenu(
                        expanded = showModelPickerMenu,
                        onDismissRequest = { showModelPickerMenu = false },
                        modifier = Modifier.heightIn(max = 440.dp),
                      ) {
                        GeminiAiModel.entries.forEach { modelOption ->
                          DropdownMenuItem(
                            text = {
                              Column {
                                Row(
                                  verticalAlignment = Alignment.CenterVertically,
                                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                  Text(
                                    text = modelOption.displayName,
                                    fontWeight = if (modelOption == selectedAiModel) FontWeight.Bold else FontWeight.Medium,
                                  )
                                  Text(
                                    text = "• ${modelOption.providerBrand}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                  )
                                }
                                Text(
                                  text = modelOption.subtitle,
                                  style = MaterialTheme.typography.labelSmall,
                                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                              }
                            },
                            leadingIcon = {
                              Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (modelOption == selectedAiModel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                              )
                            },
                            onClick = {
                              showModelPickerMenu = false
                              searchViewModel.selectAiModel(modelOption)
                            },
                          )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                          text = {
                            Column {
                              Text(
                                text = if (isDeepResearchEnabled) "Deep Research • Active" else "Enable Deep Research",
                                fontWeight = FontWeight.Bold,
                                color = if (isDeepResearchEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                              )
                              Text(
                                text = "Multi-step executive research report",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                              )
                            }
                          },
                          leadingIcon = {
                            Icon(
                              imageVector = Icons.Default.Search,
                              contentDescription = null,
                              tint = if (isDeepResearchEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                          },
                          onClick = {
                            showModelPickerMenu = false
                            searchViewModel.toggleDeepResearch()
                          },
                        )
                      }
                    }

                    // Right side kept clean (Setting, Plus, and Live Search buttons removed from top dashboard)
                    Spacer(modifier = Modifier.size(48.dp))
                  }
                }
              }



              AppDestination.PROFILE -> {
                // Profile page has its own top header with the circular Settings icon in the top-right corner
              }
            }

            // Offline Banner if disconnected
            if (!isOnline) {
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = "Offline — Smart local synthesis active.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
              }
            }

            // Main Body Content per Dashboard Tab
            when (currentDestination) {
              AppDestination.HOME -> {
                Row(
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier
                      .weight(1f)
                      .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                      contentAlignment = Alignment.Center,
                    ) {
                      AnimatedContent(
                        targetState = showHomeChatsPage,
                        label = "homeMainOrChatsPage",
                        modifier = Modifier.fillMaxSize(),
                      ) { isChatsOpen ->
                        if (isChatsOpen) {
                          // =========================================================================
                          // HOME FEATURE: CHATS PAGE (Recent Searches & Saved AI Responses)
                          // =========================================================================
                          HomeChatsPage(
                            chats = history,
                            onSelectChat = { item ->
                              showHomeChatsPage = false
                              searchViewModel.selectHistoryItem(item)
                            },
                            onReRunSearch = { queryToRun ->
                              showHomeChatsPage = false
                              queryText = ""
                              focusManager.clearFocus()
                              searchViewModel.submitQuery(rawQuery = queryToRun)
                            },
                            onDeleteChat = { itemId ->
                              searchViewModel.deleteHistoryItem(itemId)
                            },
                            onStartNewChat = {
                              showHomeChatsPage = false
                              queryText = ""
                              searchViewModel.resetToHome()
                            },
                            onClearChats = {
                              searchViewModel.clearAllHistory()
                            },
                            onBackToHome = {
                              showHomeChatsPage = false
                            },
                          )
                        } else {
                          if (activeChatTurns.isNotEmpty() || uiState !is SearchUiState.Idle) {
                            val chatListState = rememberLazyListState()

                            LaunchedEffect(activeChatTurns.size, uiState) {
                              val inFlightCount = if (uiState is SearchUiState.Loading || uiState is SearchUiState.Streaming || uiState is SearchUiState.Error) 1 else 0
                              val totalCount = activeChatTurns.size + inFlightCount
                              if (totalCount > 0) {
                                chatListState.animateScrollToItem(totalCount - 1)
                              }
                            }

                            LazyColumn(
                              state = chatListState,
                              modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = platformSpec.contentMaxWidth),
                              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                              verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                              items(activeChatTurns, key = { it.id }) { turnItem ->
                                AnswerCardSection(
                                  answer = turnItem,
                                  isSpeaking = isHomeSpeaking && lastHomeSpokenId == turnItem.id,
                                  onSpeakClick = { textToSpeak ->
                                    val tts = homeTtsRef.value
                                    if (tts != null && isHomeTtsReady) {
                                      if (isHomeSpeaking && lastHomeSpokenId == turnItem.id) {
                                        tts.stop()
                                        isHomeSpeaking = false
                                      } else {
                                        configureMaleVoice(
                                          engine = tts,
                                          moodPitch = aiVoiceGender.defaultPitch,
                                          moodRate = aiVoiceGender.defaultRate,
                                          textToSpeak = textToSpeak,
                                          voiceGender = aiVoiceGender,
                                          voiceStyle = aiVoiceStyle,
                                        )
                                        isHomeSpeaking = true
                                        lastHomeSpokenId = turnItem.id
                                        speakSpeechChunks(
                                          engine = tts,
                                          text = textToSpeak,
                                          utterancePrefix = "home_manual_${turnItem.id}",
                                        )
                                      }
                                    }
                                  },
                                  onFollowUpClick = { followUpQuestion ->
                                    homeTtsRef.value?.stop()
                                    isHomeSpeaking = false
                                    queryText = ""
                                    focusManager.clearFocus()
                                    searchViewModel.submitQuery(followUpQuestion)
                                  },
                                  onCopyClick = { textToCopy ->
                                    copyToClipboard(context, textToCopy)
                                  },
                                  onShareClick = { textToShare ->
                                    shareAnswerText(context, turnItem.query, textToShare)
                                  },
                                  onNewSearchClick = {
                                    homeTtsRef.value?.stop()
                                    isHomeSpeaking = false
                                    queryText = ""
                                    searchViewModel.startNewChat()
                                  },
                                  onRefreshClick = {
                                    homeTtsRef.value?.stop()
                                    isHomeSpeaking = false
                                    searchViewModel.submitQuery(turnItem.query)
                                  },
                                  onModifyResponseClick = { styleInstruction ->
                                    homeTtsRef.value?.stop()
                                    isHomeSpeaking = false
                                    searchViewModel.modifyResponse(turnItem, styleInstruction)
                                  },
                                  onOpenCanvasClick = { canvasTarget ->
                                    searchViewModel.openInCanvas(canvasTarget)
                                  },
                                )
                              }

                              when (val inFlightState = uiState) {
                                is SearchUiState.Loading -> {
                                  item(key = "in_flight_loading_${inFlightState.query}") {
                                    Column(
                                      modifier = Modifier.fillMaxWidth(),
                                      verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                      Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                      ) {
                                        Surface(
                                          shape = RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                                          color = MaterialTheme.colorScheme.primaryContainer,
                                          tonalElevation = 2.dp,
                                          modifier = Modifier
                                            .widthIn(max = 340.dp)
                                            .testTag("user_query_bubble"),
                                        ) {
                                          Text(
                                            text = inFlightState.query,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                          )
                                        }
                                      }

                                      AiTypingIndicatorCard(
                                        query = inFlightState.query,
                                        aiName = aiName,
                                        cornerRadius = platformSpec.cardCornerRadius,
                                      )
                                    }
                                  }
                                }

                                is SearchUiState.Streaming -> {
                                  item(key = "in_flight_streaming_${inFlightState.query}") {
                                    Column(
                                      modifier = Modifier.fillMaxWidth(),
                                      verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                      Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                      ) {
                                        Surface(
                                          shape = RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                                          color = MaterialTheme.colorScheme.primaryContainer,
                                          tonalElevation = 2.dp,
                                          modifier = Modifier
                                            .widthIn(max = 340.dp)
                                            .testTag("user_query_bubble"),
                                        ) {
                                          Text(
                                            text = inFlightState.query,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                          )
                                        }
                                      }

                                      StreamingProgressCard(
                                        query = inFlightState.query,
                                        partialText = inFlightState.partialText,
                                        aiName = aiName,
                                      )
                                    }
                                  }
                                }

                                is SearchUiState.Error -> {
                                  item(key = "in_flight_error_${inFlightState.query}") {
                                    Column(
                                      modifier = Modifier.fillMaxWidth(),
                                      verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                      Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                      ) {
                                        Surface(
                                          shape = RoundedCornerShape(topStart = 20.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                                          color = MaterialTheme.colorScheme.primaryContainer,
                                          tonalElevation = 2.dp,
                                          modifier = Modifier
                                            .widthIn(max = 340.dp)
                                            .testTag("user_query_bubble"),
                                        ) {
                                          Text(
                                            text = inFlightState.query,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                          )
                                        }
                                      }

                                      ErrorStateCard(
                                        query = inFlightState.query,
                                        message = inFlightState.message,
                                        onRetry = {
                                          searchViewModel.submitQuery(
                                            rawQuery = inFlightState.query,
                                            attachedBitmap = attachedBitmap,
                                            attachedFileText = attachedFileText,
                                            attachedFileName = attachedFileName,
                                          )
                                        },
                                      )
                                    }
                                  }
                                }

                                else -> Unit
                              }
                            }
                          } else {
                            // Google Gemini New Chat Page on Home Screen (shown immediately when app opens, no center logo icon)
                            Column(
                              horizontalAlignment = Alignment.CenterHorizontally,
                              verticalArrangement = Arrangement.Center,
                              modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = platformSpec.contentMaxWidth)
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .verticalScroll(rememberScrollState())
                                .testTag("home_new_chat_page"),
                            ) {
                              // Google Gemini Signature Blue-Purple-Rose Gradient Greeting
                              Text(
                                text = if (username.isNotBlank() && username != "User") "Hello, $username" else "Hello there",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                  letterSpacing = 0.2.sp,
                                  fontWeight = FontWeight.Bold,
                                  brush = Brush.linearGradient(
                                    colors = listOf(
                                      Color(0xFF4285F4),
                                      Color(0xFF9B72CB),
                                      Color(0xFFD96570),
                                    )
                                  ),
                                ),
                                textAlign = TextAlign.Center,
                              )

                              Spacer(modifier = Modifier.height(6.dp))

                              Text(
                                text = "How can I help you today?",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("home_center_username_text"),
                              )

                              Spacer(modifier = Modifier.height(16.dp))

                              // Google Gemini Action Chips Row (Create image, Summarize text, Help me write, Code, Brainstorm, Deep Research)
                              val geminiActionChips = listOf(
                                Triple("Create image", Icons.Default.PhotoLibrary, "Design a vivid visual concept and detailed scene breakdown for a futuristic eco-city"),
                                Triple("Summarize text", Icons.Default.Description, "Summarize recent tech & AI breakthroughs into key executive bullet points"),
                                Triple("Help me write", Icons.Default.Edit, "Help me write a polished, persuasive product launch announcement email"),
                                Triple("Code", Icons.Default.Code, "Write a Python program for Binary Search"),
                                Triple("Brainstorm", Icons.Default.Lightbulb, "Brainstorm 5 high-impact AI startup ideas that solve everyday problems"),
                                Triple("Deep Research", Icons.Default.Search, "[Deep Research] Conduct a comprehensive multi-angle technical analysis of Quantum Computing and AI"),
                              )

                              LazyRow(
                                modifier = Modifier
                                  .fillMaxWidth()
                                  .testTag("gemini_action_chips_row"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                              ) {
                                itemsIndexed(geminiActionChips) { idx, (label, chipIcon, chipPrompt) ->
                                  Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier
                                      .clip(RoundedCornerShape(18.dp))
                                      .clickable {
                                        queryText = ""
                                        searchViewModel.submitQuery(chipPrompt)
                                      }
                                      .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(18.dp),
                                      )
                                      .testTag("gemini_action_chip_$idx"),
                                  ) {
                                    Row(
                                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                      verticalAlignment = Alignment.CenterVertically,
                                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                      Icon(
                                        imageVector = chipIcon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                      )
                                      Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                      )
                                    }
                                  }
                                }
                              }

                              Spacer(modifier = Modifier.height(10.dp))

                              // Google Gemini Gems Bar (All-Round Gemini, Coding Partner, Brainstormer, Learning Coach, Writing Editor)
                              LazyRow(
                                modifier = Modifier
                                  .fillMaxWidth()
                                  .testTag("gemini_gems_selector_row"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                              ) {
                                items(GeminiGem.entries, key = { it.id }) { gem ->
                                  val isSelected = gem == selectedGem
                                  Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                      .clip(RoundedCornerShape(50))
                                      .clickable { searchViewModel.selectGem(gem) }
                                      .border(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(50),
                                      )
                                      .testTag("home_gem_chip_${gem.id}"),
                                  ) {
                                    Row(
                                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                      verticalAlignment = Alignment.CenterVertically,
                                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                      Icon(
                                        imageVector = when (gem) {
                                          GeminiGem.DEFAULT -> Icons.Default.AutoAwesome
                                          GeminiGem.CODING_PARTNER -> Icons.Default.Code
                                          GeminiGem.BRAINSTORMER -> Icons.Default.Lightbulb
                                          GeminiGem.LEARNING_COACH -> Icons.Default.School
                                          GeminiGem.WRITING_EDITOR -> Icons.Default.Edit
                                        },
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp),
                                      )
                                      Text(
                                        text = gem.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                      )
                                    }
                                  }
                                }
                              }

                              Spacer(modifier = Modifier.height(10.dp))

                              // Google Gemini @Extensions Row (@YouTube, @Workspace, @Maps, @Flights, @Utilities)
                              LazyRow(
                                modifier = Modifier
                                  .fillMaxWidth()
                                  .testTag("gemini_extensions_row"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                              ) {
                                items(GeminiExtension.entries, key = { it.id }) { ext ->
                                  Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                      .clip(RoundedCornerShape(50))
                                      .clickable {
                                        queryText = "${ext.mentionTag} "
                                      }
                                      .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(50),
                                      )
                                      .testTag("home_extension_chip_${ext.id}"),
                                  ) {
                                    Row(
                                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                      verticalAlignment = Alignment.CenterVertically,
                                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                      Text(
                                        text = ext.mentionTag,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                      )
                                      Text(
                                        text = ext.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                      )
                                    }
                                  }
                                }
                              }

                              Spacer(modifier = Modifier.height(14.dp))

                              // Google Gemini-style "Live Ask • Talk or Show Camera" Action Pill
                              Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                tonalElevation = 4.dp,
                                modifier = Modifier
                                  .clip(RoundedCornerShape(50))
                                  .clickable {
                                    try {
                                      homeSpeechRecognizer?.stopListening()
                                    } catch (_: Exception) {
                                    }
                                    isHomeListeningMic = false
                                    startLiveAskWithCamera = false
                                    showLiveAskOverlay = true
                                  }
                                  .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(50),
                                  )
                                  .testTag("home_go_live_pill"),
                              ) {
                                Row(
                                  modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                  verticalAlignment = Alignment.CenterVertically,
                                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                  Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp),
                                  )
                                  Text(
                                    text = "$aiName Live • Talk or Share Camera",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                  )
                                  Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                  )
                                }
                              }

                              Spacer(modifier = Modifier.height(10.dp))

                              // Interactive Wake Words Status & Studio Pill ("Hey Gemini" / "Ok Gemini")
                              Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier
                                  .clip(RoundedCornerShape(50))
                                  .clickable { showWakeWordsDialog = true }
                                  .border(
                                    width = 1.dp,
                                    color = if (wakeWordEnabled) {
                                      MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    } else {
                                      MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    },
                                    shape = RoundedCornerShape(50),
                                  )
                                  .testTag("home_wake_words_pill"),
                              ) {
                                Row(
                                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                  verticalAlignment = Alignment.CenterVertically,
                                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                  Icon(
                                    imageVector = Icons.Default.Hearing,
                                    contentDescription = null,
                                    tint = if (wakeWordEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                  )
                                  Text(
                                    text = if (wakeWordEnabled) {
                                      "Wake Word: \"$customWakeWord\" • Active"
                                    } else {
                                      "Wake Words Paused • Tap to Enable"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                  )
                                  Text(
                                    text = "Customize",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                  )
                                }
                              }
                            }
                          }
                        }
                      }
                    }

                    // On Tablet ("Tab") & Computer ("Desktop"), render the Search Bar inside the main workspace pane
                    if (platformSpec.isWideScreen) {
                      renderHomeSearchBar()
                    }
                  }

                  // On Tablet ("Tab") & Computer ("Desktop"), display the Live Recent Searches & Controls Supporting Pane
                  if (platformSpec.isWideScreen && !showHomeChatsPage) {
                    AdaptiveHomeSupportingPane(
                      history = history,
                      isComputerWorkstation = platformSpec.isComputerWorkstation,
                      onSelectChat = { item ->
                        searchViewModel.selectHistoryItem(item)
                      },
                      onReRunSearch = { queryToRun ->
                        queryText = ""
                        focusManager.clearFocus()
                        searchViewModel.submitQuery(rawQuery = queryToRun)
                      },
                      onCopyAnswer = { textToCopy ->
                        copyToClipboard(context, textToCopy)
                      },
                      onOpenFullChatsPage = {
                        showHomeChatsPage = true
                      },
                    )
                  }
                }
              }



              AppDestination.PROFILE -> {
                ProfileSettingsScreen(
                  currentUsername = username,
                  currentBio = userBio,
                  selectedAiModel = selectedAiModel,
                  selectedSearchMode = searchMode,
                  selectedTargetLanguage = targetLanguage,
                  supportedLanguages = searchViewModel.supportedTranslationLanguages,
                  voiceReadAloud = voiceReadAloud,
                  aiVoiceGender = aiVoiceGender,
                  aiVoiceStyle = aiVoiceStyle,
                  onSelectAiVoiceGender = { gender ->
                    searchViewModel.setAiVoiceGender(context, gender)
                  },
                  onSelectAiVoiceStyle = { style ->
                    searchViewModel.setAiVoiceStyle(context, style)
                  },
                  onTestAiVoice = { gender ->
                    searchViewModel.setAiVoiceGender(context, gender)
                    if (isHomeTtsReady) {
                      homeTtsRef.value?.let { tts ->
                        val sampleText = if (gender == AiVoiceGender.FEMALE) {
                          "Hello! Female AI voice (${aiVoiceStyle.label}) is active and ready to assist you."
                        } else {
                          "Hello! Male AI voice (${aiVoiceStyle.label}) is active and ready to assist you."
                        }
                        configureMaleVoice(
                          engine = tts,
                          moodPitch = gender.defaultPitch,
                          moodRate = gender.defaultRate,
                          textToSpeak = sampleText,
                          voiceGender = gender,
                          voiceStyle = aiVoiceStyle,
                        )
                        isHomeSpeaking = true
                        tts.speak(
                          sampleText,
                          TextToSpeech.QUEUE_FLUSH,
                          null,
                          "settings_voice_test_${System.currentTimeMillis()}",
                        )
                      }
                    }
                  },
                  wakeWordEnabled = wakeWordEnabled,
                  customWakeWord = customWakeWord,
                  extraWakeWords = extraWakeWords,
                  wakeSensitivityLevel = wakeSensitivityLevel,
                  notificationsEnabled = notificationsEnabled,
                  isBackgroundRunning = isBackgroundRunning,
                  personas = searchViewModel.friendPersonas,
                  selectedPersona = selectedPersona,
                  selectedMood = selectedMood,
                  historyCount = history.size,
                  showSettingsScreen = showProfileSettingsSubScreen,
                  onToggleSettingsScreen = { showProfileSettingsSubScreen = it },
                  onSaveProfile = { newName, newBio ->
                    searchViewModel.updateProfile(context, newName, newBio)
                  },
                  onSelectAiModel = { searchViewModel.selectAiModel(it) },
                  onSelectSearchMode = { searchViewModel.setSearchMode(it) },
                  onSelectTargetLanguage = { searchViewModel.setTargetLanguage(it) },
                  onToggleVoiceReadAloud = { searchViewModel.setVoiceReadAloud(it) },
                  onUpdateWakeWordSettings = { enabled, phrase, sensitivity ->
                    searchViewModel.updateWakeWordSettings(context, enabled, phrase, sensitivity)
                  },
                  onAddExtraWakeWord = { newPhrase ->
                    searchViewModel.addCustomWakePhrase(context, newPhrase)
                  },
                  onRemoveExtraWakeWord = { phrase ->
                    searchViewModel.removeCustomWakePhrase(context, phrase)
                  },
                  onToggleNotifications = { enabled ->
                    searchViewModel.setNotificationsEnabled(context, enabled)
                  },
                  onToggleBackgroundService = { enableBg ->
                    if (enableBg) {
                      JarvisAssistantManager.startBackgroundService(context)
                    } else {
                      JarvisAssistantManager.stopBackgroundService(context)
                    }
                  },
                  onSelectPersona = { searchViewModel.selectFriendPersona(it) },
                  onSelectMood = { searchViewModel.selectFriendMood(it) },
                  onClearHistory = { searchViewModel.clearAllHistory() },
                  selectedThemeMode = themeMode,
                  onSelectThemeMode = { searchViewModel.selectThemeMode(context, it) },
                  liquidGlassBeta = liquidGlassBeta,
                  onToggleLiquidGlassBeta = { searchViewModel.setLiquidGlassBeta(context, it) },
                  aiName = aiName,
                  aiNamePresets = searchViewModel.aiNamePresets,
                  onUpdateAiName = { searchViewModel.setAiName(context, it) },
                  isWideLayout = platformSpec.isWideScreen,
                  selectedPlatformMode = selectedPlatformMode,
                  effectivePlatformMode = platformSpec.effectiveMode,
                  onSelectPlatformMode = { mode ->
                    selectedPlatformMode = mode
                    AdaptivePlatformPrefs.saveMode(context, mode)
                  },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
    }
  }

    // Full-Screen Google Gemini-style Live Ask Overlay (Voice + Camera Vision)
    if (showLiveAskOverlay) {
      GeminiLiveAskOverlay(
        uiState = uiState,
        activeChatTurns = activeChatTurns,
        isSpeakingTts = isHomeSpeaking,
        aiVoiceGender = aiVoiceGender,
        initialCameraEnabled = startLiveAskWithCamera,
        isLiquidGlassBeta = liquidGlassBeta,
        aiName = aiName,
        onToggleVoiceGender = {
          val nextGender = if (aiVoiceGender == AiVoiceGender.FEMALE) {
            AiVoiceGender.MALE
          } else {
            AiVoiceGender.FEMALE
          }
          searchViewModel.setAiVoiceGender(context, nextGender)
        },
        onStopTts = {
          homeTtsRef.value?.stop()
          isHomeSpeaking = false
        },
        onReplayLastAnswerTts = { textToSpeak ->
          val tts = homeTtsRef.value
          if (tts != null && isHomeTtsReady) {
            configureMaleVoice(
              engine = tts,
              moodPitch = aiVoiceGender.defaultPitch,
              moodRate = aiVoiceGender.defaultRate,
              textToSpeak = textToSpeak,
              voiceGender = aiVoiceGender,
              voiceStyle = aiVoiceStyle,
            )
            isHomeSpeaking = true
            speakSpeechChunks(
              engine = tts,
              text = textToSpeak,
              utterancePrefix = "live_replay_${System.currentTimeMillis()}",
            )
          }
        },
        onSubmitLiveAsk = { liveQuery, liveCameraBitmap ->
          searchViewModel.submitLiveAskQuery(
            rawQuery = liveQuery,
            cameraBitmap = liveCameraBitmap,
          )
        },
        onDismiss = {
          homeTtsRef.value?.stop()
          isHomeSpeaking = false
          showLiveAskOverlay = false
          startLiveAskWithCamera = false
        },
      )
    }

    // Wake Words Studio Dialog (Accessible from Home Pill & Navigation Drawer)
    if (showWakeWordsDialog) {
      WakeWordsStudioDialog(
        aiName = aiName,
        wakeWordEnabled = wakeWordEnabled,
        customWakeWord = customWakeWord,
        extraWakeWords = extraWakeWords,
        wakeSensitivityLevel = wakeSensitivityLevel,
        isBackgroundRunning = isBackgroundRunning,
        onUpdateWakeWordSettings = { enabled, phrase, sensitivity ->
          searchViewModel.updateWakeWordSettings(context, enabled, phrase, sensitivity)
        },
        onAddExtraWakeWord = { newPhrase ->
          searchViewModel.addCustomWakePhrase(context, newPhrase)
        },
        onRemoveExtraWakeWord = { phrase ->
          searchViewModel.removeCustomWakePhrase(context, phrase)
        },
        onToggleBackgroundService = { enableBg ->
          if (enableBg) {
            JarvisAssistantManager.startBackgroundService(context)
          } else {
            JarvisAssistantManager.stopBackgroundService(context)
          }
        },
        onRunTestWakeCommand = { phraseToRun ->
          showWakeWordsDialog = false
          searchViewModel.setDestination(AppDestination.HOME)
          showHomeChatsPage = false
          searchViewModel.submitQuery(rawQuery = phraseToRun)
        },
        onSpeakWakeWordNow = {
          showWakeWordsDialog = false
          val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
          ) == PackageManager.PERMISSION_GRANTED
          if (hasMic) {
            startHomeVoiceListening()
          } else {
            homeMicPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
          }
        },
        onDismiss = { showWakeWordsDialog = false },
      )
    }

    // Google Gemini Canvas Interactive Workspace Dialog
    activeCanvasAnswer?.let { canvasAnswer ->
      GeminiCanvasDialog(
        canvasAnswer = canvasAnswer,
        onSaveCanvas = { newTitle, newBody ->
          searchViewModel.updateCanvasContent(newTitle, newBody)
        },
        onAskGeminiTransform = { transformPrompt ->
          searchViewModel.closeCanvas()
          searchViewModel.submitQuery(transformPrompt)
        },
        onCopyCanvas = { textToCopy ->
          copyToClipboard(context, textToCopy)
        },
        onDismiss = { searchViewModel.closeCanvas() },
      )
    }

    // Google Gemini Saved Info (Memory) Dialog
    if (showSavedInfoDialog) {
      GeminiSavedInfoDialog(
        savedMemories = savedInfoMemories,
        onAddMemory = { newMem ->
          searchViewModel.addSavedInfoMemory(context, newMem)
        },
        onRemoveMemory = { mem ->
          searchViewModel.removeSavedInfoMemory(context, mem)
        },
        onDismiss = { showSavedInfoDialog = false },
      )
    }
  }
}

@Composable
private fun WakeWordsStudioDialog(
  aiName: String = "Gemini",
  wakeWordEnabled: Boolean,
  customWakeWord: String,
  extraWakeWords: List<String>,
  wakeSensitivityLevel: Int,
  isBackgroundRunning: Boolean,
  onUpdateWakeWordSettings: (Boolean, String, Int) -> Unit,
  onAddExtraWakeWord: (String) -> Unit,
  onRemoveExtraWakeWord: (String) -> Unit,
  onToggleBackgroundService: (Boolean) -> Unit,
  onRunTestWakeCommand: (String) -> Unit,
  onSpeakWakeWordNow: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var editedPrimary by rememberSaveable(customWakeWord) { mutableStateOf(customWakeWord) }
  var extraInput by rememberSaveable { mutableStateOf("") }
  var testInput by rememberSaveable(aiName) { mutableStateOf("Hey $aiName what is the speed of light") }

  val (testMatched, testExtractedCommand) = remember(
    testInput,
    editedPrimary,
    extraWakeWords,
    wakeSensitivityLevel,
    aiName,
  ) {
    AdvancedWakeWordMatcher.matchWakePhrase(
      spokenTranscript = testInput,
      primaryCustomWake = editedPrimary,
      additionalWakes = extraWakeWords,
      sensitivityLevel = wakeSensitivityLevel,
      activeAiName = aiName,
    )
  }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(28.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("wake_words_studio_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header Row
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
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(
                    colors = listOf(
                      Color(0xFF4285F4),
                      Color(0xFF9B72CB),
                      Color(0xFFD96570),
                    )
                  )
                ),
            ) {
              Icon(
                imageVector = Icons.Default.Hearing,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
            Column {
              Text(
                text = "$aiName Wake Words",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Say \"Hey $aiName\", \"Ok $aiName\", or custom phrase",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("wake_dialog_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close Wake Words Studio",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Master Wake Word Switch & 24/7 Background Switch
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Enable Hands-Free Wake Words",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Active trigger: \"$editedPrimary\"",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Switch(
            checked = wakeWordEnabled,
            onCheckedChange = { enabled ->
              onUpdateWakeWordSettings(enabled, editedPrimary, wakeSensitivityLevel)
            },
            modifier = Modifier.testTag("wake_dialog_master_switch"),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "24/7 Background Wake Listener",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (isBackgroundRunning) "Listening in background" else "Keep Gemini listening when screen is minimized",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = isBackgroundRunning,
            onCheckedChange = onToggleBackgroundService,
            modifier = Modifier.testTag("wake_dialog_bg_switch"),
          )
        }

        // 1-Tap Wake Word Presets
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
          AdvancedWakeWordMatcher.buildPresetWakePhrases(aiName).forEachIndexed { idx, preset ->
            val isSelected = editedPrimary.equals(preset, ignoreCase = true)
            FilterChip(
              selected = isSelected,
              onClick = {
                editedPrimary = preset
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
              modifier = Modifier.testTag("wake_dialog_preset_$idx"),
            )
          }
        }

        // Custom Wake Word Input
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = editedPrimary,
            onValueChange = { editedPrimary = it },
            label = { Text("Custom Primary Wake Word") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("wake_dialog_custom_input"),
          )
          Button(
            onClick = {
              onUpdateWakeWordSettings(wakeWordEnabled, editedPrimary, wakeSensitivityLevel)
              Toast.makeText(context, "Saved wake word: \"$editedPrimary\"", Toast.LENGTH_SHORT).show()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("wake_dialog_save_button"),
          ) {
            Text("Save")
          }
        }

        // Add Extra Multi-Trigger Wake Phrase
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = extraInput,
            onValueChange = { extraInput = it },
            label = { Text("Add Extra Trigger (e.g. 'Ok Gemini')") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("wake_dialog_extra_input"),
          )
          IconButton(
            onClick = {
              val clean = extraInput.trim()
              if (clean.isNotEmpty()) {
                onAddExtraWakeWord(clean)
                extraInput = ""
              }
            },
            modifier = Modifier.testTag("wake_dialog_add_extra_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Add Extra Trigger",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }

        if (extraWakeWords.isNotEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            extraWakeWords.forEach { phrase ->
              Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.clip(RoundedCornerShape(50)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = phrase,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove $phrase",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                      .size(14.dp)
                      .clickable { onRemoveExtraWakeWord(phrase) },
                  )
                }
              }
            }
          }
        }

        // Sensitivity Level
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            1 to "Standard",
            2 to "High (Accent)",
            3 to "Ultra (Instant)",
          ).forEach { (lvl, lbl) ->
            FilterChip(
              selected = wakeSensitivityLevel == lvl,
              onClick = {
                onUpdateWakeWordSettings(wakeWordEnabled, editedPrimary, lvl)
              },
              label = { Text(lbl) },
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Live Wake Word Simulator & Voice Trigger
        Text(
          text = "Live Wake Word Tester",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
          value = testInput,
          onValueChange = { testInput = it },
          label = { Text("Test Wake Phrase") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("wake_dialog_test_input"),
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (testMatched) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
          } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = if (testMatched) "✅ WAKE WORD DETECTED" else "⚪ NO WAKE WORD DETECTED",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = if (testMatched) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = if (testMatched) {
                if (testExtractedCommand.isNotBlank()) {
                  "Command: \"$testExtractedCommand\""
                } else {
                  "Standalone Wake Word — Launches Gemini Live"
                }
              } else {
                "Start phrase with \"$editedPrimary\" or \"Ok Gemini\""
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onRunTestWakeCommand(testInput) },
            shape = RoundedCornerShape(50),
            modifier = Modifier
              .weight(1f)
              .testTag("wake_dialog_run_test_button"),
          ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Test Phrase")
          }

          Button(
            onClick = onSpeakWakeWordNow,
            shape = RoundedCornerShape(50),
            modifier = Modifier
              .weight(1f)
              .testTag("wake_dialog_speak_now_button"),
          ) {
            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Speak Now")
          }
        }
      }
    }
  }
}

@Composable
private fun HomeChatsPage(
  chats: List<AnswerPayload>,
  onSelectChat: (AnswerPayload) -> Unit,
  onReRunSearch: (String) -> Unit,
  onDeleteChat: (String) -> Unit,
  onStartNewChat: () -> Unit,
  onClearChats: () -> Unit,
  onBackToHome: () -> Unit,
) {
  val context = LocalContext.current
  var filterQuery by rememberSaveable { mutableStateOf("") }
  var expandedChatId by rememberSaveable { mutableStateOf<String?>(null) }

  val filteredChats = remember(chats, filterQuery) {
    val q = filterQuery.trim().lowercase(Locale.ROOT)
    if (q.isEmpty()) {
      chats
    } else {
      chats.filter { item ->
        item.query.lowercase(Locale.ROOT).contains(q) ||
          item.headline.lowercase(Locale.ROOT).contains(q) ||
          item.bodyText.lowercase(Locale.ROOT).contains(q) ||
          item.category.lowercase(Locale.ROOT).contains(q)
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .widthIn(max = 680.dp)
      .padding(horizontal = 20.dp, vertical = 10.dp)
      .testTag("home_chats_page"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Top Header Row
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
          onClick = onBackToHome,
          modifier = Modifier.testTag("home_chats_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to Home",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
        Column {
          Text(
            text = "Chats",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Recent Searches & AI Responses",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = onStartNewChat,
          shape = RoundedCornerShape(50),
          modifier = Modifier.testTag("home_new_chat_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("New Chat")
        }
        if (chats.isNotEmpty()) {
          OutlinedButton(
            onClick = onClearChats,
            shape = RoundedCornerShape(50),
            modifier = Modifier.testTag("home_clear_chats_button"),
          ) {
            Icon(
              imageVector = Icons.Default.DeleteSweep,
              contentDescription = "Clear All Recent Searches",
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }

    // =========================================================================
    // RECENT SEARCHES SECTION
    // =========================================================================
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .testTag("recent_searches_section"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Section Header + Count Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(30.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Column {
            Text(
              text = "Recent Searches",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Tap any inquiry to revisit its full AI response or re-ask",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = "${filteredChats.size} Saved",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      if (chats.isNotEmpty()) {
        // Search / Filter Input over Recent Inquiries & AI Responses
        OutlinedTextField(
          value = filterQuery,
          onValueChange = { filterQuery = it },
          placeholder = {
            Text(
              text = "Filter recent searches & AI responses...",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = "Search Recent Inquiries",
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          trailingIcon = {
            if (filterQuery.isNotEmpty()) {
              IconButton(
                onClick = { filterQuery = "" },
                modifier = Modifier.testTag("recent_searches_clear_filter_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = "Clear Filter",
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_searches_filter_input"),
        )

        // Quick 1-Tap Recent Inquiry Chips Row
        LazyRow(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("recent_searches_chips_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          itemsIndexed(chats.take(10), key = { _, item -> "chip_${item.id}" }) { idx, item ->
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onSelectChat(item) }
                .border(
                  width = 1.dp,
                  color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                  shape = RoundedCornerShape(50),
                )
                .testTag("recent_search_chip_$idx"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.History,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = item.query,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.widthIn(max = 200.dp),
                )
              }
            }
          }
        }
      }

      if (chats.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                  )
                }
              }
              Text(
                text = "No Recent Searches Yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Ask any question in the search bar below or tap the Mic. Your recent inquiries and AI responses will appear here for quick revisiting.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else if (filteredChats.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "No matching recent searches for \"$filterQuery\"",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedButton(
              onClick = { onReRunSearch(filterQuery) },
              shape = RoundedCornerShape(50),
              modifier = Modifier.testTag("recent_searches_ask_new_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Ask AI: \"$filterQuery\"")
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          itemsIndexed(filteredChats, key = { _, item -> item.id }) { idx, chatItem ->
            val timeFormatted = remember(chatItem.timestampMillis) {
              SimpleDateFormat("hh:mm a • MMM d", Locale.US).format(Date(chatItem.timestampMillis))
            }
            val isExpanded = expandedChatId == chatItem.id

            Card(
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { onSelectChat(chatItem) }
                .border(
                  width = 1.dp,
                  color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                  shape = RoundedCornerShape(20.dp),
                )
                .testTag("home_chat_item_$idx"),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                // Category Badge + Timestamp + Delete Button
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                  ) {
                    Text(
                      text = chatItem.category,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                  }

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Text(
                      text = timeFormatted,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(
                      onClick = { onDeleteChat(chatItem.id) },
                      modifier = Modifier
                        .size(28.dp)
                        .testTag("recent_search_delete_button_$idx"),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Recent Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                }

                // Previous User Inquiry
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = chatItem.query,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                }

                // AI Direct Answer Response Bubble with Copy to Clipboard Button
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalAlignment = Alignment.Top,
                    ) {
                      Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                          .padding(top = 2.dp)
                          .size(16.dp),
                      )
                      Text(
                        text = chatItem.headline,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (isExpanded) 10 else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                      )
                    }

                    // 1-Tap Copy to Clipboard Button inside AI Response Bubble
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.End,
                    ) {
                      Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier
                          .clip(RoundedCornerShape(50))
                          .clickable {
                            copyToClipboard(
                              context,
                              "${chatItem.headline}\n\n${chatItem.bodyText}".trim(),
                            )
                          }
                          .testTag("recent_search_copy_button_$idx"),
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy to Clipboard",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp),
                          )
                          Text(
                            text = "Copy to Clipboard",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                          )
                        }
                      }
                    }
                  }
                }

                // Expandable Full AI Response Preview (Key Takeaways removed)
                AnimatedVisibility(visible = isExpanded) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Text(
                      text = "FULL AI RESPONSE",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = chatItem.bodyText,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }

                // Action Row: Preview Toggle • Revisit Full Answer • Re-ask AI
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                      .clip(RoundedCornerShape(50))
                      .clickable {
                        expandedChatId = if (isExpanded) null else chatItem.id
                      }
                      .padding(horizontal = 8.dp, vertical = 6.dp)
                      .testTag("recent_search_preview_toggle_$idx"),
                  ) {
                    Icon(
                      imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                      contentDescription = if (isExpanded) "Hide AI Response" else "Preview AI Response",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = if (isExpanded) "Hide Preview" else "Preview Response",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                      onClick = { onReRunSearch(chatItem.query) },
                      shape = RoundedCornerShape(50),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                      modifier = Modifier.testTag("recent_search_rerun_button_$idx"),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Re-ask AI",
                        modifier = Modifier.size(14.dp),
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Re-ask", style = MaterialTheme.typography.labelMedium)
                    }

                    Button(
                      onClick = { onSelectChat(chatItem) },
                      shape = RoundedCornerShape(50),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                      modifier = Modifier.testTag("recent_search_revisit_button_$idx"),
                    ) {
                      Text("Revisit Answer", style = MaterialTheme.typography.labelMedium)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun GeminiCanvasDialog(
  canvasAnswer: AnswerPayload,
  onSaveCanvas: (String, String) -> Unit,
  onAskGeminiTransform: (String) -> Unit = {},
  onCopyCanvas: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var canvasTitle by remember(canvasAnswer.id) { mutableStateOf(canvasAnswer.headline) }
  var canvasBody by remember(canvasAnswer.id) { mutableStateOf(canvasAnswer.bodyText) }
  var selectedCanvasTab by remember { mutableIntStateOf(0) } // 0 = Document, 1 = Code/Outline

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Column {
            Text(
              text = "Gemini Canvas",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Interactive Document & Code Workspace",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = onDismiss) {
          Icon(imageVector = Icons.Default.Close, contentDescription = "Close Canvas")
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = selectedCanvasTab == 0,
            onClick = { selectedCanvasTab = 0 },
            label = { Text("Document Editor") },
            modifier = Modifier.testTag("canvas_tab_document"),
          )
          FilterChip(
            selected = selectedCanvasTab == 1,
            onClick = { selectedCanvasTab = 1 },
            label = { Text("Action Toolbar") },
            modifier = Modifier.testTag("canvas_tab_toolbar"),
          )
        }

        OutlinedTextField(
          value = canvasTitle,
          onValueChange = { canvasTitle = it },
          label = { Text("Canvas Title") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("canvas_title_input"),
        )

        OutlinedTextField(
          value = canvasBody,
          onValueChange = { canvasBody = it },
          label = { Text("Canvas Content (Live Edit)") },
          minLines = 8,
          maxLines = 14,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("canvas_body_input"),
        )

        Text(
          text = "Gemini Canvas AI Actions",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AssistChip(
            onClick = {
              onAskGeminiTransform("Polish and improve the writing clarity of this Canvas draft:\n\n$canvasBody")
            },
            label = { Text("Polish Writing") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            modifier = Modifier.testTag("canvas_action_polish"),
          )
          AssistChip(
            onClick = {
              onAskGeminiTransform("Summarize and condense this Canvas draft into key executive bullets:\n\n$canvasBody")
            },
            label = { Text("Make Shorter") },
            modifier = Modifier.testTag("canvas_action_shorter"),
          )
          AssistChip(
            onClick = {
              onAskGeminiTransform("Rewrite this Canvas draft in a formal executive tone:\n\n$canvasBody")
            },
            label = { Text("Executive Tone") },
            modifier = Modifier.testTag("canvas_action_formal"),
          )
          AssistChip(
            onClick = { onCopyCanvas("$canvasTitle\n\n$canvasBody") },
            label = { Text("Copy Canvas") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            modifier = Modifier.testTag("canvas_action_copy"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSaveCanvas(canvasTitle, canvasBody)
          onDismiss()
        },
        modifier = Modifier.testTag("canvas_save_button"),
      ) {
        Text("Save to Chat")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Close")
      }
    },
  )
}

@Composable
private fun GeminiSavedInfoDialog(
  savedMemories: List<String>,
  onAddMemory: (String) -> Unit,
  onRemoveMemory: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var newMemoryInput by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Memory,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column {
          Text(
            text = "Gemini Saved Info",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Things Gemini remembers across every chat",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = newMemoryInput,
            onValueChange = { newMemoryInput = it },
            placeholder = { Text("e.g., Prefer concise code examples in Kotlin") },
            singleLine = true,
            modifier = Modifier
              .weight(1f)
              .testTag("saved_info_input"),
          )
          Button(
            onClick = {
              if (newMemoryInput.isNotBlank()) {
                onAddMemory(newMemoryInput)
                newMemoryInput = ""
              }
            },
            modifier = Modifier.testTag("saved_info_add_button"),
          ) {
            Text("Save")
          }
        }

        if (savedMemories.isEmpty()) {
          Text(
            text = "No saved info yet. Add facts or preferences you want Gemini to remember.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          savedMemories.forEachIndexed { idx, memory ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("saved_info_item_$idx"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = memory,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { onRemoveMemory(memory) },
                  modifier = Modifier.size(28.dp),
                ) {
                  Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete memory",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Done")
      }
    },
  )
}

@Composable
private fun HomeBottomSearchBar(
  queryText: String,
  onQueryChange: (String) -> Unit,
  activeSearchUiState: SearchUiState = SearchUiState.Idle,
  attachedBitmap: Bitmap?,
  attachedFileName: String?,
  attachedFileText: String?,
  targetLanguage: String,
  showPlusMenu: Boolean,
  isListeningMic: Boolean,
  isDeepResearchEnabled: Boolean = false,
  isLiquidGlassBeta: Boolean = false,
  aiName: String = "Gemini",
  onToggleDeepResearch: () -> Unit = {},
  onInsertExtensionMention: (String) -> Unit = {},
  onTogglePlusMenu: (Boolean) -> Unit,
  onClearAttachment: () -> Unit,
  onPickPhoto: () -> Unit,
  onScanCamera: () -> Unit,
  onPickDocumentFile: () -> Unit,
  onOpenLiveTalkMood: () -> Unit,
  onOpenLiveAsk: (Boolean) -> Unit,
  onToggleVoiceMic: () -> Unit,
  onQuickTranslateAttachment: () -> Unit,
  onSubmitSearch: () -> Unit,
) {
  val canSubmit = queryText.isNotBlank() || attachedBitmap != null || !attachedFileText.isNullOrBlank()
  val isProcessingSearch = activeSearchUiState is SearchUiState.Loading || activeSearchUiState is SearchUiState.Streaming
  val activeQueryLabel = when (activeSearchUiState) {
    is SearchUiState.Loading -> activeSearchUiState.query
    is SearchUiState.Streaming -> activeSearchUiState.query
    else -> ""
  }

  Surface(
    color = if (isLiquidGlassBeta) Color.Transparent else MaterialTheme.colorScheme.surface,
    tonalElevation = if (isLiquidGlassBeta) 0.dp else 6.dp,
    shadowElevation = if (isLiquidGlassBeta) 0.dp else 8.dp,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
      .then(
        if (isLiquidGlassBeta) {
          Modifier.background(
            Brush.verticalGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.24f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.08f),
              )
            )
          )
        } else {
          Modifier
        }
      )
      .border(
        width = if (isLiquidGlassBeta) 1.2.dp else 1.dp,
        brush = Brush.horizontalGradient(
          colors = if (isLiquidGlassBeta) {
            listOf(
              Color.White.copy(alpha = 0.55f),
              MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
              Color.White.copy(alpha = 0.55f),
            )
          } else {
            listOf(
              MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
              MaterialTheme.colorScheme.outline.copy(alpha = 0.28f),
            )
          }
        ),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
      )
      .testTag("home_bottom_search_dashboard"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 680.dp)
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Animated AI typing banner whenever AI is processing or streaming a search query
      AnimatedVisibility(visible = isProcessingSearch) {
        AiCompactTypingBanner(
          query = activeQueryLabel,
          isStreaming = activeSearchUiState is SearchUiState.Streaming,
          aiName = aiName,
        )
      }

      // Google Gemini @Extension quick autocomplete strip when user types '@'
      AnimatedVisibility(visible = queryText.endsWith("@") || queryText.contains(" @")) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GeminiExtension.entries.forEach { ext ->
            AssistChip(
              onClick = { onInsertExtensionMention(ext.mentionTag) },
              label = { Text("${ext.mentionTag} • ${ext.title}", style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      }

      // Attachment Preview Strip (when Photo, Camera Scan, or Document/File is attached via + button)
      AnimatedVisibility(visible = attachedBitmap != null || !attachedFileName.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (attachedBitmap != null) {
              Image(
                bitmap = attachedBitmap.asImageBitmap(),
                contentDescription = "Attached preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(8.dp)),
              )
            } else {
              Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = attachedFileName ?: "Attached Media",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Tap 'Scan & Translate' or ask a question below",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Instant Scan & Translate to Target Language Pill
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onQuickTranslateAttachment() }
                .testTag("quick_translate_attachment_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Translate,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = targetLanguage,
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }

            IconButton(
              onClick = onClearAttachment,
              modifier = Modifier
                .size(32.dp)
                .testTag("remove_attachment_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove attachment",
              )
            }
          }
        }
      }

      // Bottom Search Bar Row based on Wireframe bfbd68eb-f936-4b21-9b16-53e3564aefff:
      // - (+) icon on the left to add file, photo, document
      // - Text input field containing placeholder "SEARCH"
      // - On the right side: Microphone icon for voice input and Send button represented by play/arrow icon
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // (+) icon on the left side of the input field
        Box {
          Surface(
            shape = CircleShape,
            color = if (isLiquidGlassBeta) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .clickable { onTogglePlusMenu(!showPlusMenu) }
              .testTag("plus_upload_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add file, photo, document",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp),
              )
            }
          }

          DropdownMenu(
            expanded = showPlusMenu,
            onDismissRequest = { onTogglePlusMenu(false) },
          ) {
            DropdownMenuItem(
              text = { Text("Add Document / File (PDF, TXT)") },
              leadingIcon = {
                Icon(imageVector = Icons.Default.Description, contentDescription = null)
              },
              onClick = onPickDocumentFile,
              modifier = Modifier.testTag("menu_upload_file"),
            )
            DropdownMenuItem(
              text = { Text("Add Photo / Image") },
              leadingIcon = {
                Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = null)
              },
              onClick = onPickPhoto,
              modifier = Modifier.testTag("menu_upload_photo"),
            )
            DropdownMenuItem(
              text = { Text("Scan Document (Camera OCR)") },
              leadingIcon = {
                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
              },
              onClick = onScanCamera,
              modifier = Modifier.testTag("menu_scan_camera"),
            )
            DropdownMenuItem(
              text = { Text("Gemini Live Ask (Voice & Camera)") },
              leadingIcon = {
                Icon(imageVector = Icons.Default.GraphicEq, contentDescription = null)
              },
              onClick = { onOpenLiveAsk(false) },
              modifier = Modifier.testTag("menu_live_ask"),
            )
            DropdownMenuItem(
              text = { Text("Live Ask with Camera Vision") },
              leadingIcon = {
                Icon(imageVector = Icons.Default.Videocam, contentDescription = null)
              },
              onClick = onOpenLiveTalkMood,
              modifier = Modifier.testTag("menu_live_talk_camera"),
            )
            DropdownMenuItem(
              text = {
                Text(if (isDeepResearchEnabled) "Deep Research: ON" else "Enable Deep Research")
              },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Search,
                  contentDescription = null,
                  tint = if (isDeepResearchEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              },
              onClick = {
                onToggleDeepResearch()
                onTogglePlusMenu(false)
              },
              modifier = Modifier.testTag("menu_deep_research"),
            )
          }
        }

        // Dynamic AI input field
        OutlinedTextField(
          value = queryText,
          onValueChange = onQueryChange,
          placeholder = {
            Text(
              text = when {
                isListeningMic -> "Listening…"
                isDeepResearchEnabled -> "Deep Research with $aiName…"
                else -> "Ask $aiName or type @ for Extensions"
              },
              style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
              ),
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          trailingIcon = if (queryText.isNotEmpty()) {
            {
              IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier
                  .size(36.dp)
                  .testTag("clear_query_button"),
              ) {
                Icon(
                  imageVector = Icons.Default.Close,
                  contentDescription = stringResource(R.string.action_clear),
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          } else null,
          shape = RoundedCornerShape(28.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isLiquidGlassBeta) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = if (isLiquidGlassBeta) Color.White.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.30f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLiquidGlassBeta) 0.22f else 0.35f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLiquidGlassBeta) 0.16f else 0.35f),
          ),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(
            onSearch = {
              if (canSubmit && !isProcessingSearch) {
                onSubmitSearch()
              }
            }
          ),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("search_input"),
        )

        // Microphone icon on right side of input field
        Surface(
          shape = CircleShape,
          color = if (isListeningMic) {
            MaterialTheme.colorScheme.errorContainer
          } else if (isLiquidGlassBeta) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
          } else {
            MaterialTheme.colorScheme.surfaceVariant
          },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable { onToggleVoiceMic() }
            .testTag("search_mic_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (isListeningMic) Icons.Default.MicOff else Icons.Default.Mic,
              contentDescription = if (isListeningMic) "Stop voice search" else "Microphone voice input",
              tint = if (isListeningMic) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp),
            )
          }
        }

        // Google Gemini-style "Live Ask" button with Gemini gradient & waveform icon
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                colors = listOf(
                  Color(0xFF4285F4),
                  Color(0xFF9B72CB),
                  Color(0xFFD96570),
                )
              )
            )
            .clickable { onOpenLiveAsk(false) }
            .testTag("live_ask_button"),
        ) {
          Icon(
            imageVector = Icons.Default.GraphicEq,
            contentDescription = "$aiName Live Ask",
            tint = Color.White,
            modifier = Modifier.size(24.dp),
          )
        }

        // Send button on right side of input field (shows CircularProgressIndicator while AI generates answer)
        FilledIconButton(
          onClick = onSubmitSearch,
          enabled = canSubmit && !isProcessingSearch,
          colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isLiquidGlassBeta) 0.85f else 1f),
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = if (isProcessingSearch) {
              MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLiquidGlassBeta) 0.28f else 1f)
            },
            disabledContentColor = if (isProcessingSearch) {
              MaterialTheme.colorScheme.onPrimary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            },
          ),
          modifier = Modifier
            .size(48.dp)
            .testTag("search_send_button"),
        ) {
          if (isProcessingSearch) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.onPrimary,
              trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f),
              strokeWidth = 2.5.dp,
              modifier = Modifier
                .size(22.dp)
                .testTag("search_send_loading_indicator"),
            )
          } else {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = "Send",
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}

private fun copyToClipboard(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("AI Search", text))
  Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}

private fun shareAnswerText(context: Context, title: String, text: String) {
  val sendIntent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, title)
    putExtra(Intent.EXTRA_TEXT, text)
  }
  val chooser = Intent.createChooser(sendIntent, "Share")
  context.startActivity(chooser)
}

private fun resolveDisplayName(context: Context, uri: Uri): String? {
  return try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
      if (cursor.moveToFirst()) {
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0) cursor.getString(idx) else null
      } else {
        null
      }
    }
  } catch (_: Exception) {
    null
  }
}

private fun readDocumentTextSafely(context: Context, uri: Uri): String? {
  return try {
    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
      reader.readText().take(20_000)
    }
  } catch (_: Exception) {
    null
  }
}

private fun renderFirstPdfPageToBitmap(context: Context, uri: Uri): Bitmap? {
  return try {
    context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
      PdfRenderer(pfd).use { renderer ->
        if (renderer.pageCount > 0) {
          renderer.openPage(0).use { page ->
            val width = (page.width * 2).coerceIn(600, 1600)
            val height = (page.height * 2).coerceIn(800, 2200)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmap
          }
        } else {
          null
        }
      }
    }
  } catch (_: Exception) {
    null
  }
}

private fun decodeDownscaledBitmap(
  context: Context,
  uri: Uri,
  maxDimension: Int,
): Bitmap? {
  return try {
    val boundsOptions = BitmapFactory.Options().apply {
      inJustDecodeBounds = true
    }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, boundsOptions)
    }
    val width = boundsOptions.outWidth
    val height = boundsOptions.outHeight
    if (width <= 0 || height <= 0) return null

    var sampleSize = 1
    while (width / sampleSize > maxDimension || height / sampleSize > maxDimension) {
      sampleSize *= 2
    }

    val decodeOptions = BitmapFactory.Options().apply {
      inSampleSize = sampleSize
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, decodeOptions)
    }
  } catch (_: Exception) {
    null
  }
}
