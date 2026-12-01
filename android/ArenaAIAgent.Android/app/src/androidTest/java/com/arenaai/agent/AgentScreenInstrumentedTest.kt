package com.arenaai.agent

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.arenaai.agent.ui.screens.AgentScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AgentScreenInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule()

    @Test
    fun agentScreen_showsHeroAndChips() {
        composeRule.setContent { AgentScreen() }
        composeRule.onNodeWithText("Experience the frontier").assertIsDisplayed()
        composeRule.onNodeWithText("Connect more apps").assertIsDisplayed()
    }
}