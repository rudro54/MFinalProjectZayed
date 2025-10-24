package com.example.finalprojectzayed.presentation.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.finalprojectzayed.presentation.navigation.Screen
import com.example.finalprojectzayed.presentation.viewmodel.AuthViewModel
import com.example.finalprojectzayed.presentation.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Add imports for context and the scheduler
import androidx.compose.ui.platform.LocalContext
import com.example.finalprojectzayed.work.ReminderScheduler

@Composable
fun HomeScreen(onNavigate: (String) -> Unit, vm: HomeViewModel = hiltViewModel()) {
    val authVm: AuthViewModel = hiltViewModel()
    val user by vm.user.collectAsState()
    val quote by vm.quote.collectAsState()
    val counts by vm.counts.collectAsState()
    val sessions by vm.sessions.collectAsState()
    val todayReflection by vm.todayReflection.collectAsState()

    // Local UI state for editable session durations and times
    var morningDuration by remember { mutableStateOf(22) }
    var eveningDuration by remember { mutableStateOf(22) }
    var morningTime by remember { mutableStateOf("07:00") }
    var eveningTime by remember { mutableStateOf("19:00") }

    // Dialog state for editing a session
    var showEditDialog by remember { mutableStateOf(false) }
    var editingSessionType by remember { mutableStateOf("") }
    var editInitialTime by remember { mutableStateOf("") }
    var editInitialDuration by remember { mutableStateOf(0) }

    // Get context for scheduling reminders
    val ctx = LocalContext.current

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        // Quote, refresh and logout
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            // Quote box takes available space (weight applied here)
            QuoteBox(text = quote ?: "Welcome to EasyTM", modifier = Modifier.weight(1f).heightIn(min = 64.dp, max = 140.dp))

            Spacer(modifier = Modifier.width(12.dp))

            // Buttons column so they align vertically in a compact area
            Column(verticalArrangement = Arrangement.Center) {
                // Refresh button with icon and label
                ElevatedButton(onClick = { vm.refreshQuote() }, modifier = Modifier.padding(bottom = 8.dp)) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Refresh")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Refresh")
                }

                // Logout button with icon and label
                ElevatedButton(onClick = {
                    authVm.logout()
                    onNavigate(Screen.SignIn.route)
                }) {
                    Icon(imageVector = Icons.Filled.ExitToApp, contentDescription = "Logout")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Logout")
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Today's Reflection - shown prominently if available
        if (!todayReflection.isNullOrEmpty()) {
            Text(text = "Today's Reflection", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Card(shape = RoundedCornerShape(10.dp), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(colors = listOf(Color(0xFFEEF7EF), Color(0xFFF8FBF8))))
                    .padding(12.dp)) {
                    Text(text = todayReflection ?: "", color = Color(0xFF1B5E20))
                }
            }

            Spacer(Modifier.height(12.dp))
        }

        Text(text = "Welcome, ${user?.name ?: "friend"}.")
        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            // Pass zero-arg lambdas so callbacks always use current local state
            SessionCard(type = "MORNING", duration = morningDuration, time = morningTime,
                onEdit = {
                    // prepare dialog with current values and show it
                    editingSessionType = "MORNING"
                    editInitialDuration = morningDuration
                    editInitialTime = morningTime
                    showEditDialog = true
                },
                onStart = { onNavigate(Screen.Timer.createRoute("MORNING", morningDuration)) }
            )

            SessionCard(type = "EVENING", duration = eveningDuration, time = eveningTime,
                onEdit = {
                    editingSessionType = "EVENING"
                    editInitialDuration = eveningDuration
                    editInitialTime = eveningTime
                    showEditDialog = true
                },
                onStart = { onNavigate(Screen.Timer.createRoute("EVENING", eveningDuration)) }
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(text = "You have completed ${counts.first} Morning and ${counts.second} Evening sessions.")

        Spacer(Modifier.height(12.dp))
        Text(text = "History")

        AnimatedVisibility(visible = sessions.isNotEmpty()) {
            LazyColumn(modifier = Modifier.fillMaxHeight()) {
                items(sessions) { s ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            Text(text = "${s.type} — ${s.durationMinutes} min")
                            Text(text = sdf.format(Date(s.dateMillis)))
                            if (!s.reflection.isNullOrEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text(text = "Reflection: ${s.reflection}")
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit dialog - shown when showEditDialog is true
    if (showEditDialog) {
        var timeText by remember(editInitialTime) { mutableStateOf(editInitialTime) }
        var durationText by remember(editInitialDuration) { mutableStateOf(editInitialDuration.toString()) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(text = "Edit ${editingSessionType.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }} session") },
            text = {
                Column {
                    OutlinedTextField(
                        value = timeText,
                        onValueChange = { timeText = it },
                        label = { Text("Time (e.g. 07:00)") },
                        singleLine = true,
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = durationText,
                        onValueChange = { durationText = it.filter { c -> c.isDigit() } },
                        label = { Text("Duration (minutes)") },
                        singleLine = true,
                        // keyboardOptions removed to avoid unresolved-symbol issues; input is filtered to digits in onValueChange
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsedDuration = durationText.toIntOrNull() ?: editInitialDuration
                    if (editingSessionType == "MORNING") {
                        morningDuration = parsedDuration
                        morningTime = timeText

                        // Parse timeText and schedule reminder for morning
                        val parts = timeText.split(":")
                        val h = parts.getOrNull(0)?.toIntOrNull() ?: 7
                        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        ReminderScheduler.scheduleReminderAt(ctx, h, m, "reminder_morning")

                    } else if (editingSessionType == "EVENING") {
                        eveningDuration = parsedDuration
                        eveningTime = timeText

                        // Parse timeText and schedule reminder for evening
                        val parts = timeText.split(":")
                        val h = parts.getOrNull(0)?.toIntOrNull() ?: 19
                        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
                        ReminderScheduler.scheduleReminderAt(ctx, h, m, "reminder_evening")
                    }
                    showEditDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QuoteBox(text: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE8F5E9), Color(0xFFF1F8F3))
                    )
                )
                .padding(12.dp)
        ) {
            Text(
                text = text,
                color = Color(0xFF1B5E20),
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
    }
}

@Composable
fun SessionCard(type: String, duration: Int, time: String = "", onEdit: () -> Unit, onStart: () -> Unit) {
    Card(modifier = Modifier
        .width(160.dp)
        .height(140.dp)) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(listOf(Color(0xFFA5D6A7), Color(0xFFE8F5E9)))))
            Column(modifier = Modifier
                .padding(12.dp)
                .align(Alignment.Center)) {
                Text(text = type, style = MaterialTheme.typography.titleMedium)
                if (time.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(text = time, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(6.dp))
                Text(text = "${duration} minutes")
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { onStart() }) { Text("Start") }
                    Spacer(Modifier.width(8.dp))

                    // Small circular edit button implemented with clip + clickable so we control size
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color = MaterialTheme.colorScheme.primary)
                            .clickable { onEdit() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.Edit, contentDescription = "Edit", tint = Color.White)
                    }
                }
            }
        }
    }
}
