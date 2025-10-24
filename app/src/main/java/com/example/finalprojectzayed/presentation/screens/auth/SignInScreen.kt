package com.example.finalprojectzayed.presentation.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.finalprojectzayed.presentation.viewmodel.AuthViewModel

@Composable
fun SignInScreen(onNavigate: (String) -> Unit, vm: AuthViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (state is com.example.finalprojectzayed.presentation.viewmodel.AuthState.Authenticated) {
            onNavigate("home")
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "EasyTM — Sign In")
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        // Disable the button when email or password is empty to avoid invalid sign-in attempts
        val isSignInEnabled = email.trim().isNotEmpty() && password.isNotEmpty()
        Button(onClick = { vm.signIn(email.trim(), password) }, enabled = isSignInEnabled, modifier = Modifier.fillMaxWidth()) {
            Text("Sign In")
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { onNavigate("sign_up") }, modifier = Modifier.fillMaxWidth()) {
            Text("Create account")
        }
        Spacer(Modifier.height(8.dp))
        when (state) {
            is com.example.finalprojectzayed.presentation.viewmodel.AuthState.Error -> Text("Error: ${(state as com.example.finalprojectzayed.presentation.viewmodel.AuthState.Error).message}")
            else -> {}
        }
    }
}
