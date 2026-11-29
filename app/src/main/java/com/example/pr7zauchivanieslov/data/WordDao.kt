package com.example.pr7zauchivanieslov.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Query(
        """
        SELECT word_sets.id AS set_id,
               word_sets.name AS name,
               (SELECT COUNT(*) FROM words WHERE words.set_id = word_sets.id) AS word_count,
               (SELECT COUNT(*) FROM words WHERE words.set_id = word_sets.id AND words.learned = 1) AS learned_count
        FROM word_sets
        ORDER BY word_sets.id DESC
        """
    )
    fun observeSets(): Flow<List<SetSummary>>

    @Query("SELECT * FROM words WHERE set_id = :setId ORDER BY id ASC")
    fun observeWords(setId: Long): Flow<List<Word>>

    @Insert
    suspend fun insertSet(set: WordSet): Long

    @Insert
    suspend fun insertWord(word: Word)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<Word>)

    @Query("UPDATE words SET learned = :learned WHERE id = :wordId")
    suspend fun setLearned(wordId: Long, learned: Boolean)
}
