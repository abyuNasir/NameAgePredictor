package com.example.nameagepredictor.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val age: Int?,
    val count: Int?,
    val photoUri: String,
    val createdAt: Long = System.currentTimeMillis()
)
