package com.yourname.pokedex.util

import androidx.compose.ui.graphics.ImageBitmap

expect suspend fun loadImageBitmap(url: String): ImageBitmap?
