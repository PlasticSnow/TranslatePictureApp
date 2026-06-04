package com.example.serverapp

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.serverapp.dataStore
import io.ktor.client.HttpClient
import kotlinx.coroutines.launch


@Composable
fun LoggedInScreen(
    currentPrefs : Preferences?,
    dataStore: DataStore<Preferences>,
    uri: Uri?,
    client: HttpClient,
    cameraHandler: (Uri) -> Unit,
    sendPicture: (Uri) -> Unit,
    clearUri: () -> Unit,
    ){
    val scope = rememberCoroutineScope()
    val selectedFile by viewModel.selectedFile.collectAsState()

    Text(modifier = Modifier.fillMaxWidth(),
        text = "Logged In As: ${currentPrefs!![usernameKey]}",
        textAlign = TextAlign.Center,
        color = androidx.compose.ui.graphics.Color.White
    )

    Row(modifier = Modifier.fillMaxWidth()){
        Button(
            modifier = Modifier.weight(1f),
            onClick = {
                scope.launch {
                    dataStore.edit { prefs ->
                        prefs.remove(tokenKey)
                        prefs.remove(usernameKey)
                        prefs
                    }
                    viewModel.username = ""
                    viewModel.password = ""
                }
            }) {
            Text("Log out")
        }
    }

    Row(modifier = Modifier.fillMaxWidth()){
        Button(
            modifier = Modifier.weight(1f),
            onClick = {
                //if the URI is not null, call uri.let ...
                uri?.let { //let is a "scope function
                    //inside here, "it" is uri, if it's not null
                    cameraHandler(it)
                }
            }) {
            Text("Take Picture")
        }


        //set by the full-res callback below
        uri?.let {

            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    sendPicture(uri)
                    clearUri()
                }) {
                Text("Send to Server")
            }

        }
    }

    Row(modifier = Modifier.fillMaxWidth()){

        //set by the full-res callback below
        selectedFile?.let {

            Button(
                modifier = Modifier.weight(1f),
                onClick = {



                }) {
                Text("Translate Image with AI")
            }

        }
    }


    Column {
        FetchAndDisplayPictures(
            dataStore = dataStore,
            client = client,
            currentPrefs = currentPrefs,
        )
    }

}