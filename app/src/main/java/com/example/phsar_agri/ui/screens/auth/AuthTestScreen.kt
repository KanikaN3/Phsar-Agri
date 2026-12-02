package com.example.phsar_agri.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.phsar_agri.data.model.UserRole
import com.example.phsar_agri.data.repository.AuthRepository
import kotlinx.coroutines.launch

// TEMPORARY screen to test AuthRepository (Step 3A). Will be deleted in Step 3B.
@Composable
fun AuthTestScreen() {
    val repo = remember { AuthRepository() }
    val scope = rememberCoroutineScope()   // lets buttons start suspend functions

    var email by remember { mutableStateOf("farmer1@test.com") }
    var password by remember { mutableStateOf("12345678") }
    var status by remember {
        mutableStateOf(if (repo.isLoggedIn) "Logged in: ${repo.currentUserId}" else "Not logged in (guest)")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Auth test (temporary)", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password (min 6)") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                scope.launch {
                    status = "Registering…"
                    repo.register(
                        name = "Test Farmer",
                        email = email,
                        password = password,
                        phoneNumber = "012345678",
                        roles = listOf(UserRole.FARMER, UserRole.BUYER)
                    ).onSuccess {
                        status = " Registered ${it.name}\nuid = ${it.uid}\nroles = ${it.roles}, active = ${it.activeRole}"
                    }.onFailure {
                        status = " Register failed: ${it.message}"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Register (farmer + buyer)") }

        Button(
            onClick = {
                scope.launch {
                    status = "Logging in…"
                    repo.login(email, password)
                        .onSuccess {
                            val uid = repo.currentUserId!!
                            repo.getUser(uid)
                                .onSuccess { user ->
                                    status = " Logged in as ${user.name}\nemail = ${user.email}\nroles = ${user.roles}, active = ${user.activeRole}"
                                }
                                .onFailure { status = "⚠️ Logged in, but profile failed: ${it.message}" }
                        }
                        .onFailure { status = " Login failed: ${it.message}" }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Log in + load profile") }

        OutlinedButton(
            onClick = {
                repo.logout()
                status = "Logged out (guest)"
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Log out") }

        Text(status)
    }
}