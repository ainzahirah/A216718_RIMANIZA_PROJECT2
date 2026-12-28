package com.example.a216718_rimaniza_lab1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun AuthenticationScreen(vm: AuthViewModel) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        key(vm.isSigningUp) {
            if (vm.isSigningUp) SignUpScreen(vm, vm::openLogin)
            else LoginScreen(vm, vm::openSignUp)
        }
    }
}

@Composable
private fun LoginScreen(vm: AuthViewModel, openSignUp: () -> Unit) {
    var email by rememberSaveable(vm.registeredEmail) { mutableStateOf(vm.registeredEmail.orEmpty()) }
    // Do not save plaintext passwords; only their salted hashes belong in Room.
    var password by remember { mutableStateOf("") }
    AuthLayout("Welcome back!", "Log in to your account saved on this device.") {
        EmailField(email, { email = it; vm.clearMessage() }, !vm.busy)
        PasswordField("Password", password, { password = it; vm.clearMessage() }, !vm.busy)
        AuthMessage(vm)
        Button(
            onClick = { vm.signIn(email, password) },
            enabled = !vm.busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Log In") }
        TextButton(onClick = openSignUp, enabled = !vm.busy) { Text("Don't have an account? Sign Up") }
    }
}

@Composable
private fun SignUpScreen(vm: AuthViewModel, openLogin: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    AuthLayout("Create your account", "Create a local account for your wellness journey.") {
        OutlinedTextField(name, { name = it; vm.clearMessage() }, label = { Text("Full name") },
            leadingIcon = { Icon(Icons.Default.Person, null) }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, enabled = !vm.busy)
        EmailField(email, { email = it; vm.clearMessage() }, !vm.busy)
        PasswordField("Password", password, { password = it; vm.clearMessage() }, !vm.busy)
        PasswordField("Confirm password", confirmation, { confirmation = it; vm.clearMessage() }, !vm.busy)
        Text("Use 12–128 characters.", style = MaterialTheme.typography.bodySmall, color = Muted)
        AuthMessage(vm)
        Button(onClick = { vm.signUp(name, email, password, confirmation) },
            enabled = !vm.busy, modifier = Modifier.fillMaxWidth()) { Text("Sign Up") }
        TextButton(onClick = openLogin, enabled = !vm.busy) { Text("Already have an account? Log In") }
    }
}

@Composable
private fun AuthLayout(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Box(Modifier.size(82.dp).background(Brush.linearGradient(listOf(Pink, Blue)), CircleShape),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Favorite, null, tint = DarkPink, modifier = Modifier.size(42.dp))
        }
        Text("WellNest", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = DarkPink)
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(subtitle, color = Muted, textAlign = TextAlign.Center)
        Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(3.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
        }
    }
}

@Composable
private fun EmailField(value: String, change: (String) -> Unit, enabled: Boolean) {
    OutlinedTextField(value, change, label = { Text("Email address") },
        leadingIcon = { Icon(Icons.Default.Email, null) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        enabled = enabled, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun PasswordField(label: String, value: String, change: (String) -> Unit, enabled: Boolean) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(value, change, label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Lock, null) },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    if (visible) "Hide password" else "Show password")
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true, enabled = enabled, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun AuthMessage(vm: AuthViewModel) {
    if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    vm.registrationNotice?.let { notice ->
        Text(notice, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
    }
    vm.message?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
}
