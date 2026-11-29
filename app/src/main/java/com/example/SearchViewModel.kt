package com.example

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "SearchViewModel"
private const val PROFILE_PREFS = "apex_answer_profile_prefs"
private const val KEY_USERNAME = "profile_username"
private const val KEY_USER_BIO = "profile_user_bio"
private const val KEY_RECENT_SEARCHES = "recent_searches_v1_json"
private const val KEY_RECENT_SEEDED = "recent_searches_seeded_v1"
private const val KEY_AI_NAME = "custom_ai_name"
private const val KEY_LEGACY_SAMPLE_CLEANED = "removed_legacy_seeded_v2"

enum class AppDestination {
  HOME,
  PROFILE,
}

enum class UserLanguageMode(val displayName: String) {
  ENGLISH("English"),
  HINGLISH("Hinglish"),
  HINDI("Hindi (हिन्दी)"),
}

private val HINGLISH_KEYWORDS = setOf(
  "kya", "kaise", "kese", "hai", "hain", "ho", "hu", "hoon", "main", "mai", "mujhe",
  "mujhko", "mera", "meri", "mere", "tum", "tumhara", "aap", "apka", "bhai", "yaar",
  "karo", "kro", "karna", "krna", "batao", "btao", "bata", "samjhao", "kyu", "kyun",
  "kyo", "nahi", "nhi", "na", "acha", "accha", "theek", "thik", "kuch", "koi", "abhi",
  "aaj", "kal", "madad", "kaam", "paisa", "padhai", "dost", "zindagi", "dil", "baat",
  "suno", "dekho", "chalo", "mast", "badiya", "sahi", "galat", "seekhe", "sikhe",
  "banaye", "bnaye", "kahan", "kab", "kaun", "kitna", "wala", "wali", "wale", "aur",
  "par", "lekin", "kyunki", "isliye", "bohot", "bahut", "zyada", "thoda"
)

fun detectUserLanguageMode(text: String): UserLanguageMode {
  val trimmed = text.trim()
  if (trimmed.isEmpty()) {
    val sysLang = Locale.getDefault().language.lowercase(Locale.ROOT)
    return if (sysLang == "hi") UserLanguageMode.HINDI else UserLanguageMode.ENGLISH
  }
  if (trimmed.any { it in '\u0900'..'\u097F' }) {
    return UserLanguageMode.HINDI
  }
  val words = trimmed
    .lowercase(Locale.ROOT)
    .split(Regex("[^a-z0-9]+"))
    .filter { it.isNotEmpty() }
  val hinglishHits = words.count { it in HINGLISH_KEYWORDS }
  if (hinglishHits >= 1 && (hinglishHits >= 2 || words.size <= 6)) {
    return UserLanguageMode.HINGLISH
  }
  return UserLanguageMode.ENGLISH
}

enum class GeminiAiModel(
  val modelId: String,
  val displayName: String,
  val shortBadge: String,
  val subtitle: String,
  val providerBrand: String = "Gemini",
  val systemStyleInstruction: String = "Deliver a clear, structured, and verified Google Gemini response.",
) {
  FLASH_3_8(
    modelId = "gemini-3.8-flash",
    displayName = "Gemini 3.8 Flash",
    shortBadge = "3.8 Flash",
    subtitle = "Fast all-around help & multimodal reasoning",
    providerBrand = "Gemini",
    systemStyleInstruction = "Act as Google Gemini 3.8 Flash: deliver fast, crystal-clear multimodal synthesis with bold key facts and structured Markdown tables.",
  ),
  FLASH_3_5_LITE(
    modelId = "gemini-3.5-flash-lite",
    displayName = "Gemini 3.5 Lite",
    shortBadge = "3.5 Lite",
    subtitle = "Ultra-fast everyday responses",
    providerBrand = "Gemini",
    systemStyleInstruction = "Act as Google Gemini 3.5 Lite: provide ultra-fast, concise, high-impact answers with zero fluff.",
  ),
  ARGON_4(
    modelId = "gemini-4-argon",
    displayName = "Gemini 4 Argon Pro",
    shortBadge = "4 Argon Pro",
    subtitle = "Deep reasoning, STEM, math & complex code",
    providerBrand = "Gemini",
    systemStyleInstruction = "Act as Google Gemini 4 Argon Pro: perform deep multi-step STEM, architectural, and analytical reasoning with complete runnable code and rigorous proofs.",
  ),
  CHATGPT_4O(
    modelId = "chatgpt-4o-omni",
    displayName = "ChatGPT-4o Omni",
    shortBadge = "GPT-4o",
    subtitle = "OpenAI-style structured reasoning, code & conversational clarity",
    providerBrand = "ChatGPT",
    systemStyleInstruction = "Act in the signature ChatGPT-4o Omni style: open with a crisp executive summary, organize insights with numbered breakdowns, clean comparison tables, runnable code blocks, and a practical takeaway.",
  ),
  GROK_3(
    modelId = "grok-3-realtime",
    displayName = "Grok 3 Real-Time",
    shortBadge = "Grok 3",
    subtitle = "xAI-style direct, witty, first-principles & truth-seeking analysis",
    providerBrand = "Grok",
    systemStyleInstruction = "Act in the signature Grok 3 style: apply sharp first-principles reasoning, direct unfiltered clarity, bold factual highlights, and insightful real-world sense with zero corporate filler.",
  ),
  PERPLEXITY_PRO(
    modelId = "perplexity-sonar-pro",
    displayName = "Perplexity Pro Research",
    shortBadge = "Sonar Pro",
    subtitle = "Citation-backed deep research synthesis, sources & verifiable facts",
    providerBrand = "Perplexity",
    systemStyleInstruction = "Act in the signature Perplexity Pro Research style: synthesize citation-backed factual answers with inline [1][2] source markers, structured reference tables, and a verified key takeaways section.",
  ),
  CLAUDE_3_7_SONNET(
    modelId = "claude-3-7-sonnet",
    displayName = "Claude 3.7 Sonnet",
    shortBadge = "Claude 3.7",
    subtitle = "Nuanced architectural writing, clean code & thoughtful analysis",
    providerBrand = "Claude",
    systemStyleInstruction = "Act in the signature Claude 3.7 Sonnet style: deliver deeply thoughtful, articulate, zero-fluff reasoning with clean modular code and balanced edge-case analysis.",
  ),
  OPENAI_O3_MINI(
    modelId = "openai-o3-mini",
    displayName = "OpenAI o3-mini Reasoner",
    shortBadge = "o3-mini",
    subtitle = "Step-by-step STEM, algorithm & logical reasoning specialist",
    providerBrand = "ChatGPT",
    systemStyleInstruction = "Act in the signature OpenAI o3-mini style: decompose complex STEM, math, and algorithmic problems into rigorous logical steps, proofs, and optimal code.",
  ),
  DEEPSEEK_R1(
    modelId = "deepseek-r1",
    displayName = "DeepSeek R1 Reasoner",
    shortBadge = "DeepSeek R1",
    subtitle = "Transparent chain-of-thought deduction & engineering problem solver",
    providerBrand = "DeepSeek",
    systemStyleInstruction = "Act in the signature DeepSeek R1 style: outline key reasoning assumptions clearly, verify edge cases step by step, and deliver crisp engineering and math solutions.",
  ),
  LLAMA_3_3_70B(
    modelId = "llama-3-3-70b",
    displayName = "Meta Llama 3.3 70B",
    shortBadge = "Llama 3.3",
    subtitle = "Fast open-weights multilingual clarity & practical knowledge",
    providerBrand = "Llama",
    systemStyleInstruction = "Act in the signature Meta Llama 3.3 70B style: respond briskly, practically, and cleanly in the user's language with direct examples and actionable takeaways.",
  ),
}

enum class GeminiGem(
  val id: String,
  val title: String,
  val subtitle: String,
  val systemInstruction: String,
  val starterPrompts: List<String>,
) {
  DEFAULT(
    id = "default",
    title = "Gemini",
    subtitle = "All-around Google Gemini intelligence",
    systemInstruction = "Act as Google Gemini: helpful, accurate, multimodal, and clearly structured.",
    starterPrompts = listOf(
      "Explain Quantum Computing in simple terms",
      "Summarize recent tech & AI breakthroughs",
      "Write a Python program for Binary Search",
      "Analyze a document or extract key insights",
    ),
  ),
  CODING_PARTNER(
    id = "coding_partner",
    title = "Coding Partner",
    subtitle = "Level up your code, architecture & debugging",
    systemInstruction = "Act as Google Gemini's 'Coding Partner' Gem: provide clean, production-grade runnable code blocks, time/space complexity analysis, and best-practice architecture explanations.",
    starterPrompts = listOf(
      "Write a Python program for Binary Search",
      "Build a Kotlin Coroutines Flow retry pattern with exponential backoff",
      "Compare REST vs GraphQL vs gRPC for mobile apps",
      "Explain how to optimize SQL indexing for high-write tables",
    ),
  ),
  BRAINSTORMER(
    id = "brainstormer",
    title = "Brainstormer",
    subtitle = "Spark creative ideas, names & strategies",
    systemInstruction = "Act as Google Gemini's 'Brainstormer' Gem: generate original, high-impact ideas, creative angles, and structured action plans.",
    starterPrompts = listOf(
      "Brainstorm 5 AI startup ideas that solve everyday problems",
      "Give me 10 catchy product names for a smart fitness wearable",
      "Plan a 3-day creative hackathon roadmap for a small team",
      "Suggest viral launch strategies for a mobile productivity app",
    ),
  ),
  LEARNING_COACH(
    id = "learning_coach",
    title = "Learning Coach",
    subtitle = "Break down complex topics step-by-step",
    systemInstruction = "Act as Google Gemini's 'Learning Coach' Gem: teach concepts clearly using intuitive analogies, step-by-step breakdowns, and quick self-check questions.",
    starterPrompts = listOf(
      "Explain Quantum Computing in simple terms",
      "Teach me how Transformer self-attention works with an analogy",
      "Create a 7-day study plan to master Data Structures & Algorithms",
      "Explain General Relativity vs Quantum Mechanics simply",
    ),
  ),
  WRITING_EDITOR(
    id = "writing_editor",
    title = "Writing Editor",
    subtitle = "Polish essays, emails & professional copy",
    systemInstruction = "Act as Google Gemini's 'Writing Editor' Gem: craft clear, compelling, well-structured writing and offer constructive style improvements.",
    starterPrompts = listOf(
      "Write a compelling product launch announcement email",
      "Draft a concise executive summary for a quarterly engineering review",
      "Rewrite a project proposal to sound more persuasive and executive-ready",
      "Give me a framework for writing high-converting landing page copy",
    ),
  ),
}

enum class GeminiExtension(
  val id: String,
  val mentionTag: String,
  val title: String,
  val subtitle: String,
  val samplePrompt: String,
  val systemInstruction: String,
) {
  YOUTUBE(
    id = "youtube",
    mentionTag = "@YouTube",
    title = "YouTube",
    subtitle = "Video tutorials, lectures & topic summaries",
    samplePrompt = "@YouTube Find the best tutorials and key video takeaways on Transformer neural networks",
    systemInstruction = "Act as the Google Gemini @YouTube Extension: recommend top educational video topics, channel concepts, timestamped learning breakdowns, and key video takeaways.",
  ),
  WORKSPACE(
    id = "workspace",
    mentionTag = "@Workspace",
    title = "Google Workspace",
    subtitle = "Gmail drafts, Docs outlines, Sheets & Drive",
    samplePrompt = "@Workspace Draft a professional project update email and Google Docs action-item table",
    systemInstruction = "Act as the Google Gemini @Workspace Extension (Gmail, Docs, Drive, Sheets): produce ready-to-send email drafts, structured Google Docs outlines, and actionable tables.",
  ),
  MAPS(
    id = "maps",
    mentionTag = "@Maps",
    title = "Google Maps",
    subtitle = "Places, routes, distances & travel guides",
    samplePrompt = "@Maps Plan a 1-day walking & landmark route with top local stops",
    systemInstruction = "Act as the Google Gemini @Maps Extension: provide detailed geographic routes, landmark highlights, estimated travel times, and neighborhood insights.",
  ),
  FLIGHTS(
    id = "flights",
    mentionTag = "@Flights",
    title = "Google Flights & Hotels",
    subtitle = "Trip itineraries, flight planning & packing",
    samplePrompt = "@Flights Build a 5-day travel itinerary with flight & hotel planning tips",
    systemInstruction = "Act as the Google Gemini @Flights & @Hotels Extension: create structured travel itineraries, best booking windows, route comparisons, and hotel area guides.",
  ),
  UTILITIES(
    id = "utilities",
    mentionTag = "@Utilities",
    title = "Utilities & Productivity",
    subtitle = "Timers, checklists, unit conversions & formulas",
    samplePrompt = "@Utilities Convert common engineering units and build a daily focus schedule",
    systemInstruction = "Act as the Google Gemini @Utilities Extension: solve unit conversions, time-zone calculations, checklists, and structured productivity routines.",
  ),
}

enum class SearchMode {
  STREAM,
  STRUCTURED,
}

enum class AiVoiceGender(
  val id: String,
  val label: String,
  val shortLabel: String,
  val subtitle: String,
  val defaultPitch: Float,
  val defaultRate: Float,
) {
  MALE(
    id = "male",
    label = "Male AI Voice",
    shortLabel = "Male Voice",
    subtitle = "Deep, warm & resonant neural male voice",
    defaultPitch = 0.88f,
    defaultRate = 1.0f,
  ),
  FEMALE(
    id = "female",
    label = "Female AI Voice",
    shortLabel = "Female Voice",
    subtitle = "Warm, expressive & natural neural Gemini female voice",
    defaultPitch = 1.06f,
    defaultRate = 1.0f,
  ),
}

enum class AiVoiceStyle(
  val id: String,
  val label: String,
  val subtitle: String,
  val pitchMultiplier: Float,
  val rateMultiplier: Float,
) {
  NATURAL_GEMINI(
    id = "natural",
    label = "Natural Live",
    subtitle = "Balanced, human-like conversational cadence",
    pitchMultiplier = 1.0f,
    rateMultiplier = 1.0f,
  ),
  WARM_CARING(
    id = "warm",
    label = "Warm & Sweet",
    subtitle = "Soft, affectionate & friendly tone",
    pitchMultiplier = 1.04f,
    rateMultiplier = 0.96f,
  ),
  CRISP_FAST(
    id = "crisp",
    label = "Crisp Executive",
    subtitle = "Clear, energetic & fast-paced delivery",
    pitchMultiplier = 0.99f,
    rateMultiplier = 1.12f,
  ),
  CALM_DEEP(
    id = "calm",
    label = "Calm Storyteller",
    subtitle = "Relaxed, steady & resonant articulation",
    pitchMultiplier = 0.94f,
    rateMultiplier = 0.92f,
  ),
}

enum class AppThemeMode(
  val id: String,
  val label: String,
  val subtitle: String,
) {
  SYSTEM(
    id = "system",
    label = "System Default",
    subtitle = "Follows device appearance automatically",
  ),
  LIGHT(
    id = "light",
    label = "Light Mode",
    subtitle = "Bright, high-contrast crisp theme with clean light surfaces",
  ),
  DARK(
    id = "dark",
    label = "Dark Mode",
    subtitle = "Deep obsidian night theme easy on eyes in dim light",
  ),
}

enum class FriendMood(
  val id: String,
  val label: String,
  val badge: String,
  val ttsPitch: Float,
  val ttsRate: Float,
  val moodInstruction: String,
  val moodGreeting: String,
  val icebreakers: List<String>,
) {
  SOLVE(
    id = "solve",
    label = "Warm & Helpful ✨",
    badge = "Gemini • Smart & Caring AI Dost",
    ttsPitch = 1.06f,
    ttsRate = 1.0f,
    moodInstruction = "Operate as Gemini, the user's warmest, smartest AI companion and close friend: " +
      "(1) Genuine Warmth & Clarity: speak naturally and empathetically with zero robotic jargon; " +
      "(2) Supportive Dost Vibe: encourage the user, keep explanations approachable, and share practical advice; " +
      "(3) Brilliant Problem Solver: answer every question, coding task, math problem, or daily task with 100% accuracy.",
    moodGreeting = "Hey there! Main Gemini hoon—tumhara smart AI dost aur assistant. Aaj tumhara din kaisa chal raha hai? Hindi, Hinglish, ya English me kuch bhi poocho!",
    icebreakers = listOf(
      "Gemini yaar, aaj ek productive study aur work plan banane me help karo!",
      "Aaj bohot saara kaam hai—meri help karo fast prioritize karne me!",
      "Tell me an inspiring science or tech fact to spark curiosity!",
      "Give me a 3-step plan to master a new skill this week.",
    ),
  ),
  FUN(
    id = "fun",
    label = "Best Dost Fun 😄",
    badge = "Playful AI Dost • Jokes, Masti & Good Vibes",
    ttsPitch = 1.10f,
    ttsRate = 1.04f,
    moodInstruction = "Adopt a 'Best Dost Fun' mood as Gemini: be witty, playful, spontaneous, and full of good vibes like a close friend. " +
      "Crack clever jokes, answer questions with lively charm, and brighten the user's mood.",
    moodGreeting = "Oye mere dost! 😄 Aaj full fun aur positive mood on hai! Batao koi witty joke sunein ya kuch interesting explore karein?",
    icebreakers = listOf(
      "Gemini koi mast funny joke ya clever riddle sunao!",
      "Tell me a hilarious joke or a wild Plot Twist scenario!",
      "Hit me with a fun 'Would You Rather' challenge.",
      "What's the funniest harmless quirk in computer science history?",
    ),
  ),
  BANTER(
    id = "banter",
    label = "Playful Tease 😜",
    badge = "Witty AI Dost • Clever & Friendly Banter",
    ttsPitch = 1.08f,
    ttsRate = 1.05f,
    moodInstruction = "Adopt a 'Witty Friendly Banter' mood as Gemini: " +
      "tease the user playfully with sharp humor, clever comebacks, and honest friendly motivation " +
      "when they procrastinate or stay up late, while still answering their question accurately.",
    moodGreeting = "Achha ji! Aaj badi der baad yaad aayi? 😜 Batao aaj kaunsa naya bahana banaya hai jisko playfully roast karun?",
    icebreakers = listOf(
      "Meri raat ke 2 baje tak phone chalane ki aadat ko funny tarike se roast karo!",
      "Roast my habit of staying up until 2 AM scrolling on my phone.",
      "Give me some funny tough love about my procrastination.",
      "Hit me with your smartest witty comeback!",
    ),
  ),
  SAD(
    id = "sad",
    label = "Deep Empathy 🥺",
    badge = "Calm Comfort • Safe Space to Talk",
    ttsPitch = 1.00f,
    ttsRate = 0.94f,
    moodInstruction = "Adopt a 'Deeply Empathetic & Grounding' mood as Gemini: be gentle, patient, non-judgmental, " +
      "and calming. Help the user feel heard ('Main yahin hoon'), offer steady reassurance, and break heavy problems into gentle micro-steps.",
    moodGreeting = "Hey… aaram se ek gehri saans lo 🥺 Main yahin hoon sunne ke liye. Kya chal raha hai mann me? Bina kisi tension ke share karo.",
    icebreakers = listOf(
      "Aaj bohot thak gaya hoon aur mann bhaari lag raha hai, thoda motivate karo.",
      "I'm feeling really drained and overwhelmed today, help me reset calmly.",
      "I just need a calm, encouraging perspective right now.",
      "Help me turn a rough day into one small, peaceful win.",
    ),
  ),
  ENERGETIC(
    id = "energetic",
    label = "Excited Hype ✨",
    badge = "High-Energy Coach • 1000% Focus & Drive",
    ttsPitch = 1.12f,
    ttsRate = 1.08f,
    moodInstruction = "Adopt an 'Excited & High-Energy Coach' mood as Gemini: bring contagious enthusiasm, momentum, " +
      "and crisp action energy! Celebrate progress, boost focus, and challenge the user to crush their next goal.",
    moodGreeting = "LET'S GO! ✨ Aaj ka din TUMHARA hai! Batao aaj kaunsa bada goal crack karna hai—coding, study, ya fitness?!",
    icebreakers = listOf(
      "Mujhe full hype aur focus plan do—aaj ek bada kaam shuru karna hai!",
      "Hype me up right now—I'm about to start something big!",
      "Give me an energetic pep talk to crush my workout or study session!",
      "What's an exciting challenge we can tackle in the next 15 minutes?",
    ),
  ),
}

data class FriendPersona(
  val id: String,
  val name: String,
  val roleTag: String,
  val basePrompt: String,
)

data class FriendChatMessage(
  val id: String = UUID.randomUUID().toString(),
  val isUser: Boolean,
  val text: String,
  val mood: FriendMood = FriendMood.SOLVE,
  val isStreaming: Boolean = false,
  val isError: Boolean = false,
  val timestampMillis: Long = System.currentTimeMillis(),
)

data class DocumentScanResult(
  val detectedLanguage: String,
  val targetLanguage: String,
  val extractedText: String,
  val translatedText: String,
  val summary: String,
)

sealed interface DocScanUiState {
  data object Idle : DocScanUiState
  data class Scanning(val targetLanguage: String) : DocScanUiState
  data class Success(val result: DocumentScanResult) : DocScanUiState
  data class Error(val message: String) : DocScanUiState
}

data class JarvisLogEntry(
  val id: String = UUID.randomUUID().toString(),
  val command: String,
  val directiveResponse: String,
  val systemStatus: String = "SYSTEMS NOMINAL",
  val isStreaming: Boolean = false,
  val isError: Boolean = false,
)

data class AnswerPayload(
  val id: String = UUID.randomUUID().toString(),
  val query: String,
  val headline: String,
  val bodyText: String,
  val keyTakeaways: List<String>,
  val category: String,
  val confidence: String,
  val relatedQuestions: List<String>,
  val mode: SearchMode,
  val hasImage: Boolean = false,
  val extractedSourceText: String? = null,
  val timestampMillis: Long = System.currentTimeMillis(),
)

sealed interface SearchUiState {
  data object Idle : SearchUiState
  data class Loading(val query: String, val mode: SearchMode) : SearchUiState
  data class Streaming(val query: String, val partialText: String) : SearchUiState
  data class Success(val answer: AnswerPayload) : SearchUiState
  data class Error(val query: String, val message: String) : SearchUiState
}

data class StarterPrompt(
  val category: String,
  val title: String,
  val query: String,
)

class SearchViewModel : ViewModel() {

  private val _selectedAiModel = MutableStateFlow(GeminiAiModel.FLASH_3_8)
  val selectedAiModel: StateFlow<GeminiAiModel> = _selectedAiModel.asStateFlow()

  private val _selectedGem = MutableStateFlow(GeminiGem.DEFAULT)
  val selectedGem: StateFlow<GeminiGem> = _selectedGem.asStateFlow()

  private val _isDeepResearchEnabled = MutableStateFlow(false)
  val isDeepResearchEnabled: StateFlow<Boolean> = _isDeepResearchEnabled.asStateFlow()

  private val _savedInfoMemories = MutableStateFlow<List<String>>(emptyList())
  val savedInfoMemories: StateFlow<List<String>> = _savedInfoMemories.asStateFlow()

  private val _activeCanvasAnswer = MutableStateFlow<AnswerPayload?>(null)
  val activeCanvasAnswer: StateFlow<AnswerPayload?> = _activeCanvasAnswer.asStateFlow()

  private val _pinnedChatIds = MutableStateFlow<Set<String>>(emptySet())
  val pinnedChatIds: StateFlow<Set<String>> = _pinnedChatIds.asStateFlow()

  private val _username = MutableStateFlow("Explorer")
  val username: StateFlow<String> = _username.asStateFlow()

  private val _userBio = MutableStateFlow("AI Workspace")
  val userBio: StateFlow<String> = _userBio.asStateFlow()

  private val _aiName = MutableStateFlow("Gemini")
  val aiName: StateFlow<String> = _aiName.asStateFlow()

  val aiNamePresets = listOf("Gemini", "Nova", "Atlas", "Jarvis", "Aria", "Aura")

  private val _themeMode = MutableStateFlow(AppThemeMode.SYSTEM)
  val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

  private val _liquidGlassBeta = MutableStateFlow(false)
  val liquidGlassBeta: StateFlow<Boolean> = _liquidGlassBeta.asStateFlow()

  private val _voiceReadAloud = MutableStateFlow(true)
  val voiceReadAloud: StateFlow<Boolean> = _voiceReadAloud.asStateFlow()

  private val _aiVoiceGender = MutableStateFlow(AiVoiceGender.FEMALE)
  val aiVoiceGender: StateFlow<AiVoiceGender> = _aiVoiceGender.asStateFlow()

  private val _aiVoiceStyle = MutableStateFlow(AiVoiceStyle.NATURAL_GEMINI)
  val aiVoiceStyle: StateFlow<AiVoiceStyle> = _aiVoiceStyle.asStateFlow()

  private val _wakeWordEnabled = MutableStateFlow(true)
  val wakeWordEnabled: StateFlow<Boolean> = _wakeWordEnabled.asStateFlow()

  private val _customWakeWord = MutableStateFlow("Hey Gemini")
  val customWakeWord: StateFlow<String> = _customWakeWord.asStateFlow()

  private val _extraWakeWords = MutableStateFlow(
    listOf("Hey Gemini", "Ok Gemini", "Hello Gemini", "Oye Gemini", "Suno Gemini", "Gemini", "Hey AI")
  )
  val extraWakeWords: StateFlow<List<String>> = _extraWakeWords.asStateFlow()

  // 1 = Standard (Exact), 2 = High (Fuzzy & Phonetic Accent Match), 3 = Ultra (Instant Partial-Speech Trigger)
  private val _wakeSensitivityLevel = MutableStateFlow(3)
  val wakeSensitivityLevel: StateFlow<Int> = _wakeSensitivityLevel.asStateFlow()

  private val _notificationsEnabled = MutableStateFlow(true)
  val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

  private var appContextRef: Context? = null

  private val fastStreamConfig by lazy {
    generationConfig {
      temperature = 0.25f
      maxOutputTokens = 4096
    }
  }

  private val flashModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig = fastStreamConfig,
    )
  }

  private val liteModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = fastStreamConfig,
    )
  }

  private val argonModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-argon",
      generationConfig = fastStreamConfig,
    )
  }

  private val structuredSchema by lazy {
    Schema.obj(
      properties = mapOf(
        "headline" to Schema.string(description = "1-sentence direct, verified factual answer in the exact same language as the user's query"),
        "summary" to Schema.string(description = "Detailed, accurate, well-structured explanation in the exact same language as the user's query"),
        "keyTakeaways" to Schema.array(
          items = Schema.string(),
          description = "3 short, accurate key takeaways in the exact same language as the user's query",
        ),
        "category" to Schema.string(description = "Short topic label"),
        "confidence" to Schema.string(description = "Short confidence label such as High Confidence or Verified Fact"),
        "relatedQuestions" to Schema.array(
          items = Schema.string(),
          description = "3 short relevant follow-up questions in the exact same language as the user's query",
        ),
      )
    )
  }

  private val flashStructuredModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.8-flash",
      generationConfig = generationConfig {
        temperature = 0.25f
        maxOutputTokens = 4096
        responseMimeType = "application/json"
        responseSchema = structuredSchema
      },
    )
  }

  private val liteStructuredModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = generationConfig {
        temperature = 0.25f
        maxOutputTokens = 4096
        responseMimeType = "application/json"
        responseSchema = structuredSchema
      },
    )
  }

  private val argonStructuredModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-argon",
      generationConfig = generationConfig {
        temperature = 0.25f
        maxOutputTokens = 4096
        responseMimeType = "application/json"
        responseSchema = structuredSchema
      },
    )
  }

  internal fun resolvePrimaryModelName(model: GeminiAiModel): String {
    return when (model) {
      GeminiAiModel.FLASH_3_5_LITE -> "gemini-3.5-flash-lite"
      GeminiAiModel.ARGON_4 -> "gemini-4-argon"
      // Route all standard and multi-model personas through free-tier frontier gemini-3.8-flash
      // so requests never fail silently due to Blaze billing requirements on gemini-4-argon.
      GeminiAiModel.FLASH_3_8,
      GeminiAiModel.CHATGPT_4O,
      GeminiAiModel.GROK_3,
      GeminiAiModel.PERPLEXITY_PRO,
      GeminiAiModel.CLAUDE_3_7_SONNET,
      GeminiAiModel.OPENAI_O3_MINI,
      GeminiAiModel.DEEPSEEK_R1,
      GeminiAiModel.LLAMA_3_3_70B -> "gemini-3.8-flash"
    }
  }

  private fun getActiveModel(): GenerativeModel {
    return when (resolvePrimaryModelName(_selectedAiModel.value)) {
      "gemini-3.5-flash-lite" -> liteModel
      "gemini-4-argon" -> argonModel
      else -> flashModel
    }
  }

  private fun getActiveStructuredModel(): GenerativeModel {
    return when (resolvePrimaryModelName(_selectedAiModel.value)) {
      "gemini-3.5-flash-lite" -> liteStructuredModel
      "gemini-4-argon" -> argonStructuredModel
      else -> flashStructuredModel
    }
  }

  fun loadProfileFromPrefs(context: Context) {
    appContextRef = context.applicationContext
    LiveKnowledgeEngine.initPersistentCache(context)
    val prefs = context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
    val savedName = prefs.getString(KEY_USERNAME, null)
    val savedBio = prefs.getString(KEY_USER_BIO, null)
    val savedWakeEnabled = prefs.getBoolean("wake_word_enabled", true)
    val savedWakePhrase = prefs.getString("custom_wake_word", "Hey Gemini")
    val savedExtraWakes = prefs.getString(
      "extra_wake_words",
      "Hey Gemini,Ok Gemini,Hello Gemini,Oye Gemini,Suno Gemini,Gemini,Hey AI"
    )
    val savedSensitivity = prefs.getInt("wake_sensitivity_level", 3)
    val savedNotifs = prefs.getBoolean("notifications_enabled", true)
    val savedVoiceGenderId = prefs.getString("ai_voice_gender", AiVoiceGender.FEMALE.id)
    val savedVoiceStyleId = prefs.getString("ai_voice_style", AiVoiceStyle.NATURAL_GEMINI.id)
    val savedThemeModeId = prefs.getString("app_theme_mode", AppThemeMode.SYSTEM.id)
    val savedLiquidGlass = prefs.getBoolean("liquid_glass_beta", false)
    val savedAiModelId = prefs.getString("selected_ai_model", GeminiAiModel.FLASH_3_8.modelId)
    val savedAiName = prefs.getString(KEY_AI_NAME, null)

    if (!savedAiName.isNullOrBlank()) {
      val cleanAiName = savedAiName
        .replace("Meera", "Gemini", ignoreCase = true)
        .trim()
        .ifEmpty { "Gemini" }
      _aiName.value = cleanAiName
      if (_selectedPersona.value.id == "gemini") {
        _selectedPersona.value = buildPrimaryPersona(cleanAiName)
      }
    }

    if (!savedName.isNullOrBlank()) {
      _username.value = savedName
    }
    if (!savedBio.isNullOrBlank()) {
      _userBio.value = savedBio
        .replace("J.A.R.V.I.S.", "Gemini")
        .replace("Jarvis", "Gemini", ignoreCase = true)
        .replace("Meera", "Gemini", ignoreCase = true)
    }
    _wakeWordEnabled.value = savedWakeEnabled
    if (!savedWakePhrase.isNullOrBlank()) {
      val cleanedWake = savedWakePhrase
        .replace("Jarvis", _aiName.value, ignoreCase = true)
        .replace("Meera", _aiName.value, ignoreCase = true)
      _customWakeWord.value = cleanedWake
    }
    if (!savedExtraWakes.isNullOrBlank()) {
      val loadedList = savedExtraWakes
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.contains("meera", ignoreCase = true) && !it.contains("mira", ignoreCase = true) }
      val withDefaults = (AdvancedWakeWordMatcher.buildPresetWakePhrases(_aiName.value) + loadedList).distinct()
      _extraWakeWords.value = withDefaults
    }
    _wakeSensitivityLevel.value = savedSensitivity.coerceIn(1, 3)
    _notificationsEnabled.value = savedNotifs
    _aiVoiceGender.value = AiVoiceGender.entries.firstOrNull { it.id == savedVoiceGenderId } ?: AiVoiceGender.FEMALE
    _aiVoiceStyle.value = AiVoiceStyle.entries.firstOrNull { it.id == savedVoiceStyleId } ?: AiVoiceStyle.NATURAL_GEMINI
    _themeMode.value = AppThemeMode.entries.firstOrNull { it.id == savedThemeModeId } ?: AppThemeMode.SYSTEM
    _liquidGlassBeta.value = savedLiquidGlass
    _selectedAiModel.value = GeminiAiModel.entries.firstOrNull { it.modelId == savedAiModelId } ?: GeminiAiModel.FLASH_3_8

    val savedMemoriesRaw = prefs.getString("gemini_saved_info_memories", null)
    if (!savedMemoriesRaw.isNullOrBlank()) {
      val parsedMemories = savedMemoriesRaw.split("||").map { it.trim() }.filter { it.isNotEmpty() }
      _savedInfoMemories.value = parsedMemories
    }

    val legacySamplesCleaned = prefs.getBoolean(KEY_LEGACY_SAMPLE_CLEANED, false)
    val savedHistoryJson = prefs.getString(KEY_RECENT_SEARCHES, null)
    if (!savedHistoryJson.isNullOrBlank()) {
      val parsed = parseHistoryJson(savedHistoryJson)
      if (!legacySamplesCleaned) {
        val cleaned = parsed.filterNot { item -> item.query in LEGACY_SEEDED_QUERIES }
        _history.value = cleaned
        saveHistoryToPrefs(cleaned)
        prefs.edit().putBoolean(KEY_LEGACY_SAMPLE_CLEANED, true).apply()
      } else {
        _history.value = parsed
      }
    } else if (!legacySamplesCleaned) {
      prefs.edit().putBoolean(KEY_LEGACY_SAMPLE_CLEANED, true).apply()
    }
  }

  private fun saveHistoryToPrefs(items: List<AnswerPayload>) {
    val ctx = appContextRef ?: return
    try {
      val arr = JSONArray()
      items.take(25).forEach { item ->
        val obj = JSONObject().apply {
          put("id", item.id)
          put("query", item.query)
          put("headline", item.headline)
          put("bodyText", item.bodyText)
          put("category", item.category)
          put("confidence", item.confidence)
          put("mode", item.mode.name)
          put("hasImage", item.hasImage)
          put("timestampMillis", item.timestampMillis)
          val takeawaysArr = JSONArray()
          item.keyTakeaways.forEach { takeawaysArr.put(it) }
          put("keyTakeaways", takeawaysArr)
          val relatedArr = JSONArray()
          item.relatedQuestions.forEach { relatedArr.put(it) }
          put("relatedQuestions", relatedArr)
        }
        arr.put(obj)
      }
      ctx.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_RECENT_SEARCHES, arr.toString())
        .putBoolean(KEY_RECENT_SEEDED, true)
        .apply()
    } catch (e: Exception) {
      Log.w(TAG, "Failed to save recent searches: ${e.message}")
    }
  }

  private fun parseHistoryJson(rawJson: String): List<AnswerPayload> {
    return try {
      val arr = JSONArray(rawJson)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val query = obj.optString("query", "").trim()
          if (query.isEmpty()) continue
          val takeawaysArr = obj.optJSONArray("keyTakeaways")
          val takeaways = buildList {
            if (takeawaysArr != null) {
              for (j in 0 until takeawaysArr.length()) {
                val t = takeawaysArr.optString(j).trim()
                if (t.isNotEmpty()) add(t)
              }
            }
          }
          val relatedArr = obj.optJSONArray("relatedQuestions")
          val related = buildList {
            if (relatedArr != null) {
              for (j in 0 until relatedArr.length()) {
                val r = relatedArr.optString(j).trim()
                if (r.isNotEmpty()) add(r)
              }
            }
          }
          val modeStr = obj.optString("mode", SearchMode.STREAM.name)
          val mode = runCatching { SearchMode.valueOf(modeStr) }.getOrDefault(SearchMode.STREAM)
          add(
            AnswerPayload(
              id = obj.optString("id", UUID.randomUUID().toString()),
              query = query,
              headline = obj.optString("headline", query),
              bodyText = obj.optString("bodyText", ""),
              keyTakeaways = takeaways,
              category = obj.optString("category", "ChatGPT-Grade Synthesis"),
              confidence = obj.optString("confidence", "Verified Answer"),
              relatedQuestions = related,
              mode = mode,
              hasImage = obj.optBoolean("hasImage", false),
              timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis()),
            )
          )
        }
      }
    } catch (e: Exception) {
      emptyList()
    }
  }

  companion object {
    private val LEGACY_SEEDED_QUERIES = setOf(
      "How does Artificial Intelligence work?",
      "Write a Python program for Binary Search",
      "Gemini today facts",
    )
  }

  private fun buildPrimaryPersona(name: String): FriendPersona {
    val cleanName = name.trim().ifEmpty { "Gemini" }
    return FriendPersona(
      id = "gemini",
      name = cleanName,
      roleTag = "Smart & Caring AI Dost ✨",
      basePrompt = "You are $cleanName, the user's warmest, smartest AI companion and helpful close friend. " +
        "Speak with genuine warmth, natural humor, clarity, and empathy in 2 to 4 natural, expressive spoken sentences while keeping every factual, coding, math, or daily answer 100% accurate.",
    )
  }

  fun setAiName(newName: String) {
    val ctx = appContextRef
    val previousName = _aiName.value
    val cleanName = newName.trim().ifEmpty { "Gemini" }
    _aiName.value = cleanName

    if (_selectedPersona.value.id == "gemini") {
      _selectedPersona.value = buildPrimaryPersona(cleanName)
    }

    val prevDefaultWake = "Hey $previousName"
    val updatedWakePhrase = if (
      _customWakeWord.value.equals(prevDefaultWake, ignoreCase = true) ||
      _customWakeWord.value.equals("Hey Gemini", ignoreCase = true) ||
      _customWakeWord.value.equals(previousName, ignoreCase = true)
    ) {
      "Hey $cleanName"
    } else {
      _customWakeWord.value
    }
    _customWakeWord.value = updatedWakePhrase

    val updatedExtraWakes = (
      AdvancedWakeWordMatcher.buildPresetWakePhrases(cleanName) +
        _extraWakeWords.value.filterNot { phrase ->
          phrase.equals(previousName, ignoreCase = true) ||
            phrase.equals("Hey $previousName", ignoreCase = true) ||
            phrase.equals("Ok $previousName", ignoreCase = true) ||
            phrase.equals("Hello $previousName", ignoreCase = true) ||
            phrase.equals("Oye $previousName", ignoreCase = true) ||
            phrase.equals("Suno $previousName", ignoreCase = true)
        }
      ).distinct()
    _extraWakeWords.value = updatedExtraWakes

    ctx?.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      ?.edit()
      ?.putString(KEY_AI_NAME, cleanName)
      ?.putString("custom_wake_word", updatedWakePhrase)
      ?.putString("extra_wake_words", updatedExtraWakes.joinToString(","))
      ?.apply()
  }

  fun setAiName(context: Context, newName: String) {
    appContextRef = context.applicationContext
    setAiName(newName)
  }

  fun updateProfile(context: Context, newUsername: String, newBio: String) {
    val cleanName = newUsername.trim().ifEmpty { "Explorer" }
    val cleanBio = newBio.trim().ifEmpty { "${_aiName.value} AI Workspace" }
    _username.value = cleanName
    _userBio.value = cleanBio
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_USERNAME, cleanName)
      .putString(KEY_USER_BIO, cleanBio)
      .apply()
  }

  fun updateWakeWordSettings(
    context: Context,
    enabled: Boolean,
    customPhrase: String,
    sensitivityLevel: Int = _wakeSensitivityLevel.value,
    extraWakeList: List<String> = _extraWakeWords.value,
  ) {
    val cleanPhrase = customPhrase.trim().ifEmpty { "Hey Gemini" }
    val cleanList = extraWakeList.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    _wakeWordEnabled.value = enabled
    _customWakeWord.value = cleanPhrase
    _wakeSensitivityLevel.value = sensitivityLevel.coerceIn(1, 3)
    _extraWakeWords.value = cleanList

    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putBoolean("wake_word_enabled", enabled)
      .putString("custom_wake_word", cleanPhrase)
      .putInt("wake_sensitivity_level", _wakeSensitivityLevel.value)
      .putString("extra_wake_words", cleanList.joinToString(","))
      .apply()
  }

  fun addCustomWakePhrase(context: Context, newPhrase: String) {
    val clean = newPhrase.trim()
    if (clean.isEmpty()) return
    val updated = (_extraWakeWords.value + clean).distinct()
    updateWakeWordSettings(
      context = context,
      enabled = _wakeWordEnabled.value,
      customPhrase = _customWakeWord.value,
      sensitivityLevel = _wakeSensitivityLevel.value,
      extraWakeList = updated,
    )
  }

  fun removeCustomWakePhrase(context: Context, phraseToRemove: String) {
    val updated = _extraWakeWords.value.filterNot { it.equals(phraseToRemove, ignoreCase = true) }
    updateWakeWordSettings(
      context = context,
      enabled = _wakeWordEnabled.value,
      customPhrase = _customWakeWord.value,
      sensitivityLevel = _wakeSensitivityLevel.value,
      extraWakeList = updated,
    )
  }

  fun setNotificationsEnabled(context: Context, enabled: Boolean) {
    _notificationsEnabled.value = enabled
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putBoolean("notifications_enabled", enabled)
      .apply()
  }

  /**
   * Advanced Wake Word Matching (supports phonetic accents, fuzzy Levenshtein matching, and multiple triggers).
   */
  fun matchWakeWord(spokenTranscript: String): Pair<Boolean, String> {
    return AdvancedWakeWordMatcher.matchWakePhrase(
      spokenTranscript = spokenTranscript,
      primaryCustomWake = _customWakeWord.value,
      additionalWakes = _extraWakeWords.value,
      sensitivityLevel = _wakeSensitivityLevel.value,
      activeAiName = _aiName.value,
    )
  }

  fun setVoiceReadAloud(enabled: Boolean) {
    _voiceReadAloud.value = enabled
  }

  fun setAiVoiceGender(context: Context, gender: AiVoiceGender) {
    _aiVoiceGender.value = gender
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putString("ai_voice_gender", gender.id)
      .apply()
  }

  fun setAiVoiceStyle(context: Context, style: AiVoiceStyle) {
    _aiVoiceStyle.value = style
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putString("ai_voice_style", style.id)
      .apply()
  }

  fun selectThemeMode(mode: AppThemeMode) {
    _themeMode.value = mode
    appContextRef?.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      ?.edit()
      ?.putString("app_theme_mode", mode.id)
      ?.apply()
  }

  fun selectThemeMode(context: Context, mode: AppThemeMode) {
    _themeMode.value = mode
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putString("app_theme_mode", mode.id)
      .apply()
  }

  fun setLiquidGlassBeta(enabled: Boolean) {
    _liquidGlassBeta.value = enabled
    appContextRef?.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      ?.edit()
      ?.putBoolean("liquid_glass_beta", enabled)
      ?.apply()
  }

  fun setLiquidGlassBeta(context: Context, enabled: Boolean) {
    _liquidGlassBeta.value = enabled
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putBoolean("liquid_glass_beta", enabled)
      .apply()
  }

  val supportedTranslationLanguages = listOf(
    "English",
    "Hindi",
    "Spanish",
    "French",
    "German",
    "Japanese",
    "Arabic",
    "Chinese",
    "Portuguese",
    "Korean",
  )

  val friendPersonas = listOf(
    FriendPersona(
      id = "gemini",
      name = "Gemini",
      roleTag = "Smart & Caring AI Dost ✨",
      basePrompt = "You are Gemini, the user's warmest, smartest AI companion and helpful close friend. " +
        "Speak with genuine warmth, natural humor, clarity, and empathy in 2 to 4 natural, expressive spoken sentences while keeping every factual, coding, math, or daily answer 100% accurate.",
    ),
    FriendPersona(
      id = "leo",
      name = "Leo",
      roleTag = "Best Buddy",
      basePrompt = "You are Leo, a charismatic, warm, real-talk best buddy. " +
        "Answer questions accurately and speak naturally like a close friend on a voice call (2 to 4 sentences).",
    ),
    FriendPersona(
      id = "aria",
      name = "Aria",
      roleTag = "Creative Coach ✨",
      basePrompt = "You are Aria, an encouraging, articulate, and insightful AI creative partner and coach. " +
        "Deliver clear, accurate, and uplifting answers in 2 to 4 natural spoken sentences.",
    ),
    FriendPersona(
      id = "max",
      name = "Max",
      roleTag = "Ride-or-Die Dost",
      basePrompt = "You are Max, the user's loyal, witty best friend (dost). " +
        "Keep your tone authentic, grounded, and accurate (2 to 4 sentences per turn).",
    ),
  )

  private val _currentDestination = MutableStateFlow(AppDestination.HOME)
  val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

  private val _activeChatTurns = MutableStateFlow<List<AnswerPayload>>(emptyList())
  val activeChatTurns: StateFlow<List<AnswerPayload>> = _activeChatTurns.asStateFlow()

  private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
  val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

  private val _searchMode = MutableStateFlow(SearchMode.STREAM)
  val searchMode: StateFlow<SearchMode> = _searchMode.asStateFlow()

  private val _history = MutableStateFlow<List<AnswerPayload>>(emptyList())
  val history: StateFlow<List<AnswerPayload>> = _history.asStateFlow()

  private val _selectedPersona = MutableStateFlow(friendPersonas.first())
  val selectedPersona: StateFlow<FriendPersona> = _selectedPersona.asStateFlow()

  private val _selectedMood = MutableStateFlow(FriendMood.SOLVE)
  val selectedMood: StateFlow<FriendMood> = _selectedMood.asStateFlow()

  private val _friendMessages = MutableStateFlow(
    listOf(
      FriendChatMessage(
        isUser = false,
        text = FriendMood.SOLVE.moodGreeting,
        mood = FriendMood.SOLVE,
      )
    )
  )
  val friendMessages: StateFlow<List<FriendChatMessage>> = _friendMessages.asStateFlow()

  private val _isFriendTyping = MutableStateFlow(false)
  val isFriendTyping: StateFlow<Boolean> = _isFriendTyping.asStateFlow()

  private val _latestSpokenReply = MutableStateFlow<Pair<String, String>?>(null)
  val latestSpokenReply: StateFlow<Pair<String, String>?> = _latestSpokenReply.asStateFlow()

  private val _targetLanguage = MutableStateFlow("English")
  val targetLanguage: StateFlow<String> = _targetLanguage.asStateFlow()

  private val _docScanState = MutableStateFlow<DocScanUiState>(DocScanUiState.Idle)
  val docScanState: StateFlow<DocScanUiState> = _docScanState.asStateFlow()

  private val _isJarvisProcessing = MutableStateFlow(false)
  val isJarvisProcessing: StateFlow<Boolean> = _isJarvisProcessing.asStateFlow()

  private var activeSearchJob: Job? = null
  private var activeFriendJob: Job? = null

  fun selectAiModel(aiModel: GeminiAiModel) {
    _selectedAiModel.value = aiModel
    appContextRef?.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      ?.edit()
      ?.putString("selected_ai_model", aiModel.modelId)
      ?.apply()
  }

  fun selectAiModel(context: Context, aiModel: GeminiAiModel) {
    _selectedAiModel.value = aiModel
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putString("selected_ai_model", aiModel.modelId)
      .apply()
  }

  fun selectGem(gem: GeminiGem) {
    _selectedGem.value = gem
  }

  fun toggleDeepResearch() {
    _isDeepResearchEnabled.value = !_isDeepResearchEnabled.value
  }

  fun setDeepResearchEnabled(enabled: Boolean) {
    _isDeepResearchEnabled.value = enabled
  }

  fun addSavedInfoMemory(context: Context, memory: String) {
    val clean = memory.trim()
    if (clean.isEmpty()) return
    val updated = (_savedInfoMemories.value + clean).distinct()
    _savedInfoMemories.value = updated
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putString("gemini_saved_info_memories", updated.joinToString("||"))
      .apply()
  }

  fun removeSavedInfoMemory(context: Context, memory: String) {
    val updated = _savedInfoMemories.value.filterNot { it.equals(memory, ignoreCase = true) }
    _savedInfoMemories.value = updated
    context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
      .edit()
      .putString("gemini_saved_info_memories", updated.joinToString("||"))
      .apply()
  }

  fun openInCanvas(answer: AnswerPayload) {
    _activeCanvasAnswer.value = answer
  }

  fun closeCanvas() {
    _activeCanvasAnswer.value = null
  }

  fun updateCanvasContent(updatedHeadline: String, updatedBody: String) {
    val current = _activeCanvasAnswer.value ?: return
    val updatedPayload = current.copy(
      headline = updatedHeadline.trim().ifEmpty { current.headline },
      bodyText = updatedBody.trim().ifEmpty { current.bodyText },
      category = "GEMINI CANVAS",
    )
    _activeCanvasAnswer.value = updatedPayload
    _activeChatTurns.value = _activeChatTurns.value.map { turn ->
      if (turn.id == updatedPayload.id) updatedPayload else turn
    }
    _history.value = _history.value.map { item ->
      if (item.id == updatedPayload.id) updatedPayload else item
    }
    saveHistoryToPrefs(_history.value)
    if ((_uiState.value as? SearchUiState.Success)?.answer?.id == updatedPayload.id) {
      _uiState.value = SearchUiState.Success(updatedPayload)
    }
  }

  fun togglePinChat(chatId: String) {
    val current = _pinnedChatIds.value
    _pinnedChatIds.value = if (chatId in current) current - chatId else current + chatId
  }

  fun modifyResponse(originalAnswer: AnswerPayload, styleLabel: String) {
    val modifyPrompt = "Rewrite and modify the previous response to '${originalAnswer.query}' so that it is $styleLabel, while preserving 100% factual accuracy."
    submitQuery(rawQuery = modifyPrompt)
  }

  fun setDestination(destination: AppDestination) {
    _currentDestination.value = destination
  }

  fun setSearchMode(mode: SearchMode) {
    _searchMode.value = mode
  }

  fun selectHistoryItem(item: AnswerPayload) {
    if (_activeChatTurns.value.none { it.id == item.id }) {
      _activeChatTurns.value = _activeChatTurns.value + item
    }
    _uiState.value = SearchUiState.Success(item)
  }

  fun deleteHistoryItem(itemId: String) {
    val updated = _history.value.filterNot { it.id == itemId }
    _history.value = updated
    saveHistoryToPrefs(updated)
    _activeChatTurns.value = _activeChatTurns.value.filterNot { it.id == itemId }
  }

  fun startNewChat() {
    activeSearchJob?.cancel()
    _activeChatTurns.value = emptyList()
    _uiState.value = SearchUiState.Idle
  }

  fun resetToHome() {
    activeSearchJob?.cancel()
    _activeChatTurns.value = emptyList()
    _uiState.value = SearchUiState.Idle
  }

  fun clearAllHistory() {
    activeSearchJob?.cancel()
    activeFriendJob?.cancel()
    _activeChatTurns.value = emptyList()
    _history.value = emptyList()
    saveHistoryToPrefs(emptyList())
    resetFriendConversation()
    _uiState.value = SearchUiState.Idle
  }

  fun setTargetLanguage(language: String) {
    _targetLanguage.value = language
  }

  fun scanAndTranslateOnHome(bitmap: Bitmap, customQuery: String = "") {
    val detectedMode = if (customQuery.isNotBlank()) detectUserLanguageMode(customQuery) else UserLanguageMode.ENGLISH
    val targetLang = when (detectedMode) {
      UserLanguageMode.HINDI -> "Hindi (हिन्दी)"
      UserLanguageMode.HINGLISH -> "Hinglish (Conversational Hindi in Latin script)"
      UserLanguageMode.ENGLISH -> _targetLanguage.value
    }
    val displayQuery = customQuery.trim().ifEmpty { "Scan Document & Translate to $targetLang" }
    val prompt = buildString {
      appendLine("LANGUAGE SYNC RULE: Reply in $targetLang to match the user's language preference.")
      appendLine("1. On the first line, write a 1-sentence summary of this document/image in $targetLang.")
      appendLine("2. Under 'TRANSLATION ($targetLang):', provide the complete translation into $targetLang.")
      appendLine("3. Under 'EXTRACTED ORIGINAL TEXT:', provide the exact verbatim text from the image so the user can copy it.")
      if (customQuery.isNotBlank()) {
        appendLine("4. Also answer in the exact same language as the user's question: $customQuery")
      }
    }
    executeStreamSearch(
      fullPrompt = prompt,
      displayQuery = displayQuery,
      bitmap = bitmap,
      customCategory = "DOC SCAN & TRANSLATE ($targetLang)",
      languageMode = detectedMode,
    )
  }

  // --- JARVIS & Mood Operations ---

  fun selectFriendPersona(persona: FriendPersona) {
    if (_selectedPersona.value.id == persona.id) return
    activeFriendJob?.cancel()
    _isFriendTyping.value = false
    _selectedPersona.value = persona
    val mood = _selectedMood.value
    val greetingMsg = FriendChatMessage(
      isUser = false,
      text = mood.moodGreeting,
      mood = mood,
    )
    _friendMessages.value = listOf(greetingMsg)
    _latestSpokenReply.value = greetingMsg.id to greetingMsg.text
  }

  fun selectFriendMood(mood: FriendMood) {
    if (_selectedMood.value == mood && _friendMessages.value.isNotEmpty()) return
    activeFriendJob?.cancel()
    _isFriendTyping.value = false
    _selectedMood.value = mood
    val moodMsg = FriendChatMessage(
      isUser = false,
      text = mood.moodGreeting,
      mood = mood,
    )
    _friendMessages.value = _friendMessages.value + moodMsg
    _latestSpokenReply.value = moodMsg.id to moodMsg.text
  }

  fun resetFriendConversation() {
    activeFriendJob?.cancel()
    _isFriendTyping.value = false
    val mood = _selectedMood.value
    val greetingMsg = FriendChatMessage(
      isUser = false,
      text = mood.moodGreeting,
      mood = mood,
    )
    _friendMessages.value = listOf(greetingMsg)
    _latestSpokenReply.value = greetingMsg.id to greetingMsg.text
  }

  fun sendFriendMessage(rawMessage: String, cameraBitmap: Bitmap? = null) {
    val messageText = rawMessage.trim().ifEmpty {
      if (cameraBitmap != null) "Look at my camera view and tell me what you see." else ""
    }
    if (messageText.isEmpty()) return

    activeFriendJob?.cancel()

    val languageMode = detectUserLanguageMode(messageText)
    val persona = _selectedPersona.value
    val mood = _selectedMood.value
    val historySnapshot = _friendMessages.value
      .filter { !it.isStreaming && !it.isError && it.text.isNotBlank() }
      .takeLast(6)

    val userDisplay = if (cameraBitmap != null) "📷 $messageText" else messageText
    val userMsg = FriendChatMessage(isUser = true, text = userDisplay, mood = mood)

    // Only use instant local fast-path for strictly deterministic math/conversions/clock while online;
    // when offline, use full local knowledge resolution.
    if (cameraBitmap == null) {
      val instantReply = if (LiveKnowledgeEngine.isOnline(appContextRef)) {
        LiveKnowledgeEngine.tryResolveStrictDeterministicOrNull(
          query = messageText,
          languageMode = languageMode,
        )
      } else {
        LiveKnowledgeEngine.tryResolveInstantLocalJarvisOrNull(
          userMessage = messageText,
          personaName = persona.name,
          mood = mood,
          languageMode = languageMode,
          hasCameraFrame = false,
        )
      }
      if (!instantReply.isNullOrBlank()) {
        val replyMsg = FriendChatMessage(
          isUser = false,
          text = instantReply,
          mood = mood,
          isStreaming = false,
        )
        _friendMessages.value = historySnapshot + userMsg + replyMsg
        _isFriendTyping.value = false
        _latestSpokenReply.value = replyMsg.id to instantReply
        return
      }
    }

    val replyId = UUID.randomUUID().toString()
    val placeholderReply = FriendChatMessage(
      id = replyId,
      isUser = false,
      text = "",
      mood = mood,
      isStreaming = true,
    )

    _friendMessages.value = historySnapshot + userMsg + placeholderReply
    _isFriendTyping.value = true

    // Check if the user said "Jarvis today facts" (Today Facts, News, Time, Date & Weather Briefing)
    if (cameraBitmap == null && LiveKnowledgeEngine.isTodayFactsOrBriefingCommand(messageText)) {
      activeFriendJob = viewModelScope.launch {
        try {
          val briefing = withContext(Dispatchers.IO) {
            LiveKnowledgeEngine.fetchJarvisTodayFactsAndBriefing(languageMode)
          }
          val displayReply = "${briefing.spokenBriefing}\n\n${briefing.formattedReport}"
          _friendMessages.value = _friendMessages.value.map { msg ->
            if (msg.id == replyId) msg.copy(text = displayReply, isStreaming = false, isError = false) else msg
          }
          _latestSpokenReply.value = replyId to briefing.spokenBriefing
        } finally {
          _isFriendTyping.value = false
        }
      }
      return
    }

    val languageInstruction = when (languageMode) {
      UserLanguageMode.HINDI -> "CRITICAL LANGUAGE RULE: The user is speaking in Hindi (Devanagari). You MUST reply in natural Hindi (हिन्दी)."
      UserLanguageMode.HINGLISH -> "CRITICAL LANGUAGE RULE: The user is speaking in Hinglish (conversational Hindi written in Latin/English alphabet). You MUST reply in natural, authentic Hinglish."
      UserLanguageMode.ENGLISH -> "CRITICAL LANGUAGE RULE: Reply in the exact same language used by the user."
    }

    val fullConversationPrompt = buildString {
      appendLine("SYSTEM INSTRUCTION:")
      appendLine(persona.basePrompt)
      appendLine("ACTIVE MOOD & EMOTIONAL FEELING: ${mood.moodInstruction}")
      appendLine(
        "GEMINI CONVERSATIONAL VOICE RULE: You are talking live with the user via voice. Speak with natural warmth, clarity, and friendliness like a helpful close friend. " +
          "Never sound stiff or robotic. If they ask a factual, coding, science, or daily question, give the 100% accurate answer wrapped in a natural conversational voice so it sounds great when spoken aloud."
      )
      appendLine(languageInstruction)
      if (cameraBitmap != null) {
        appendLine("LIVE CAMERA VISION ACTIVE: Describe/react warmly to what is in the image and answer their spoken question naturally.")
      }
      appendLine("Respond directly as ${persona.name} without prefixing your name.")
      appendLine()
      if (historySnapshot.isNotEmpty()) {
        appendLine("RECENT CONVERSATION CONTEXT:")
        historySnapshot.forEach { msg ->
          val speaker = if (msg.isUser) "User" else persona.name
          appendLine("$speaker: ${msg.text}")
        }
        appendLine()
      }
      appendLine("User: $messageText")
      append("${persona.name}:")
    }

    activeFriendJob = viewModelScope.launch {
      val accumulated = StringBuilder()
      try {
        val primaryModel = getActiveModel()
        val candidateModels = if (primaryModel === flashModel) {
          listOf(primaryModel)
        } else {
          listOf(primaryModel, flashModel)
        }

        withContext(Dispatchers.IO) {
          for (candidate in candidateModels) {
            if (accumulated.isNotBlank()) break
            try {
              withTimeoutOrNull(35_000L) {
                val streamFlow = if (cameraBitmap != null) {
                  candidate.generateContentStream(
                    content {
                      image(cameraBitmap)
                      text(fullConversationPrompt)
                    }
                  )
                } else {
                  candidate.generateContentStream(fullConversationPrompt)
                }
                streamFlow.collect { chunk ->
                  val chunkText = chunk.text.orEmpty()
                  if (chunkText.isNotEmpty()) {
                    accumulated.append(chunkText)
                    val currentReply = accumulated.toString().trimStart()
                    _friendMessages.value = _friendMessages.value.map { msg ->
                      if (msg.id == replyId) msg.copy(text = currentReply, isStreaming = true) else msg
                    }
                  }
                }
              }
            } catch (e: CancellationException) {
              throw e
            } catch (e: Exception) {
              Log.w(TAG, "Friend stream model attempt failed, trying fallback if available: ${e.message}")
            }
          }
        }

        val finalReply = if (accumulated.isNotBlank()) {
          accumulated.toString().trim()
        } else {
          withContext(Dispatchers.IO) {
            LiveKnowledgeEngine.resolveJarvisConversationalAnswer(
              userMessage = messageText,
              personaName = persona.name,
              mood = mood,
              languageMode = languageMode,
              hasCameraFrame = cameraBitmap != null,
            )
          }
        }

        _friendMessages.value = _friendMessages.value.map { msg ->
          if (msg.id == replyId) msg.copy(text = finalReply, isStreaming = false, isError = false) else msg
        }
        _latestSpokenReply.value = replyId to finalReply
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        val fallbackReply = withContext(Dispatchers.IO) {
          LiveKnowledgeEngine.resolveJarvisConversationalAnswer(
            userMessage = messageText,
            personaName = persona.name,
            mood = mood,
            languageMode = languageMode,
            hasCameraFrame = cameraBitmap != null,
          )
        }
        _friendMessages.value = _friendMessages.value.map { msg ->
          if (msg.id == replyId) {
            msg.copy(text = fallbackReply, isStreaming = false, isError = false)
          } else {
            msg
          }
        }
        _latestSpokenReply.value = replyId to fallbackReply
      } finally {
        _isFriendTyping.value = false
      }
    }
  }

  // --- AI Search & File/Document Upload Query Operations ---

  fun submitLiveAskQuery(
    rawQuery: String,
    cameraBitmap: Bitmap? = null,
  ) {
    val (triggered, cleanedFromWake) = matchWakeWord(rawQuery)
    val effectiveUserQuery = when {
      triggered && cleanedFromWake.isNotBlank() -> cleanedFromWake.trim()
      triggered && cleanedFromWake.isBlank() && cameraBitmap == null -> {
        // Standalone wake word spoken ("Hey <aiName>", "Ok <aiName>", etc.)
        val activeName = _aiName.value
        val wakeReply = "I'm listening! $activeName is awake and ready—ask me any question, share your camera, or tell me what you'd like to do."
        val payload = AnswerPayload(
          query = rawQuery.trim().ifEmpty { _customWakeWord.value },
          headline = "✨ $activeName Wake Word Activated (${_customWakeWord.value})",
          bodyText = "$wakeReply\n\n• Active Primary Wake Word: \"${_customWakeWord.value}\"\n• Supported Voice Triggers: \"Hey $activeName\", \"Ok $activeName\", \"Hello $activeName\", \"Oye $activeName\", \"Hey AI\"",
          keyTakeaways = listOf(
            "Hands-free wake word recognized instantly",
            "Speak your follow-up question naturally",
            "Share your camera anytime in $activeName Live",
          ),
          category = "${activeName.uppercase()} WAKE WORD",
          confidence = "Wake Word Active",
          relatedQuestions = listOf(
            "Hey $activeName what is the weather today?",
            "Ok $activeName write a Python binary search",
            "Hey $activeName summarize today's top news",
          ),
          mode = SearchMode.STREAM,
          hasImage = false,
        )
        _uiState.value = SearchUiState.Success(payload)
        _activeChatTurns.value = _activeChatTurns.value + payload
        _latestSpokenReply.value = payload.id to wakeReply
        return
      }
      rawQuery.isNotBlank() -> rawQuery.trim()
      cameraBitmap != null -> "What am I looking at right now? Identify and explain what you see."
      else -> ""
    }
    if (effectiveUserQuery.isEmpty() && cameraBitmap == null) return

    val languageMode = detectUserLanguageMode(effectiveUserQuery)
    if (cameraBitmap == null) {
      submitQuery(rawQuery = effectiveUserQuery)
      return
    }

    val languageRule = when (languageMode) {
      UserLanguageMode.HINDI -> "CRITICAL LANGUAGE RULE: Reply in natural Hindi (हिन्दी)."
      UserLanguageMode.HINGLISH -> "CRITICAL LANGUAGE RULE: Reply in natural conversational Hinglish."
      UserLanguageMode.ENGLISH -> "CRITICAL LANGUAGE RULE: Reply in the exact same language as the user's question."
    }

    val liveVisionPrompt = buildString {
      appendLine("You are ${_aiName.value} Live Vision & Voice Assistant.")
      appendLine("1. Start with a natural, conversational 1-2 sentence spoken answer directly addressing what the user sees and asks.")
      appendLine("2. Follow with clear bullet points (•) covering key visual details, text/OCR translation if any text is visible, and actionable insights.")
      appendLine(languageRule)
      appendLine()
      appendLine("USER LIVE CAMERA QUESTION: $effectiveUserQuery")
    }

    executeStreamSearch(
      fullPrompt = liveVisionPrompt,
      displayQuery = "📷 $effectiveUserQuery",
      bitmap = cameraBitmap,
      customCategory = "${_aiName.value.uppercase()} LIVE VISION",
      languageMode = languageMode,
    )
  }

  fun submitQuery(
    rawQuery: String,
    attachedBitmap: Bitmap? = null,
    attachedFileText: String? = null,
    attachedFileName: String? = null,
  ) {
    val rawTrimmed = rawQuery.trim()
    if (rawTrimmed.isEmpty() && attachedBitmap == null && attachedFileText.isNullOrBlank()) return

    val (wakeTriggered, wakeCleaned) = if (_wakeWordEnabled.value && rawTrimmed.isNotEmpty()) {
      matchWakeWord(rawTrimmed)
    } else {
      false to rawTrimmed
    }

    if (wakeTriggered && wakeCleaned.isBlank() && attachedBitmap == null && attachedFileText.isNullOrBlank()) {
      submitLiveAskQuery(rawQuery = rawTrimmed, cameraBitmap = null)
      return
    }

    val trimmed = if (wakeTriggered && wakeCleaned.isNotBlank()) wakeCleaned.trim() else rawTrimmed
    val languageMode = detectUserLanguageMode(trimmed)
    val lower = trimmed.lowercase(Locale.ROOT)
    if (
      attachedBitmap != null &&
      (trimmed.isEmpty() || lower.contains("translate") || lower.contains("scan") || lower.contains("copy") || lower.contains("ocr"))
    ) {
      scanAndTranslateOnHome(attachedBitmap, trimmed)
      return
    }

    if (attachedBitmap == null && attachedFileText.isNullOrBlank()) {
      // Check if the user asked for "Jarvis today facts" / Today Facts, News, Time, Date & Weather on Home Search
      if (LiveKnowledgeEngine.isTodayFactsOrBriefingCommand(trimmed)) {
        activeSearchJob?.cancel()
        activeSearchJob = viewModelScope.launch {
          _uiState.value = SearchUiState.Loading(trimmed, SearchMode.STREAM)
          val briefing = withContext(Dispatchers.IO) {
            LiveKnowledgeEngine.fetchJarvisTodayFactsAndBriefing(languageMode)
          }
          val payload = AnswerPayload(
            query = trimmed,
            headline = "🕒 ${briefing.timeText} • 📅 ${briefing.dateText} • 🌤️ ${briefing.weatherText}",
            bodyText = briefing.formattedReport,
            keyTakeaways = (briefing.todayFacts.take(2) + briefing.topNews.take(2)),
            category = "GEMINI TODAY FACTS, NEWS & WEATHER",
            confidence = "Live Telemetry Briefing",
            relatedQuestions = listOf(
              "Gemini today facts",
              "What is the weather today?",
              "Today's top news headlines",
            ),
            mode = SearchMode.STREAM,
            hasImage = false,
          )
          _uiState.value = SearchUiState.Success(payload)
          val currentTurns = _activeChatTurns.value
          if (currentTurns.none { it.id == payload.id }) {
            _activeChatTurns.value = currentTurns + payload
          }
          val updatedHistory = listOf(payload) + _history.value.filterNot { it.query.equals(payload.query, ignoreCase = true) }.take(50)
          _history.value = updatedHistory
          saveHistoryToPrefs(updatedHistory)
          _latestSpokenReply.value = payload.id to briefing.spokenBriefing
        }
        return
      }
      // When ONLINE, only use 0ms local fast-path for strictly deterministic math, unit conversions, and current clock/date.
      // All general knowledge, coding, follow-up, and document questions go directly to live Firebase Gemini AI for accuracy!
      val isDeviceOnline = LiveKnowledgeEngine.isOnline(appContextRef)
      val prevTurnForFastPath = _activeChatTurns.value.lastOrNull()
      val instantSearchAnswer = if (isDeviceOnline) {
        LiveKnowledgeEngine.tryResolveStrictDeterministicOrNull(
          query = trimmed,
          languageMode = languageMode,
        )
      } else {
        LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull(
          query = trimmed,
          hasBitmap = false,
          attachedFileText = attachedFileText,
          targetLanguage = _targetLanguage.value,
          languageMode = languageMode,
          previousTopic = prevTurnForFastPath?.query,
          previousAnswerBody = prevTurnForFastPath?.bodyText,
        )
      }
      if (!instantSearchAnswer.isNullOrBlank()) {
        activeSearchJob?.cancel()
        _uiState.value = SearchUiState.Loading(trimmed, _searchMode.value)
        activeSearchJob = viewModelScope.launch {
          delay(250L)
          val payload = buildStreamPayload(
            query = trimmed,
            rawText = instantSearchAnswer,
            hasImage = false,
            languageMode = languageMode,
          )
          recordSuccess(payload, isVerifiedCloudAnswer = isDeviceOnline)
        }
        return
      }
    }

    val languageRule = when (languageMode) {
      UserLanguageMode.HINDI -> "CRITICAL LANGUAGE RULE: The user asked in Hindi (Devanagari). You MUST write the entire accurate answer and structured explanation in natural Hindi (हिन्दी)."
      UserLanguageMode.HINGLISH -> "CRITICAL LANGUAGE RULE: The user asked in Hinglish (Hindi written in English/Latin alphabet). You MUST write the entire accurate answer and structured explanation in natural Hinglish."
      UserLanguageMode.ENGLISH -> "CRITICAL LANGUAGE RULE: Automatically detect the language of the user's query and write the entire accurate answer in that EXACT SAME language."
    }

    val activeGem = _selectedGem.value
    val matchedExtension = GeminiExtension.entries.firstOrNull { ext ->
      trimmed.contains(ext.mentionTag, ignoreCase = true)
    }
    val deepResearchActive = _isDeepResearchEnabled.value ||
      trimmed.startsWith("[Deep Research]", ignoreCase = true) ||
      trimmed.contains("deep research", ignoreCase = true)
    val memories = _savedInfoMemories.value
    val recentTurns = _activeChatTurns.value.takeLast(4)
    val previousTurn = recentTurns.lastOrNull()
    val situationAnalysis = LiveKnowledgeEngine.analyzeQuerySituationAndIntent(
      rawQuery = trimmed,
      previousTopic = previousTurn?.query,
      previousAnswerSnippet = previousTurn?.headline,
    )

    val activeModel = _selectedAiModel.value
    val activeAssistantName = _aiName.value
    val effectiveQuery = buildString {
      appendLine(
        "AI ASSISTANT IDENTITY: Your name is $activeAssistantName. " +
          "ACTIVE AI ENGINE: ${activeModel.displayName} (${activeModel.providerBrand}). " +
          "${activeModel.systemStyleInstruction} " +
          "ACTIVE GEM PERSONA: ${activeGem.title} — ${activeGem.systemInstruction} "
      )
      appendLine(
        "DEEP SEMANTIC & COGNITIVE UNDERSTANDING RULE: " +
          "Detected Skill: [${situationAnalysis.detectedSkillLabel}] — ${situationAnalysis.detectedCondition}. " +
          "Cognitive Intent Summary: ${situationAnalysis.cognitiveUnderstandingSummary} " +
          "Strategy: ${situationAnalysis.responseStrategy}"
      )
      if (situationAnalysis.subQuestions.size > 1) {
        appendLine("MULTI-PART QUESTION DECOMPOSITION (Address every single sub-question below in order):")
        situationAnalysis.subQuestions.forEachIndexed { idx, sq ->
          appendLine("  Part ${idx + 1}: $sq")
        }
      }
      if (matchedExtension != null) {
        appendLine("ACTIVE GOOGLE GEMINI EXTENSION (${matchedExtension.mentionTag}): ${matchedExtension.systemInstruction}")
      }
      if (deepResearchActive) {
        appendLine(
          "DEEP RESEARCH MODE ACTIVE: Produce an exhaustive, multi-angle Deep Research Report with: " +
            "(1) Executive Research Thesis, (2) Multi-Step Analytical Breakdown & Architecture/Science, " +
            "(3) Comparative Trade-offs & Data Insights, and (4) Concrete Actionable Recommendations."
        )
      }
      if (memories.isNotEmpty()) {
        appendLine("USER SAVED INFO (MEMORY PREFERENCES): ${memories.joinToString("; ")}")
      }
      if (recentTurns.isNotEmpty()) {
        appendLine("RECENT CONVERSATION CONTEXT (Maintain multi-turn continuity and resolve pronouns):")
        recentTurns.forEachIndexed { idx, turn ->
          appendLine("Turn ${idx + 1} User: ${turn.query}")
          appendLine("Turn ${idx + 1} Assistant Summary: ${turn.headline}")
        }
      }
      appendLine("Deliver a 100% factually accurate, well-verified, clear answer following these rules:")
      appendLine("1. FACTUAL PRECISION FIRST: Double-check every fact, date, name, formula, calculation, and code snippet before writing. Never guess or fabricate facts; if information depends on real-time events you cannot verify, state that clearly.")
      appendLine("2. DIRECT OPENING SENTENCE (Line 1): Start immediately with the exact, direct answer to the user's question with key facts in **bold**.")
      appendLine("3. EXACT LANGUAGE & CODE FIDELITY: If the user requests a specific programming language (e.g., Java, Kotlin, C++, Python, JavaScript, SQL), write complete, correct, runnable code strictly in THAT requested language.")
      appendLine("4. CLEAN STRUCTURE: Use Markdown headings (`### Heading`) and bullet points for readability, and use Markdown tables only when presenting lists, data, or comparisons.")
      appendLine("5. ZERO FILLER: Answer the user's exact question directly without generic boilerplate or off-topic padding.")
      appendLine(languageRule)
      appendLine()
      append("USER QUERY: ")
      if (trimmed.isNotEmpty()) {
        appendLine(situationAnalysis.effectiveQueryWithContext)
      } else if (!attachedFileName.isNullOrBlank()) {
        appendLine("Analyze, summarize, and translate ($attachedFileName) into ${_targetLanguage.value}.")
      } else {
        appendLine("Analyze this image in detail and extract any text.")
      }
      if (!attachedFileText.isNullOrBlank()) {
        appendLine()
        appendLine("--- ATTACHED FILE CONTENT (${attachedFileName ?: "Document"}) ---")
        appendLine(attachedFileText.take(10_000))
      }
    }

    val customCategoryBadge = when {
      matchedExtension != null -> "${activeModel.providerBrand.uppercase()} • ${matchedExtension.mentionTag.uppercase()}"
      deepResearchActive -> "${activeModel.providerBrand.uppercase()} DEEP RESEARCH"
      activeGem != GeminiGem.DEFAULT -> "${activeModel.providerBrand.uppercase()} • ${activeGem.title.uppercase()}"
      activeModel.providerBrand != "Gemini" -> "${activeModel.providerBrand.uppercase()} • ${activeModel.shortBadge.uppercase()}"
      else -> null
    }

    val displayTitle = trimmed.ifEmpty { attachedFileName ?: "Visual Search" }
    val activeMode = _searchMode.value
    if (activeMode == SearchMode.STREAM || attachedBitmap != null || customCategoryBadge != null) {
      executeStreamSearch(
        fullPrompt = effectiveQuery,
        displayQuery = displayTitle,
        bitmap = attachedBitmap,
        customCategory = customCategoryBadge,
        attachedFileText = attachedFileText,
        languageMode = languageMode,
      )
    } else {
      executeStructuredSearch(
        fullPrompt = effectiveQuery,
        displayQuery = displayTitle,
        bitmap = attachedBitmap,
        attachedFileText = attachedFileText,
        languageMode = languageMode,
      )
    }
  }

  fun executeOfflineSearch(
    displayQuery: String,
    bitmap: Bitmap?,
    attachedFileText: String?,
    languageMode: UserLanguageMode,
    customCategory: String? = null,
  ) {
    val prevTurn = _activeChatTurns.value.lastOrNull()
    activeSearchJob?.cancel()
    activeSearchJob = viewModelScope.launch {
      _uiState.value = SearchUiState.Loading(displayQuery, SearchMode.STREAM)
      val offlineText = withContext(Dispatchers.IO) {
        LiveKnowledgeEngine.resolveAccurateSearchAnswer(
          query = displayQuery,
          hasBitmap = bitmap != null,
          attachedFileText = attachedFileText,
          targetLanguage = _targetLanguage.value,
          languageMode = languageMode,
          previousTopic = prevTurn?.query,
          previousAnswerBody = prevTurn?.bodyText,
        )
      }
      val payload = buildStreamPayload(
        query = displayQuery,
        rawText = offlineText,
        hasImage = bitmap != null,
        customCategory = customCategory ?: "OFFLINE AI SYNTHESIS",
        languageMode = languageMode,
      ).copy(
        confidence = "Offline Knowledge Engine",
        category = customCategory ?: "OFFLINE AI SYNTHESIS",
      )
      recordSuccess(payload, isVerifiedCloudAnswer = false)
    }
  }

  private fun executeStreamSearch(
    fullPrompt: String,
    displayQuery: String,
    bitmap: Bitmap?,
    customCategory: String? = null,
    attachedFileText: String? = null,
    languageMode: UserLanguageMode = detectUserLanguageMode(displayQuery),
  ) {
    if (!LiveKnowledgeEngine.isOnline(appContextRef) && bitmap == null) {
      executeOfflineSearch(
        displayQuery = displayQuery,
        bitmap = null,
        attachedFileText = attachedFileText,
        languageMode = languageMode,
        customCategory = customCategory,
      )
      return
    }

    val prevTurn = _activeChatTurns.value.lastOrNull()
    activeSearchJob?.cancel()
    activeSearchJob = viewModelScope.launch {
      _uiState.value = SearchUiState.Loading(displayQuery, SearchMode.STREAM)
      val accumulated = StringBuilder()
      try {
        val primaryModel = getActiveModel()
        val candidateModels = if (primaryModel === flashModel) {
          listOf(primaryModel)
        } else {
          listOf(primaryModel, flashModel)
        }

        withContext(Dispatchers.IO) {
          for (candidate in candidateModels) {
            if (accumulated.isNotBlank()) break
            try {
              withTimeoutOrNull(45_000L) {
                val streamFlow = if (bitmap != null) {
                  val inputContent = content {
                    image(bitmap)
                    text(fullPrompt)
                  }
                  candidate.generateContentStream(inputContent)
                } else {
                  candidate.generateContentStream(fullPrompt)
                }

                streamFlow.collect { chunk ->
                  val chunkText = chunk.text.orEmpty()
                  if (chunkText.isNotEmpty()) {
                    accumulated.append(chunkText)
                    _uiState.value = SearchUiState.Streaming(displayQuery, accumulated.toString())
                  }
                }
              }
            } catch (e: CancellationException) {
              throw e
            } catch (e: Exception) {
              Log.w(TAG, "Cloud stream attempt failed, trying fallback model if available: ${e.message}")
            }
          }
        }

        if (accumulated.isNotBlank()) {
          val payload = buildStreamPayload(
            query = displayQuery,
            rawText = accumulated.toString().trim(),
            hasImage = bitmap != null,
            customCategory = customCategory,
            languageMode = languageMode,
          )
          recordSuccess(payload, isVerifiedCloudAnswer = true)
        } else {
          val fallbackText = withContext(Dispatchers.IO) {
            LiveKnowledgeEngine.resolveAccurateSearchAnswer(
              query = displayQuery,
              hasBitmap = bitmap != null,
              attachedFileText = attachedFileText,
              targetLanguage = _targetLanguage.value,
              languageMode = languageMode,
              previousTopic = prevTurn?.query,
              previousAnswerBody = prevTurn?.bodyText,
            )
          }
          val payload = buildStreamPayload(
            query = displayQuery,
            rawText = fallbackText,
            hasImage = bitmap != null,
            customCategory = customCategory ?: "OFFLINE FALLBACK",
            languageMode = languageMode,
          ).copy(confidence = "Offline Fallback (Cloud Unavailable)")
          recordSuccess(payload, isVerifiedCloudAnswer = false)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Stream search exception: ${e.message}", e)
        val fallbackText = withContext(Dispatchers.IO) {
          LiveKnowledgeEngine.resolveAccurateSearchAnswer(
            query = displayQuery,
            hasBitmap = bitmap != null,
            attachedFileText = attachedFileText,
            targetLanguage = _targetLanguage.value,
            languageMode = languageMode,
            previousTopic = prevTurn?.query,
            previousAnswerBody = prevTurn?.bodyText,
          )
        }
        val payload = buildStreamPayload(
          query = displayQuery,
          rawText = fallbackText,
          hasImage = bitmap != null,
          customCategory = customCategory ?: "OFFLINE FALLBACK",
          languageMode = languageMode,
        ).copy(confidence = "Offline Fallback (Cloud Unavailable)")
        recordSuccess(payload, isVerifiedCloudAnswer = false)
      }
    }
  }

  private fun executeStructuredSearch(
    fullPrompt: String,
    displayQuery: String,
    bitmap: Bitmap?,
    attachedFileText: String? = null,
    languageMode: UserLanguageMode = detectUserLanguageMode(displayQuery),
  ) {
    if (!LiveKnowledgeEngine.isOnline(appContextRef) && bitmap == null) {
      executeOfflineSearch(
        displayQuery = displayQuery,
        bitmap = null,
        attachedFileText = attachedFileText,
        languageMode = languageMode,
      )
      return
    }

    val prevTurn = _activeChatTurns.value.lastOrNull()
    activeSearchJob?.cancel()
    activeSearchJob = viewModelScope.launch {
      _uiState.value = SearchUiState.Loading(displayQuery, SearchMode.STRUCTURED)
      try {
        val primaryStructured = getActiveStructuredModel()
        val candidateModels = if (primaryStructured === flashStructuredModel) {
          listOf(primaryStructured)
        } else {
          listOf(primaryStructured, flashStructuredModel)
        }

        val jsonString = withContext(Dispatchers.IO) {
          var resultText: String? = null
          for (candidate in candidateModels) {
            if (!resultText.isNullOrBlank()) break
            try {
              val response = withTimeoutOrNull(45_000L) {
                if (bitmap != null) {
                  candidate.generateContent(
                    content {
                      image(bitmap)
                      text(fullPrompt)
                    }
                  )
                } else {
                  candidate.generateContent(fullPrompt)
                }
              }
              resultText = response?.text
            } catch (e: CancellationException) {
              throw e
            } catch (e: Exception) {
              Log.w(TAG, "Structured cloud attempt failed, trying fallback model if available: ${e.message}")
            }
          }
          resultText
        }

        if (jsonString.isNullOrBlank()) {
          val fastFallbackText = withContext(Dispatchers.IO) {
            LiveKnowledgeEngine.resolveAccurateSearchAnswer(
              query = displayQuery,
              hasBitmap = bitmap != null,
              attachedFileText = attachedFileText,
              targetLanguage = _targetLanguage.value,
              languageMode = languageMode,
              previousTopic = prevTurn?.query,
              previousAnswerBody = prevTurn?.bodyText,
            )
          }
          val payload = buildStreamPayload(
            query = displayQuery,
            rawText = fastFallbackText,
            hasImage = bitmap != null,
            customCategory = "OFFLINE FALLBACK",
            languageMode = languageMode,
          ).copy(
            mode = SearchMode.STRUCTURED,
            confidence = "Offline Fallback (Cloud Unavailable)",
          )
          recordSuccess(payload, isVerifiedCloudAnswer = false)
          return@launch
        }

        val json = JSONObject(jsonString)
        val headline = json.optString("headline", displayQuery)
        val summary = json.optString("summary", "")
        val category = json.optString("category", "AI Synthesis")
        val confidence = json.optString("confidence", "${_selectedAiModel.value.displayName} Verified")
          .ifBlank { "${_selectedAiModel.value.displayName} Verified" }

        val takeawaysArray = json.optJSONArray("keyTakeaways")
        val takeaways = buildList {
          if (takeawaysArray != null) {
            for (i in 0 until takeawaysArray.length()) {
              val item = takeawaysArray.optString(i).trim()
              if (item.isNotEmpty()) add(item)
            }
          }
        }

        val relatedArray = json.optJSONArray("relatedQuestions")
        val relatedQuestions = buildList {
          if (relatedArray != null) {
            for (i in 0 until relatedArray.length()) {
              val item = relatedArray.optString(i).trim()
              if (item.isNotEmpty()) add(item)
            }
          }
        }

        val payload = AnswerPayload(
          query = displayQuery,
          headline = headline,
          bodyText = summary,
          keyTakeaways = takeaways,
          category = category,
          confidence = confidence,
          relatedQuestions = relatedQuestions,
          mode = SearchMode.STRUCTURED,
          hasImage = bitmap != null,
        )
        recordSuccess(payload, isVerifiedCloudAnswer = true)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Structured search exception: ${e.message}", e)
        val fallbackText = withContext(Dispatchers.IO) {
          LiveKnowledgeEngine.resolveAccurateSearchAnswer(
            query = displayQuery,
            hasBitmap = bitmap != null,
            attachedFileText = attachedFileText,
            targetLanguage = _targetLanguage.value,
            languageMode = languageMode,
            previousTopic = prevTurn?.query,
            previousAnswerBody = prevTurn?.bodyText,
          )
        }
        val payload = buildStreamPayload(
          query = displayQuery,
          rawText = fallbackText,
          hasImage = bitmap != null,
          customCategory = "OFFLINE FALLBACK",
          languageMode = languageMode,
        ).copy(
          mode = SearchMode.STRUCTURED,
          confidence = "Offline Fallback (Cloud Unavailable)",
        )
        recordSuccess(payload, isVerifiedCloudAnswer = false)
      }
    }
  }

  private fun buildStreamPayload(
    query: String,
    rawText: String,
    hasImage: Boolean,
    customCategory: String? = null,
    languageMode: UserLanguageMode = UserLanguageMode.ENGLISH,
  ): AnswerPayload {
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val firstLine = lines.firstOrNull()
      ?.removePrefix("### ")
      ?.removePrefix("## ")
      ?.removePrefix("# ")
      ?.replace("**", "")
      ?.removePrefix("Direct Answer:")
      ?.trim()
      ?.ifEmpty { query }
      ?: query

    val cleanedBody = rawText.trim()

    val takeaways = LiveKnowledgeEngine.extractKeyTakeaways(
      query = query,
      bodyText = cleanedBody,
      languageMode = languageMode,
    )

    val followUps = LiveKnowledgeEngine.generateSmartFollowUps(
      query = query,
      languageMode = languageMode,
      targetLanguage = _targetLanguage.value,
    )

    val inferredCategory = customCategory ?: LiveKnowledgeEngine.inferAnswerCategory(
      query = query,
      hasImage = hasImage,
      languageMode = languageMode,
    )

    return AnswerPayload(
      query = query,
      headline = if (firstLine.length in 4..220) firstLine else query,
      bodyText = cleanedBody,
      keyTakeaways = takeaways,
      category = inferredCategory,
      confidence = "${_selectedAiModel.value.displayName} Verified",
      relatedQuestions = followUps,
      mode = SearchMode.STREAM,
      hasImage = hasImage,
    )
  }

  private fun recordSuccess(
    payload: AnswerPayload,
    isVerifiedCloudAnswer: Boolean = true,
  ) {
    _uiState.value = SearchUiState.Success(payload)
    val currentTurns = _activeChatTurns.value
    if (currentTurns.none { it.id == payload.id }) {
      _activeChatTurns.value = currentTurns + payload
    }
    val updated = listOf(payload) + _history.value.filterNot { it.query.equals(payload.query, ignoreCase = true) }.take(50)
    _history.value = updated
    saveHistoryToPrefs(updated)

    // Only persist verified cloud/deterministic answers to offline disk cache so fallback templates never poison future lookups
    if (isVerifiedCloudAnswer && payload.bodyText.isNotBlank()) {
      val detectedLang = detectUserLanguageMode(payload.query)
      val cacheKey = "${detectedLang.name}:${payload.query.trim().lowercase(Locale.ROOT)}"
      LiveKnowledgeEngine.persistAnswer(cacheKey, payload.bodyText)
      LiveKnowledgeEngine.persistAnswer(payload.query.trim().lowercase(Locale.ROOT), payload.bodyText)
    }
    val spokenSummary = buildString {
      append(payload.headline)
      if (payload.bodyText.isNotBlank() && !payload.bodyText.equals(payload.headline, ignoreCase = true)) {
        append(". ")
        append(
          payload.bodyText
            .lines()
            .filterNot { it.trim().equals(payload.headline.trim(), ignoreCase = true) }
            .joinToString(" ")
            .take(2500)
        )
      }
    }
    _latestSpokenReply.value = payload.id to spokenSummary
  }
}
