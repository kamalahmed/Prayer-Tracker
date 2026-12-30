package com.kamalahmed.prayerapp.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import com.kamalahmed.prayerapp.R
import com.kamalahmed.prayerapp.core.i18n.L
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.yield

/**
 * In-app live preview of a Glance widget.
 *
 * Glance compositions are serialized: running several at once from Widget Studio cancelled each other,
 * and catching [CancellationException] left the preview empty. The result is drawn to a bitmap so the
 * preview does not depend on hosting RemoteViews inside [androidx.compose.ui.viewinterop.AndroidView].
 */
object WidgetPreviewRenderer {
    private val mutex = Mutex()

    @OptIn(ExperimentalGlanceRemoteViewsApi::class)
    suspend fun bitmap(context: Context, kind: WidgetKind, style: WidgetStyle, data: WidgetData, size: DpSize): Bitmap {
        val previewData = if (kind == WidgetKind.TASBIH && data.counterItems.isEmpty()) data.copy(
            counterItems = com.kamalahmed.prayerapp.nafl.NaflDefaults.items,
            counterLogs = listOf(
                com.kamalahmed.prayerapp.nafl.NaflLog(
                    data.now.withZoneSameInstant(java.time.ZoneId.systemDefault()).toLocalDate().toString(),
                    style.counterId,
                    33,
                ),
            ),
        ) else data
        return mutex.withLock {
            yield()
            val rv = GlanceRemoteViews().compose(context, size) {
                WidgetContent(kind, style, previewData, interactive = false)
            }.remoteViews
            val density = context.resources.displayMetrics.density
            val w = (size.width.value * density).toInt().coerceAtLeast(1)
            val h = (size.height.value * density).toInt().coerceAtLeast(1)
            val host = FrameLayout(context)
            val content = rv.apply(context, host)
            host.addView(content, FrameLayout.LayoutParams(w, h))
            host.measure(
                View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY),
            )
            host.layout(0, 0, w, h)
            Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { host.draw(Canvas(it)) }
        }
    }
}

@Composable
fun WidgetPreview(kind: WidgetKind, style: WidgetStyle, data: WidgetData, modifier: Modifier = Modifier, sizeOverride: DpSize? = null) {
    val ctx = LocalContext.current
    val size = sizeOverride ?: previewSize(kind)
    var bitmap by remember(kind, style, data, size) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(kind, style, data, size) {
        try {
            bitmap = WidgetPreviewRenderer.bitmap(ctx.applicationContext, kind, style, data, size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            android.util.Log.e("WidgetPreview", "compose failed for $kind", e)
            bitmap = null
        }
    }
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = L.s(R.string.widget_config_widget_preview),
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size.width, size.height),
        )
    } else {
        androidx.compose.foundation.layout.Box(
            modifier.size(size.width, size.height).semantics { contentDescription = L.s(R.string.widget_config_widget_preview) },
        )
    }
}
