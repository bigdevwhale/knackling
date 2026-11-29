package app.knackling.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import app.knackling.MainActivity
import app.knackling.container
import app.knackling.domain.Book
import app.knackling.domain.Lang
import app.knackling.domain.tr
import app.knackling.ui.art.Art
import app.knackling.ui.art.frameOf
import app.knackling.ui.theme.Dark
import app.knackling.ui.theme.Light
import app.knackling.ui.theme.Pal
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The widget follows every change: a burst of saves redraws it once. */
object Widgets {
    private var pending: Job? = null
    /** Bumped on every change: a running widget session reloads its data from it (it doesn't run provideGlance again). */
    val tick = kotlinx.coroutines.flow.MutableStateFlow(0)

    fun refresh(ctx: Context) {
        val c = ctx.container
        pending?.cancel()
        pending = c.scope.launch { delay(300); tick.value++; runCatching { WeekWidget().updateAll(c.app) } }
    }
}

/**
 * The week's hobbies on the home screen (#11): each apprentice with the minutes this week against its goal, and
 * ▶ to start a session right there (■ to stop the one running); a tap on a line opens the app.
 */
class WeekWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val c = context.container
        Lang.ru = context.resources.configuration.locales[0].language == "ru"
        suspend fun load(): Pair<Pal, List<Row>> {
            val b = c.book()
            val p = when (b.s.theme) { "dark" -> Dark; "light" -> Light; else -> if (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES) Dark else Light }
            // every hobby, in a list that scrolls when the widget is small (#11: four goals, two lines in sight)
            val rows = b.active.sortedBy { it.order }.map { h ->
                val pic = (Art.pet(context, h.species, frameOf(b.stage(h).coerceAtLeast(0))) ?: Art.item(context, h.icon.ifBlank { "gear" }))?.asAndroidBitmap()
                Row(h.id, h.label, b.weekMin(h), h.goal, pic, b.s.live?.hobbyId == h.id, b.s.live?.let { it.hobbyId == h.id && it.paused } == true)
            }
            return p to rows
        }
        val first = load()
        provideContent {
            // the data again on every change (a session stays alive: ▶ pressed here didn't show until the app opened)
            val tick by Widgets.tick.collectAsState()
            var data by remember { mutableStateOf(first) }
            LaunchedEffect(tick) { data = load() }
            Week(data.first, data.second)
        }
    }

    private class Row(val id: Long, val title: String, val min: Int, val goal: Int, val pic: Bitmap?, val live: Boolean, val paused: Boolean)

    @Composable
    private fun Week(p: Pal, rows: List<Row>) {
        fun col(c: androidx.compose.ui.graphics.Color) = ColorProvider(c)
        Column(GlanceModifier.fillMaxSize().appWidgetBackground().background(col(p.bg)).cornerRadius(20.dp).padding(12.dp)) {
            Row(GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>()), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Хобби недели", "This week's hobbies"), style = TextStyle(color = col(p.ink), fontSize = 15.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.defaultWeight())
                val met = rows.count { it.goal > 0 && it.min >= it.goal }
                if (rows.any { it.goal > 0 }) Text(tr("цели: $met из ${rows.count { it.goal > 0 }}", "goals: $met of ${rows.count { it.goal > 0 }}"), style = TextStyle(color = col(p.mute), fontSize = 12.sp))
            }
            if (rows.isEmpty()) Text(tr("Пока ни одного хобби – добавьте в приложении.", "No hobbies yet – add one in the app."), style = TextStyle(color = col(p.mute), fontSize = 13.sp),
                modifier = GlanceModifier.padding(top = 8.dp).clickable(actionStartActivity<MainActivity>()))
            LazyColumn(GlanceModifier.fillMaxWidth().defaultWeight().padding(top = 2.dp)) { items(rows.size) { i -> val r = rows[i]
              Column {
                Spacer(GlanceModifier.height(6.dp))
                // the line opens the app and ▶ starts the clock: side by side, not nested – a clickable line swallowed the button's tap
                Row(GlanceModifier.fillMaxWidth().background(col(p.card)).cornerRadius(14.dp).padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                  Row(GlanceModifier.defaultWeight().clickable(actionStartActivity<MainActivity>()), verticalAlignment = Alignment.CenterVertically) {
                    if (r.pic != null) Image(ImageProvider(r.pic), r.title, GlanceModifier.size(34.dp)) else Spacer(GlanceModifier.size(34.dp))
                    Column(GlanceModifier.defaultWeight().padding(horizontal = 8.dp)) {
                        Text(r.title, style = TextStyle(color = col(p.ink), fontSize = 13.sp, fontWeight = FontWeight.Medium), maxLines = 1)
                        Text(if (r.paused) tr("занятие на паузе", "session paused") else if (r.live) tr("идёт занятие", "in a session") else if (r.goal > 0) tr("${r.min} из ${r.goal} мин", "${r.min} of ${r.goal} min") else tr("${r.min} мин за неделю", "${r.min} min this week"),
                            style = TextStyle(color = col(if (r.live) p.acc else p.mute), fontSize = 11.sp), maxLines = 1)
                        if (r.goal > 0) Bar(r.min.toFloat() / r.goal, col(p.track), col(if (r.min >= r.goal) p.ok else p.acc))
                    }
                  }
                    Box(GlanceModifier.size(34.dp).background(col(if (r.live) p.accSoft else p.card2)).cornerRadius(17.dp)
                        .clickable(actionRunCallback<Toggle>(actionParametersOf(Toggle.HOBBY to r.id))), contentAlignment = Alignment.Center) {
                        Text(if (r.live) "■" else "▶", style = TextStyle(color = col(if (r.live) p.acc else p.ok), fontSize = 15.sp, fontWeight = FontWeight.Bold))
                    }
                }
              }
            } }
        }
    }

    @Composable
    private fun Bar(f: Float, track: ColorProvider, fill: ColorProvider) {
        // a strip of ten cells: Glance has no fractional widths
        val n = (f.coerceIn(0f, 1f) * 10).toInt()
        Row(GlanceModifier.padding(top = 3.dp)) {
            repeat(10) { i -> Box(GlanceModifier.width(9.dp).height(4.dp).background(if (i < n) fill else track)) {}; if (i < 9) Spacer(GlanceModifier.width(2.dp)) }
        }
    }
}

/** ▶ starts the clock on a hobby from the home screen, ■ stops it (the session is written down in the app, as always). */
class Toggle : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[HOBBY] ?: return
        val c = context.container
        val live = c.settings.now().live
        if (live?.hobbyId == id) {
            // stopping hands over to the app, where the session is written down with its minutes
            context.startActivity(android.content.Intent(context, MainActivity::class.java).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP))
        } else c.startLive(id)
        Widgets.tick.value++
    }
    companion object { val HOBBY = ActionParameters.Key<Long>("hobby") }
}

class WeekWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeekWidget()
}
