package com.example.serverapp

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.launch


@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    dataStore: DataStore<Preferences>,
    client: HttpClient,
    usernameChange: (String) -> Unit,
    passwordChange: (String) -> Unit,
    username: String,
    password: String

){
    val scope = rememberCoroutineScope()
    var showAlert by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
    ){
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = username,
            onValueChange = { usernameChange(it) },
            label = { Text("Username") }
        )
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = password,
            onValueChange = { passwordChange(it) },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation()
        )

        Row {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                scope.launch {
                    try {
                        val tokenResp =
                            client.post("http://10.0.2.2:8080/api/auth") {
                                contentType(ContentType.Application.Json)
                                setBody(LoginRequest(username, password))
                            }
                        val token: AuthResponse = tokenResp.body()
                        dataStore.edit { prefs ->
                            prefs[tokenKey] = token.token
                            prefs[usernameKey] = username
                        }
                        Log.d("Login", "Token: ${token.token}")
                    } catch (e: Exception) {
                        Log.e("LoginError", "Login failed: ${e.message}")
                        showAlert = true
                    }

                }
            }) {
                Text("Log in")
            }

            /* Pop up if invalid login */
            if (showAlert){
                AlertDialog(
                    onDismissRequest = { showAlert = false },
                    text = { Text(
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        text = "Invalid username or password")
                           },
                    confirmButton = {
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { showAlert = false }) {
                            Text("OK")
                        }
                    }
                )

            }
        }
    }
}