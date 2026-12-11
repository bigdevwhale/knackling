package app.knackling.ui.session

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import app.knackling.data.Photos
import app.knackling.ui.components.Btn
import app.knackling.ui.components.Ghost
import app.knackling.ui.components.card
import app.knackling.ui.theme.C
import app.knackling.ui.theme.T
import app.knackling.domain.tr
import kotlin.math.abs

/**
 * Cutting a photo down to the work (#18): a frame over the picture, dragged by its corners or moved whole.
 * [onDone] gets the new file's name, or null when the photo stays as it was.
 */
@Composable
fun CropPhoto(name: String, onDone: (String?) -> Unit) {
    val ctx = LocalContext.current
    val img by produceState<Bitmap?>(null, name) { value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Photos.load(ctx, name, 1400) } }
    // the frame in fractions of the picture: left, top, right, bottom
    var box by remember(name) { mutableStateOf(listOf(.04f, .04f, .96f, .96f)) }
    androidx.compose.ui.window.Dialog({ onDone(null) }, androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(Modifier.padding(16.dp).fillMaxWidth().card(24.dp).padding(16.dp)) {
                Text(tr("Обрезать фото", "Crop the photo"), style = T.h2)
                Text(tr("Потяните за углы рамки или передвиньте её целиком.", "Drag the frame's corners or move it whole."), style = T.small, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
                val bm = img
                if (bm != null) BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val density = LocalDensity.current
                    val maxW = with(density) { maxWidth.toPx() }
                    val maxH = with(density) { 440.dp.toPx() }
                    val s = minOf(maxW / bm.width, maxH / bm.height)
                    val pw = bm.width * s; val ph = bm.height * s
                    Box(Modifier.size(with(density) { pw.toDp() }, with(density) { ph.toDp() })) {
                        Image(bm.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                        val grab = with(density) { 28.dp.toPx() }
                        Canvas(Modifier.fillMaxSize().pointerInput(name, pw, ph) {
                            var mode = -1 // 0..3 a corner (tl, tr, br, bl), 4 the whole frame
                            detectDragGestures(onDragStart = { p ->
                                val (l, t, r, b) = box.let { listOf(it[0] * pw, it[1] * ph, it[2] * pw, it[3] * ph) }
                                val corners = listOf(Offset(l, t), Offset(r, t), Offset(r, b), Offset(l, b))
                                val near = corners.indexOfFirst { abs(it.x - p.x) < grab && abs(it.y - p.y) < grab }
                                mode = if (near >= 0) near else if (p.x in l..r && p.y in t..b) 4 else -1
                            }, onDragEnd = { mode = -1 }) { change, d ->
                                change.consume()
                                val dx = d.x / pw; val dy = d.y / ph
                                var (l, t, r, b) = box
                                val min = .12f
                                when (mode) {
                                    0 -> { l = (l + dx).coerceIn(0f, r - min); t = (t + dy).coerceIn(0f, b - min) }
                                    1 -> { r = (r + dx).coerceIn(l + min, 1f); t = (t + dy).coerceIn(0f, b - min) }
                                    2 -> { r = (r + dx).coerceIn(l + min, 1f); b = (b + dy).coerceIn(t + min, 1f) }
                                    3 -> { l = (l + dx).coerceIn(0f, r - min); b = (b + dy).coerceIn(t + min, 1f) }
                                    4 -> {
                                        val mx = dx.coerceIn(-l, 1f - r); val my = dy.coerceIn(-t, 1f - b)
                                        l += mx; r += mx; t += my; b += my
                                    }
                                    else -> return@detectDragGestures
                                }
                                box = listOf(l, t, r, b)
                            }
                        }) {
                            val (l, t, r, b) = box.let { listOf(it[0] * size.width, it[1] * size.height, it[2] * size.width, it[3] * size.height) }
                            val dim = Color(0x99000000)
                            drawRect(dim, Offset.Zero, Size(size.width, t))
                            drawRect(dim, Offset(0f, b), Size(size.width, size.height - b))
                            drawRect(dim, Offset(0f, t), Size(l, b - t))
                            drawRect(dim, Offset(r, t), Size(size.width - r, b - t))
                            drawRect(Color.White, Offset(l, t), Size(r - l, b - t), style = Stroke(2.dp.toPx()))
                            val k = 18.dp.toPx(); val sw = 4.dp.toPx()
                            listOf(Offset(l, t) to Offset(1f, 1f), Offset(r, t) to Offset(-1f, 1f), Offset(r, b) to Offset(-1f, -1f), Offset(l, b) to Offset(1f, -1f)).forEach { (p, dir) ->
                                drawLine(Color.White, p, Offset(p.x + dir.x * k, p.y), sw)
                                drawLine(Color.White, p, Offset(p.x, p.y + dir.y * k), sw)
                            }
                        }
                    }
                } else Box(Modifier.fillMaxWidth().size(200.dp), contentAlignment = Alignment.Center) { Text("…", style = T.h2.copy(color = C.mute)) }
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Ghost(tr("Как есть", "Keep as is"), Modifier.weight(1f)) { onDone(null) }
                    Btn(tr("Обрезать", "Crop"), Modifier.weight(1f), enabled = img != null) {
                        val (l, t, r, b) = box
                        onDone(if (l <= .005f && t <= .005f && r >= .995f && b >= .995f) null else Photos.crop(ctx, name, l, t, r, b))
                    }
                }
            }
        }
    }
}
