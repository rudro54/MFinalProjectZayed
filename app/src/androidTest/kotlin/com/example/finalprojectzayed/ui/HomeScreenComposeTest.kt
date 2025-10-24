package com.example.finalprojectzayed.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

import com.example.finalprojectzayed.presentation.screens.home.SessionCard

@RunWith(AndroidJUnit4::class)
class HomeScreenComposeTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun clickingEditShowsDialog() {
        composeTestRule.setContent {
            val show = remember { mutableStateOf(false) }
            Column {
                SessionCard(type = "MORNING", duration = 12, time = "07:00", onEdit = { show.value = true }, onStart = {})
                if (show.value) {
                    AlertDialog(onDismissRequest = { show.value = false }, title = { Text("Edit MORNING session") }, text = { Text("Dialog body") }, confirmButton = {}, dismissButton = {})
                }
            }
        }

        // find the edit icon (contentDescription = "Edit") and click it
        composeTestRule.onNodeWithContentDescription("Edit").assertExists().performClick()

        // Now the dialog title should be visible
        composeTestRule.onNodeWithText("Edit MORNING session").assertExists()
    }
}

