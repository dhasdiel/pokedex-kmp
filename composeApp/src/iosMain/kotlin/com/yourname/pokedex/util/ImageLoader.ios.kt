package com.yourname.pokedex.util

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

actual suspend fun loadImageBitmap(url: String): ImageBitmap? = withContext(Dispatchers.Default) {
    try {
        val client = HttpClient()
        val bytes = client.get(url).body<ByteArray>()
        client.close()
        
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
