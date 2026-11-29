package com.example.pr7zauchivanieslov.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "word_sets")
data class WordSet(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)
