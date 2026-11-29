package com.example.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AnswerPayload
import com.example.R
import com.example.SearchMode
import com.example.StarterPrompt

@Composable
fun AtmosphericBackdrop(modifier: Modifier = Modifier) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  Canvas(modifier = modifier.fillMaxSize()) {
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(primaryColor.copy(alpha = 0.16f), Color.Transparent),
        center = Offset(size.width * 0.85f, size.height * 0.12f),
        radius = size.width * 0.65f,
      ),
      center = Offset(size.width * 0.85f, size.height * 0.12f),
      radius = size.width * 0.65f,
    )
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(secondaryColor.copy(alpha = 0.14f), Color.Transparent),
        center = Offset(size.width * 0.15f, size.height * 0.35f),
        radius = size.width * 0.6f,
      ),
      center = Offset(size.width * 0.15f, size.height * 0.35f),
      radius = size.width * 0.6f,
    )
  }
}

@Composable
fun HeroHeaderSection(
  selectedMode: SearchMode,
  onModeSelected: (SearchMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(50),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
      modifier = Modifier.border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        shape = RoundedCornerShape(50),
      ),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = stringResource(R.string.hero_badge),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    }

    Text(
      text = stringResource(R.string.hero_title),
      style = MaterialTheme.typography.displayMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )

    Text(
      text = stringResource(R.string.hero_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Row(
      modifier = Modifier.padding(top = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FilterChip(
        selected = selectedMode == SearchMode.STRUCTURED,
        onClick = { onModeSelected(SearchMode.STRUCTURED) },
        label = { Text(stringResource(R.string.mode_structured)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.ViewAgenda,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
        ),
        modifier = Modifier.testTag("mode_structured_chip"),
      )

      FilterChip(
        selected = selectedMode == SearchMode.STREAM,
        onClick = { onModeSelected(SearchMode.STREAM) },
        label = { Text(stringResource(R.string.mode_stream)) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
          selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
          selectedLeadingIconColor = MaterialTheme.colorScheme.secondary,
        ),
        modifier = Modifier.testTag("mode_stream_chip"),
      )
    }
  }
}

@Composable
fun AttachedImagePreview(
  bitmap: Bitmap?,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = bitmap != null,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier,
  ) {
    if (bitmap != null) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
      ) {
        Row(
          modifier = Modifier.padding(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.action_attach_image),
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(52.dp)
              .clip(RoundedCornerShape(10.dp)),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Visual Context Attached",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "AI Search will analyze this image with your question",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onRemove,
            modifier = Modifier.testTag("remove_image_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = stringResource(R.string.action_remove_image),
            )
          }
        }
      }
    }
  }
}

private sealed interface AnswerBodySegment {
  data class Prose(val text: String) : AnswerBodySegment
  data class CodeBlock(val language: String, val code: String) : AnswerBodySegment
}

private sealed interface ProseBlock {
  data class Paragraph(val text: String) : ProseBlock
  data class Heading(val text: String) : ProseBlock
  data class Bullet(val text: String) : ProseBlock
  data class Table(val headers: List<String>, val rows: List<List<String>>) : ProseBlock
}

internal fun parseInlineBoldAnnotatedString(raw: String): AnnotatedString {
  if (!raw.contains("**")) {
    return AnnotatedString(raw)
  }
  return buildAnnotatedString {
    val boldRegex = Regex("""\*\*(.+?)\*\*""")
    var lastIdx = 0
    for (match in boldRegex.findAll(raw)) {
      if (match.range.first > lastIdx) {
        append(raw.substring(lastIdx, match.range.first))
      }
      withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
        append(match.groupValues[1])
      }
      lastIdx = match.range.last + 1
    }
    if (lastIdx < raw.length) {
      append(raw.substring(lastIdx))
    }
  }
}

private fun parseProseBlocks(rawProse: String): List<ProseBlock> {
  val lines = rawProse.lines()
  val blocks = mutableListOf<ProseBlock>()
  var i = 0
  while (i < lines.size) {
    val trimmed = lines[i].trim()
    if (trimmed.isEmpty()) {
      i++
      continue
    }

    // Check if this line starts a Markdown table: | Col1 | Col2 | ...
    if (trimmed.startsWith("|") && trimmed.count { it == '|' } >= 2) {
      val tableLines = mutableListOf<String>()
      while (i < lines.size) {
        val candidate = lines[i].trim()
        if (candidate.startsWith("|") && candidate.count { it == '|' } >= 2) {
          tableLines.add(candidate)
          i++
        } else {
          break
        }
      }
      val parsedRows = tableLines
        .map { rowStr ->
          rowStr.trim('|')
            .split("|")
            .map { it.trim() }
        }
        .filter { cells ->
          // Filter out separator lines like | --- | --- | --- |
          cells.isNotEmpty() && !cells.all { cell ->
            cell.isEmpty() || cell.all { ch -> ch == '-' || ch == ':' || ch == ' ' }
          }
        }

      if (parsedRows.isNotEmpty()) {
        val headers = parsedRows.first()
        val dataRows = parsedRows.drop(1)
        blocks.add(ProseBlock.Table(headers = headers, rows = dataRows))
      }
      continue
    }

    // Check Markdown Headings: ### States and Capitals, ## Heading, or numbered section headers
    val isExplicitHeading = trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ")
    val isColonHeading = (Regex("""^\d+\.\s+.*:$""").matches(trimmed) ||
      (trimmed.endsWith(":") && trimmed.length <= 72 && !trimmed.startsWith("•") && !trimmed.startsWith("-")))

    if (isExplicitHeading) {
      val cleanHeading = trimmed
        .removePrefix("### ")
        .removePrefix("## ")
        .removePrefix("# ")
        .replace("**", "")
        .trim()
      if (cleanHeading.isNotEmpty()) {
        blocks.add(ProseBlock.Heading(cleanHeading))
      }
      i++
      continue
    }

    if (isColonHeading) {
      blocks.add(ProseBlock.Heading(trimmed.replace("**", "").trim()))
      i++
      continue
    }

    // Check bullet points
    if (trimmed.startsWith("• ") || trimmed.startsWith("- ") || trimmed.startsWith("* ")) {
      val cleanBullet = trimmed.removePrefix("• ").removePrefix("- ").removePrefix("* ").trim()
      blocks.add(ProseBlock.Bullet(cleanBullet))
      i++
      continue
    }

    blocks.add(ProseBlock.Paragraph(trimmed))
    i++
  }
  return blocks
}

@Composable
private fun GeminiMarkdownTable(
  headers: List<String>,
  rows: List<List<String>>,
  modifier: Modifier = Modifier,
) {
  val colCount = headers.size.coerceAtLeast(1)
  val firstHeaderLower = headers.firstOrNull().orEmpty().lowercase()
  val isFirstColSerial = colCount >= 3 && (
    firstHeaderLower.contains("s.no") ||
      firstHeaderLower.contains("sr") ||
      firstHeaderLower.contains("no") ||
      firstHeaderLower == "#" ||
      firstHeaderLower.contains("क्रम")
    )

  fun columnWeight(colIndex: Int): Float {
    if (!isFirstColSerial) return 1f / colCount.toFloat()
    return if (colIndex == 0) {
      0.18f
    } else {
      0.82f / (colCount - 1).coerceAtLeast(1).toFloat()
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(top = 6.dp, bottom = 8.dp)
      .testTag("gemini_markdown_table"),
  ) {
    // Table Header Row (matches Google Gemini screenshot: bold S.No. | State | Capital)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      headers.forEachIndexed { colIdx, headerText ->
        Text(
          text = parseInlineBoldAnnotatedString(headerText),
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
          ),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(columnWeight(colIdx)),
        )
      }
    }

    HorizontalDivider(
      thickness = 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
    )

    // Table Data Rows
    rows.forEachIndexed { rowIdx, rowCells ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 14.dp)
          .testTag("gemini_table_row_$rowIdx"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        for (colIdx in 0 until colCount) {
          val cellText = rowCells.getOrNull(colIdx).orEmpty()
          Text(
            text = parseInlineBoldAnnotatedString(cellText),
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = 16.sp,
              lineHeight = 22.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(columnWeight(colIdx)),
          )
        }
      }

      HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
      )
    }
  }
}

private fun parseAnswerBodySegments(rawBody: String): List<AnswerBodySegment> {
  if (!rawBody.contains("```")) {
    return listOf(AnswerBodySegment.Prose(rawBody.trim()))
  }
  val segments = mutableListOf<AnswerBodySegment>()
  val regex = Regex("```([a-zA-Z0-9_+\\-]*)\\n?([\\s\\S]*?)```")
  var lastIndex = 0
  for (match in regex.findAll(rawBody)) {
    val before = rawBody.substring(lastIndex, match.range.first).trim()
    if (before.isNotEmpty()) {
      segments.add(AnswerBodySegment.Prose(before))
    }
    val lang = match.groupValues[1].trim().ifEmpty { "code" }
    val code = match.groupValues[2].trimEnd()
    if (code.isNotEmpty()) {
      segments.add(AnswerBodySegment.CodeBlock(lang, code))
    }
    lastIndex = match.range.last + 1
  }
  if (lastIndex < rawBody.length) {
    val tail = rawBody.substring(lastIndex).trim()
    if (tail.isNotEmpty()) {
      segments.add(AnswerBodySegment.Prose(tail))
    }
  }
  return if (segments.isEmpty()) listOf(AnswerBodySegment.Prose(rawBody.trim())) else segments
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnswerCardSection(
  answer: AnswerPayload,
  isSpeaking: Boolean = false,
  onSpeakClick: (String) -> Unit = {},
  onFollowUpClick: (String) -> Unit,
  onCopyClick: (String) -> Unit,
  onShareClick: (String) -> Unit,
  onNewSearchClick: () -> Unit = {},
  onRefreshClick: () -> Unit = {},
  onModifyResponseClick: (String) -> Unit = {},
  onOpenCanvasClick: (AnswerPayload) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var isLiked by rememberSaveable(answer.id) { mutableStateOf(false) }
  var isDisliked by rememberSaveable(answer.id) { mutableStateOf(false) }
  var showModifyMenu by remember { mutableStateOf(false) }
  var showDoubleCheckFacts by rememberSaveable(answer.id) { mutableStateOf(false) }
  var showThinkingSteps by rememberSaveable(answer.id) { mutableStateOf(false) }
  var showDraftsRow by rememberSaveable(answer.id) { mutableStateOf(false) }
  var selectedDraftIndex by rememberSaveable(answer.id) { mutableIntStateOf(0) }

  val activeDraftBodyText = remember(answer.bodyText, answer.keyTakeaways, selectedDraftIndex) {
    when (selectedDraftIndex) {
      1 -> {
        buildString {
          appendLine("### Executive Summary & Key Insights")
          if (answer.keyTakeaways.isNotEmpty()) {
            answer.keyTakeaways.forEach { appendLine("• $it") }
            appendLine()
          }
          appendLine(answer.bodyText.lines().take(12).joinToString("\n"))
        }.trim()
      }
      2 -> {
        buildString {
          appendLine("### Step-by-Step Actionable Breakdown")
          val nonEmptyLines = answer.bodyText.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("|") }
          nonEmptyLines.forEachIndexed { idx, line ->
            val cleaned = line.removePrefix("• ").removePrefix("- ").removePrefix("### ")
            appendLine("${idx + 1}. $cleaned")
          }
        }.trim()
      }
      else -> answer.bodyText
    }
  }
  val bodySegments = parseAnswerBodySegments(activeDraftBodyText)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("answer_result_card"),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. User Query Bubble on the right side with light-blue circular Play (▷) button
    // Matches the Google Gemini screenshot pixel-for-pixel
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 4.dp),
      horizontalArrangement = Arrangement.End,
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        tonalElevation = 1.dp,
        modifier = Modifier
          .widthIn(min = 180.dp, max = 340.dp)
          .testTag("user_query_bubble"),
      ) {
        Row(
          modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = answer.query,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontSize = 16.sp,
              lineHeight = 22.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
              .weight(1f, fill = false)
              .padding(end = 12.dp),
          )

          // Light-blue circular Play (▷) button on the right edge of the query bubble
          Surface(
            shape = CircleShape,
            color = Color(0xFFA8C7FA),
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .clickable {
                val spokenText = "${answer.headline}. $activeDraftBodyText"
                onSpeakClick(spokenText)
              }
              .testTag("query_bubble_play_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = if (isSpeaking) Icons.Default.Close else Icons.Default.PlayArrow,
                contentDescription = if (isSpeaking) "Stop listening" else "Listen to response",
                tint = Color(0xFF041E49),
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }
    }

    // 2. Clean Google Gemini Response Body (directly on surface, supporting bold text, headings, and tables)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      val situationAnalysis = remember(answer.query) {
        com.example.LiveKnowledgeEngine.analyzeQuerySituationAndIntent(answer.query)
      }
      val isOfflineAnswer = answer.category.contains("OFFLINE", ignoreCase = true) ||
        answer.confidence.contains("Offline", ignoreCase = true)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          modifier = Modifier.testTag("ai_understanding_skill_badge"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "Active AI Skill",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = "${situationAnalysis.detectedSkillLabel} • ${answer.category.ifBlank { "AI Synthesis" }}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        if (isOfflineAnswer) {
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
            modifier = Modifier.testTag("offline_answer_badge"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.WifiOff,
                contentDescription = "Offline Mode",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = "Offline Mode",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
      }

      val firstBodyLineClean = activeDraftBodyText
        .lines()
        .firstOrNull { it.isNotBlank() }
        ?.replace("**", "")
        ?.removePrefix("### ")
        ?.removePrefix("## ")
        ?.trim()
        .orEmpty()
      val headlineClean = answer.headline.replace("**", "").trim()
      val shouldShowSeparateHeadline = headlineClean.isNotEmpty() &&
        !firstBodyLineClean.equals(headlineClean, ignoreCase = true) &&
        !activeDraftBodyText.startsWith(answer.headline.trim(), ignoreCase = true)

      if (shouldShowSeparateHeadline) {
        Text(
          text = parseInlineBoldAnnotatedString(answer.headline),
          style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = 16.5.sp,
            lineHeight = 24.sp,
          ),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag("headline_of_topic"),
        )
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("body_text_scroll_area")
          .testTag("body_text_area")
          .then(if (!shouldShowSeparateHeadline) Modifier.testTag("headline_of_topic") else Modifier),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        bodySegments.forEachIndexed { segIdx, segment ->
          when (segment) {
            is AnswerBodySegment.Prose -> {
              val proseBlocks = remember(segment.text) { parseProseBlocks(segment.text) }
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                proseBlocks.forEach { block ->
                  when (block) {
                    is ProseBlock.Heading -> {
                      Text(
                        text = parseInlineBoldAnnotatedString(block.text),
                        style = MaterialTheme.typography.headlineSmall.copy(
                          fontWeight = FontWeight.Medium,
                          fontSize = 21.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                      )
                    }
                    is ProseBlock.Table -> {
                      GeminiMarkdownTable(
                        headers = block.headers,
                        rows = block.rows,
                      )
                    }
                    is ProseBlock.Bullet -> {
                      Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Text(
                          text = "•",
                          style = MaterialTheme.typography.bodyLarge,
                          fontWeight = FontWeight.Bold,
                          color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                          text = parseInlineBoldAnnotatedString(block.text),
                          style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                          ),
                          color = MaterialTheme.colorScheme.onSurface,
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }
                    is ProseBlock.Paragraph -> {
                      Text(
                        text = parseInlineBoldAnnotatedString(block.text),
                        style = MaterialTheme.typography.bodyLarge.copy(
                          fontSize = 16.5.sp,
                          lineHeight = 24.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }
            }

            is AnswerBodySegment.CodeBlock -> {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                  modifier = Modifier
                    .fillMaxWidth()
                    .border(
                      width = 1.dp,
                      color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                      shape = RoundedCornerShape(14.dp),
                    )
                    .testTag("answer_code_block_$segIdx"),
                ) {
                  Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = segment.language.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                          .clip(RoundedCornerShape(50))
                          .clickable { onCopyClick(segment.code) }
                          .padding(horizontal = 8.dp, vertical = 4.dp)
                          .testTag("copy_code_button_$segIdx"),
                      ) {
                        Icon(
                          imageVector = Icons.Default.ContentCopy,
                          contentDescription = "Copy Code",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = "Copy Code",
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.SemiBold,
                          color = MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                    Text(
                      text = segment.code,
                      style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(14.dp),
                    )
                  }
                }
              }
            }
          }
        }

        // Google Gemini "Double-check response" expandable verified takeaways panel
        AnimatedVisibility(visible = showDoubleCheckFacts && answer.keyTakeaways.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("double_check_facts_panel"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Google Gemini Verified Key Takeaways",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              answer.keyTakeaways.forEach { fact ->
                Text(
                  text = "• $fact",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        // Google Gemini "Show thinking ▾" & "View other drafts ▾" Footer Pills
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = if (showThinkingSteps) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { showThinkingSteps = !showThinkingSteps }
              .testTag("show_thinking_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = if (showThinkingSteps) "Hide thinking" else "Show thinking",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Icon(
                imageVector = if (showThinkingSteps) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(50),
            color = if (showDraftsRow) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            },
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { showDraftsRow = !showDraftsRow }
              .testTag("show_drafts_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "View other drafts (Draft ${selectedDraftIndex + 1})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Icon(
                imageVector = if (showDraftsRow) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp),
              )
            }
          }
        }

        AnimatedVisibility(visible = showThinkingSteps) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("thinking_steps_panel"),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Deep Semantic Understanding & Reasoning Process",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "1. Semantic & Intent Analysis: ${situationAnalysis.detectedCondition} (Parsed: \"${situationAnalysis.normalizedQuery}\").",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "2. Active Skill Selection: [${situationAnalysis.detectedSkillLabel}] — ${situationAnalysis.cognitiveUnderstandingSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (situationAnalysis.subQuestions.size > 1) {
                Text(
                  text = "3. Multi-Part Question Decomposition: Addressed ${situationAnalysis.subQuestions.size} sub-questions (${situationAnalysis.subQuestions.joinToString(" • ")}) with ${answer.confidence}.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                Text(
                  text = "3. Fact Verification & Structuring: Synthesized verified core facts (${answer.confidence}) and organized structured takeaways.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        AnimatedVisibility(visible = showDraftsRow) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("drafts_selector_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              0 to "Draft 1 • Full",
              1 to "Draft 2 • Executive",
              2 to "Draft 3 • Step-by-Step",
            ).forEach { (draftIdx, draftLabel) ->
              FilterChip(
                selected = selectedDraftIndex == draftIdx,
                onClick = { selectedDraftIndex = draftIdx },
                label = { Text(draftLabel, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("draft_chip_$draftIdx"),
              )
            }
          }
        }

        // Google Gemini Bottom Action Row:
        // Thumbs Up • Thumbs Down • Modify Response (Tune) • Regenerate • Share • Copy • Google Double-Check • Listen
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("answer_card_bottom_action_row"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Thumbs-up icon
            Surface(
              shape = CircleShape,
              color = if (isLiked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                  isLiked = !isLiked
                  if (isLiked) isDisliked = false
                }
                .testTag("like_answer_button")
                .testTag("thumbs_up_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.ThumbUp,
                  contentDescription = if (isLiked) "Good response" else "Good response",
                  tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            // Thumbs-down icon (Google Gemini feedback)
            Surface(
              shape = CircleShape,
              color = if (isDisliked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                  isDisliked = !isDisliked
                  if (isDisliked) isLiked = false
                }
                .testTag("dislike_answer_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.ThumbDown,
                  contentDescription = "Bad response",
                  tint = if (isDisliked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            // Google Gemini "Modify response" button (Shorter, Longer, Simpler, More casual, More professional)
            Box {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .clickable { showModifyMenu = true }
                  .testTag("modify_response_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Modify response",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              DropdownMenu(
                expanded = showModifyMenu,
                onDismissRequest = { showModifyMenu = false },
              ) {
                listOf(
                  "Shorter" to "shorter and more concise",
                  "Longer" to "longer with deeper detail and examples",
                  "Simpler (ELI5)" to "simpler and easier for a beginner to understand, using an intuitive analogy",
                  "Convert to table" to "structured as a clean comparison table with | S.No. | Feature | Details | columns",
                  "Executive 3-bullet summary" to "summarized into 3 high-impact executive bullet points with bold key terms",
                  "Add code / real-world examples" to "enriched with practical real-world examples or clean code snippets",
                  "More casual" to "more casual and conversational",
                  "More professional" to "more formal, executive, and professional",
                ).forEach { (label, instruction) ->
                  DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                      showModifyMenu = false
                      onModifyResponseClick(instruction)
                    },
                  )
                }
              }
            }

            // Copy icon
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                  val formattedCopyText = buildString {
                    appendLine(answer.headline)
                    appendLine()
                    appendLine(answer.bodyText)
                  }
                  onCopyClick(formattedCopyText)
                }
                .testTag("copy_answer_button")
                .testTag("copy_icon_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.ContentCopy,
                  contentDescription = "Copy response",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            // Regenerate / Refresh icon
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable { onRefreshClick() }
                .testTag("refresh_answer_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = "Regenerate response",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            // Share icon
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                  val formattedShareText = buildString {
                    appendLine("Q: ${answer.query}")
                    appendLine()
                    appendLine(answer.headline)
                    appendLine()
                    appendLine(answer.bodyText)
                  }
                  onShareClick(formattedShareText)
                }
                .testTag("share_answer_button")
                .testTag("share_icon_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Share,
                  contentDescription = "Share response",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Google Gemini "Open in Canvas" interactive document/code workspace button
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable { onOpenCanvasClick(answer) }
                .testTag("open_canvas_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Edit,
                  contentDescription = "Open in Gemini Canvas",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            // Google Gemini "Double-check response" ("G" / Check icon)
            if (answer.keyTakeaways.isNotEmpty()) {
              Surface(
                shape = CircleShape,
                color = if (showDoubleCheckFacts) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .clickable { showDoubleCheckFacts = !showDoubleCheckFacts }
                  .testTag("double_check_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Double-check response",
                    tint = if (showDoubleCheckFacts) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }

            // Voice read-aloud TTS button
            Surface(
              shape = CircleShape,
              color = if (isSpeaking) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                  val spokenText = "${answer.headline}. $activeDraftBodyText"
                  onSpeakClick(spokenText)
                }
                .testTag("speak_answer_button")
                .testTag("read_aloud_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isSpeaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                  contentDescription = if (isSpeaking) "Stop voice" else "Speak answer",
                  tint = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        // Google Gemini & ChatGPT Follow-Up Suggestions ("Explore Next / Ask Follow-Up")
        if (answer.relatedQuestions.isNotEmpty()) {
          Spacer(modifier = Modifier.height(14.dp))
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("related_questions_section"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Explore Next",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = "Explore Next · Follow-Up Skills",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
              )
            }

            answer.relatedQuestions.take(3).forEachIndexed { idx, followUp ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                border = BorderStroke(
                  width = 1.dp,
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onFollowUpClick(followUp) }
                  .testTag("follow_up_chip_$idx"),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = followUp,
                    style = MaterialTheme.typography.bodySmall.copy(
                      fontWeight = FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Ask follow-up",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
}

@Composable
fun PulsingDotsTypingIndicator(
  dotColor: Color = MaterialTheme.colorScheme.primary,
  dotSize: Dp = 8.dp,
  dotSpacing: Dp = 6.dp,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pulsing_dots_transition")
  val delays = listOf(0, 140, 280)

  Row(
    modifier = modifier
      .testTag("typing_pulsing_dots_indicator")
      .testTag("typing_indicator"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(dotSpacing),
  ) {
    delays.forEachIndexed { index, delayMs ->
      val scale by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 440, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
          initialStartOffset = StartOffset(delayMs),
        ),
        label = "dot_scale_$index",
      )
      val offsetY by infiniteTransition.animateFloat(
        initialValue = 3.5f,
        targetValue = -5.5f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 440, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
          initialStartOffset = StartOffset(delayMs),
        ),
        label = "dot_offset_y_$index",
      )
      val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 440, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
          initialStartOffset = StartOffset(delayMs),
        ),
        label = "dot_alpha_$index",
      )
      Box(
        modifier = Modifier
          .size(dotSize)
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationY = offsetY
            this.alpha = alpha
          }
          .clip(CircleShape)
          .background(dotColor)
          .testTag("typing_dot_$index"),
      )
    }
  }
}

@Composable
fun AiWaveBarsIndicator(
  barColor: Color = MaterialTheme.colorScheme.primary,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ai_wave_bars_transition")
  val delays = listOf(0, 110, 220, 330)

  Row(
    modifier = modifier
      .height(20.dp)
      .testTag("ai_wave_bars_indicator"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    delays.forEachIndexed { index, delayMs ->
      val heightFraction by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 380, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
          initialStartOffset = StartOffset(delayMs),
        ),
        label = "wave_bar_$index",
      )
      Box(
        modifier = Modifier
          .width(3.5.dp)
          .fillMaxHeight(heightFraction)
          .clip(RoundedCornerShape(50))
          .background(barColor.copy(alpha = 0.85f)),
      )
    }
  }
}

@Composable
fun AiAvatarPulseBadge(
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ai_avatar_pulse")
  val haloScale by infiniteTransition.animateFloat(
    initialValue = 0.92f,
    targetValue = 1.22f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "ai_halo_scale",
  )
  val haloAlpha by infiniteTransition.animateFloat(
    initialValue = 0.55f,
    targetValue = 0.12f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 750, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "ai_halo_alpha",
  )

  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(44.dp)
      .testTag("ai_avatar_pulse_badge"),
  ) {
    Box(
      modifier = Modifier
        .size(42.dp)
        .graphicsLayer {
          scaleX = haloScale
          scaleY = haloScale
          alpha = haloAlpha
        }
        .clip(CircleShape)
        .background(Color(0xFF4285F4)),
    )
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(36.dp)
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
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiTypingIndicatorCard(
  query: String,
  aiName: String = "Gemini",
  statusText: String = "$aiName is processing your search query…",
  cornerRadius: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "ai_card_glow")
  val borderAlpha by infiniteTransition.animateFloat(
    initialValue = 0.3f,
    targetValue = 0.85f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "ai_border_alpha",
  )
  val activeStepFloat by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 3f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800),
      repeatMode = RepeatMode.Restart,
    ),
    label = "ai_step_index",
  )
  val activeStepIndex = activeStepFloat.toInt().coerceIn(0, 2)
  val steps = listOf("Analyzing query", "Searching knowledge", "Synthesizing answer")

  Card(
    shape = RoundedCornerShape(cornerRadius),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.5.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = borderAlpha),
        shape = RoundedCornerShape(cornerRadius),
      )
      .testTag("ai_typing_indicator"),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(48.dp),
          ) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              strokeWidth = 3.5.dp,
              strokeCap = StrokeCap.Round,
              modifier = Modifier
                .size(48.dp)
                .testTag("ai_loading_progress_indicator"),
            )
            AiAvatarPulseBadge(modifier = Modifier.size(36.dp))
          }

          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = aiName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
              )
              PulsingDotsTypingIndicator(
                dotColor = MaterialTheme.colorScheme.primary,
                dotSize = 7.dp,
                dotSpacing = 5.dp,
              )
            }
            Text(
              text = statusText,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("ai_typing_status_text"),
            )
          }
        }

        AiWaveBarsIndicator(barColor = MaterialTheme.colorScheme.primary)
      }

      LinearProgressIndicator(
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        strokeCap = StrokeCap.Round,
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .clip(RoundedCornerShape(50))
          .testTag("ai_loading_linear_progress"),
      )

      Text(
        text = "Query: \"$query\"",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        steps.forEachIndexed { idx, stepLabel ->
          val isCurrent = idx == activeStepIndex
          Surface(
            shape = RoundedCornerShape(50),
            color = if (isCurrent) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
            modifier = Modifier.border(
              width = 1.dp,
              color = if (isCurrent) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
              },
              shape = RoundedCornerShape(50),
            ),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AiCompactTypingBanner(
  query: String,
  isStreaming: Boolean = false,
  aiName: String = "Gemini",
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
    tonalElevation = 4.dp,
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
        shape = RoundedCornerShape(50),
      )
      .testTag("ai_compact_typing_banner"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        CircularProgressIndicator(
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
          strokeWidth = 2.5.dp,
          strokeCap = StrokeCap.Round,
          modifier = Modifier
            .size(18.dp)
            .testTag("ai_compact_loading_spinner"),
        )
        Text(
          text = if (isStreaming) {
            "$aiName is generating answer for \"$query\"…"
          } else {
            "$aiName is thinking about \"$query\"…"
          },
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      AiWaveBarsIndicator(barColor = MaterialTheme.colorScheme.primary)
    }
  }
}

@Composable
fun StreamingProgressCard(
  query: String,
  partialText: String,
  aiName: String = "Gemini",
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
        shape = RoundedCornerShape(24.dp),
      )
      .testTag("streaming_card"),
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
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(44.dp),
          ) {
            CircularProgressIndicator(
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
              strokeWidth = 3.dp,
              strokeCap = StrokeCap.Round,
              modifier = Modifier
                .size(44.dp)
                .testTag("ai_streaming_loading_spinner"),
            )
            AiAvatarPulseBadge(modifier = Modifier.size(34.dp))
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = aiName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
              )
              PulsingDotsTypingIndicator(
                dotColor = MaterialTheme.colorScheme.primary,
                dotSize = 7.dp,
              )
            }
            Text(
              text = "$aiName is generating live response…",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        AiWaveBarsIndicator(barColor = MaterialTheme.colorScheme.primary)
      }

      LinearProgressIndicator(
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        strokeCap = StrokeCap.Round,
        modifier = Modifier
          .fillMaxWidth()
          .height(3.dp)
          .clip(RoundedCornerShape(50)),
      )

      Text(
        text = query,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (partialText.isNotBlank()) {
        Text(
          text = partialText,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
fun ErrorStateCard(
  query: String,
  message: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
    ),
    modifier = modifier
      .fillMaxWidth()
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
        shape = RoundedCornerShape(20.dp),
      )
      .testTag("error_card"),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Default.ErrorOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
        Text(
          text = "Unable to complete search",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Button(
        onClick = onRetry,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.testTag("retry_search_button"),
      ) {
        Icon(
          imageVector = Icons.Default.Refresh,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Retry \"$query\"", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CuratedStartersSection(
  starters: List<StarterPrompt>,
  history: List<AnswerPayload>,
  onStarterClick: (String) -> Unit,
  onHistoryClick: (AnswerPayload) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text(
      text = stringResource(R.string.section_starters),
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      starters.forEachIndexed { index, starter ->
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onStarterClick(starter.query) }
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
              shape = RoundedCornerShape(18.dp),
            )
            .testTag("starter_card_$index"),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = starter.category.uppercase(),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = starter.title,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = starter.query,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    if (history.isNotEmpty()) {
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Default.History,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
        )
        Text(
          text = stringResource(R.string.section_history),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        history.forEachIndexed { index, item ->
          Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable { onHistoryClick(item) }
              .testTag("history_item_$index"),
          ) {
            Text(
              text = item.query,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
          }
        }
      }
    }
  }
}
