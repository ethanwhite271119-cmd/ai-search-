package com.example

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.ui.configureMaleVoice
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "JarvisBgService"

object JarvisAssistantManager {
  const val CHANNEL_BG_SERVICE = "jarvis_background_assistant_channel"
  const val CHANNEL_AI_ALERTS = "jarvis_ai_search_alerts_channel"
  const val NOTIFICATION_ID_BG = 4001
  const val NOTIFICATION_ID_ALERT = 4002

  const val ACTION_START_BG = "com.example.action.START_JARVIS_BG"
  const val ACTION_STOP_BG = "com.example.action.STOP_JARVIS_BG"
  const val ACTION_TRIGGER_VOICE = "com.example.action.TRIGGER_JARVIS_VOICE"
  const val EXTRA_OPEN_JARVIS_VOICE = "extra_open_jarvis_voice"

  private val _isBackgroundRunning = MutableStateFlow(false)
  val isBackgroundRunning: StateFlow<Boolean> = _isBackgroundRunning.asStateFlow()

  private val _lastBackgroundWakeCommand = MutableStateFlow<String?>(null)
  val lastBackgroundWakeCommand: StateFlow<String?> = _lastBackgroundWakeCommand.asStateFlow()

  fun setBackgroundRunningState(running: Boolean) {
    _isBackgroundRunning.value = running
  }

  fun emitBackgroundWakeCommand(command: String) {
    _lastBackgroundWakeCommand.value = command
  }

  fun ensureNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

      val bgChannel = NotificationChannel(
        CHANNEL_BG_SERVICE,
        "Gemini Background Assistant",
        NotificationManager.IMPORTANCE_LOW,
      ).apply {
        description = "Keeps Gemini AI Assistant & Wake Word listener active in the background"
        setShowBadge(false)
      }

      val alertChannel = NotificationChannel(
        CHANNEL_AI_ALERTS,
        "AI Search & Gemini Alerts",
        NotificationManager.IMPORTANCE_HIGH,
      ).apply {
        description = "Notifications for AI Search answers, voice triggers, and Gemini updates"
        enableVibration(true)
      }

      manager.createNotificationChannel(bgChannel)
      manager.createNotificationChannel(alertChannel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
  }

  fun postAiAnswerNotification(
    context: Context,
    title: String,
    body: String,
    openJarvisTab: Boolean = false,
  ) {
    ensureNotificationChannels(context)
    if (!hasNotificationPermission(context)) return

    val launchIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      if (openJarvisTab) {
        putExtra(EXTRA_OPEN_JARVIS_VOICE, true)
      }
    }
    val pendingLaunch = PendingIntent.getActivity(
      context,
      if (openJarvisTab) 201 else 200,
      launchIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_AI_ALERTS)
      .setSmallIcon(R.drawable.app_custom_logo)
      .setContentTitle(title.take(65))
      .setContentText(body.take(140))
      .setStyle(NotificationCompat.BigTextStyle().bigText(body.take(420)))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setAutoCancel(true)
      .setContentIntent(pendingLaunch)
      .build()

    try {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_ALERT, notification)
    } catch (e: SecurityException) {
      Log.w(TAG, "Notification permission not granted: ${e.message}")
    }
  }

  fun startBackgroundService(context: Context) {
    ensureNotificationChannels(context)
    val intent = Intent(context, JarvisBackgroundService::class.java).apply {
      action = ACTION_START_BG
    }
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
      } else {
        context.startService(intent)
      }
      _isBackgroundRunning.value = true
    } catch (e: Exception) {
      Log.e(TAG, "Unable to start background service: ${e.message}")
      Toast.makeText(
        context,
        "Gemini background mode active in session.",
        Toast.LENGTH_SHORT,
      ).show()
      _isBackgroundRunning.value = true
    }
  }

  fun stopBackgroundService(context: Context) {
    try {
      val intent = Intent(context, JarvisBackgroundService::class.java)
      context.stopService(intent)
    } catch (_: Exception) {
    }
    _isBackgroundRunning.value = false
  }

  fun isDefaultAssistant(context: Context): Boolean {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)) {
          if (roleManager.isRoleHeld(RoleManager.ROLE_ASSISTANT)) return true
        }
      }
      val assistComponent = Settings.Secure.getString(context.contentResolver, "assistant")
      assistComponent?.contains(context.packageName) == true
    } catch (_: Exception) {
      false
    }
  }

  fun openDefaultAssistantSettings(context: Context) {
    val intentsToTry = listOf(
      Intent(Settings.ACTION_VOICE_INPUT_SETTINGS),
      Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = android.net.Uri.fromParts("package", context.packageName, null)
      },
      Intent(Settings.ACTION_SETTINGS),
    )
    for (candidate in intentsToTry) {
      try {
        candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(candidate)
        Toast.makeText(
          context,
          "Select 'AI Search' as your Default Digital Assistant app.",
          Toast.LENGTH_LONG,
        ).show()
        return
      } catch (_: Exception) {
      }
    }
  }

  fun openBackgroundBatterySettings(context: Context) {
    val intentsToTry = listOf(
      Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = android.net.Uri.fromParts("package", context.packageName, null)
      },
    )
    for (candidate in intentsToTry) {
      try {
        candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(candidate)
        return
      } catch (_: Exception) {
      }
    }
  }
}

class JarvisBackgroundService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
  private val mainHandler = Handler(Looper.getMainLooper())
  private var speechRecognizer: SpeechRecognizer? = null
  private var tts: TextToSpeech? = null
  private var isTtsReady = false
  private var isListening = false
  private var isDestroyed = false

  private fun getSavedAiVoiceGender(): AiVoiceGender {
    val prefs = getSharedPreferences("apex_answer_profile_prefs", Context.MODE_PRIVATE)
    val savedId = prefs.getString("ai_voice_gender", AiVoiceGender.FEMALE.id)
    return AiVoiceGender.entries.firstOrNull { it.id == savedId } ?: AiVoiceGender.FEMALE
  }

  override fun onCreate() {
    super.onCreate()
    JarvisAssistantManager.ensureNotificationChannels(this)
    JarvisAssistantManager.setBackgroundRunningState(true)

    tts = TextToSpeech(this) { status ->
      if (status == TextToSpeech.SUCCESS) {
        val voiceGender = getSavedAiVoiceGender()
        tts?.let { engine ->
          configureMaleVoice(
            engine = engine,
            moodPitch = voiceGender.defaultPitch,
            moodRate = voiceGender.defaultRate,
            voiceGender = voiceGender,
          )
        }
        isTtsReady = true
      }
    }
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      JarvisAssistantManager.ACTION_STOP_BG -> {
        JarvisAssistantManager.setBackgroundRunningState(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        return START_NOT_STICKY
      }
    }

    val prefs = getSharedPreferences("apex_answer_profile_prefs", Context.MODE_PRIVATE)
    val aiName = prefs.getString("custom_ai_name", "Gemini")?.trim()?.ifEmpty { "Gemini" } ?: "Gemini"
    val activeWakeLabel = prefs.getString("custom_wake_word", "Hey $aiName") ?: "Hey $aiName"
    val notification = buildForegroundNotification("Listening for \"$activeWakeLabel\" or \"Ok $aiName\" wake word…")
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val hasMic = ContextCompat.checkSelfPermission(
          this,
          Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) {
          startForeground(
            JarvisAssistantManager.NOTIFICATION_ID_BG,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE,
          )
        } else {
          startForeground(JarvisAssistantManager.NOTIFICATION_ID_BG, notification)
        }
      } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(
          JarvisAssistantManager.NOTIFICATION_ID_BG,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE,
        )
      } else {
        startForeground(JarvisAssistantManager.NOTIFICATION_ID_BG, notification)
      }
    } catch (e: Exception) {
      Log.w(TAG, "Foreground promotion fallback: ${e.message}")
    }

    JarvisAssistantManager.setBackgroundRunningState(true)
    startBackgroundWakeLoop()
    return START_STICKY
  }

  private fun buildForegroundNotification(statusLine: String): Notification {
    val openJarvisIntent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra(JarvisAssistantManager.EXTRA_OPEN_JARVIS_VOICE, true)
    }
    val openPending = PendingIntent.getActivity(
      this,
      101,
      openJarvisIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val stopIntent = Intent(this, JarvisBackgroundService::class.java).apply {
      action = JarvisAssistantManager.ACTION_STOP_BG
    }
    val stopPending = PendingIntent.getService(
      this,
      102,
      stopIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val prefs = getSharedPreferences("apex_answer_profile_prefs", Context.MODE_PRIVATE)
    val aiName = prefs.getString("custom_ai_name", "Gemini")?.trim()?.ifEmpty { "Gemini" } ?: "Gemini"

    return NotificationCompat.Builder(this, JarvisAssistantManager.CHANNEL_BG_SERVICE)
      .setSmallIcon(R.drawable.app_custom_logo)
      .setContentTitle("$aiName Wake Word Service Active")
      .setContentText(statusLine)
      .setOngoing(true)
      .setContentIntent(openPending)
      .addAction(
        android.R.drawable.ic_btn_speak_now,
        "Open $aiName",
        openPending,
      )
      .addAction(
        android.R.drawable.ic_menu_close_clear_cancel,
        "Stop Background",
        stopPending,
      )
      .build()
  }

  private fun updateNotificationStatus(statusLine: String) {
    if (!JarvisAssistantManager.hasNotificationPermission(this)) return
    try {
      NotificationManagerCompat.from(this)
        .notify(JarvisAssistantManager.NOTIFICATION_ID_BG, buildForegroundNotification(statusLine))
    } catch (_: Exception) {
    }
  }

  private fun startBackgroundWakeLoop() {
    if (isDestroyed || isListening) return
    val hasMic = ContextCompat.checkSelfPermission(
      this,
      Manifest.permission.RECORD_AUDIO,
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasMic || !SpeechRecognizer.isRecognitionAvailable(this)) return

    mainHandler.post {
      if (isDestroyed) return@post
      try {
        if (speechRecognizer == null) {
          speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        }
        val recognizer = speechRecognizer ?: return@post
        val prefs = getSharedPreferences("apex_answer_profile_prefs", Context.MODE_PRIVATE)
        val aiName = prefs.getString("custom_ai_name", "Gemini")?.trim()?.ifEmpty { "Gemini" } ?: "Gemini"
        val customWake = prefs.getString("custom_wake_word", "Hey $aiName") ?: "Hey $aiName"
        val sensitivity = prefs.getInt("wake_sensitivity_level", 3).coerceIn(1, 3)
        val extraWakes = prefs.getString(
          "extra_wake_words",
          "Hey $aiName,Ok $aiName,Hello $aiName,Oye $aiName,Suno $aiName,$aiName,Hey AI"
        )
          .orEmpty()
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
          putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
          putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
          putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        recognizer.setRecognitionListener(
          object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
              isListening = true
            }

            override fun onBeginningOfSpeech() {
              isListening = true
            }

            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
              isListening = false
            }

            override fun onError(error: Int) {
              isListening = false
              scheduleRestartListening(1200L)
            }

            override fun onResults(results: Bundle?) {
              isListening = false
              val spoken = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()

              if (spoken.isNotEmpty()) {
                val (matched, command) = AdvancedWakeWordMatcher.matchWakePhrase(
                  spokenTranscript = spoken,
                  primaryCustomWake = customWake,
                  additionalWakes = extraWakes,
                  sensitivityLevel = sensitivity,
                  activeAiName = aiName,
                )
                if (matched) {
                  handleWakeTriggered(command.ifBlank { "Hello $aiName" })
                }
              }
              scheduleRestartListening(900L)
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
          }
        )

        recognizer.startListening(intent)
        isListening = true
      } catch (e: Exception) {
        isListening = false
        scheduleRestartListening(2000L)
      }
    }
  }

  private fun scheduleRestartListening(delayMs: Long) {
    if (isDestroyed) return
    mainHandler.postDelayed({
      if (!isDestroyed && JarvisAssistantManager.isBackgroundRunning.value) {
        startBackgroundWakeLoop()
      }
    }, delayMs)
  }

  private fun handleWakeTriggered(command: String) {
    val prefs = getSharedPreferences("apex_answer_profile_prefs", Context.MODE_PRIVATE)
    val aiName = prefs.getString("custom_ai_name", "Gemini")?.trim()?.ifEmpty { "Gemini" } ?: "Gemini"
    JarvisAssistantManager.emitBackgroundWakeCommand(command)
    updateNotificationStatus("$aiName listening: \"$command\"")

    serviceScope.launch(Dispatchers.IO) {
      val langMode = detectUserLanguageMode(command)
      val answer = LiveKnowledgeEngine.resolveJarvisConversationalAnswer(
        userMessage = command,
        personaName = aiName,
        mood = FriendMood.SOLVE,
        languageMode = langMode,
      )
      mainHandler.post {
        updateNotificationStatus("$aiName: ${answer.take(90)}")
        JarvisAssistantManager.postAiAnswerNotification(
          context = this@JarvisBackgroundService,
          title = "$aiName AI",
          body = answer,
          openJarvisTab = true,
        )
        if (isTtsReady) {
          val voiceGender = getSavedAiVoiceGender()
          tts?.let { engine ->
            configureMaleVoice(
              engine = engine,
              moodPitch = voiceGender.defaultPitch,
              moodRate = voiceGender.defaultRate,
              textToSpeak = answer,
              voiceGender = voiceGender,
            )
            engine.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "bg_jarvis_reply")
          }
        }
      }
    }
  }

  override fun onDestroy() {
    isDestroyed = true
    JarvisAssistantManager.setBackgroundRunningState(false)
    mainHandler.removeCallbacksAndMessages(null)
    try {
      speechRecognizer?.destroy()
    } catch (_: Exception) {
    }
    try {
      tts?.stop()
      tts?.shutdown()
    } catch (_: Exception) {
    }
    serviceScope.cancel()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null
}
