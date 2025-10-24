package com.example.finalprojectzayed.presentation.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.finalprojectzayed.presentation.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(vm: HomeViewModel = hiltViewModel()) {
    val sessions by vm.sessions.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(text = "History")
        Spacer(modifier = Modifier.height(8.dp))
        val last3 = sessions.take(3)
        Text(text = "Last 3 reflections:")
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(last3) { s ->
                Card(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                        Text(text = "${s.type} — ${s.durationMinutes} min")
                        Text(text = sdf.format(Date(s.dateMillis)))
                        if (!s.reflection.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = s.reflection)
                        }
                    }
                }
            }
        }
    }
}

