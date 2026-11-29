package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.AppDestination
import com.example.DocScanUiState
import com.example.FriendMood
import com.example.GeminiAiModel
import com.example.SearchMode
import com.example.SearchUiState

data class DynamicAiStatusState(
  val isWorking: Boolean,
  val isError: Boolean,
  val headline: String,
  val detailThought: String,
  val activeEngineBadge: String,
)

fun deriveDynamicAiStatus(
  isOnline: Boolean,
  selectedAiModel: GeminiAiModel,
  currentDestination: AppDestination,
  searchUiState: SearchUiState,
  searchMode: SearchMode,
  isFriendTyping: Boolean,
  friendName: String,
  friendMood: FriendMood,
  docScanState: DocScanUiState,
  isJarvisProcessing: Boolean,
  aiName: String = "Gemini",
): DynamicAiStatusState {
  if (!isOnline) {
    return DynamicAiStatusState(
      isWorking = false,
      isError = false,
      headline = "$aiName Offline • Local Engine Active",
      detailThought = "Instant math, conversions, code, tables & cached knowledge ready offline.",
      activeEngineBadge = "OFFLINE",
    )
  }

  when (searchUiState) {
    is SearchUiState.Loading -> {
      return DynamicAiStatusState(
        isWorking = true,
        isError = false,
        headline = "$aiName • ${selectedAiModel.shortBadge} Processing…",
        detailThought = "$aiName (${selectedAiModel.displayName}) is analyzing intent: \"${searchUiState.query}\"",
        activeEngineBadge = selectedAiModel.shortBadge.uppercase(),
      )
    }
    is SearchUiState.Streaming -> {
      return DynamicAiStatusState(
        isWorking = true,
        isError = false,
        headline = "$aiName • Typing response…",
        detailThought = "$aiName streaming live answer (${searchUiState.partialText.length} chars): \"${searchUiState.query}\"",
        activeEngineBadge = "LIVE",
      )
    }
    else -> {}
  }

  if (isFriendTyping) {
    return DynamicAiStatusState(
      isWorking = true,
      isError = false,
      headline = "$friendName (${friendMood.label}) thinking…",
      detailThought = "${selectedAiModel.displayName} crafting a ${friendMood.label.lowercase()}-mode reply.",
      activeEngineBadge = friendMood.label.uppercase(),
    )
  }

  if (docScanState is DocScanUiState.Scanning) {
    return DynamicAiStatusState(
      isWorking = true,
      isError = false,
      headline = "Scanning & Translating…",
      detailThought = "$aiName extracting OCR text & translating into ${docScanState.targetLanguage}.",
      activeEngineBadge = "OCR",
    )
  }

  if (isJarvisProcessing) {
    return DynamicAiStatusState(
      isWorking = true,
      isError = false,
      headline = "$aiName • Speaking…",
      detailThought = "$aiName (${selectedAiModel.displayName}) responding with live voice synthesis.",
      activeEngineBadge = "VOICE",
    )
  }

  if (searchUiState is SearchUiState.Error && currentDestination == AppDestination.HOME) {
    return DynamicAiStatusState(
      isWorking = false,
      isError = true,
      headline = "AI Search paused • Tap for details",
      detailThought = searchUiState.message,
      activeEngineBadge = "ALERT",
    )
  }

  return when (currentDestination) {
    AppDestination.HOME -> {
      val modeLabel = if (searchMode == SearchMode.STRUCTURED) "Brief" else "Stream"
      val detail = if (searchUiState is SearchUiState.Success) {
        "Completed: \"${searchUiState.answer.query}\" • $aiName (${selectedAiModel.displayName})"
      } else {
        "$aiName • ${selectedAiModel.displayName} (${selectedAiModel.subtitle}) ready."
      }
      DynamicAiStatusState(
        isWorking = false,
        isError = false,
        headline = "$aiName • ${selectedAiModel.shortBadge} • $modeLabel",
        detailThought = detail,
        activeEngineBadge = "READY",
      )
    }

    AppDestination.PROFILE -> DynamicAiStatusState(
      isWorking = false,
      isError = false,
      headline = "$aiName • Profile & Settings",
      detailThought = "AI Name: $aiName • Model: ${selectedAiModel.displayName}",
      activeEngineBadge = "CONFIG",
    )
  }
}

@Composable
fun DynamicAiIslandBar(
  status: DynamicAiStatusState,
  selectedAiModel: GeminiAiModel,
  onSelectAiModel: (GeminiAiModel) -> Unit,
  currentDestination: AppDestination,
  onSelectDestination: (AppDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  var isManuallyExpanded by rememberSaveable { mutableStateOf(false) }
  val showExpanded = status.isWorking || isManuallyExpanded

  // Matches the app theme color scheme directly (same surface, onSurface, and primary colors)
  val containerColor = MaterialTheme.colorScheme.surface
  val contentColor = MaterialTheme.colorScheme.onSurface
  val accentColor = if (status.isError) {
    MaterialTheme.colorScheme.error
  } else {
    MaterialTheme.colorScheme.primary
  }

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(if (showExpanded) 26.dp else 50.dp),
      color = containerColor,
      contentColor = contentColor,
      tonalElevation = 3.dp,
      shadowElevation = 4.dp,
      modifier = Modifier
        .widthIn(min = 190.dp, max = 480.dp)
        .clip(RoundedCornerShape(if (showExpanded) 26.dp else 50.dp))
        .clickable { isManuallyExpanded = !isManuallyExpanded }
        .border(
          width = 1.dp,
          color = accentColor.copy(alpha = if (status.isWorking) 0.75f else 0.35f),
          shape = RoundedCornerShape(if (showExpanded) 26.dp else 50.dp),
        )
        .animateContentSize(
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow,
          )
        )
        .testTag("dynamic_ai_island_bar"),
    ) {
      Column(
        modifier = Modifier.padding(
          horizontal = if (showExpanded) 16.dp else 12.dp,
          vertical = if (showExpanded) 12.dp else 7.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(24.dp)
              .clip(CircleShape)
              .background(accentColor.copy(alpha = 0.22f)),
          ) {
            when {
              status.isWorking -> {
                CircularProgressIndicator(
                  modifier = Modifier.size(14.dp),
                  strokeWidth = 2.dp,
                  color = accentColor,
                )
              }
              status.isError -> {
                Icon(
                  imageVector = Icons.Default.ErrorOutline,
                  contentDescription = null,
                  tint = accentColor,
                  modifier = Modifier.size(15.dp),
                )
              }
              else -> {
                Icon(
                  imageVector = Icons.Default.Psychology,
                  contentDescription = null,
                  tint = accentColor,
                  modifier = Modifier.size(15.dp),
                )
              }
            }
          }

          Text(
            text = status.headline,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )

          if (status.isWorking) {
            DynamicThinkingWaveform(color = accentColor)
          } else {
            Surface(
              shape = RoundedCornerShape(50),
              color = accentColor.copy(alpha = 0.2f),
            ) {
              Text(
                text = status.activeEngineBadge,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }

          Icon(
            imageVector = if (showExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (showExpanded) "Collapse AI Status" else "Expand AI Status",
            tint = contentColor.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp),
          )
        }

        AnimatedVisibility(
          visible = showExpanded,
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            if (status.isWorking) {
              LinearProgressIndicator(
                color = accentColor,
                trackColor = contentColor.copy(alpha = 0.15f),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(4.dp)
                  .clip(RoundedCornerShape(50)),
              )
            }

            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = if (status.isWorking) Icons.Default.AutoAwesome else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier
                  .padding(top = 2.dp)
                  .size(15.dp),
              )
              Text(
                text = status.detailThought,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor.copy(alpha = 0.9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }

            if (isManuallyExpanded) {
              HorizontalDivider(color = contentColor.copy(alpha = 0.15f))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                DynamicIslandQuickAction(
                  label = "Home",
                  icon = Icons.Default.Home,
                  selected = currentDestination == AppDestination.HOME,
                  accentColor = accentColor,
                  contentColor = contentColor,
                  onClick = { onSelectDestination(AppDestination.HOME) },
                )

                DynamicIslandQuickAction(
                  label = "Profile",
                  icon = Icons.Default.Person,
                  selected = currentDestination == AppDestination.PROFILE,
                  accentColor = accentColor,
                  contentColor = contentColor,
                  onClick = { onSelectDestination(AppDestination.PROFILE) },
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
private fun DynamicThinkingWaveform(color: androidx.compose.ui.graphics.Color) {
  val transition = rememberInfiniteTransition(label = "islandWave")
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
    modifier = Modifier.height(14.dp),
  ) {
    listOf(0, 140, 280, 100).forEachIndexed { idx, delay ->
      val barFraction by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
          animation = tween(durationMillis = 420, delayMillis = delay),
          repeatMode = RepeatMode.Reverse,
        ),
        label = "bar_$idx",
      )
      Box(
        modifier = Modifier
          .width(3.dp)
          .height((14f * barFraction).dp)
          .clip(RoundedCornerShape(50))
          .background(color)
      )
    }
  }
}

@Composable
private fun DynamicIslandQuickAction(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  accentColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = if (selected) accentColor.copy(alpha = 0.24f) else contentColor.copy(alpha = 0.08f),
    modifier = Modifier
      .clip(RoundedCornerShape(50))
      .clickable { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (selected) accentColor else contentColor.copy(alpha = 0.8f),
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) accentColor else contentColor.copy(alpha = 0.85f),
      )
    }
  }
}
