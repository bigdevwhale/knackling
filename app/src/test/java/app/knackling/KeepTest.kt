package app.knackling

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import app.knackling.data.Hobby
import app.knackling.data.Live
import app.knackling.domain.Book
import app.knackling.domain.Lang
import app.knackling.ui.Nav
import app.knackling.ui.Root
import app.knackling.ui.Screen
import app.knackling.ui.Start
import app.knackling.ui.theme.KnackTheme
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/** #20: the phone closes the app behind the camera, and the session being written down is still there. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "ru-w393dp-h873dp-xxhdpi")
class KeepTest {
    @get:Rule val rule = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val c get() = ApplicationProvider.getApplicationContext<KnacklingApp>().container

    /** Two hobbies, a clock that has run for 40 minutes, no introductions in the way. */
    private fun running(also: Boolean = false): List<Long> = runBlocking {
        Lang.ru = true
        val ids = listOf("embroidery" to "Крестик", "guitar" to "Струна").map { (s, n) -> c.saveHobby(Hobby(species = s, name = n, since = c.clock())) }
        c.settings.update { it.copy(onboarded = true, seen = setOf("i.album","i.hobby","i.home","i.journal","i.live","i.shop","i.stats"),
            live = Live(ids[0], System.currentTimeMillis() - 40 * 60_000L, also = if (also) listOf(ids[1]) else emptyList())) }
        ids
    }
    private fun live() = runBlocking { c.settings.now().live }
    private fun sessions() = runBlocking { c.dao.sessionList() }
    /** Waits for the store too: it is written from the main thread, which the test has to let go. */
    private fun until(ok: () -> Boolean) = rule.waitUntil(5000) { ShadowLooper.idleMainLooper(); ok() }
    private fun shown(text: String) = until { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    private fun tap(text: String) { shown(text); rule.onAllNodesWithText(text).onLast().performClick() }
    private fun save(text: String) { shown(text); rule.onNodeWithText(text).performScrollTo().performClick() }
    private fun open(): StateRestorationTester {
        Start.tab = 0; Start.open = "live"
        return StateRestorationTester(rule).apply { setContent { KnackTheme(false) { val s by c.settings.settings.collectAsState(null); s?.let { Root(it) } } } }
    }

    @Test fun theFormAndItsTimeSurviveTheAppBeingClosed() {
        running()
        val phone = open()
        tap("Готово"); shown("Записать занятие")
        rule.onAllNodes(hasSetTextAction()).onLast().performScrollTo().performTextInput("Лепесток готов")   // the note
        phone.emulateSavedInstanceStateRestore()
        shown("Записать занятие"); shown("Лепесток готов")
        assertNotNull(live())
        save("Сохранить")
        until { sessions().isNotEmpty() && live() == null }
        sessions().single().let { assertEquals(40, it.minutes); assertEquals("Лепесток готов", it.note) }
    }

    @Test fun backFromTheFormReturnsToTheStandingClock() {
        running(); open()
        tap("Готово"); shown("Записать занятие")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        shown("Дальше")
        val l = live()!!
        assertTrue(l.paused); assertEquals(40, l.ms() / 60_000)
        tap("Дальше")
        until { live()?.paused == false }
        assertEquals(0, live()!!.end)
    }

    @Test fun hobbiesDoneAlongsideWaitForTheirForms() {
        val (a, b) = running(also = true); open()
        tap("Готово"); save("Сохранить и дальше")
        until { sessions().size == 1 && live()?.hobbyId == b }
        assertEquals(a, sessions().single().hobbyId); assertEquals(emptyList<Long>(), live()!!.also)
        // the news of the first session (hatched, badges) lies over the second form until it is read
        until { rule.onAllNodesWithText("Ура!").fetchSemanticsNodes().isNotEmpty() }
        runBlocking { val bk = Book(c.dao.hobbyList(), c.dao.sessionList(), c.dao.projectList(), c.settings.now(), c.clock()); c.told(stage = a to bk.stage(bk.byId[a]!!), badges = bk.badges.map { it.id }.toSet()) }
        until { rule.onAllNodesWithText("Ура!").fetchSemanticsNodes().isEmpty() }
        save("Сохранить")
        until { sessions().size == 2 && live() == null }
        assertEquals(setOf(40), sessions().map { it.minutes }.toSet())
    }

    @Test fun everyPageIsKept() {
        val pages = listOf(Screen.HobbyInfo(3, 1), Screen.AddHobby, Screen.EditHobby(4), Screen.Live, Screen.Log(5, 40, 123, 6, true, listOf(7, 8), true), Screen.Log(5),
            Screen.ProjectInfo(9), Screen.ProjectEdit(0, 2), Screen.Species("guitar"), Screen.Shop, Screen.Settings)
        val nav = Nav().apply { tab = 2; stack.addAll(pages) }
        val back = Nav.Keep.restore(with(Nav.Keep) { SaverScope { true }.save(nav) }!!)!!
        assertEquals(2, back.tab); assertEquals(pages, back.stack.toList())
        assertNull(Screen.of("nonsense/1"))
    }

    @Test fun theClockKeepsTheMomentItWasStopped() {
        val l = Live(1, 1_000, also = listOf(2)).finished(61_000)
        assertEquals(60_000, l.ms(500_000)); assertEquals(l, l.finished(900_000)); assertEquals(l, Live.of(JSONObject(l.json().toString())))
        assertEquals(l.copy(hobbyId = 2, also = emptyList()), l.without(1)); assertNull(l.without(1)!!.without(2)); assertEquals(l, l.without(9))
    }
}
