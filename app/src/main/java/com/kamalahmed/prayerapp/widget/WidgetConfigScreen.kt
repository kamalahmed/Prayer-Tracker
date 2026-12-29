package com.kamalahmed.prayerapp.widget

import com.kamalahmed.prayerapp.core.i18n.L
import com.kamalahmed.prayerapp.R

import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import com.kamalahmed.prayerapp.ui.common.CardGroup
import com.kamalahmed.prayerapp.ui.common.RowDivider
import com.kamalahmed.prayerapp.ui.common.SectionHeader
import com.kamalahmed.prayerapp.ui.common.SliderRow
import com.kamalahmed.prayerapp.ui.common.SwitchRow
import kotlin.math.roundToInt

fun previewSize(kind: WidgetKind): DpSize = when (kind) {
    WidgetKind.NEXT_SMALL -> DpSize(170.dp, 170.dp)
    WidgetKind.ALL_WIDE -> DpSize(320.dp, 140.dp)
    WidgetKind.NEXT_STREAK -> DpSize(290.dp, 165.dp)
    WidgetKind.TRACKER -> DpSize(320.dp, 140.dp)
    WidgetKind.LARGE -> DpSize(320.dp, 330.dp)
    WidgetKind.TASBIH -> DpSize(170.dp, 170.dp)
    WidgetKind.IQAMAH_TABLE -> DpSize(320.dp, 300.dp)
    WidgetKind.MINIMAL -> DpSize(300.dp, 64.dp)
}

/** Renders the real Glance widget composition to RemoteViews and shows it — a true live preview. */
@OptIn(ExperimentalGlanceRemoteViewsApi::class)
@Composable
fun WidgetPreview(kind: WidgetKind, style: WidgetStyle, data: WidgetData, modifier: Modifier = Modifier, sizeOverride: DpSize? = null) {
    val ctx = LocalContext.current
    val size = sizeOverride ?: previewSize(kind)
    var rv by remember { mutableStateOf<RemoteViews?>(null) }
    LaunchedEffect(kind, style, data, size) {
        rv = runCatching {
            val previewData = if (kind == WidgetKind.TASBIH && data.counterItems.isEmpty()) data.copy(
                counterItems = com.kamalahmed.prayerapp.nafl.NaflDefaults.items,
                counterLogs = listOf(com.kamalahmed.prayerapp.nafl.NaflLog(data.now.withZoneSameInstant(java.time.ZoneId.systemDefault()).toLocalDate().toString(), style.counterId, 33)),
            ) else data
            GlanceRemoteViews().compose(ctx, size) { WidgetContent(kind, style, previewData, interactive = false) }.remoteViews
        }.getOrNull()
    }
    AndroidView(
        factory = { FrameLayout(it) },
        update = { fl -> rv?.let { r -> fl.removeAllViews(); runCatching { fl.addView(r.apply(fl.context, fl)) } } },
        modifier = modifier.size(size.width, size.height).semantics { contentDescription = L.s(R.string.widget_config_widget_preview) },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WidgetConfigScreen(
    kind: WidgetKind,
    style: WidgetStyle,
    data: WidgetData,
    isNew: Boolean,
    onChange: (WidgetStyle) -> Unit,
    onSave: (WidgetStyle) -> Unit,
    onClose: () -> Unit,
) {
    var lightWallpaper by remember { mutableStateOf(false) }
    var previewW by remember(kind) { mutableStateOf(previewSize(kind).width.value) }
    var previewH by remember(kind) { mutableStateOf(previewSize(kind).height.value) }
    fun set(f: WidgetStyle.() -> WidgetStyle) = onChange(style.f().sanitized())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(kind.label) },
                navigationIcon = { IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = L.s(R.string.backup_cancel)) } },
                actions = { TextButton(onClick = { onChange(WidgetStyle.defaults(kind)) }) { Text(L.s(R.string.qada_reset_2)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(16.dp)) {
                Button(onClick = { onSave(style) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Text(if (isNew) L.s(R.string.widget_config_add_widget) else L.s(R.string.widget_config_save), style = MaterialTheme.typography.titleMedium)
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Live preview on a fake wallpaper so transparency is visible.
            val wall = if (lightWallpaper) listOf(Color(0xFFE9D8B8), Color(0xFF9CC5E8)) else listOf(Color(0xFF1B3B2F), Color(0xFF3A2A4F))
            Box(
                Modifier.fillMaxWidth().height(previewH.dp + 32.dp)
                    .background(Brush.linearGradient(wall)).clickable { lightWallpaper = !lightWallpaper },
                contentAlignment = Alignment.Center,
            ) {
                WidgetPreview(kind, style, data, sizeOverride = DpSize(previewW.dp, previewH.dp))
                Text(
                    L.s(R.string.widget_config_tap_to_switch_wallpaper), color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp),
                )
            }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
                if (kind == WidgetKind.TASBIH) {
                    SectionHeader(L.s(R.string.nafl_counter_item))
                    CardGroup {
                        FlowRow(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            data.counterItems.filter { it.isCounter && it.enabled }.forEach { item ->
                                FilterChip(selected = style.counterId == item.id, onClick = { set { copy(counterId = item.id) } }, label = { Text(item.displayName) })
                            }
                        }
                        Text(L.s(R.string.widget_config_add_custom_counters_in_streaks), Modifier.padding(12.dp))
                    }
                } else if (kind != WidgetKind.IQAMAH_TABLE) {
                    SectionHeader(L.s(R.string.widget_config_times_to_show))
                    CardGroup {
                        FlowRow(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            WidgetTimeMode.entries.forEach { mode ->
                                FilterChip(selected = style.timeMode == mode, onClick = { set { copy(timeMode = mode) } }, label = { Text(mode.label) })
                            }
                        }
                    }
                }
                SectionHeader(L.s(R.string.widget_config_theme))
                CardGroup {
                    FlowRow(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetTheme.entries.forEach { t ->
                            FilterChip(selected = style.theme == t, onClick = {
                                set { copy(theme = t, opacity = if (t == WidgetTheme.MINIMAL) 0 else if (opacity == 0) 80 else opacity) }
                            }, label = { Text(t.label) })
                        }
                    }
                    RowDivider()
                    Text(L.s(R.string.widget_config_accent), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp, top = 12.dp))
                    FlowRow(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AccentPalette.forEach { c ->
                            val selected = style.accent == c.argb
                            Box(
                                Modifier.size(36.dp).clip(CircleShape).background(Color(c.argb))
                                    .border(if (selected) 3.dp else 0.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                    .clickable { set { copy(accent = c.argb) } }
                                    .semantics { contentDescription = L.s(if (selected) R.string.widget_accent_selected else R.string.widget_accent_desc, c.name) },
                            )
                        }
                    }
                    RowDivider()
                    SliderRow(L.s(R.string.widget_config_opacity), style.opacity.toFloat(), 0f..100f, L.digits("${style.opacity}%")) { set { copy(opacity = it.roundToInt()) } }
                }

                SectionHeader(L.s(R.string.widget_config_coverage_size))
                CardGroup {
                    SwitchRow(L.s(R.string.widget_config_fill_the_entire_cell), style.fillPanel, subtitle = L.s(R.string.widget_config_off_wrap_content_the_launcher)) { v -> set { copy(fillPanel = v) } }
                    SliderRow(L.s(R.string.widget_config_overall_content_scale), style.contentScale, 0.6f..1.5f, pct(style.contentScale)) { set { copy(contentScale = step(it)) } }
                    SliderRow(L.s(R.string.widget_config_outer_margin), style.outerMargin.toFloat(), 0f..24f, L.s(R.string.widget_config_dp, L.arg(style.outerMargin))) { set { copy(outerMargin = it.roundToInt()) } }
                    Text(L.s(R.string.widget_config_use_the_launcher_s_handles), Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                    SliderRow(L.s(R.string.widget_config_preview_width), previewW, 120f..360f, L.s(R.string.widget_config_dp, L.arg(previewW.roundToInt()))) { previewW = it.roundToInt().toFloat() }
                    SliderRow(L.s(R.string.widget_config_preview_height), previewH, 60f..360f, L.s(R.string.widget_config_dp, L.arg(previewH.roundToInt()))) { previewH = it.roundToInt().toFloat() }
                    if (kind == WidgetKind.TASBIH) Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !WidgetLayout.wideCounter(previewW, previewH), onClick = { previewW = 170f; previewH = 170f }, label = { Text(L.s(R.string.widget_config_square)) })
                        FilterChip(selected = WidgetLayout.wideCounter(previewW, previewH), onClick = { previewW = 320f; previewH = 80f }, label = { Text(L.s(R.string.widget_config_wide)) })
                    }
                }
                if (kind == WidgetKind.TRACKER || kind == WidgetKind.NEXT_STREAK) {
                    SectionHeader(L.s(R.string.widget_config_prayer_times_around_ticks))
                    CardGroup {
                        FlowRow(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TickTimes.entries.forEach { pos -> FilterChip(selected = style.tickTimes == pos, onClick = { set { copy(tickTimes = pos) } }, label = { Text(pos.label) }) }
                        }
                    }
                }
                SectionHeader(L.s(R.string.widget_config_layout))
                CardGroup {
                    SliderRow(L.s(R.string.widget_config_corner_radius), style.corner.toFloat(), 0f..40f, L.s(R.string.widget_config_dp, L.arg(style.corner))) { set { copy(corner = it.roundToInt()) } }
                    SliderRow(L.s(R.string.widget_config_vertical_padding_top_bottom), style.padV.toFloat(), 0f..32f, L.s(R.string.widget_config_dp, L.arg(style.padV))) { set { copy(padV = it.roundToInt()) } }
                    SliderRow(L.s(R.string.widget_config_horizontal_padding_start_end), style.padH.toFloat(), 0f..32f, L.s(R.string.widget_config_dp, L.arg(style.padH))) { set { copy(padH = it.roundToInt()) } }
                    SliderRow(L.s(R.string.widget_config_spacing_between_items), style.spacing.toFloat(), 0f..24f, L.s(R.string.widget_config_dp, L.arg(style.spacing))) { set { copy(spacing = it.roundToInt()) } }
                    RowDivider()
                    Text(L.s(R.string.widget_config_position_in_cell), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp, top = 12.dp))
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetAlign.entries.forEach { a ->
                            FilterChip(selected = style.align == a, onClick = { set { copy(align = a) } }, label = { Text(a.label) })
                        }
                    }
                    SliderRow(L.s(R.string.widget_config_box_size), style.boxScale, 0.6f..1.5f, pct(style.boxScale)) { set { copy(boxScale = step(it)) } }
                }

                SectionHeader(L.s(R.string.widget_config_text_icons))
                CardGroup {
                    SliderRow(L.s(R.string.widget_config_text_size), style.textScale, 0.6f..1.8f, pct(style.textScale)) { set { copy(textScale = step(it)) } }
                    SliderRow(L.s(R.string.widget_config_icon_size), style.iconScale, 0.5f..1.8f, pct(style.iconScale)) { set { copy(iconScale = step(it)) } }
                    RowDivider()
                    Text(L.s(R.string.widget_config_font_weight), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp, top = 12.dp))
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WidgetWeight.entries.forEach { w ->
                            FilterChip(selected = style.weight == w, onClick = { set { copy(weight = w) } }, label = { Text(w.label) })
                        }
                    }
                }

                SectionHeader(L.s(R.string.widget_config_show))
                CardGroup {
                    SwitchRow(L.s(R.string.prayer_settings_hijri_date), style.showHijri) { v -> set { copy(showHijri = v) } }
                    RowDivider()
                    SwitchRow(L.s(R.string.widget_config_countdown), style.showCountdown) { v -> set { copy(showCountdown = v) } }
                    RowDivider()
                    SwitchRow(L.s(R.string.widget_config_icons), style.showIcons) { v -> set { copy(showIcons = v) } }
                    RowDivider()
                    SwitchRow(L.s(R.string.widget_config_am_pm), style.showAmPm, subtitle = L.s(R.string.widget_config_12_hour_clock_only)) { v -> set { copy(showAmPm = v) } }
                    if (kind == WidgetKind.ALL_WIDE || kind == WidgetKind.LARGE) {
                        RowDivider()
                        SwitchRow(L.s(R.string.prayer_sunrise), style.showSunrise) { v -> set { copy(showSunrise = v) } }
                        RowDivider()
                        SwitchRow(L.s(R.string.widget_config_islamic_midnight), style.showMidnight) { v -> set { copy(showMidnight = v) } }
                    }
                    if (kind == WidgetKind.ALL_WIDE || kind == WidgetKind.NEXT_STREAK || kind == WidgetKind.TRACKER) {
                        RowDivider()
                        SwitchRow(L.s(R.string.widget_config_always_show_full_layout), style.alwaysFull,
                            subtitle = L.s(R.string.widget_config_all_prayers_with_icons_and)) { v -> set { copy(alwaysFull = v) } }
                    }
                }

                SectionHeader(L.s(R.string.prayer_settings_format))
                CardGroup {
                    TriRow(L.s(R.string.prayer_settings_24_hour_clock), style.clock24) { set { copy(clock24 = it) } }
                    RowDivider()
                    TriRow(L.s(R.string.widget_config_abbreviated_names), style.abbreviations) { set { copy(abbreviations = it) } }
                }
            }
        }
    }
}

private fun pct(f: Float) = L.digits("${(f * 100).roundToInt()}%")
private fun step(f: Float) = (f * 20).roundToInt() / 20f

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TriRow(title: String, value: Tri, onChange: (Tri) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tri.entries.forEach { t ->
                FilterChip(selected = value == t, onClick = { onChange(t) }, label = { Text(t.label) }, shape = RoundedCornerShape(8.dp))
            }
        }
    }
}
