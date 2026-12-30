package com.kamalahmed.prayerapp.ui.common

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import com.kamalahmed.prayerapp.core.i18n.LabelFit

/**
 * A single-line centred label sized to the width it is given.
 * Shows [full] when it fits and [short] only when it does not. With [alwaysFull] the full label is kept
 * and its font is reduced just enough to fit.
 */
@Composable
fun FittedLabel(
    full: String,
    short: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    alwaysFull: Boolean = false,
    centered: Boolean = true,
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = if (centered) Alignment.Center else Alignment.CenterStart) {
        val available = constraints.maxWidth.toFloat()
        val (text, scale) = remember(full, short, style, available, density, alwaysFull) {
            val width = { s: String -> measurer.measure(s, style, maxLines = 1, softWrap = false).size.width.toFloat() }
            if (!constraints.hasBoundedWidth) full to 1f
            else if (alwaysFull) full to LabelFit.shrink(width(full), available)
            else LabelFit.pick(full, short, available, width) to 1f
        }
        val fitted = if (scale < 1f) style.copy(fontSize = style.fontSize * (scale * 0.97f)) else style
        Text(text, Modifier.fillMaxWidth(), style = fitted, color = color, textAlign = if (centered) TextAlign.Center else TextAlign.Start)
    }
}
