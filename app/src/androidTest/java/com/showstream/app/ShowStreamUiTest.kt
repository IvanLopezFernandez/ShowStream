package com.showstream.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.showstream.app.data.local.ShowEntity
import com.showstream.app.di.AppContainer
import com.showstream.app.ui.TestTags
import com.showstream.app.ui.navigation.AppNavHost
import com.showstream.app.ui.theme.ShowStreamTheme
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShowStreamUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<ShowStreamApplication>()
        container = app.container
        runBlocking {
            container.authRepository.logout()
            container.showRepository.clearAll()
        }
    }

    private fun waitForTag(tag: String, timeoutMs: Long) {
        composeRule.waitUntil(timeoutMs) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    // Comprueba que el login real navega a la lista de series
    @Test
    fun loginWithValidCredentials_navigatesToShowList() {
        composeRule.setContent { ShowStreamTheme { AppNavHost() } }

        waitForTag(TestTags.LOGIN_SCREEN, timeoutMs = 5_000)

        composeRule.onNodeWithTag(TestTags.EMAIL_FIELD).performTextInput("admin@lasalle.es")
        composeRule.onNodeWithTag(TestTags.PASSWORD_FIELD).performTextInput("admin1234")
        composeRule.onNodeWithTag(TestTags.LOGIN_BUTTON).performClick()

        waitForTag(TestTags.SHOW_LIST_SCREEN, timeoutMs = 15_000)
        composeRule.onNodeWithTag(TestTags.SHOW_LIST_SCREEN).assertIsDisplayed()
    }

    // Sembramos sesión y una serie en Room para probar la navegación al detalle sin depender de red
    @Test
    fun clickOnShow_navigatesToDetail() {
        runBlocking {
            container.sessionManager.saveSession("admin@lasalle.es", "test-token")
            container.database.showDao().insertAll(listOf(fakeShow))
        }

        composeRule.setContent { ShowStreamTheme { AppNavHost() } }

        waitForTag(TestTags.SHOW_ITEM, timeoutMs = 10_000)
        composeRule.onAllNodesWithTag(TestTags.SHOW_ITEM).onFirst().performClick()

        waitForTag(TestTags.SHOW_DETAIL_SCREEN, timeoutMs = 5_000)
        composeRule.onNodeWithTag(TestTags.SHOW_DETAIL_SCREEN).assertIsDisplayed()
    }

    private val fakeShow = ShowEntity(
        id = 1,
        name = "Under the Dome",
        imageMedium = null,
        imageOriginal = null,
        genres = "Drama, Science-Fiction, Thriller",
        premiered = "2013-06-24",
        status = "Ended",
        language = "English",
        rating = 6.5,
        network = "CBS",
        runtime = 60,
        summary = "Under the Dome is the story of a small town sealed off by a dome.",
        officialSite = "http://www.cbs.com/shows/under-the-dome/"
    )
}
