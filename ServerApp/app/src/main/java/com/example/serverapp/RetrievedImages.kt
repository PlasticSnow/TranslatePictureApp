package com.example.serverapp

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.readRawBytes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

@Composable
fun RetrievedImage(
    userImage: UserImage,
    token: String,
    client: HttpClient,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {

        Text(
            text = userImage.name,
            color = Color.White,
            modifier = Modifier
                .padding(bottom = 8.dp)
                .clickable(onClick = onSelect),
            fontWeight = FontWeight.Bold,
        )

        var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
        var engTranslation by remember { mutableStateOf("") }
        var jaTranslation by remember { mutableStateOf("") }

        // Download bytes & request translation
        LaunchedEffect(userImage.url, token) {
            try {
                // ⃣ Download image bytes
                val responseBytes = client.get(userImage.url) {
                    header("Authorization", "Bearer $token")
                }.readRawBytes()
                val bmp = BitmapFactory.decodeByteArray(responseBytes, 0, responseBytes.size)
                bitmap = bmp?.asImageBitmap()

                // ⃣ Request translation
                val translationResult: TranslationResult = client.post(
                    "http://10.0.2.2:8080/api/process/${userImage.name}"
                ) {
                    header("Authorization", "Bearer $token")
                }.body() // Body read once, with ContentNegotiation enabled

                jaTranslation = translationResult.jaTranslation
                engTranslation = translationResult.enTranslation

                Log.d("translation", "JA: $jaTranslation")
                Log.d("translation", "EN: $engTranslation")
                Log.d("translation", "Parsed body: $translationResult")

            } catch (e: Exception) {
                Log.e("Translation failed", e.toString())
            }
        }

        // Display the image and translations
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = userImage.name,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop,
            )
            Text(text = jaTranslation, color = Color.White)
            Text(text = engTranslation, color = Color.White)
        } ?: Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color.Gray)
        ) {
            Text("Loading...", modifier = Modifier.align(Alignment.Center), color = Color.White)
        }
    }
}

