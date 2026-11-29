package com.example.pr7zauchivanieslov.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import com.example.pr7zauchivanieslov.data.AppDatabase
import com.example.pr7zauchivanieslov.data.SetSummary
import com.example.pr7zauchivanieslov.data.Word
import com.example.pr7zauchivanieslov.data.WordDao
import com.example.pr7zauchivanieslov.data.WordSet
import com.example.pr7zauchivanieslov.util.WordFileParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class FlashcardRepository(private val dao: WordDao) {

    val sets: Flow<List<SetSummary>> = dao.observeSets()

    fun words(setId: Long): Flow<List<Word>> = dao.observeWords(setId)

    suspend fun createSet(name: String): Long = withContext(Dispatchers.IO) {
        dao.insertSet(WordSet(name = name.trim()))
    }

    suspend fun addWord(setId: Long, word: String, translation: String) =
        withContext(Dispatchers.IO) {
            dao.insertWord(
                Word(
                    setId = setId,
                    word = word.trim(),
                    translation = translation.trim()
                )
            )
        }

    suspend fun setLearned(wordId: Long, learned: Boolean) = withContext(Dispatchers.IO) {
        dao.setLearned(wordId, learned)
    }

    suspend fun importWords(setId: Long, uri: Uri, resolver: ContentResolver): Int =
        withContext(Dispatchers.IO) {
            val lines = resolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader().use { reader -> reader.readLines() }
            }.orEmpty()

            val pairs = WordFileParser.parse(lines)
            if (pairs.isNotEmpty()) {
                dao.insertWords(
                    pairs.map { pair ->
                        Word(
                            setId = setId,
                            word = pair.word,
                            translation = pair.translation
                        )
                    }
                )
            }
            pairs.size
        }

    companion object {
        fun create(context: Context): FlashcardRepository =
            FlashcardRepository(AppDatabase.get(context.applicationContext).wordDao())
    }
}
