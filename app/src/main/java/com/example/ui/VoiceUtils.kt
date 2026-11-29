package com.example.ui

import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.AiVoiceGender
import com.example.AiVoiceStyle
import com.example.UserLanguageMode
import com.example.detectUserLanguageMode
import java.util.Locale

/**
 * Configures the Android TextToSpeech engine to use a high-definition Neural/WaveNet
 * Male or Female AI Voice profile, applies assistant AudioAttributes for crystal-clear
 * vocal output, and syncs dynamically with the reply language (Hindi, Hinglish, or English).
 */
fun configureAiVoice(
  engine: TextToSpeech,
  voiceGender: AiVoiceGender = AiVoiceGender.FEMALE,
  moodPitch: Float = voiceGender.defaultPitch,
  moodRate: Float = voiceGender.defaultRate,
  textToSpeak: String = "",
  voiceStyle: AiVoiceStyle = AiVoiceStyle.NATURAL_GEMINI,
) {
  try {
    val audioAttrs = AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_ASSISTANT)
      .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
      .build()
    engine.setAudioAttributes(audioAttrs)
  } catch (_: Exception) {
  }

  val langMode = detectUserLanguageMode(textToSpeak)
  try {
    val targetLocale = when (langMode) {
      UserLanguageMode.HINDI -> Locale.forLanguageTag("hi-IN")
      UserLanguageMode.HINGLISH -> Locale.forLanguageTag("en-IN")
      UserLanguageMode.ENGLISH -> Locale.US
    }
    val langResult = engine.setLanguage(targetLocale)
    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
      val fallbackIn = Locale.forLanguageTag("en-IN")
      val fallbackRes = engine.setLanguage(fallbackIn)
      if (fallbackRes == TextToSpeech.LANG_MISSING_DATA || fallbackRes == TextToSpeech.LANG_NOT_SUPPORTED) {
        engine.language = Locale.US
      }
    }

    val availableVoices = engine.voices?.toList().orEmpty()
    if (availableVoices.isNotEmpty()) {
      val preferredLangPrefix = if (langMode == UserLanguageMode.HINDI) "hi" else "en"
      val preferredCountry = if (langMode == UserLanguageMode.ENGLISH) "us" else "in"

      val candidateVoices = availableVoices
        .filter { voice ->
          val vLang = voice.locale?.language?.lowercase(Locale.ROOT).orEmpty()
          vLang.startsWith(preferredLangPrefix) || vLang.startsWith("en")
        }
        .sortedWith(
          compareByDescending<Voice> { voice ->
            voice.locale?.language?.lowercase(Locale.ROOT)?.startsWith(preferredLangPrefix) == true
          }
            .thenByDescending { voice ->
              voice.locale?.country?.lowercase(Locale.ROOT) == preferredCountry
            }
            .thenByDescending { voice ->
              voice.quality >= Voice.QUALITY_HIGH
            }
            .thenByDescending { voice ->
              val n = voice.name.lowercase(Locale.ROOT)
              n.contains("wavenet") || n.contains("neural") || n.contains("local") || n.contains("-x-")
            }
            .thenBy { voice ->
              voice.isNetworkConnectionRequired
            }
            .thenByDescending { voice ->
              voice.quality
            }
        )

      val matchedVoice = if (voiceGender == AiVoiceGender.FEMALE) {
        candidateVoices.firstOrNull { voice ->
          val nameLower = voice.name.lowercase(Locale.ROOT)
          nameLower.contains("female") ||
            nameLower.contains("#female") ||
            nameLower.contains("-sfg") ||
            nameLower.contains("-iob") ||
            nameLower.contains("-tpf") ||
            nameLower.contains("-lec") ||
            nameLower.contains("-gbg") ||
            nameLower.contains("-hif") ||
            nameLower.contains("-hia") ||
            nameLower.contains("-enc") ||
            nameLower.contains("-ene")
        } ?: candidateVoices.firstOrNull { voice ->
          val nameLower = voice.name.lowercase(Locale.ROOT)
          !nameLower.contains("male") &&
            !nameLower.contains("-iom") &&
            !nameLower.contains("-tpd") &&
            !nameLower.contains("-rjs") &&
            !nameLower.contains("-gba") &&
            !nameLower.contains("-end") &&
            !nameLower.contains("-hie") &&
            !nameLower.contains("-hid")
        }
      } else {
        candidateVoices.firstOrNull { voice ->
          val nameLower = voice.name.lowercase(Locale.ROOT)
          (nameLower.contains("male") && !nameLower.contains("female")) ||
            nameLower.contains("-iom") ||
            nameLower.contains("-tpd") ||
            nameLower.contains("-rjs") ||
            nameLower.contains("-gba") ||
            nameLower.contains("-end") ||
            nameLower.contains("-hie") ||
            nameLower.contains("-hid") ||
            nameLower.contains("#male")
        }
      }

      if (matchedVoice != null) {
        engine.voice = matchedVoice
      }
    }
  } catch (_: Exception) {
  }

  // Tune pitch and speech rate for natural, warm human cadence
  val languageRateAdjust = when (langMode) {
    UserLanguageMode.HINDI -> 0.97f
    UserLanguageMode.HINGLISH -> 0.98f
    UserLanguageMode.ENGLISH -> 1.0f
  }

  if (voiceGender == AiVoiceGender.FEMALE) {
    val basePitch = if (moodPitch < 0.95f) voiceGender.defaultPitch else moodPitch
    val tunedPitch = (basePitch * voiceStyle.pitchMultiplier).coerceIn(1.02f, 1.24f)
    val tunedRate = (moodRate * voiceStyle.rateMultiplier * languageRateAdjust).coerceIn(0.88f, 1.22f)
    engine.setPitch(tunedPitch)
    engine.setSpeechRate(tunedRate)
  } else {
    val basePitch = if (moodPitch > 1.02f) voiceGender.defaultPitch else moodPitch
    val tunedPitch = (basePitch * voiceStyle.pitchMultiplier).coerceIn(0.78f, 0.94f)
    val tunedRate = (moodRate * voiceStyle.rateMultiplier * languageRateAdjust).coerceIn(0.88f, 1.22f)
    engine.setPitch(tunedPitch)
    engine.setSpeechRate(tunedRate)
  }
}

fun configureMaleVoice(
  engine: TextToSpeech,
  moodPitch: Float = 0.88f,
  moodRate: Float = 1.0f,
  textToSpeak: String = "",
  voiceGender: AiVoiceGender = AiVoiceGender.MALE,
  voiceStyle: AiVoiceStyle = AiVoiceStyle.NATURAL_GEMINI,
) {
  configureAiVoice(
    engine = engine,
    voiceGender = voiceGender,
    moodPitch = if (voiceGender == AiVoiceGender.FEMALE) voiceGender.defaultPitch else moodPitch,
    moodRate = moodRate,
    textToSpeak = textToSpeak,
    voiceStyle = voiceStyle,
  )
}

/**
 * Cleans Markdown formatting, code blocks, and Markdown tables so the TTS engine
 * speaks with natural human fluency instead of reading out raw pipes or syntax.
 */
fun cleanMarkdownForSpeech(raw: String): String {
  if (raw.isBlank()) return ""

  // Process Markdown tables line-by-line if table pipes are present
  val processedLines = raw.lines().mapNotNull { line ->
    val trimmedLine = line.trim()
    if (trimmedLine.startsWith("|") && trimmedLine.endsWith("|")) {
      val cells = trimmedLine
        .trim('|')
        .split("|")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
      val isSeparatorRow = cells.all { cell -> cell.all { ch -> ch == '-' || ch == ':' || ch == ' ' } }
      if (isSeparatorRow || cells.isEmpty()) {
        null
      } else {
        cells.joinToString(", ") + "."
      }
    } else {
      line
    }
  }.joinToString("\n")

  return processedLines
    .replace(Regex("""```[\s\S]*?```"""), " Code block omitted. ")
    .replace(Regex("""`([^`]+)`"""), "$1")
    .replace(Regex("""\*\*([^*]+)\*\*"""), "$1")
    .replace(Regex("""\*([^*]+)\*"""), "$1")
    .replace(Regex("""^#+\s+""", RegexOption.MULTILINE), "")
    .replace(Regex("""^[•\-\*]\s+""", RegexOption.MULTILINE), "")
    .replace(Regex("""\s+"""), " ")
    .trim()
}

/**
 * Speaks response text with natural sentence-level prosody and conversational breathing pauses.
 */
fun speakSpeechChunks(
  engine: TextToSpeech,
  text: String,
  utterancePrefix: String,
) {
  val cleaned = cleanMarkdownForSpeech(text)
  if (cleaned.isBlank()) return
  val maxChunkLen = 280
  val sentences = cleaned
    .split(Regex("(?<=[.!?।])\\s+"))
    .map { it.trim() }
    .filter { it.isNotEmpty() }

  var isFirst = true
  var chunkIdx = 0
  val currentChunk = StringBuilder()

  fun flushCurrentChunk(addPauseAfter: Boolean) {
    val chunkText = currentChunk.toString().trim()
    if (chunkText.isNotEmpty()) {
      chunkIdx++
      val utteranceId = "${utterancePrefix}_${chunkIdx}_${System.currentTimeMillis()}"
      engine.speak(
        chunkText,
        if (isFirst) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
        null,
        utteranceId,
      )
      isFirst = false
      if (addPauseAfter) {
        try {
          engine.playSilentUtterance(
            110L,
            TextToSpeech.QUEUE_ADD,
            "${utteranceId}_pause",
          )
        } catch (_: Exception) {
        }
      }
    }
    currentChunk.clear()
  }

  for (sentence in sentences) {
    if (currentChunk.isNotEmpty() && currentChunk.length + sentence.length > maxChunkLen) {
      flushCurrentChunk(addPauseAfter = true)
    }
    currentChunk.append(sentence).append(" ")
  }
  if (currentChunk.isNotEmpty()) {
    flushCurrentChunk(addPauseAfter = false)
  }
}
