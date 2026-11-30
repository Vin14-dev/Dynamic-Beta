package com.dynamicbeta.app.presentation.appearance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynamicbeta.app.core.theme.AccentAmber
import com.dynamicbeta.app.core.theme.AccentBlue
import com.dynamicbeta.app.core.theme.AccentCyan
import com.dynamicbeta.app.core.theme.AccentGreen
import com.dynamicbeta.app.core.theme.AccentRed
import com.dynamicbeta.app.core.theme.BorderDark
import com.dynamicbeta.app.core.theme.ChoiceChipRow
import com.dynamicbeta.app.core.theme.PageHeader
import com.dynamicbeta.app.core.theme.SectionHeader
import com.dynamicbeta.app.core.theme.SliderItem
import com.dynamicbeta.app.core.theme.SurfaceCard
import com.dynamicbeta.app.core.theme.ToggleItem
import com.dynamicbeta.app.domain.entity.BorderMode
import com.dynamicbeta.app.domain.entity.BubbleCategory
import com.dynamicbeta.app.domain.entity.BubbleSide
import com.dynamicbeta.app.domain.entity.ChargingSource
import com.dynamicbeta.app.domain.entity.Elasticity
import com.dynamicbeta.app.domain.entity.ExpandStyle
import com.dynamicbeta.app.domain.entity.IslandFontStyle
import com.dynamicbeta.app.domain.entity.IslandOrientation
import com.dynamicbeta.app.domain.entity.IslandTextTarget
import com.dynamicbeta.app.domain.entity.LandscapeBehavior
import com.dynamicbeta.app.domain.entity.LandscapeSide
import com.dynamicbeta.app.domain.entity.TextVisibilityMode
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandCallbacks
import com.dynamicbeta.app.island.IslandDisplayMode
import com.dynamicbeta.app.island.IslandState
import com.dynamicbeta.app.island.LandscapeLayout
import com.dynamicbeta.app.island.PortraitLayout
import com.dynamicbeta.app.island.SystemEventKind
import com.dynamicbeta.app.presentation.MainViewModel
import java.util.Locale
import kotlin.math.roundToInt

private enum class AppearanceTab(val label: String) {
    ALWAYS_ON("Always-On"),
    BUBBLE("Bubble"),
    MULTI_ACTIVITY("3 Pil"),
    TEXT_VISIBILITY("Text Visibility"),
    LANDSCAPE("Landscape"),
    ANIMATION("Animasi & Gaya")
}

@Composable
fun AppearanceScreen(
    viewModel: MainViewModel,
    onFeedback: (String) -> Unit = {}
) {
    val settings by viewModel.settings.collectAsState()
    var activeTab by remember { mutableStateOf(AppearanceTab.ALWAYS_ON) }
    var selectedBubble by remember { mutableStateOf(BubbleCategory.MUSIC) }
    var selectedTextTarget by remember { mutableStateOf(IslandTextTarget.MUSIC) }
    var previewOrientation by remember { mutableStateOf(IslandOrientation.PORTRAIT) }
    var previewExpanded by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (viewModel.settings.value.calibrationMode) {
                viewModel.updateSettings { it.copy(calibrationMode = false) }
            }
        }
    }

    val capsulePresets = listOf(0xFF000000L, 0xFF121216L, 0xFF1C1C22L, 0xFF0A192FL, 0xFF1E142AL)
    val accentPresets = listOf(0xFF168BFFL, 0xFF24C866L, 0xFFFF9F0AL, 0xFFFF4545L, 0xFFBF5AF2L, 0xFF32ADE6L)
    val textPresets = listOf(0xFFFFFFFFL, 0xFFE5E5EAL, 0xFFFFD60AL, 0xFF64D2FFL)

    val previewState = remember(activeTab, selectedBubble, selectedTextTarget, previewExpanded, previewOrientation) {
        buildAppearancePreview(activeTab, selectedBubble, selectedTextTarget, previewExpanded, previewOrientation)
    }

    val needsTallPreview = previewExpanded ||
        (activeTab == AppearanceTab.BUBBLE && selectedBubble == BubbleCategory.EXPANDED)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader(
            title = "Tampilan",
            subtitle = "Always-On, bentuk Bubble terpisah, 3 Pil, Text Visibility & Animasi"
        )

        SurfaceCard {
            SectionHeader(
                title = "Live Dynamic Island Preview",
                subtitle = "Perubahan slider dan visibilitas teks langsung terlihat tanpa restart"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    ChoiceChipRow(
                        options = listOf(IslandOrientation.PORTRAIT to "Portrait", IslandOrientation.LANDSCAPE to "Landscape"),
                        selected = previewOrientation,
                        onSelected = { previewOrientation = it }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    ChoiceChipRow(
                        options = listOf(false to "Compact", true to "Expanded"),
                        selected = previewExpanded,
                        onSelected = { previewExpanded = it }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (needsTallPreview) 196.dp else 94.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0C0D10))
                    .border(1.dp, BorderDark, RoundedCornerShape(18.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                val previewCallbacks = IslandCallbacks(
                    onToggleExpand = { previewExpanded = !previewExpanded },
                    onCollapse = { previewExpanded = false }
                )
                if (previewOrientation == IslandOrientation.LANDSCAPE && settings.landscapeBehavior == LandscapeBehavior.SIDE) {
                    LandscapeLayout(state = previewState, settings = settings, callbacks = previewCallbacks)
                } else {
                    PortraitLayout(state = previewState, settings = settings, callbacks = previewCallbacks)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppearanceTab.entries.forEach { tab ->
                val isSelected = activeTab == tab
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        activeTab = tab
                        if (tab == AppearanceTab.ALWAYS_ON || tab == AppearanceTab.MULTI_ACTIVITY) {
                            previewExpanded = false
                        } else if (tab == AppearanceTab.TEXT_VISIBILITY) {
                            previewExpanded = selectedTextTarget == IslandTextTarget.MUSIC
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AccentBlue,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        when (activeTab) {
            AppearanceTab.ALWAYS_ON -> {
                SurfaceCard {
                    SectionHeader(
                        title = "Always-On Idle Settings",
                        subtitle = "Kapsul hitam polos #000000 saat idle — terpisah dari ukuran Bubble aktivitas"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ToggleItem(
                        icon = Icons.Rounded.CenterFocusStrong,
                        title = "Mode Kalibrasi Kamera (Merah)",
                        subtitle = "Warnai kapsul merah sementara untuk penyelarasan tepat di atas punch-hole",
                        checked = settings.calibrationMode,
                        iconTint = AccentRed,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(calibrationMode = v) } }
                    )
                    SliderItem("Idle Width", "${settings.islandWidthDp.roundToInt()} dp", settings.islandWidthDp, 96f..220f) { v ->
                        viewModel.updateSettings { it.copy(islandWidthDp = v) }
                    }
                    SliderItem("Idle Height", "${settings.islandHeightDp.roundToInt()} dp", settings.islandHeightDp, 28f..52f) { v ->
                        viewModel.updateSettings { it.copy(islandHeightDp = v) }
                    }
                    SliderItem("Idle Corner Radius", "${settings.cornerRadiusDp.roundToInt()} dp", settings.cornerRadiusDp, 14f..36f) { v ->
                        viewModel.updateSettings { it.copy(cornerRadiusDp = v) }
                    }
                    SliderItem("Vertical Position", "${settings.portraitVerticalOffsetDp.roundToInt()} dp", settings.portraitVerticalOffsetDp, 0f..64f) { v ->
                        viewModel.updateSettings { it.copy(portraitVerticalOffsetDp = v) }
                    }
                    SliderItem("Horizontal Position", "${settings.portraitHorizontalOffsetDp.roundToInt()} dp", settings.portraitHorizontalOffsetDp, -48f..48f) { v ->
                        viewModel.updateSettings { it.copy(portraitHorizontalOffsetDp = v) }
                    }
                    ToggleItem(
                        icon = Icons.Rounded.CropFree,
                        title = "Mode Poni (Menempel Tepi Atas)",
                        subtitle = "Tempelkan kapsul ke tepi atas untuk layar waterdrop notch",
                        checked = settings.notchFlushTop,
                        iconTint = AccentBlue,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(notchFlushTop = v) } }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader(title = "Sisi Secondary Bubble (Saat 2 Aktivitas)")
                    Spacer(modifier = Modifier.height(6.dp))
                    ChoiceChipRow(
                        options = listOf(BubbleSide.LEFT to "Sisi Kiri", BubbleSide.RIGHT to "Sisi Kanan"),
                        selected = settings.bubbleSide,
                        onSelected = { s -> viewModel.updateSettings { it.copy(bubbleSide = s) } }
                    )
                }
            }

            AppearanceTab.BUBBLE -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BubbleCategory.entries.forEach { cat ->
                        val label = when (cat) {
                            BubbleCategory.MUSIC -> "Music"
                            BubbleCategory.TIMER -> "Timer"
                            BubbleCategory.ALARM -> "Alarm"
                            BubbleCategory.COMPACT -> "Compact"
                            BubbleCategory.EXPANDED -> "Expanded"
                            BubbleCategory.SECONDARY_PILL -> "Secondary Pills"
                        }
                        FilterChip(
                            selected = selectedBubble == cat,
                            onClick = {
                                selectedBubble = cat
                                previewExpanded = cat == BubbleCategory.EXPANDED
                            },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentGreen,
                                selectedLabelColor = Color.Black
                            )
                        )
                    }
                }

                val cfg = settings.bubbleConfigFor(selectedBubble)
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, null, tint = AccentBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        SectionHeader(
                            title = "Konfigurasi Independen · ${selectedBubble.name}",
                            subtitle = "Tidak mengubah ukuran Always-On Idle maupun Bubble lainnya"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SliderItem("Compact Width", "${cfg.widthDp.roundToInt()} dp", cfg.widthDp, if (selectedBubble == BubbleCategory.SECONDARY_PILL) 30f..54f else 150f..340f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(widthDp = v) }
                    }
                    SliderItem("Compact Height", "${cfg.heightDp.roundToInt()} dp", cfg.heightDp, 30f..64f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(heightDp = v) }
                    }
                    if (selectedBubble != BubbleCategory.SECONDARY_PILL) {
                        SliderItem("Expanded Width", "${cfg.expandedWidthDp.roundToInt()} dp", cfg.expandedWidthDp, 260f..364f) { v ->
                            viewModel.updateBubbleConfig(selectedBubble) { it.copy(expandedWidthDp = v) }
                        }
                        SliderItem("Expanded Height", "${cfg.expandedHeightDp.roundToInt()} dp", cfg.expandedHeightDp, 68f..210f) { v ->
                            viewModel.updateBubbleConfig(selectedBubble) { it.copy(expandedHeightDp = v) }
                        }
                    }
                    SliderItem("Corner Radius", "${cfg.cornerRadiusDp.roundToInt()} dp", cfg.cornerRadiusDp, 8f..38f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(cornerRadiusDp = v) }
                    }
                    SliderItem("Padding", "${cfg.paddingDp.roundToInt()} dp", cfg.paddingDp, 4f..24f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(paddingDp = v) }
                    }
                    SliderItem("Icon Size", "${cfg.iconSizeDp.roundToInt()} dp", cfg.iconSizeDp, 14f..34f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(iconSizeDp = v) }
                    }
                    SliderItem("Text Size", String.format(Locale.US, "%.1f sp", cfg.textSizeSp), cfg.textSizeSp, 10f..18f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(textSizeSp = v) }
                    }
                    SliderItem("Content Spacing", "${cfg.contentSpacingDp.roundToInt()} dp", cfg.contentSpacingDp, 4f..18f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(contentSpacingDp = v) }
                    }
                    SliderItem("Position Offset Vertikal", "${cfg.verticalOffsetDeltaDp.roundToInt()} dp", cfg.verticalOffsetDeltaDp, -12f..24f) { v ->
                        viewModel.updateBubbleConfig(selectedBubble) { it.copy(verticalOffsetDeltaDp = v) }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            viewModel.resetBubbleConfig(selectedBubble)
                            onFeedback("Bentuk ${selectedBubble.name} dikembalikan ke default")
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.RestartAlt, null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Bubble Ini")
                    }
                }
            }

            AppearanceTab.MULTI_ACTIVITY -> {
                SurfaceCard {
                    SectionHeader(
                        title = "Multi-Activity Pills (3 Pil)",
                        subtitle = "[ LEFT PILL ]  [ MAIN CENTER ISLAND ]  [ RIGHT PILL ] dengan Main Island terkunci di tengah"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ToggleItem(
                        icon = Icons.Rounded.Layers,
                        title = "Enable Multi-Activity Pills",
                        subtitle = "Tampilkan hingga 3 aktivitas internal & sistem sekaligus, selebihnya masuk antrean",
                        checked = settings.multiActivityPillsEnabled,
                        iconTint = AccentBlue,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(multiActivityPillsEnabled = v) } }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeader(title = "Maximum Visible Activities")
                    Spacer(modifier = Modifier.height(6.dp))
                    ChoiceChipRow(
                        options = listOf(1 to "1 Aktivitas", 2 to "2 Pil", 3 to "3 Pil"),
                        selected = settings.maxVisibleActivities,
                        onSelected = { c -> viewModel.updateSettings { it.copy(maxVisibleActivities = c) } }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SliderItem("Left Pill Size", "${settings.leftPillSizeDp.roundToInt()} dp", settings.leftPillSizeDp, 30f..52f) { v ->
                        viewModel.updateSettings { it.copy(leftPillSizeDp = v, secondaryPillBubble = it.secondaryPillBubble.copy(widthDp = v)) }
                    }
                    SliderItem("Right Pill Size", "${settings.rightPillSizeDp.roundToInt()} dp", settings.rightPillSizeDp, 30f..52f) { v ->
                        viewModel.updateSettings { it.copy(rightPillSizeDp = v, secondaryPillBubble = it.secondaryPillBubble.copy(heightDp = v)) }
                    }
                    SliderItem("Pill Spacing", "${settings.pillSpacingDp.roundToInt()} dp", settings.pillSpacingDp, 4f..16f) { v ->
                        viewModel.updateSettings { it.copy(pillSpacingDp = v, secondaryPillBubble = it.secondaryPillBubble.copy(contentSpacingDp = v)) }
                    }
                    SliderItem("Pill Corner Radius", "${settings.pillCornerRadiusDp.roundToInt()} dp", settings.pillCornerRadiusDp, 8f..26f) { v ->
                        viewModel.updateSettings { it.copy(pillCornerRadiusDp = v, secondaryPillBubble = it.secondaryPillBubble.copy(cornerRadiusDp = v)) }
                    }
                    ToggleItem(
                        icon = Icons.Rounded.Animation,
                        title = "Pill Animation",
                        subtitle = "Transisi slide dan fade halus saat pil kiri dan kanan muncul",
                        checked = settings.pillAnimationEnabled,
                        iconTint = AccentGreen,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(pillAnimationEnabled = v) } }
                    )
                    ToggleItem(
                        icon = Icons.Rounded.MusicNote,
                        title = "Activity Priority · Prefer Music",
                        subtitle = "Pertahankan Music sebagai Main Island di atas timer dan sistem",
                        checked = settings.preferMusicPriority,
                        iconTint = AccentGreen,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(preferMusicPriority = v) } }
                    )
                }
            }

            AppearanceTab.TEXT_VISIBILITY -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IslandTextTarget.entries.forEach { target ->
                        FilterChip(
                            selected = selectedTextTarget == target,
                            onClick = {
                                selectedTextTarget = target
                                previewExpanded = target == IslandTextTarget.MUSIC
                            },
                            label = { Text(target.label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AccentBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                val vis = settings.textVisibilityFor(selectedTextTarget)
                SurfaceCard {
                    SectionHeader(
                        title = "Text Visibility · ${selectedTextTarget.label}",
                        subtitle = "Hide All Text menyembunyikan tulisan saja, ikon, logo & tombol tetap terlihat"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ChoiceChipRow(
                        options = listOf(
                            TextVisibilityMode.DEFAULT to "Default",
                            TextVisibilityMode.HIDE_ALL to "Hide All Text",
                            TextVisibilityMode.CUSTOM to "Custom"
                        ),
                        selected = vis.mode,
                        onSelected = { mode ->
                            viewModel.updateTextVisibility(selectedTextTarget) { it.copy(mode = mode) }
                        }
                    )
                    if (vis.mode == TextVisibilityMode.CUSTOM) {
                        Spacer(modifier = Modifier.height(10.dp))
                        when (selectedTextTarget) {
                            IslandTextTarget.MUSIC -> {
                                ToggleItem(Icons.Rounded.TextFields, "Show Song Title", "Tampilkan judul lagu pada Music Island", vis.showSongTitle, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showSongTitle = v) } }, AccentBlue)
                                ToggleItem(Icons.Rounded.TextFields, "Show Artist Name", "Tampilkan nama artis", vis.showArtistName, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showArtistName = v) } }, AccentBlue)
                                ToggleItem(Icons.Rounded.TextFields, "Show Music Duration", "Tampilkan total durasi lagu", vis.showMusicDuration, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showMusicDuration = v) } }, AccentCyan)
                                ToggleItem(Icons.Rounded.TextFields, "Show Progress Text", "Tampilkan waktu berjalan lagu", vis.showProgressText, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showProgressText = v) } }, AccentCyan)
                                ToggleItem(Icons.Rounded.TextFields, "Show Metadata", "Tampilkan metadata tambahan jika tersedia", vis.showMetadata, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showMetadata = v) } }, AccentGreen)
                            }
                            IslandTextTarget.TIMER, IslandTextTarget.STOPWATCH, IslandTextTarget.ALARM -> {
                                ToggleItem(Icons.Rounded.TextFields, "Show Activity Title", "Tampilkan judul Timer/Stopwatch/Alarm", vis.showActivityTitle, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showActivityTitle = v) } }, AccentAmber)
                                ToggleItem(Icons.Rounded.TextFields, "Show Remaining Time", "Tampilkan waktu berjalan atau tersisa", vis.showRemainingTime, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showRemainingTime = v) } }, AccentBlue)
                                ToggleItem(Icons.Rounded.TextFields, "Show Status Text", "Tampilkan informasi aplikasi dan status", vis.showStatusText, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showStatusText = v) } }, AccentCyan)
                            }
                            IslandTextTarget.ALWAYS_ON_IDLE -> {
                                Text(
                                    text = "Always-On Idle selalu tampil sebagai kapsul hitam polos (#000000) tanpa teks maupun ikon",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                            else -> {
                                ToggleItem(Icons.Rounded.TextFields, "Show Primary Text", "Tampilkan teks atau angka utama pada Island", vis.showPrimaryText, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showPrimaryText = v) } }, AccentBlue)
                                ToggleItem(Icons.Rounded.TextFields, "Show Secondary Text", "Tampilkan informasi tambahan atau subtitel", vis.showSecondaryText, { v -> viewModel.updateTextVisibility(selectedTextTarget) { it.copy(showSecondaryText = v) } }, AccentCyan)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            viewModel.resetTextVisibility(selectedTextTarget)
                            onFeedback("Text Visibility ${selectedTextTarget.label} dikembalikan ke Default")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Reset Text Visibility (${selectedTextTarget.label})")
                    }
                }
            }

            AppearanceTab.LANDSCAPE -> {
                SurfaceCard {
                    SectionHeader(title = "Landscape Appearance", subtitle = "Atur perilaku dan posisi Island saat layar mendatar")
                    Spacer(modifier = Modifier.height(8.dp))
                    ChoiceChipRow(
                        options = listOf(
                            LandscapeBehavior.SIDE to "Sisi Layar",
                            LandscapeBehavior.CAMERA to "Di Kamera",
                            LandscapeBehavior.HIDE to "Sembunyikan"
                        ),
                        selected = settings.landscapeBehavior,
                        onSelected = { b -> viewModel.updateSettings { it.copy(landscapeBehavior = b) } }
                    )
                    if (settings.landscapeBehavior == LandscapeBehavior.SIDE) {
                        Spacer(modifier = Modifier.height(8.dp))
                        ChoiceChipRow(
                            options = listOf(LandscapeSide.LEFT to "Kiri Atas", LandscapeSide.RIGHT to "Kanan Atas"),
                            selected = settings.landscapeSide,
                            onSelected = { s -> viewModel.updateSettings { it.copy(landscapeSide = s) } }
                        )
                        SliderItem("Jarak Samping Landscape", "${settings.landscapeHorizontalOffsetDp.roundToInt()} dp", settings.landscapeHorizontalOffsetDp, 4f..80f) { v ->
                            viewModel.updateSettings { it.copy(landscapeHorizontalOffsetDp = v) }
                        }
                        SliderItem("Jarak Atas Landscape", "${settings.landscapeVerticalOffsetDp.roundToInt()} dp", settings.landscapeVerticalOffsetDp, 4f..64f) { v ->
                            viewModel.updateSettings { it.copy(landscapeVerticalOffsetDp = v) }
                        }
                    }
                }
            }

            AppearanceTab.ANIMATION -> {
                SurfaceCard {
                    SectionHeader(title = "Animation Engine", subtitle = "Spring expansion, collapse & transisi antar-aktivitas yang halus")
                    Spacer(modifier = Modifier.height(8.dp))
                    ToggleItem(
                        icon = Icons.Rounded.Animation,
                        title = "Animation Enabled",
                        subtitle = "Aktifkan animasi pegas saat mengembang, mengecil, dan berpindah aktivitas",
                        checked = settings.animationEnabled,
                        iconTint = AccentBlue,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(animationEnabled = v) } }
                    )
                    ToggleItem(
                        icon = Icons.Rounded.Eco,
                        title = "Reduced Motion",
                        subtitle = "Kurangi gerak, blur, dan efek glow untuk hemat daya dan kenyamanan mata",
                        checked = settings.reduceEffects,
                        iconTint = AccentGreen,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(reduceEffects = v) } }
                    )
                    SliderItem("Animation Speed", String.format(Locale.US, "%.1fx", settings.animationSpeed), settings.animationSpeed, 0.5f..1.8f) { v ->
                        viewModel.updateSettings { it.copy(animationSpeed = v) }
                    }
                    SliderItem("Animation Intensity", "${(settings.animationIntensity * 100).roundToInt()}%", settings.animationIntensity, 0.4f..1.5f) { v ->
                        viewModel.updateSettings { it.copy(animationIntensity = v) }
                    }
                    SliderItem("Durasi Expanded Mode", "${settings.expandDurationSeconds} detik", settings.expandDurationSeconds.toFloat(), 4f..25f) { v ->
                        viewModel.updateSettings { it.copy(expandDurationSeconds = v.roundToInt()) }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    ChoiceChipRow(
                        options = listOf(
                            ExpandStyle.SPRING to "Spring",
                            ExpandStyle.LIQUID_BLUR to "Liquid",
                            ExpandStyle.SMOOTH to "Smooth",
                            ExpandStyle.NONE to "Mati"
                        ),
                        selected = settings.expandStyle,
                        onSelected = { e -> viewModel.updateSettings { it.copy(expandStyle = e) } }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ChoiceChipRow(
                        options = listOf(
                            Elasticity.NONE to "Tanpa",
                            Elasticity.LIGHT to "Ringan",
                            Elasticity.MEDIUM to "Sedang",
                            Elasticity.STRONG to "Kuat"
                        ),
                        selected = settings.elasticity,
                        onSelected = { el -> viewModel.updateSettings { it.copy(elasticity = el) } }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ToggleItem(
                        icon = Icons.Rounded.Vibration,
                        title = "Efek Getar & Lonceng Berayun",
                        subtitle = "Animasi getar mode dering dan ayunan ikon saat timer/alarm selesai",
                        checked = settings.shakeAndBellEffects,
                        iconTint = AccentAmber,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(shakeAndBellEffects = v) } }
                    )
                }

                SurfaceCard {
                    SectionHeader(title = "Warna, Material & Tipografi")
                    Spacer(modifier = Modifier.height(8.dp))
                    SliderItem("Radius Kartu Diperluas", "${settings.cardRadiusDp.roundToInt()} dp", settings.cardRadiusDp, 18f..38f) { v ->
                        viewModel.updateSettings { it.copy(cardRadiusDp = v) }
                    }
                    SliderItem("Opasitas Kapsul", "${(settings.capsuleOpacity * 100).roundToInt()}%", settings.capsuleOpacity, 0.55f..1.0f) { v ->
                        viewModel.updateSettings { it.copy(capsuleOpacity = v) }
                    }
                    ColorPaletteRow("Warna Kapsul", capsulePresets, settings.capsuleColorArgb) { c ->
                        viewModel.updateSettings { it.copy(capsuleColorArgb = c) }
                    }
                    ColorPaletteRow("Warna Aksen", accentPresets, settings.accentColorArgb) { c ->
                        viewModel.updateSettings { it.copy(accentColorArgb = c) }
                    }
                    ColorPaletteRow("Warna Teks", textPresets, settings.textColorArgb) { c ->
                        viewModel.updateSettings { it.copy(textColorArgb = c) }
                    }
                    ToggleItem(Icons.Rounded.AutoFixHigh, "Material Kaca (Glass)", "Kilau kaca halus pada kapsul aktif", settings.glassMaterialEnabled, { v -> viewModel.updateSettings { it.copy(glassMaterialEnabled = v) } }, AccentCyan)
                    ToggleItem(Icons.Rounded.BlurOn, "Blur Transisi (Android 12+)", "Efek blur halus saat konten berubah", settings.blurOnChangeEnabled, { v -> viewModel.updateSettings { it.copy(blurOnChangeEnabled = v) } }, AccentBlue)
                    ToggleItem(Icons.Rounded.Layers, "Bayangan Kapsul", "Bayangan halus di bawah kapsul aktif", settings.shadowEnabled, { v -> viewModel.updateSettings { it.copy(shadowEnabled = v) } }, MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    ChoiceChipRow(
                        options = listOf(BorderMode.NONE to "Border Mati", BorderMode.UNIFORM to "Seragam", BorderMode.PER_EDGE to "Per Sisi"),
                        selected = settings.borderMode,
                        onSelected = { m -> viewModel.updateSettings { it.copy(borderMode = m) } }
                    )
                    if (settings.borderMode != BorderMode.NONE) {
                        SliderItem("Ketebalan Border", String.format(Locale.US, "%.1f dp", settings.borderWidthDp), settings.borderWidthDp, 0.4f..2.6f) { v ->
                            viewModel.updateSettings { it.copy(borderWidthDp = v, borderTopDp = v, borderBottomDp = v, borderLeftDp = v, borderRightDp = v) }
                        }
                        SliderItem("Opasitas Border", "${(settings.borderOpacity * 100).roundToInt()}%", settings.borderOpacity, 0.05f..0.8f) { v ->
                            viewModel.updateSettings { it.copy(borderOpacity = v) }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ChoiceChipRow(
                        options = listOf(
                            IslandFontStyle.SYSTEM to "Sistem",
                            IslandFontStyle.SANS_CLEAN to "Sans",
                            IslandFontStyle.ROUNDED to "Bulat",
                            IslandFontStyle.MONO to "Mono"
                        ),
                        selected = settings.fontStyle,
                        onSelected = { f -> viewModel.updateSettings { it.copy(fontStyle = f) } }
                    )
                    SliderItem("Skala Teks", "${(settings.textScale * 100).roundToInt()}%", settings.textScale, 0.85f..1.25f) { v ->
                        viewModel.updateSettings { it.copy(textScale = v) }
                    }
                    SliderItem("Skala Ikon", "${(settings.iconScale * 100).roundToInt()}%", settings.iconScale, 0.85f..1.25f) { v ->
                        viewModel.updateSettings { it.copy(iconScale = v) }
                    }
                }

                Button(
                    onClick = {
                        viewModel.resetAppearanceDefaults()
                        onFeedback("Pengaturan Tampilan, Bubble & Text Visibility dikembalikan ke default")
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(Icons.Rounded.RestartAlt, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Tampilan (Always-On Aman)", fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

private fun buildAppearancePreview(
    tab: AppearanceTab,
    bubble: BubbleCategory,
    textTarget: IslandTextTarget,
    expanded: Boolean,
    orientation: IslandOrientation
): IslandState {
    val mode = if (expanded) IslandDisplayMode.EXPANDED else IslandDisplayMode.COMPACT
    val musicSample = IslandActivity.Music(
        albumArt = null,
        dominantColorArgb = 0xFF24C866.toInt(),
        title = "Midnight Drive",
        artist = "Dynamic Audio",
        album = null,
        lyricsText = null,
        isPlaying = true,
        currentPositionMs = 54_000L,
        durationMs = 210_000L,
        packageName = "android.media",
        mediaKey = "prev_music"
    )
    val timerSample = IslandActivity.Timer("prev_t", "android.clock", "Jam", "Timer", false, 155_000L, 300_000L, "02:35", false)
    val stopwatchSample = IslandActivity.Timer("prev_sw", "android.clock", "Jam", "Stopwatch", true, 48_000L, null, "00:48", false)
    val alarmSample = IslandActivity.Alarm("prev_a", "android.clock", "Jam", "Alarm Pagi", "06:00", null, false, null, null, null)
    val batterySample = IslandActivity.Battery(86, true, ChargingSource.AC, false, false, 2100, 18.0f)
    val btSample = IslandActivity.Bluetooth(true, true, "TWS Pro", true, 85)
    val hotspotSample = IslandActivity.Hotspot(true, "Hotspot Aktif", "Berbagi koneksi aktif")
    val flashSample = IslandActivity.Flashlight(true, 1, 1)
    val wifiSample = IslandActivity.SystemEvent(SystemEventKind.WIFI_ON, "Wi-Fi Tersambung", "Home 5GHz")

    val threePillState = IslandState(
        primaryActivity = hotspotSample,
        secondaryActivity = btSample,
        rightPillActivity = btSample,
        leftPillActivity = flashSample,
        queuedActivityCount = 1,
        displayMode = IslandDisplayMode.COMPACT,
        orientation = orientation
    )

    return when (tab) {
        AppearanceTab.ALWAYS_ON -> IslandState(primaryActivity = IslandActivity.Idle, displayMode = IslandDisplayMode.COMPACT, orientation = orientation)
        AppearanceTab.MULTI_ACTIVITY -> threePillState
        AppearanceTab.LANDSCAPE, AppearanceTab.ANIMATION -> IslandState(primaryActivity = musicSample, displayMode = mode, orientation = orientation)
        AppearanceTab.BUBBLE -> when (bubble) {
            BubbleCategory.MUSIC -> IslandState(primaryActivity = musicSample, displayMode = mode, orientation = orientation)
            BubbleCategory.TIMER -> IslandState(primaryActivity = timerSample, displayMode = mode, orientation = orientation)
            BubbleCategory.ALARM -> IslandState(primaryActivity = alarmSample, displayMode = mode, orientation = orientation)
            BubbleCategory.COMPACT -> IslandState(primaryActivity = batterySample, displayMode = mode, orientation = orientation)
            BubbleCategory.EXPANDED -> IslandState(primaryActivity = musicSample, displayMode = IslandDisplayMode.EXPANDED, orientation = orientation)
            BubbleCategory.SECONDARY_PILL -> threePillState
        }
        AppearanceTab.TEXT_VISIBILITY -> when (textTarget) {
            IslandTextTarget.ALWAYS_ON_IDLE -> IslandState(primaryActivity = IslandActivity.Idle, displayMode = IslandDisplayMode.COMPACT, orientation = orientation)
            IslandTextTarget.MUSIC -> IslandState(primaryActivity = musicSample, displayMode = IslandDisplayMode.EXPANDED, orientation = orientation)
            IslandTextTarget.TIMER -> IslandState(primaryActivity = timerSample, displayMode = mode, orientation = orientation)
            IslandTextTarget.STOPWATCH -> IslandState(primaryActivity = stopwatchSample, displayMode = mode, orientation = orientation)
            IslandTextTarget.ALARM -> IslandState(primaryActivity = alarmSample, displayMode = mode, orientation = orientation)
            IslandTextTarget.BATTERY -> IslandState(primaryActivity = batterySample, displayMode = mode, orientation = orientation)
            IslandTextTarget.BLUETOOTH -> IslandState(primaryActivity = btSample, displayMode = mode, orientation = orientation)
            IslandTextTarget.WIFI -> IslandState(primaryActivity = wifiSample, displayMode = mode, orientation = orientation)
            IslandTextTarget.SECONDARY_BUBBLE, IslandTextTarget.MULTI_ACTIVITY_PILLS -> threePillState
        }
    }
}

@Composable
private fun ColorPaletteRow(
    label: String,
    colors: List<Long>,
    selectedArgb: Long,
    onSelect: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            colors.forEach { argb ->
                val isSelected = argb == selectedArgb
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(argb.toInt()))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) AccentBlue else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable { onSelect(argb) }
                )
            }
        }
    }
}