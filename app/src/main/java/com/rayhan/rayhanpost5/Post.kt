package com.rayhan.rayhanpost5

import android.net.Uri

data class Post(
    val username: String,
    val caption: String,
    val imageUri: Uri? = null,
    val imageRes: Int? = null
)
