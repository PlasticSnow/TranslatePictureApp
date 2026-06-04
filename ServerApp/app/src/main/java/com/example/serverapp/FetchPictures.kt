package com.example.serverapp

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapLatest

@Composable
fun FetchPictures(
    dataStore: DataStore<Preferences>,
    client: HttpClient,
    refreshIntervalMs: Long = 5000L,
    imagesChange: (List<UserImage>) -> Unit
) {
    var token by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        token = dataStore.data.mapLatest { it[tokenKey]!! }.first()
    }

    LaunchedEffect(token) {
        if (token == null) return@LaunchedEffect

        while (true) {
            try {
                val resp: ImagesResponse = client.get("http://10.0.2.2:8080/api/upload") {
                    bearerAuth(token!!)
                }.body()

                val fetchedImages = resp.images.map { fname ->
                    UserImage(
                        name = fname,
                        url = "http://10.0.2.2:8080/api/fetch/$fname"
                    )
                }

                imagesChange(fetchedImages)
                Log.d("Image Fetch", "Fetched images: ${fetchedImages.size}")

            } catch (e: Exception) {
                Log.e("Image Fetch failed", e.toString())
            }

            kotlinx.coroutines.delay(refreshIntervalMs)
        }
    }
}