package com.perpcorp.k53pass

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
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
    fun mainActivity_launchesDirectlyIntoOfflineHomeAndSupportsPracticeBookingAndOptionalSignIn() {
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Offline Ready").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Offline Ready").assertIsDisplayed()
        composeRule.onNodeWithTag("home_lazy_column")
            .performScrollToNode(hasText("Official K53 Mock Exam"))
        composeRule.onNodeWithText("Official K53 Mock Exam").assertIsDisplayed()

        // Navigate to Flashcards tab offline and mark a sign mastered
        composeRule.onNodeWithTag("nav_signs").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Interactive Flashcards").assertIsDisplayed()
        composeRule.onNodeWithTag("flashcard_got_it_button").performClick()
        composeRule.waitForIdle()

        // Navigate to Book tab offline, create a Kasi Driving School booking, and verify it persists in list
        composeRule.onNodeWithTag("nav_book").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Kasi Driving School").assertIsDisplayed()
        composeRule.onNodeWithTag("kasi_facebook_button").assertIsDisplayed()
        composeRule.onNodeWithTag("booking_lazy_column")
            .performScrollToNode(hasTestTag("booking_name_input"))
        composeRule.onNodeWithTag("booking_name_input").performTextInput("Lerato Ndlovu")
        composeRule.onNodeWithTag("booking_lazy_column")
            .performScrollToNode(hasTestTag("booking_phone_input"))
        composeRule.onNodeWithTag("booking_phone_input").performTextInput("0793010675")
        composeRule.onNodeWithTag("booking_lazy_column")
            .performScrollToNode(hasTestTag("booking_suburb_input"))
        composeRule.onNodeWithTag("booking_suburb_input").performTextInput("Orlando East")
        composeRule.onNodeWithTag("booking_lazy_column")
            .performScrollToNode(hasTestTag("submit_booking_button"))
        composeRule.onNodeWithTag("submit_booking_button").performClick()
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Booking saved", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("booking_lazy_column")
            .performScrollToNode(hasText("Lerato Ndlovu (0793010675)"))
        composeRule.onNodeWithText("Lerato Ndlovu (0793010675)").assertIsDisplayed()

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
