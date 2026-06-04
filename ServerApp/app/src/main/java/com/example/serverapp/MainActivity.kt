package com.example.serverapp



import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.example.serverapp.ui.theme.ServerAppTheme
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.getValue





val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "login")

val tokenKey = stringPreferencesKey("token")
val usernameKey = stringPreferencesKey("username")

val viewModel = ServerAppVM()



class MainActivity : ComponentActivity() {
    private val client by lazy {
        HttpClient(Android) {
            install(ContentNegotiation) {
                json(Json {
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }
        }
    }
    val cameraHandler =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { result ->
            fullResAvailable = result
        }

    //places for our camera response callbacks to alert the rest of the app
    var fullResAvailable by mutableStateOf(false)
    //URI for Images
    var uri by mutableStateOf<Uri?>(null)
    private val prefsFlow by lazy { dataStore.data }




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues())!!
        Log.d("URI", "$uri")

        enableEdgeToEdge()
        setContent {
            val currentPrefs by prefsFlow.collectAsState(null)
            val loggedIn = currentPrefs?.contains(tokenKey) ?: false
            Log.d("LoggedIn", "$tokenKey")

            ServerAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        Column(modifier = Modifier.fillMaxSize()
                            .background(androidx.compose.ui.graphics.Color.DarkGray)
                            .paddingFromBaseline(top = 100.dp)) {

                            if (loggedIn) {

                                LoggedInScreen(
                                    currentPrefs = currentPrefs,
                                    dataStore = dataStore,
                                    uri = uri,
                                    client = client,
                                    cameraHandler = {
                                        cameraHandler.launch(it)
                                    },
                                    sendPicture = { sendPicture(it) },
                                    clearUri = { uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, ContentValues()) }
                                )

                            } else {

                                if (viewModel.showSignup){
                                    SignupScreen(
                                        username = viewModel.username,
                                        password = viewModel.password,
                                        usernameChange = {
                                            viewModel.username = it
                                            Log.d("Username", it)
                                        },
                                        passwordChange = {
                                            viewModel.password = it
                                            Log.d("Password", it)
                                        },
                                        client = client,
                                        dataStore = dataStore,
                                        showSignup = { viewModel.showSignup = false }
                                    )
                                } else {
                                    LoginScreen(
                                        dataStore = dataStore,
                                        client = client,
                                        usernameChange = { viewModel.username = it },
                                        passwordChange = { viewModel.password = it },
                                        username = viewModel.username,
                                        password = viewModel.password
                                    )

                                    Row(modifier = Modifier.fillMaxWidth()){
                                        Button(
                                            modifier = Modifier.weight(1f),
                                            onClick = { viewModel.showSignup = true }) {
                                            Text("Sign Up")
                                        }
                                    }

                                }

                            }
                        }

                    }
                }
            }
        }
    }



    @OptIn(ExperimentalCoroutinesApi::class)
    fun sendPicture(uri: Uri) {
        lifecycleScope.launch {
            val token = dataStore.data.mapLatest { it[tokenKey]!! }.first()
            try {
                val inpStream = contentResolver.openInputStream(uri)
                inpStream?.let { stream ->
                    val bytes = stream.readBytes()
                    stream.close()
                    val picUpload: HttpResponse = client.post("http://10.0.2.2:8080/api/upload/profile.png") {
                        setBody(
                            MultiPartFormDataContent(
                                formData {
                                    append("description", "My Profile Pic")
                                    append("image", bytes, Headers.build {
                                        append(HttpHeaders.ContentType, "image/png")
                                        bearerAuth(token)
                                        append(
                                            HttpHeaders.ContentDisposition,
                                            "filename=\"someImage.png\""
                                        )
                                    })
                                }
                            )
                        )
                    }
                    Log.d("upl", picUpload.body())
                }

            } catch (e: Exception) {
                Log.e("upl", "Image upload failed: $e")
            }
        }
    }



    fun sendMessageHFServer(uri: Uri){
        lifecycleScope.launch {
            try {
                val hugResp: MessageResponse = client.get("http://10.0.2.2:8000/").body()
                Log.d("upl", hugResp.message)
            } catch (e: Exception) {
                Log.e("upl", "Error occurred when sending message: $e")
            }
        }
    }


    @OptIn(ExperimentalCoroutinesApi::class)
    fun sendPictureHF(uri: Uri) {
        lifecycleScope.launch {
            try {
                val inpStream = contentResolver.openInputStream(uri)
                inpStream?.let { stream ->
                    val bytes = stream.readBytes()
                    stream.close()
                    val trans: HttpResponse = client.post("http://10.0.2.2:8000/runImageTranslationModel") {
                        setBody(
                            MultiPartFormDataContent(
                                formData {
                                    append("description", "My Profile Pic")
                                    append("image", bytes, Headers.build {
                                        append(HttpHeaders.ContentType, "image/png")
                                        append(
                                            HttpHeaders.ContentDisposition,
                                            "filename=\"someImage.png\""
                                        )                                    })
                                }
                            )
                        )
                    }

                    Log.d("upl", trans.body())
                }
            } catch (e: Exception) {
                Log.e("upl", "Image upload failed: $e")
            }
        }
    }


}


