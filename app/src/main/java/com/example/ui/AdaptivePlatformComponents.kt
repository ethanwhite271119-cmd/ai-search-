package com.example.ui

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TabletMac
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AnswerPayload
import com.example.AppDestination
import com.example.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DeviceFormFactorMode(
  val id: String,
  val shortLabel: String,
  val fullTitle: String,
  val subtitle: String,
) {
  AUTO(
    id = "auto",
    shortLabel = "Auto",
    fullTitle = "Auto Adaptive",
    subtitle = "Automatically adapts to Phone, Tablet, or Computer screen size",
  ),
  ANDROID_PHONE(
    id = "android",
    shortLabel = "Android",
    fullTitle = "Android Phone",
    subtitle = "Material 3 Expressive handheld layout",
  ),
  IOS_PHONE(
    id = "ios",
    shortLabel = "iOS",
    fullTitle = "iOS / iPhone",
    subtitle = "Cupertino frosted glass dock & continuous squircle cards",
  ),
  TABLET(
    id = "tab",
    shortLabel = "Tab",
    fullTitle = "Tablet Split-View",
    subtitle = "Navigation Rail + Dual-Pane Multi-Tasking Canvas",
  ),
  COMPUTER(
    id = "computer",
    shortLabel = "Computer",
    fullTitle = "Desktop Workstation",
    subtitle = "Command Sidebar + Multi-Column Workstation & Live History Dock",
  ),
}

data class ResolvedPlatformSpec(
  val selectedMode: DeviceFormFactorMode,
  val effectiveMode: DeviceFormFactorMode,
  val isWideScreen: Boolean,
  val isComputerWorkstation: Boolean,
  val isTabletLayout: Boolean,
  val isIosAesthetic: Boolean,
  val cardCornerRadius: Dp,
  val contentMaxWidth: Dp,
)

fun resolvePlatformSpec(
  selectedMode: DeviceFormFactorMode,
  maxWidth: Dp,
): ResolvedPlatformSpec {
  val effective = when (selectedMode) {
    DeviceFormFactorMode.AUTO -> DeviceFormFactorMode.ANDROID_PHONE
    else -> selectedMode
  }

  val isComputer = effective == DeviceFormFactorMode.COMPUTER
  val isTablet = effective == DeviceFormFactorMode.TABLET
  val isWide = isComputer || isTablet
  val isIos = effective == DeviceFormFactorMode.IOS_PHONE

  return ResolvedPlatformSpec(
    selectedMode = selectedMode,
    effectiveMode = effective,
    isWideScreen = isWide,
    isComputerWorkstation = isComputer,
    isTabletLayout = isTablet,
    isIosAesthetic = isIos,
    cardCornerRadius = if (isIos) 28.dp else if (isComputer) 18.dp else 22.dp,
    contentMaxWidth = when {
      isComputer -> 1440.dp
      isTablet -> 1080.dp
      else -> 680.dp
    },
  )
}

object AdaptivePlatformPrefs {
  private const val PREFS_NAME = "adaptive_platform_prefs"
  private const val KEY_MODE = "selected_form_factor_mode"

  fun loadMode(context: Context): DeviceFormFactorMode {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val id = prefs.getString(KEY_MODE, DeviceFormFactorMode.ANDROID_PHONE.id)
    return DeviceFormFactorMode.entries.firstOrNull { it.id == id } ?: DeviceFormFactorMode.ANDROID_PHONE
  }

  fun saveMode(context: Context, mode: DeviceFormFactorMode) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_MODE, mode.id)
      .apply()
  }
}

private fun modeIcon(mode: DeviceFormFactorMode): ImageVector = when (mode) {
  DeviceFormFactorMode.AUTO -> Icons.Default.Devices
  DeviceFormFactorMode.ANDROID_PHONE -> Icons.Default.PhoneAndroid
  DeviceFormFactorMode.IOS_PHONE -> Icons.Default.PhoneIphone
  DeviceFormFactorMode.TABLET -> Icons.Default.TabletMac
  DeviceFormFactorMode.COMPUTER -> Icons.Default.DesktopWindows
}

@Composable
fun AdaptivePlatformSwitcherBar(
  selectedMode: DeviceFormFactorMode,
  effectiveMode: DeviceFormFactorMode,
  onSelectMode: (DeviceFormFactorMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    tonalElevation = 2.dp,
    modifier = modifier
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
        shape = RoundedCornerShape(50),
      )
      .testTag("platform_mode_switcher_bar"),
  ) {
    Row(
      modifier = Modifier
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 6.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      DeviceFormFactorMode.entries.forEach { mode ->
        val isSelected = selectedMode == mode
        val bgColor by animateColorAsState(
          targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
          } else {
            Color.Transparent
          },
          label = "modeChipBg_${mode.id}",
        )
        val contentColor by animateColorAsState(
          targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          label = "modeChipFg_${mode.id}",
        )

        Surface(
          shape = RoundedCornerShape(50),
          color = bgColor,
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onSelectMode(mode) }
            .testTag("platform_mode_chip_${mode.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = modeIcon(mode),
              contentDescription = mode.fullTitle,
              tint = contentColor,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = if (mode == DeviceFormFactorMode.AUTO && isSelected) {
                "Auto (${effectiveMode.shortLabel})"
              } else {
                mode.shortLabel
              },
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = contentColor,
            )
          }
        }
      }
    }
  }
}

@Composable
fun AdaptiveLeftNavigationSidebar(
  currentDestination: AppDestination,
  spec: ResolvedPlatformSpec,
  historyCount: Int,
  isChatsOpen: Boolean,
  onSelectDestination: (AppDestination) -> Unit,
  onToggleChats: () -> Unit,
  onNewSearch: () -> Unit,
  isLiquidGlassBeta: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val isExpandedSidebar = spec.isComputerWorkstation
  val sidebarWidth = if (isExpandedSidebar) 216.dp else 84.dp

  Surface(
    color = if (isLiquidGlassBeta) {
      MaterialTheme.colorScheme.surface.copy(alpha = 0.16f)
    } else {
      MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    },
    tonalElevation = if (isLiquidGlassBeta) 0.dp else 4.dp,
    modifier = modifier
      .width(sidebarWidth)
      .fillMaxHeight()
      .then(
        if (isLiquidGlassBeta) {
          Modifier.background(
            Brush.verticalGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.16f),
                MaterialTheme.colorScheme.surface.copy(alpha = 0.10f),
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
        color = if (isLiquidGlassBeta) {
          Color.White.copy(alpha = 0.32f)
        } else {
          MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
        },
      )
      .testTag("adaptive_navigation_rail"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxHeight()
        .padding(horizontal = 10.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = if (isExpandedSidebar) Alignment.Start else Alignment.CenterHorizontally,
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = if (isExpandedSidebar) Alignment.Start else Alignment.CenterHorizontally,
      ) {
        // Brand Header inside Tablet/Computer Sidebar
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(14.dp))
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
              ),
          ) {
            Image(
              painter = painterResource(id = R.drawable.app_custom_logo),
              contentDescription = stringResource(R.string.app_name),
              contentScale = ContentScale.Crop,
            )
          }

          if (isExpandedSidebar) {
            Column {
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = spec.effectiveMode.fullTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        // Quick New Search CTA on Tablet/Computer
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onNewSearch() }
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
              shape = RoundedCornerShape(16.dp),
            )
            .testTag("sidebar_new_search_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isExpandedSidebar) Arrangement.spacedBy(8.dp) else Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "New Search",
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(18.dp),
            )
            if (isExpandedSidebar) {
              Text(
                text = "New AI Inquiry",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

        // Main Navigation Destinations
        SidebarDestinationItem(
          label = "Home",
          subtitle = "AI Search & Vision",
          icon = Icons.Default.Home,
          selected = currentDestination == AppDestination.HOME && !isChatsOpen,
          isExpanded = isExpandedSidebar,
          onClick = { onSelectDestination(AppDestination.HOME) },
          testTag = "dashboard_home_tab",
        )



        SidebarDestinationItem(
          label = "Profile",
          subtitle = "Identity & Settings",
          icon = Icons.Default.Person,
          selected = currentDestination == AppDestination.PROFILE,
          isExpanded = isExpandedSidebar,
          onClick = { onSelectDestination(AppDestination.PROFILE) },
          testTag = "dashboard_profile_tab",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

        // Quick Recent Searches Drawer Toggle
        SidebarDestinationItem(
          label = if (historyCount > 0) "Chats ($historyCount)" else "Chats",
          subtitle = "Recent Searches",
          icon = Icons.AutoMirrored.Filled.Chat,
          selected = isChatsOpen && currentDestination == AppDestination.HOME,
          isExpanded = isExpandedSidebar,
          onClick = onToggleChats,
          testTag = "sidebar_chats_button",
        )
      }
    }
  }
}

@Composable
private fun SidebarDestinationItem(
  label: String,
  subtitle: String,
  icon: ImageVector,
  selected: Boolean,
  isExpanded: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (selected) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    } else {
      Color.Transparent
    },
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onClick() }
      .then(
        if (selected) {
          Modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
            shape = RoundedCornerShape(16.dp),
          )
        } else {
          Modifier
        }
      )
      .testTag(testTag),
  ) {
    if (isExpanded) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun IosFloatingTabDock(
  currentDestination: AppDestination,
  onSelectDestination: (AppDestination) -> Unit,
  isLiquidGlassBeta: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 24.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(34.dp),
      color = if (isLiquidGlassBeta) {
        Color.Transparent
      } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
      },
      tonalElevation = if (isLiquidGlassBeta) 0.dp else 10.dp,
      shadowElevation = if (isLiquidGlassBeta) 0.dp else 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(34.dp))
        .then(
          if (isLiquidGlassBeta) {
            Modifier.background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.White.copy(alpha = 0.22f),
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
          width = if (isLiquidGlassBeta) 1.2.dp else 0.8.dp,
          brush = Brush.horizontalGradient(
            colors = if (isLiquidGlassBeta) {
              listOf(
                Color.White.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.55f),
              )
            } else {
              listOf(
                Color.White.copy(alpha = 0.35f),
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.35f),
              )
            }
          ),
          shape = RoundedCornerShape(34.dp),
        )
        .testTag("bottom_dashboard_bar"),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IosDockTabButton(
          label = "Home",
          icon = Icons.Default.Home,
          selected = currentDestination == AppDestination.HOME,
          onClick = { onSelectDestination(AppDestination.HOME) },
          testTag = "dashboard_home_tab",
          modifier = Modifier.weight(1f),
        )

        IosDockTabButton(
          label = "Profile",
          icon = Icons.Default.Person,
          selected = currentDestination == AppDestination.PROFILE,
          onClick = { onSelectDestination(AppDestination.PROFILE) },
          testTag = "dashboard_profile_tab",
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun IosDockTabButton(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(26.dp),
    color = if (selected) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    } else {
      Color.Transparent
    },
    modifier = modifier
      .clip(RoundedCornerShape(26.dp))
      .clickable { onClick() }
      .testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(21.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun AdaptiveHomeSupportingPane(
  history: List<AnswerPayload>,
  isComputerWorkstation: Boolean,
  onSelectChat: (AnswerPayload) -> Unit,
  onReRunSearch: (String) -> Unit,
  onCopyAnswer: (String) -> Unit,
  onOpenFullChatsPage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val paneWidth = if (isComputerWorkstation) 330.dp else 268.dp

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
    tonalElevation = 3.dp,
    modifier = modifier
      .width(paneWidth)
      .fillMaxHeight()
      .padding(end = 14.dp, top = 8.dp, bottom = 8.dp)
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
        shape = RoundedCornerShape(24.dp),
      )
      .testTag("adaptive_home_side_pane"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxHeight()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top Quick System Control Strip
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
            modifier = Modifier.size(28.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
              )
            }
          }
          Column {
            Text(
              text = "Recent Searches",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (isComputerWorkstation) "Workstation Live Dock" else "Tablet Split Dock",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(
            onClick = onOpenFullChatsPage,
            modifier = Modifier
              .size(30.dp)
              .testTag("side_pane_expand_chats_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Chat,
              contentDescription = "Expand All Chats",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

      if (history.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(12.dp),
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
              modifier = Modifier.size(28.dp),
            )
            Text(
              text = "No recent inquiries yet",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Your searched questions and AI responses will appear here in real time.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .testTag("recent_searches_side_list"),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          itemsIndexed(history.take(15), key = { _, item -> "side_${item.id}" }) { idx, item ->
            val timeFormatted = remember(item.timestampMillis) {
              SimpleDateFormat("hh:mm a", Locale.US).format(Date(item.timestampMillis))
            }

            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelectChat(item) }
                .border(
                  width = 1.dp,
                  color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(16.dp),
                )
                .testTag("side_recent_search_item_$idx"),
            ) {
              Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = timeFormatted,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                Text(
                  text = item.query,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )

                Text(
                  text = item.headline,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier
                      .clip(RoundedCornerShape(50))
                      .clickable {
                        onCopyAnswer("${item.headline}\n\n${item.bodyText}".trim())
                      }
                      .testTag("side_recent_copy_$idx"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy to Clipboard",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(11.dp),
                      )
                      Text(
                        text = "Copy",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                      )
                    }
                  }

                  Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier
                      .clip(RoundedCornerShape(50))
                      .clickable { onReRunSearch(item.query) }
                      .testTag("side_recent_rerun_$idx"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Re-ask AI",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(11.dp),
                      )
                      Text(
                        text = "Re-ask",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                      )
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
