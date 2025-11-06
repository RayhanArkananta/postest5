package com.rayhan.rayhanpost5

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "post_table")
data class PostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var username: String,
    var caption: String,
    var imageUri: String?,
    var imageRes: Int? = null
)
