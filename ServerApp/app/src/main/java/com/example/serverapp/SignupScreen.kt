package com.example.serverapp

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.launch

@Composable
fun SignupScreen(
    username: String,
    password: String,
    usernameChange: (String) -> Unit,
    passwordChange: (String) -> Unit,
    client: HttpClient,
    dataStore: DataStore<Preferences>,
    showSignup: () -> Unit
){
    val scope = rememberCoroutineScope()

    Column{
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

        Row()
        {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                scope.launch {
                    try{
                        Log.d("Signup", "Attempting signup: $username, $password")
                        val resp =
                            client.post("http://10.0.2.2:8080/api/user") {
                                contentType(ContentType.Application.Json)
                                setBody(LoginRequest(username, password))
                            }

                        if (resp.status == HttpStatusCode.Created) {
                            val tokenResp =
                                client.post("http://10.0.2.2:8080/api/auth") {
                                    contentType(ContentType.Application.Json)
                                    setBody(LoginRequest(username, password))
                                }
                            Log.d("SignResp", "$tokenResp")
                            val token: AuthResponse = tokenResp.body()
                            dataStore.edit { prefs ->
                                prefs[tokenKey] = token.token
                                prefs[usernameKey] = username
                                prefs
                            }
                        }



                    } catch (e: Exception){
                        Log.e("SignupError", "Signup failed: ${e.message}")
                    }
                }

                showSignup()

            }){
                Text("Sign Up")
            }

        }

        Row{
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showSignup() }) {
                Text("Cancel")
            }
        }

    }

}