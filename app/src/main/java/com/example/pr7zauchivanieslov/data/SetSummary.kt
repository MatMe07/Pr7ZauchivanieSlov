package com.example.pr7zauchivanieslov.data

import androidx.room.ColumnInfo

data class SetSummary(
    @ColumnInfo(name = "set_id")
    val setId: Long,
    val name: String,
    @ColumnInfo(name = "word_count")
    val wordCount: Int,
    @ColumnInfo(name = "learned_count")
    val learnedCount: Int
)
