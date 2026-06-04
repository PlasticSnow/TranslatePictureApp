package com.example.serverapp

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import io.ktor.client.HttpClient


@Composable
fun FetchAndDisplayPictures(
    dataStore: DataStore<Preferences>,
    client: HttpClient,
    currentPrefs: Preferences?
){
    var images by remember { mutableStateOf<List<UserImage>>(emptyList()) }

    FetchPictures(
        dataStore = dataStore,
        client = client,
        imagesChange = { images = it }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(images) { img ->
            Log.d("Images", img.name)
            RetrievedImage(
                userImage = img,
                token = currentPrefs!![tokenKey]!!,
                client = client,
                onSelect = { viewModel.selectFile(img.name) }
            )
        }
    }
}