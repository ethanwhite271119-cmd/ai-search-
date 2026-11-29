package com.example.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.AiVoiceGender
import com.example.AnswerPayload
import com.example.SearchUiState
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

enum class GeminiLivePhase {
  LISTENING,
  THINKING,
  SPEAKING,
  HOLD,
}

@Composable
fun GeminiLiveAskOverlay(
  uiState: SearchUiState,
  activeChatTurns: List<AnswerPayload>,
  isSpeakingTts: Boolean,
  aiVoiceGender: AiVoiceGender,
  initialCameraEnabled: Boolean = false,
  isLiquidGlassBeta: Boolean = false,
  aiName: String = "Gemini",
  onToggleVoiceGender: () -> Unit,
  onStopTts: () -> Unit,
  onReplayLastAnswerTts: (String) -> Unit,
  onSubmitLiveAsk: (query: String, cameraBitmap: Bitmap?) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val focusManager = LocalFocusManager.current

  var isHoldPaused by rememberSaveable { mutableStateOf(false) }
  var isCameraEnabled by rememberSaveable { mutableStateOf(initialCameraEnabled) }
  var useFrontCamera by rememberSaveable { mutableStateOf(false) }
  var showTypeInputBar by rememberSaveable { mutableStateOf(false) }
  var liveInputText by rememberSaveable { mutableStateOf("") }

  var isMicListening by remember { mutableStateOf(false) }
  var partialSpokenText by remember { mutableStateOf("") }
  var micRmsLevel by remember { mutableFloatStateOf(0.18f) }
  var lastCapturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
  var autoListenTrigger by remember { mutableIntStateOf(0) }

  val isAiThinking = uiState is SearchUiState.Loading || uiState is SearchUiState.Streaming

  val livePhase = when {
    isHoldPaused -> GeminiLivePhase.HOLD
    isAiThinking -> GeminiLivePhase.THINKING
    isSpeakingTts -> GeminiLivePhase.SPEAKING
    else -> GeminiLivePhase.LISTENING
  }

  val latestTurn = activeChatTurns.lastOrNull()
  val activeQueryText = when {
    partialSpokenText.isNotBlank() -> partialSpokenText
    uiState is SearchUiState.Loading -> uiState.query
    uiState is SearchUiState.Streaming -> uiState.query
    latestTurn != null -> latestTurn.query
    else -> ""
  }

  val activeAnswerText = when (uiState) {
    is SearchUiState.Loading -> "Thinking…"
    is SearchUiState.Streaming -> uiState.partialText.ifBlank { "Synthesizing live response…" }
    is SearchUiState.Success -> "${uiState.answer.headline}\n\n${uiState.answer.bodyText}".trim()
    is SearchUiState.Error -> uiState.message
    SearchUiState.Idle -> {
      if (latestTurn != null) {
        "${latestTurn.headline}\n\n${latestTurn.bodyText}".trim()
      } else {
        "Start speaking, tap a quick prompt below, or turn on Live Camera to ask about anything you see."
      }
    }
  }

  // Dedicated SpeechRecognizer for Gemini Live continuous conversation
  val liveSpeechRecognizer = remember(context) {
    if (SpeechRecognizer.isRecognitionAvailable(context)) {
      SpeechRecognizer.createSpeechRecognizer(context)
    } else {
      null
    }
  }

  DisposableEffect(liveSpeechRecognizer) {
    onDispose {
      try {
        liveSpeechRecognizer?.stopListening()
        liveSpeechRecognizer?.destroy()
      } catch (_: Exception) {
      }
    }
  }

  fun captureCurrentCameraBitmap(): Bitmap? {
    if (!isCameraEnabled) return null
    val viewBmp = try {
      previewViewRef?.bitmap
    } catch (_: Exception) {
      null
    }
    if (viewBmp != null) {
      lastCapturedBitmap = viewBmp
      return viewBmp
    }
    return lastCapturedBitmap ?: createFallbackCameraSceneBitmap()
  }

  fun dispatchLiveQuestion(rawQuestion: String, forceCameraFrame: Boolean = false) {
    val cleanQ = rawQuestion.trim().ifEmpty {
      if (isCameraEnabled || forceCameraFrame) "What am I looking at right now? Explain what you see." else ""
    }
    if (cleanQ.isEmpty()) return
    try {
      liveSpeechRecognizer?.stopListening()
    } catch (_: Exception) {
    }
    isMicListening = false
    partialSpokenText = ""
    isHoldPaused = false
    onStopTts()
    val frameBitmap = if (isCameraEnabled || forceCameraFrame) captureCurrentCameraBitmap() else null
    onSubmitLiveAsk(cleanQ, frameBitmap)
  }

  fun startLiveMicSession() {
    if (isHoldPaused || isAiThinking || isSpeakingTts) return
    val recognizer = liveSpeechRecognizer ?: return
    val hasMicPerm = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO,
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasMicPerm) return

    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
      putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
    }

    recognizer.setRecognitionListener(
      object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
          isMicListening = true
        }

        override fun onBeginningOfSpeech() {
          isMicListening = true
        }

        override fun onRmsChanged(rmsdB: Float) {
          val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.10f, 1.0f)
          micRmsLevel = normalized
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
          isMicListening = false
          micRmsLevel = 0.18f
        }

        override fun onError(error: Int) {
          isMicListening = false
          micRmsLevel = 0.18f
        }

        override fun onResults(results: Bundle?) {
          isMicListening = false
          micRmsLevel = 0.18f
          val spoken = results
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
          if (spoken.isNotEmpty()) {
            dispatchLiveQuestion(spoken)
          }
        }

        override fun onPartialResults(partialResults: Bundle?) {
          val partial = partialResults
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
          if (partial.isNotEmpty()) {
            partialSpokenText = partial
          }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
      }
    )

    try {
      recognizer.startListening(intent)
      isMicListening = true
    } catch (_: Exception) {
      isMicListening = false
    }
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      startLiveMicSession()
    } else {
      showTypeInputBar = true
      Toast.makeText(
        context,
        "Microphone permission denied — you can still type or tap Live Ask chips below.",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      isCameraEnabled = true
    } else {
      isCameraEnabled = false
      Toast.makeText(
        context,
        "Camera permission is required for Live Camera vision.",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  // Request microphone permission or start listening when Gemini Live opens
  LaunchedEffect(Unit) {
    if (initialCameraEnabled) {
      val hasCam = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA,
      ) == PackageManager.PERMISSION_GRANTED
      if (!hasCam) {
        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
      }
    }
    val hasMic = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.RECORD_AUDIO,
    ) == PackageManager.PERMISSION_GRANTED
    if (hasMic) {
      startLiveMicSession()
    } else {
      micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  // Automatically re-arm listening after Gemini finishes speaking a response (hands-free turn-taking)
  LaunchedEffect(isSpeakingTts, isAiThinking, isHoldPaused, autoListenTrigger) {
    if (!isSpeakingTts && !isAiThinking && !isHoldPaused && !isMicListening) {
      delay(450L)
      val hasMic = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO,
      ) == PackageManager.PERMISSION_GRANTED
      if (hasMic && !isSpeakingTts && !isAiThinking && !isHoldPaused) {
        startLiveMicSession()
      }
    }
  }

  BackHandler {
    try {
      liveSpeechRecognizer?.stopListening()
    } catch (_: Exception) {
    }
    onStopTts()
    onDismiss()
  }

  val quickLivePrompts = remember(isCameraEnabled) {
    if (isCameraEnabled) {
      listOf(
        "What am I looking at right now?",
        "Read and translate text in view",
        "Summarize key details you see",
        "How does this work step-by-step?",
      )
    } else {
      listOf(
        "Explain Quantum Computing simply",
        "Brainstorm 3 creative app ideas",
        "Today's facts, news & weather",
        "Give me a quick coding interview tip",
      )
    }
  }

  Surface(
    modifier = Modifier
      .fillMaxSize()
      .testTag("gemini_live_ask_overlay"),
    color = Color(0xFF090D16),
    contentColor = Color.White,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              Color(0xFF0B1020),
              Color(0xFF111A30),
              Color(0xFF090D16),
            )
          )
        )
        .imePadding(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // =====================================================================
        // 1. TOP BAR: Gemini Live Badge, Voice Switcher, Keyboard Toggle & Close
        // =====================================================================
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          // Gemini Live Status Pill
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.10f),
            modifier = Modifier
              .border(
                width = 1.dp,
                color = Color(0xFF7CACF8).copy(alpha = 0.45f),
                shape = RoundedCornerShape(50),
              )
              .testTag("gemini_live_status_badge"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFF8AB4F8),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "$aiName Live",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(
                    when (livePhase) {
                      GeminiLivePhase.LISTENING -> Color(0xFF4ADE80)
                      GeminiLivePhase.THINKING -> Color(0xFFFBBF24)
                      GeminiLivePhase.SPEAKING -> Color(0xFF60A5FA)
                      GeminiLivePhase.HOLD -> Color(0xFF94A3B8)
                    }
                  )
              )
              Text(
                text = when (livePhase) {
                  GeminiLivePhase.LISTENING -> if (isMicListening) "Listening" else "Ready"
                  GeminiLivePhase.THINKING -> "Thinking"
                  GeminiLivePhase.SPEAKING -> "Speaking"
                  GeminiLivePhase.HOLD -> "On Hold"
                },
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            // Voice Profile Switcher (Female / Male Voice)
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.10f),
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onToggleVoiceGender() }
                .testTag("live_voice_gender_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.RecordVoiceOver,
                  contentDescription = "Switch AI Voice",
                  tint = Color(0xFFC4B5FD),
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = aiVoiceGender.shortLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White,
                )
              }
            }

            // Toggle Type Input Bar inside Live Ask
            IconButton(
              onClick = { showTypeInputBar = !showTypeInputBar },
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (showTypeInputBar) 0.22f else 0.10f))
                .testTag("live_keyboard_toggle_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Keyboard,
                contentDescription = "Type a Live question",
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        // =====================================================================
        // 2. CENTER STAGE: Live Camera Viewfinder (if active) + Glowing Gemini Orb + Live Captions
        // =====================================================================
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          // Live Camera Viewfinder ("Ask about what you see")
          AnimatedVisibility(visible = isCameraEnabled) {
            Card(
              shape = RoundedCornerShape(24.dp),
              colors = CardDefaults.cardColors(containerColor = Color(0xFF141C2E)),
              modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(bottom = 12.dp)
                .border(
                  width = 1.5.dp,
                  color = Color(0xFF60A5FA).copy(alpha = 0.6f),
                  shape = RoundedCornerShape(24.dp),
                )
                .testTag("live_camera_preview_card"),
            ) {
              Box(modifier = Modifier.fillMaxSize()) {
                LiveCameraPreviewSurface(
                  context = context,
                  lifecycleOwner = lifecycleOwner,
                  useFrontCamera = useFrontCamera,
                  onPreviewReady = { previewViewRef = it },
                )

                // Top-left Live Vision Badge
                Surface(
                  shape = RoundedCornerShape(50),
                  color = Color.Black.copy(alpha = 0.62f),
                  modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Default.Videocam,
                      contentDescription = null,
                      tint = Color(0xFF60A5FA),
                      modifier = Modifier.size(15.dp),
                    )
                    Text(
                      text = "LIVE CAMERA VISION • ASK WHAT YOU SEE",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                  }
                }

                // Top-right Flip Camera Lens Button
                IconButton(
                  onClick = { useFrontCamera = !useFrontCamera },
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .testTag("live_camera_flip_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.Cameraswitch,
                    contentDescription = "Flip Camera",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                  )
                }

                // Bottom-right 1-Tap "Analyze View" Button
                Button(
                  onClick = {
                    val prompt = liveInputText.trim().ifEmpty {
                      "What am I looking at right now? Identify and explain what you see."
                    }
                    liveInputText = ""
                    dispatchLiveQuestion(prompt, forceCameraFrame = true)
                  },
                  shape = RoundedCornerShape(50),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB),
                    contentColor = Color.White,
                  ),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                  modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .testTag("live_ask_what_you_see_button"),
                ) {
                  Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Ask About This View",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }

          // Animated Multi-Layered Gemini Live Orb & Waveform Visualizer
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(if (isCameraEnabled) 136.dp else 196.dp)
              .clip(CircleShape)
              .clickable {
                // Tapping the orb interrupts TTS or toggles listening just like Gemini Live
                when {
                  isSpeakingTts -> {
                    onStopTts()
                    isHoldPaused = false
                    autoListenTrigger++
                  }
                  isHoldPaused -> {
                    isHoldPaused = false
                    autoListenTrigger++
                  }
                  isMicListening -> {
                    try {
                      liveSpeechRecognizer?.stopListening()
                    } catch (_: Exception) {
                    }
                    isMicListening = false
                  }
                  else -> {
                    startLiveMicSession()
                  }
                }
              }
              .testTag("gemini_live_orb"),
          ) {
            GeminiLiveGlowingOrb(
              phase = livePhase,
              micRms = micRmsLevel,
              modifier = Modifier.fillMaxSize(),
            )

            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              if (livePhase == GeminiLivePhase.THINKING) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier.size(if (isCameraEnabled) 46.dp else 56.dp),
                ) {
                  CircularProgressIndicator(
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.24f),
                    strokeWidth = 3.5.dp,
                    modifier = Modifier
                      .fillMaxSize()
                      .testTag("live_thinking_progress_indicator"),
                  )
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Generating answer",
                    tint = Color.White,
                    modifier = Modifier.size(if (isCameraEnabled) 22.dp else 26.dp),
                  )
                }
              } else {
                Icon(
                  imageVector = when (livePhase) {
                    GeminiLivePhase.LISTENING -> Icons.Default.GraphicEq
                    GeminiLivePhase.THINKING -> Icons.Default.AutoAwesome
                    GeminiLivePhase.SPEAKING -> Icons.AutoMirrored.Filled.VolumeUp
                    GeminiLivePhase.HOLD -> Icons.Default.Pause
                  },
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(if (isCameraEnabled) 32.dp else 42.dp),
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = when (livePhase) {
                  GeminiLivePhase.LISTENING -> if (isMicListening) "Listening…" else "Tap to Speak"
                  GeminiLivePhase.THINKING -> "Generating…"
                  GeminiLivePhase.SPEAKING -> "Tap to Interrupt"
                  GeminiLivePhase.HOLD -> "Paused"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.92f),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Live Captions & Transcript Card
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White.copy(alpha = 0.08f),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 96.dp, max = if (isCameraEnabled) 150.dp else 210.dp)
              .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(22.dp),
              )
              .testTag("live_transcript_card"),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              if (activeQueryText.isNotBlank()) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  if (lastCapturedBitmap != null && isCameraEnabled) {
                    Image(
                      bitmap = lastCapturedBitmap!!.asImageBitmap(),
                      contentDescription = "Captured camera frame",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    )
                  }
                  Text(
                    text = "You: \"$activeQueryText\"",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF93C5FD),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("live_user_query_caption"),
                  )
                }
              }

              AnimatedContent(
                targetState = activeAnswerText,
                label = "liveAnswerCaptionAnimation",
              ) { captionText ->
                Text(
                  text = captionText,
                  style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                  color = Color.White.copy(alpha = 0.94f),
                  modifier = Modifier.testTag("live_ai_answer_caption"),
                )
              }

              if (latestTurn != null && !isSpeakingTts && !isAiThinking) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End,
                ) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF3B82F6).copy(alpha = 0.25f),
                    modifier = Modifier
                      .clip(RoundedCornerShape(50))
                      .clickable {
                        onReplayLastAnswerTts("${latestTurn.headline}. ${latestTurn.bodyText}")
                      }
                      .testTag("live_replay_tts_button"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak answer aloud",
                        tint = Color(0xFF93C5FD),
                        modifier = Modifier.size(14.dp),
                      )
                      Text(
                        text = "Speak Aloud",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF93C5FD),
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // =====================================================================
        // 3. QUICK LIVE ASK CHIPS + INLINE LIVE TEXT INPUT + CONTROL DOCK
        // =====================================================================
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // 1-Tap Quick Live Prompt Chips
          LazyRow(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("live_quick_chips_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            itemsIndexed(quickLivePrompts) { idx, chipPrompt ->
              Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.10f),
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .clickable {
                    dispatchLiveQuestion(chipPrompt)
                  }
                  .border(
                    width = 1.dp,
                    color = Color(0xFF8AB4F8).copy(alpha = 0.35f),
                    shape = RoundedCornerShape(50),
                  )
                  .testTag("live_quick_chip_$idx"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = if (isCameraEnabled) Icons.Default.CameraAlt else Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF8AB4F8),
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = chipPrompt,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                  )
                }
              }
            }
          }

          // Optional Inline Live Text Input (so user can also type any Live Ask query)
          AnimatedVisibility(visible = showTypeInputBar) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = liveInputText,
                onValueChange = { liveInputText = it },
                placeholder = {
                  Text(
                    text = if (isCameraEnabled) "Ask about what your camera sees…" else "Ask $aiName Live anything…",
                    color = Color.White.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodyMedium,
                  )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedTextColor = Color.White,
                  unfocusedTextColor = Color.White,
                  focusedBorderColor = Color(0xFF60A5FA),
                  unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
                  focusedContainerColor = Color.White.copy(alpha = 0.08f),
                  unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                  onSend = {
                    if (liveInputText.isNotBlank() || isCameraEnabled) {
                      val q = liveInputText
                      liveInputText = ""
                      focusManager.clearFocus()
                      dispatchLiveQuestion(q)
                    }
                  }
                ),
                modifier = Modifier
                  .weight(1f)
                  .testTag("live_ask_text_input"),
              )

              FilledIconButton(
                onClick = {
                  val q = liveInputText
                  liveInputText = ""
                  focusManager.clearFocus()
                  dispatchLiveQuestion(q)
                },
                enabled = liveInputText.isNotBlank() || isCameraEnabled,
                colors = IconButtonDefaults.filledIconButtonColors(
                  containerColor = Color(0xFF3B82F6),
                  contentColor = Color.White,
                ),
                modifier = Modifier
                  .size(48.dp)
                  .testTag("live_ask_send_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = "Send Live Ask",
                )
              }
            }
          }

          // ===================================================================
          // GEMINI LIVE BOTTOM CONTROL PILL DOCK
          // (Camera On/Off • Hold/Resume • Mic/Interrupt • End Live X)
          // ===================================================================
          Surface(
            shape = RoundedCornerShape(36.dp),
            color = if (isLiquidGlassBeta) {
              Color.White.copy(alpha = 0.14f)
            } else {
              Color(0xFF151E32).copy(alpha = 0.95f)
            },
            tonalElevation = if (isLiquidGlassBeta) 0.dp else 8.dp,
            modifier = Modifier
              .fillMaxWidth()
              .border(
                width = if (isLiquidGlassBeta) 1.2.dp else 1.dp,
                brush = if (isLiquidGlassBeta) {
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color.White.copy(alpha = 0.55f),
                      Color(0xFF60A5FA).copy(alpha = 0.45f),
                      Color.White.copy(alpha = 0.55f),
                    )
                  )
                } else {
                  Brush.horizontalGradient(
                    colors = listOf(
                      Color.White.copy(alpha = 0.14f),
                      Color.White.copy(alpha = 0.14f),
                    )
                  )
                },
                shape = RoundedCornerShape(36.dp),
              )
              .testTag("gemini_live_control_dock"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // 1. Live Camera Toggle Button ("Ask about what you see")
              LiveDockControlButton(
                icon = if (isCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                label = if (isCameraEnabled) "Cam On" else "Camera",
                containerColor = if (isCameraEnabled) Color(0xFF2563EB) else Color.White.copy(alpha = 0.12f),
                contentColor = Color.White,
                testTag = "live_camera_toggle_button",
                onClick = {
                  if (isCameraEnabled) {
                    isCameraEnabled = false
                  } else {
                    val hasCam = ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasCam) {
                      isCameraEnabled = true
                    } else {
                      cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                  }
                },
              )

              // 2. Hold / Pause Button
              LiveDockControlButton(
                icon = if (isHoldPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                label = if (isHoldPaused) "Resume" else "Hold",
                containerColor = if (isHoldPaused) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.12f),
                contentColor = Color.White,
                testTag = "live_hold_button",
                onClick = {
                  isHoldPaused = !isHoldPaused
                  if (isHoldPaused) {
                    try {
                      liveSpeechRecognizer?.stopListening()
                    } catch (_: Exception) {
                    }
                    isMicListening = false
                    onStopTts()
                  } else {
                    autoListenTrigger++
                  }
                },
              )

              // 3. Speak Now / Interrupt / Mic Button
              LiveDockControlButton(
                icon = when {
                  isSpeakingTts -> Icons.Default.Stop
                  isMicListening -> Icons.Default.Mic
                  else -> Icons.Default.MicOff
                },
                label = when {
                  isSpeakingTts -> "Interrupt"
                  isMicListening -> "Listening"
                  else -> "Speak"
                },
                containerColor = when {
                  isSpeakingTts -> Color(0xFF8B5CF6)
                  isMicListening -> Color(0xFF10B981)
                  else -> Color.White.copy(alpha = 0.12f)
                },
                contentColor = Color.White,
                testTag = "live_mic_action_button",
                onClick = {
                  isHoldPaused = false
                  if (isSpeakingTts) {
                    onStopTts()
                    autoListenTrigger++
                  } else if (isMicListening) {
                    try {
                      liveSpeechRecognizer?.stopListening()
                    } catch (_: Exception) {
                    }
                    isMicListening = false
                  } else {
                    val hasMic = ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasMic) {
                      startLiveMicSession()
                    } else {
                      micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                  }
                },
              )

              // 4. End Gemini Live Button (Red Close Pill)
              LiveDockControlButton(
                icon = Icons.Default.Close,
                label = "End Live",
                containerColor = Color(0xFFEF4444),
                contentColor = Color.White,
                testTag = "live_end_button",
                onClick = {
                  try {
                    liveSpeechRecognizer?.stopListening()
                  } catch (_: Exception) {
                  }
                  onStopTts()
                  onDismiss()
                },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LiveDockControlButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  containerColor: Color,
  contentColor: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
    modifier = Modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 4.dp)
      .testTag(testTag),
  ) {
    Surface(
      shape = CircleShape,
      color = containerColor,
      modifier = Modifier.size(52.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = contentColor,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = Color.White.copy(alpha = 0.88f),
    )
  }
}

@Composable
private fun GeminiLiveGlowingOrb(
  phase: GeminiLivePhase,
  micRms: Float,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "geminiLiveOrbTransition")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.86f,
    targetValue = 1.14f,
    animationSpec = infiniteRepeatable(
      animation = tween(
        durationMillis = when (phase) {
          GeminiLivePhase.SPEAKING -> 900
          GeminiLivePhase.THINKING -> 700
          GeminiLivePhase.LISTENING -> 1400
          GeminiLivePhase.HOLD -> 2400
        },
        easing = FastOutSlowInEasing,
      ),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "orbPulseScale",
  )

  val wavePhase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "orbWavePhase",
  )

  val animatedRms by animateFloatAsState(
    targetValue = micRms.coerceIn(0.12f, 1.0f),
    animationSpec = tween(durationMillis = 150),
    label = "orbAnimatedRms",
  )

  val primaryColors = when (phase) {
    GeminiLivePhase.LISTENING -> listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFF06B6D4))
    GeminiLivePhase.THINKING -> listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF8B5CF6))
    GeminiLivePhase.SPEAKING -> listOf(Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFF34D399))
    GeminiLivePhase.HOLD -> listOf(Color(0xFF475569), Color(0xFF64748B), Color(0xFF334155))
  }

  Canvas(modifier = modifier) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val baseRadius = (size.minDimension / 2f) * 0.62f
    val dynamicBoost = if (phase == GeminiLivePhase.LISTENING) animatedRms * 0.22f else 0.10f
    val outerRadius = baseRadius * (pulseScale + dynamicBoost)

    // Outer atmospheric glow halo
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          primaryColors[0].copy(alpha = 0.42f),
          primaryColors[1].copy(alpha = 0.18f),
          Color.Transparent,
        ),
        center = center,
        radius = outerRadius * 1.35f,
      ),
      radius = outerRadius * 1.35f,
      center = center,
    )

    // Secondary harmonic ring
    drawCircle(
      brush = Brush.sweepGradient(
        colors = listOf(
          primaryColors[0].copy(alpha = 0.75f),
          primaryColors[1].copy(alpha = 0.75f),
          primaryColors[2].copy(alpha = 0.75f),
          primaryColors[0].copy(alpha = 0.75f),
        ),
        center = center,
      ),
      radius = outerRadius * 0.96f,
      center = center,
      style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
    )

    // Core Gemini Live gradient sphere
    drawCircle(
      brush = Brush.linearGradient(
        colors = primaryColors,
        start = Offset(
          x = center.x + cos(wavePhase) * baseRadius * 0.5f,
          y = center.y + sin(wavePhase) * baseRadius * 0.5f,
        ),
        end = Offset(
          x = center.x - cos(wavePhase) * baseRadius * 0.5f,
          y = center.y - sin(wavePhase) * baseRadius * 0.5f,
        ),
      ),
      radius = baseRadius * 0.85f,
      center = center,
    )
  }
}

@Composable
private fun LiveCameraPreviewSurface(
  context: Context,
  lifecycleOwner: androidx.lifecycle.LifecycleOwner,
  useFrontCamera: Boolean,
  onPreviewReady: (PreviewView) -> Unit,
) {
  val previewView = remember(context) {
    PreviewView(context).apply {
      layoutParams = ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT,
      )
      scaleType = PreviewView.ScaleType.FILL_CENTER
    }
  }

  LaunchedEffect(previewView, useFrontCamera) {
    onPreviewReady(previewView)
    try {
      val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
      cameraProviderFuture.addListener(
        {
          try {
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
              it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val selector = if (useFrontCamera) {
              CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
              CameraSelector.DEFAULT_BACK_CAMERA
            }
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
          } catch (_: Exception) {
          }
        },
        ContextCompat.getMainExecutor(context),
      )
    } catch (_: Exception) {
    }
  }

  AndroidView(
    factory = { previewView },
    modifier = Modifier.fillMaxSize(),
  )
}

private fun createFallbackCameraSceneBitmap(): Bitmap {
  val bmp = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
  val canvas = AndroidCanvas(bmp)
  val bgPaint = Paint().apply {
    shader = LinearGradient(
      0f,
      0f,
      640f,
      480f,
      AndroidColor.rgb(18, 28, 52),
      AndroidColor.rgb(37, 99, 235),
      Shader.TileMode.CLAMP,
    )
  }
  canvas.drawRect(0f, 0f, 640f, 480f, bgPaint)
  val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    color = AndroidColor.WHITE
    textSize = 28f
  }
  canvas.drawText("Gemini Live Camera Frame", 140f, 240f, textPaint)
  return bmp
}
