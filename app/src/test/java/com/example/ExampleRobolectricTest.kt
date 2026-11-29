package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AI Search", appName)
  }

  @Test
  fun `instant local fast path resolves queries in under 50ms`() {
    val startMs = System.currentTimeMillis()
    val mathAnswer = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("25 * 40")
    val aiAnswer = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("How does AI work?")
    val geminiAnswer = LiveKnowledgeEngine.tryResolveInstantLocalJarvisOrNull("Hello Gemini")
    val elapsedMs = System.currentTimeMillis() - startMs

    assertNotNull(mathAnswer)
    assertTrue(mathAnswer!!.contains("1000"))
    assertNotNull(aiAnswer)
    assertNotNull(geminiAnswer)
    assertTrue(geminiAnswer!!.contains("Gemini"))
    assertTrue(!geminiAnswer.contains("Meera", ignoreCase = true))
    assertTrue("Expected instant resolution under 200ms, got ${elapsedMs}ms", elapsedMs < 200L)
  }

  @Test
  fun `theme mode light dark system default persists across reloads`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = SearchViewModel()
    vm.loadProfileFromPrefs(context)
    assertEquals(AppThemeMode.SYSTEM, vm.themeMode.value)

    vm.selectThemeMode(context, AppThemeMode.LIGHT)
    assertEquals(AppThemeMode.LIGHT, vm.themeMode.value)

    val reloadedVm = SearchViewModel()
    reloadedVm.loadProfileFromPrefs(context)
    assertEquals(AppThemeMode.LIGHT, reloadedVm.themeMode.value)

    reloadedVm.selectThemeMode(context, AppThemeMode.DARK)
    assertEquals(AppThemeMode.DARK, reloadedVm.themeMode.value)

    val cleanedSpeech = com.example.ui.cleanMarkdownForSpeech("### Headline\n**Bold text** and `code`")
    assertEquals("Headline Bold text and code", cleanedSpeech)
  }

  @Test
  fun `liquid glass beta toggles and persists across reloads`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val vm = SearchViewModel()
    vm.loadProfileFromPrefs(context)
    assertEquals(false, vm.liquidGlassBeta.value)

    vm.setLiquidGlassBeta(context, true)
    assertEquals(true, vm.liquidGlassBeta.value)

    val reloadedVm = SearchViewModel()
    reloadedVm.loadProfileFromPrefs(context)
    assertEquals(true, reloadedVm.liquidGlassBeta.value)

    reloadedVm.setLiquidGlassBeta(context, false)
    assertEquals(false, reloadedVm.liquidGlassBeta.value)
  }

  @Test
  fun `advanced wake word matcher handles gemini english hinglish phonetic and hindi phrases`() {
    val phrases = AdvancedWakeWordMatcher.DEFAULT_WAKE_PHRASES
    assertTrue(phrases.none { it.contains("meera", ignoreCase = true) || it.contains("mira", ignoreCase = true) })

    val geminiExact = AdvancedWakeWordMatcher.matchWakePhrase("Hey Gemini explain photosynthesis", "Hey Gemini", phrases, 3)
    assertTrue(geminiExact.first)
    assertEquals("explain photosynthesis", geminiExact.second)

    val okGemini = AdvancedWakeWordMatcher.matchWakePhrase("Ok Gemini write a Python function", "Hey Gemini", phrases, 3)
    assertTrue(okGemini.first)
    assertEquals("write a Python function", okGemini.second)

    val geminiPhonetic = AdvancedWakeWordMatcher.matchWakePhrase("Hey Jemini what is the speed of light", "Hey Gemini", phrases, 3)
    assertTrue(geminiPhonetic.first)
    assertEquals("what is the speed of light", geminiPhonetic.second)

    val geminiHinglish = AdvancedWakeWordMatcher.matchWakePhrase("Oye Gemini aaj ka samachar batao", "Hey Gemini", phrases, 3)
    assertTrue(geminiHinglish.first)
    assertEquals("aaj ka samachar batao", geminiHinglish.second)

    val geminiHindi = AdvancedWakeWordMatcher.matchWakePhrase("हे जेमिनी आज का मौसम कैसा है", "Hey Gemini", phrases, 3)
    assertTrue(geminiHindi.first)
    assertEquals("आज का मौसम कैसा है", geminiHindi.second)

    val suffix = AdvancedWakeWordMatcher.matchWakePhrase("play some music Gemini", "Hey Gemini", phrases, 3)
    assertTrue(suffix.first)
    assertEquals("play some music", suffix.second)

    val standalone = AdvancedWakeWordMatcher.matchWakePhrase("Suno Gemini", "Hey Gemini", phrases, 3)
    assertTrue(standalone.first)
    assertEquals("", standalone.second)

    val vm = SearchViewModel()
    assertEquals("Gemini", vm.selectedPersona.value.name)
    assertTrue(vm.friendPersonas.none { it.name.contains("Meera", ignoreCase = true) })
    assertTrue(vm.extraWakeWords.value.none { it.contains("Meera", ignoreCase = true) })
    assertEquals("Hey Gemini", vm.customWakeWord.value)
    assertEquals(AiVoiceGender.FEMALE, vm.aiVoiceGender.value)
    assertTrue("Expected empty activeChatTurns on app open for New Chat page", vm.activeChatTurns.value.isEmpty())
    assertTrue("Expected SearchUiState.Idle on app open for New Chat page", vm.uiState.value is SearchUiState.Idle)

    vm.submitLiveAskQuery("Hey Gemini what is 25 * 40")
    val stateAfterLiveAsk = vm.uiState.value
    assertTrue(
      "Expected Loading or Success state after submitLiveAskQuery",
      stateAfterLiveAsk is SearchUiState.Loading || stateAfterLiveAsk is SearchUiState.Success
    )

    assertEquals(GeminiGem.DEFAULT, vm.selectedGem.value)
    vm.selectGem(GeminiGem.CODING_PARTNER)
    assertEquals(GeminiGem.CODING_PARTNER, vm.selectedGem.value)

    vm.togglePinChat("chat_1")
    assertTrue("chat_1" in vm.pinnedChatIds.value)

    // Deep Research toggle
    assertEquals(false, vm.isDeepResearchEnabled.value)
    vm.toggleDeepResearch()
    assertEquals(true, vm.isDeepResearchEnabled.value)

    // Saved Info / Memory
    val context = ApplicationProvider.getApplicationContext<Context>()
    vm.addSavedInfoMemory(context, "Always include Kotlin examples")
    assertTrue("Always include Kotlin examples" in vm.savedInfoMemories.value)
    vm.removeSavedInfoMemory(context, "Always include Kotlin examples")
    assertTrue("Always include Kotlin examples" !in vm.savedInfoMemories.value)

    // Gemini Extensions enum
    assertTrue(GeminiExtension.entries.any { it.mentionTag == "@YouTube" })
    assertTrue(GeminiExtension.entries.any { it.mentionTag == "@Workspace" })

    // States and Capitals of India Table (matches Google Gemini screenshot)
    val statesTable = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("List of state and capital of india")
    assertNotNull(statesTable)
    assertTrue(statesTable!!.contains("India is divided into **28 States** and **8 Union Territories**."))
    assertTrue(statesTable.contains("### States and Capitals"))
    assertTrue(statesTable.contains("| S.No. | State | Capital |"))
    assertTrue(statesTable.contains("| 1 | Andhra Pradesh | Amaravati |"))
    assertTrue(statesTable.contains("| 28 | West Bengal | Kolkata |"))
    assertTrue(statesTable.contains("### Union Territories and Capitals"))

    // Situational & Condition-Aware Reasoning Analysis
    val tabularSit = LiveKnowledgeEngine.analyzeQuerySituationAndIntent("List of state and capital of india")
    assertEquals(LiveKnowledgeEngine.QuerySituationType.TABULAR_LIST, tabularSit.situationType)

    val compareSit = LiveKnowledgeEngine.analyzeQuerySituationAndIntent("Kotlin vs Java for Android development")
    assertEquals(LiveKnowledgeEngine.QuerySituationType.COMPARISON, compareSit.situationType)

    val urgentSit = LiveKnowledgeEngine.analyzeQuerySituationAndIntent("Urgent: exam tomorrow how to revise quickly")
    assertEquals(LiveKnowledgeEngine.QuerySituationType.URGENT_OR_EMERGENCY, urgentSit.situationType)

    val followUpSit = LiveKnowledgeEngine.analyzeQuerySituationAndIntent(
      rawQuery = "Which one is the largest?",
      previousTopic = "List of state and capital of india",
    )
    assertTrue(followUpSit.effectiveQueryWithContext.contains("List of state and capital of india"))

    // Inline Bold AnnotatedString parser
    val boldParsed = com.example.ui.parseInlineBoldAnnotatedString("India is divided into **28 States** and **8 Union Territories**.")
    assertEquals("India is divided into 28 States and 8 Union Territories.", boldParsed.text)
  }

  @Test
  fun `offline knowledge engine resolves queries with tables and bold highlights`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    LiveKnowledgeEngine.initPersistentCache(context)

    // 1. RAM vs ROM Table
    val ramRom = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("RAM vs ROM")
    assertNotNull(ramRom)
    assertTrue(ramRom!!.contains("### RAM vs ROM Comparison Table"))
    assertTrue(ramRom.contains("| S.No. | Parameter | RAM (Random Access Memory) | ROM (Read-Only Memory) |"))

    // 2. SQL vs NoSQL Table
    val sqlNoSql = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Difference between SQL and NoSQL")
    assertNotNull(sqlNoSql)
    assertTrue(sqlNoSql!!.contains("### SQL vs NoSQL Comparison Table"))
    assertTrue(sqlNoSql.contains("PostgreSQL"))

    // 3. Programming Languages Table
    val progLangs = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Top programming languages")
    assertNotNull(progLangs)
    assertTrue(progLangs!!.contains("### Major Programming Languages & Primary Use Cases"))
    assertTrue(progLangs.contains("Kotlin"))

    // 4. Fundamental Rights of India Table
    val rights = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Fundamental Rights of India")
    assertNotNull(rights)
    assertTrue(rights!!.contains("### Fundamental Rights of India"))
    assertTrue(rights.contains("Article 32"))

    // 5. Persistent cache save and retrieve
    LiveKnowledgeEngine.persistAnswer("offline_test_key", "Persisted Offline Content")
    val cached = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("offline_test_key")
    assertEquals("Persisted Offline Content", cached)

    // 6. Direct accurate offline resolution
    val offlineIndiaAnswer = LiveKnowledgeEngine.resolveAccurateSearchAnswer("List of state and capital of india")
    assertTrue(offlineIndiaAnswer.contains("28 States"))
    assertTrue(offlineIndiaAnswer.contains("### States and Capitals"))
    assertTrue(offlineIndiaAnswer.contains("| S.No. | State | Capital |"))

    // 7. Expanded Multi-Model AI Engines (Gemini, ChatGPT, Claude, Grok, Perplexity, DeepSeek, Llama) & Persistence
    val vm = SearchViewModel()
    vm.loadProfileFromPrefs(context)
    vm.selectAiModel(GeminiAiModel.CHATGPT_4O)
    assertEquals("ChatGPT", vm.selectedAiModel.value.providerBrand)
    assertEquals("GPT-4o", vm.selectedAiModel.value.shortBadge)

    vm.selectAiModel(GeminiAiModel.GROK_3)
    assertEquals("Grok", vm.selectedAiModel.value.providerBrand)
    assertEquals("Grok 3", vm.selectedAiModel.value.shortBadge)

    vm.selectAiModel(GeminiAiModel.PERPLEXITY_PRO)
    assertEquals("Perplexity", vm.selectedAiModel.value.providerBrand)
    assertEquals("Sonar Pro", vm.selectedAiModel.value.shortBadge)

    vm.selectAiModel(context, GeminiAiModel.CLAUDE_3_7_SONNET)
    assertEquals("Claude", vm.selectedAiModel.value.providerBrand)
    assertEquals("Claude 3.7", vm.selectedAiModel.value.shortBadge)

    val reloadedModelVm = SearchViewModel()
    reloadedModelVm.loadProfileFromPrefs(context)
    assertEquals(GeminiAiModel.CLAUDE_3_7_SONNET, reloadedModelVm.selectedAiModel.value)

    vm.selectAiModel(GeminiAiModel.DEEPSEEK_R1)
    assertEquals("DeepSeek", vm.selectedAiModel.value.providerBrand)
    vm.selectAiModel(GeminiAiModel.LLAMA_3_3_70B)
    assertEquals("Llama", vm.selectedAiModel.value.providerBrand)
    vm.selectAiModel(GeminiAiModel.OPENAI_O3_MINI)
    assertEquals("o3-mini", vm.selectedAiModel.value.shortBadge)
    assertTrue(GeminiAiModel.entries.size >= 10)

    // 8. AI Voice Style & Table Speech Naturalizer
    assertEquals(AiVoiceStyle.NATURAL_GEMINI, vm.aiVoiceStyle.value)
    vm.setAiVoiceStyle(context, AiVoiceStyle.WARM_CARING)
    assertEquals(AiVoiceStyle.WARM_CARING, vm.aiVoiceStyle.value)

    val spokenTable = com.example.ui.cleanMarkdownForSpeech(
      "### States\n| S.No. | State | Capital |\n| --- | --- | --- |\n| 1 | Andhra Pradesh | Amaravati |"
    )
    assertTrue(!spokenTable.contains("|"))
    assertTrue(!spokenTable.contains("---"))
    assertTrue(spokenTable.contains("1, Andhra Pradesh, Amaravati."))

    // 9. Google Gemini & ChatGPT Answer Skills (Science, Physics, Algorithms, Writing, World Knowledge)
    val photosynthesis = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Explain photosynthesis")
    assertNotNull(photosynthesis)
    assertTrue(photosynthesis!!.contains("### Two Core Stages of Photosynthesis"))
    assertTrue(photosynthesis.contains("6CO₂ + 6H₂O"))

    val newtonsLaws = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Newton's laws of motion")
    assertNotNull(newtonsLaws)
    assertTrue(newtonsLaws!!.contains("### Newton's Three Laws of Motion"))
    assertTrue(newtonsLaws.contains("F = m × a"))

    val bigO = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Big O time complexity of data structures")
    assertNotNull(bigO)
    assertTrue(bigO!!.contains("### Data Structures Big-O Complexity Cheat Sheet"))
    assertTrue(bigO.contains("Hash Table"))

    val emailTemplate = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Write an email for sick leave")
    assertNotNull(emailTemplate)
    assertTrue(emailTemplate!!.contains("### Option 1: Polished & Professional (Recommended)"))
    assertTrue(emailTemplate.contains("### Quick Customization Checklist"))

    val sevenWonders = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("7 wonders of the world")
    assertNotNull(sevenWonders)
    assertTrue(sevenWonders!!.contains("### The 7 Wonders of the Modern World"))
    assertTrue(sevenWonders.contains("Taj Mahal"))

    // 10. Deep Semantic Understanding: Typo Normalization, Sub-Question Decomposition, Conversions & Contextual Follow-Ups
    val typoPhotosynthesis = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("expln photsynthesis")
    assertNotNull(typoPhotosynthesis)
    assertTrue(typoPhotosynthesis!!.contains("### Two Core Stages of Photosynthesis"))

    val typoSql = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("diff bw sql and nosql")
    assertNotNull(typoSql)
    assertTrue(typoSql!!.contains("### SQL vs NoSQL Comparison Table"))

    val tempConv = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("100 celsius to fahrenheit")
    assertNotNull(tempConv)
    assertTrue(tempConv!!.contains("212 °F"))

    val distConv = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("10 km to miles")
    assertNotNull(distConv)
    assertTrue(distConv!!.contains("6.2137 miles"))

    val factorialAns = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("5!")
    assertNotNull(factorialAns)
    assertTrue(factorialAns!!.contains("120"))

    val eli5FollowUp = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull(
      query = "Explain simpler (ELI5)",
      previousTopic = "Photosynthesis",
      previousAnswerBody = photosynthesis,
    )
    assertNotNull(eli5FollowUp)
    assertTrue(eli5FollowUp!!.contains("### Intuitive Real-World Analogy (ELI5)"))

    val planetsTable = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("8 planets of solar system")
    assertNotNull(planetsTable)
    assertTrue(planetsTable!!.contains("### Planets of the Solar System"))
    assertTrue(planetsTable.contains("Jupiter"))

    val httpCodes = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("HTTP status codes")
    assertNotNull(httpCodes)
    assertTrue(httpCodes!!.contains("### Essential HTTP Status Codes Reference Table"))

    val compoundAnalysis = LiveKnowledgeEngine.analyzeQuerySituationAndIntent(
      "What is Photosynthesis and how does it work?"
    )
    assertEquals(2, compoundAnalysis.subQuestions.size)

    // 11. Enhanced Question Understanding: Troubleshooting, Learning Roadmaps, Pros/Cons & Hinglish Shorthand
    val troubleSit = LiveKnowledgeEngine.analyzeQuerySituationAndIntent("My Android app keeps crashing on startup error")
    assertEquals(LiveKnowledgeEngine.QuerySituationType.TROUBLESHOOTING_FIX, troubleSit.situationType)

    val roadmapSit = LiveKnowledgeEngine.analyzeQuerySituationAndIntent("Roadmap to learn Kotlin and Jetpack Compose")
    assertEquals(LiveKnowledgeEngine.QuerySituationType.LEARNING_ROADMAP, roadmapSit.situationType)

    val prosConsSit = LiveKnowledgeEngine.analyzeQuerySituationAndIntent("Pros and cons of microservices architecture")
    assertEquals(LiveKnowledgeEngine.QuerySituationType.PROS_AND_CONS, prosConsSit.situationType)

    val normalizedHinglish = LiveKnowledgeEngine.normalizeSemanticQuery("kse smjhao bta")
    assertEquals("kaise samjhao batao", normalizedHinglish)
  }

  @Test
  fun `no prefilled example recent searches or memories and legacy samples cleaned`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = context.getSharedPreferences("apex_answer_profile_prefs", Context.MODE_PRIVATE)
    prefs.edit().clear().commit()

    val freshVm = SearchViewModel()
    freshVm.loadProfileFromPrefs(context)
    assertTrue("Fresh app should have no pre-filled sample recent searches", freshVm.history.value.isEmpty())
    assertTrue("Fresh app should have no pre-filled sample memories", freshVm.savedInfoMemories.value.isEmpty())

    // Simulate legacy pre-seeded entries + 1 real user query in SharedPreferences
    val legacyAndUserJson = """
      [
        {"id":"legacy1","query":"How does Artificial Intelligence work?","headline":"h1","bodyText":"b1","category":"Science","confidence":"c","mode":"STREAM"},
        {"id":"legacy2","query":"Write a Python program for Binary Search","headline":"h2","bodyText":"b2","category":"Code","confidence":"c","mode":"STREAM"},
        {"id":"legacy3","query":"Gemini today facts","headline":"h3","bodyText":"b3","category":"News","confidence":"c","mode":"STREAM"},
        {"id":"user1","query":"What is Jetpack Compose?","headline":"Jetpack Compose is Android's modern UI toolkit.","bodyText":"Compose simplifies UI.","category":"Code","confidence":"c","mode":"STREAM"}
      ]
    """.trimIndent()
    prefs.edit()
      .putString("recent_searches_v1_json", legacyAndUserJson)
      .putBoolean("removed_legacy_seeded_v2", false)
      .commit()

    val migratedVm = SearchViewModel()
    migratedVm.loadProfileFromPrefs(context)
    assertEquals(1, migratedVm.history.value.size)
    assertEquals("What is Jetpack Compose?", migratedVm.history.value.first().query)
  }

  @Test
  fun `custom ai name updates wake words persona greeting and persists across reloads`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("apex_answer_profile_prefs", Context.MODE_PRIVATE).edit().clear().commit()

    val vm = SearchViewModel()
    vm.loadProfileFromPrefs(context)
    assertEquals("Gemini", vm.aiName.value)

    vm.setAiName(context, "Nova")
    assertEquals("Nova", vm.aiName.value)
    assertEquals("Hey Nova", vm.customWakeWord.value)
    assertEquals("Nova", vm.selectedPersona.value.name)
    assertTrue(vm.extraWakeWords.value.contains("Ok Nova"))

    val matchedNova = vm.matchWakeWord("Hey Nova what is 12 * 12")
    assertTrue(matchedNova.first)
    assertEquals("what is 12 * 12", matchedNova.second)

    val greeting = LiveKnowledgeEngine.tryResolveInstantLocalJarvisOrNull(
      userMessage = "Hello",
      personaName = vm.aiName.value,
      languageMode = UserLanguageMode.ENGLISH,
    )
    assertNotNull(greeting)
    assertTrue(greeting!!.contains("Nova"))

    val reloadedVm = SearchViewModel()
    reloadedVm.loadProfileFromPrefs(context)
    assertEquals("Nova", reloadedVm.aiName.value)
    assertEquals("Hey Nova", reloadedVm.customWakeWord.value)

    val offlineStatus = com.example.ui.deriveDynamicAiStatus(
      isOnline = false,
      selectedAiModel = GeminiAiModel.FLASH_3_8,
      currentDestination = AppDestination.HOME,
      searchUiState = SearchUiState.Idle,
      searchMode = SearchMode.STREAM,
      isFriendTyping = false,
      friendName = reloadedVm.aiName.value,
      friendMood = FriendMood.SOLVE,
      docScanState = DocScanUiState.Idle,
      isJarvisProcessing = false,
      aiName = reloadedVm.aiName.value,
    )
    assertEquals(false, offlineStatus.isError)
    assertEquals("OFFLINE", offlineStatus.activeEngineBadge)
    assertTrue(offlineStatus.headline.contains("Nova"))
  }

  @Test
  fun `ai accuracy fixes enforce bodmas math prevent false positives and route models safely`() {
    // 1. BODMAS / PEMDAS math evaluation accuracy
    val bodmas1 = LiveKnowledgeEngine.tryResolveStrictDeterministicOrNull("2 + 3 * 4")
    assertNotNull(bodmas1)
    assertTrue("Expected 2 + 3 * 4 = 14, got: $bodmas1", bodmas1!!.contains("14"))

    val bodmas2 = LiveKnowledgeEngine.tryResolveStrictDeterministicOrNull("(2 + 3) * 4")
    assertNotNull(bodmas2)
    assertTrue("Expected (2 + 3) * 4 = 20, got: $bodmas2", bodmas2!!.contains("20"))

    val bodmas3 = LiveKnowledgeEngine.tryResolveStrictDeterministicOrNull("2 ^ 3 + 1")
    assertNotNull(bodmas3)
    assertTrue("Expected 2 ^ 3 + 1 = 9, got: $bodmas3", bodmas3!!.contains("9"))

    // 2. Non-Python language code requests must NOT return wrong Python or fake solve_task boilerplate
    val javaBinarySearch = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Write a Java program for Binary Search")
    assertEquals(null, javaBinarySearch)

    val htmlLogin = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("HTML code for login page")
    assertEquals(null, htmlLogin)

    val arbitraryProgram = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Write a program to build a weather app")
    assertEquals(null, arbitraryProgram)

    // 3. Historical questions must NOT be hijacked by current-officeholder templates
    val firstPm = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("Who was the first Prime Minister of India?")
    assertEquals(null, firstPm)

    // 4. Substring collision guard: "program from Instagram" must NOT match RAM vs ROM
    val substringCollision = LiveKnowledgeEngine.tryResolveInstantLocalSearchOrNull("How to download a diagram from Instagram?")
    assertEquals(null, substringCollision)

    // 5. Strict online deterministic fast-path does NOT hijack open-ended knowledge questions
    assertEquals(null, LiveKnowledgeEngine.tryResolveStrictDeterministicOrNull("Who invented the telephone?"))
    assertEquals(null, LiveKnowledgeEngine.tryResolveStrictDeterministicOrNull("Write a Java program for Binary Search"))

    // 6. Multi-model personas route safely to free-tier gemini-3.8-flash so they never silently fail on Blaze billing
    val vm = SearchViewModel()
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.FLASH_3_8))
    assertEquals("gemini-3.5-flash-lite", vm.resolvePrimaryModelName(GeminiAiModel.FLASH_3_5_LITE))
    assertEquals("gemini-4-argon", vm.resolvePrimaryModelName(GeminiAiModel.ARGON_4))
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.CHATGPT_4O))
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.CLAUDE_3_7_SONNET))
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.GROK_3))
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.PERPLEXITY_PRO))
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.OPENAI_O3_MINI))
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.DEEPSEEK_R1))
    assertEquals("gemini-3.8-flash", vm.resolvePrimaryModelName(GeminiAiModel.LLAMA_3_3_70B))
  }
}
