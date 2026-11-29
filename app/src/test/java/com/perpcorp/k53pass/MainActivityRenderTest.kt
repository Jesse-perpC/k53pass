package com.perpcorp.k53pass

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityRenderTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_launchesDirectlyIntoOfflineHomeAndSupportsPracticeAndOptionalSignIn() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Official K53 Mock Exam").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Official K53 Mock Exam").assertIsDisplayed()
        composeRule.onNodeWithText("Offline Ready").assertIsDisplayed()

        // Navigate to Flashcards tab offline and mark a sign mastered
        composeRule.onNodeWithTag("nav_signs").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Interactive Flashcards").assertIsDisplayed()
        composeRule.onNodeWithTag("flashcard_got_it_button").performClick()
        composeRule.waitForIdle()

        // Navigate to Progress tab and verify optional Google backup card is shown
        composeRule.onNodeWithTag("nav_progress").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Your K53 Progress").assertIsDisplayed()
        composeRule.onNodeWithTag("progress_lazy_column")
            .performScrollToNode(hasTestTag("google_sign_in_button"))
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()

        // Go back to Home, scroll to Quick Topic Quiz, answer a question, and see next button
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasTestTag("quick_quiz_rules"))
        composeRule.onNodeWithTag("quick_quiz_rules").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("answer_option_0").assertIsDisplayed()
        composeRule.onNodeWithTag("answer_option_0").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("next_question_button").assertIsDisplayed()
    }
}
