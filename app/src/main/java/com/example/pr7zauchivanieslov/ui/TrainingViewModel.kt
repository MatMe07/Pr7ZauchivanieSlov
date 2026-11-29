package com.example.pr7zauchivanieslov.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.pr7zauchivanieslov.R
import com.example.pr7zauchivanieslov.repository.FlashcardRepository
import com.example.pr7zauchivanieslov.util.AnswerChecker
import com.example.pr7zauchivanieslov.util.EXTRA_SET_ID
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrainingViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = FlashcardRepository.create(application)
    private val setId: Long = savedStateHandle[EXTRA_SET_ID] ?: -1L

    private val allWords = repository.words(setId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _order = MutableStateFlow(
        savedStateHandle.get<LongArray>(KEY_ORDER)?.toList().orEmpty()
    )
    private val _position = MutableStateFlow(savedStateHandle[KEY_POSITION] ?: 0)
    private val _input = MutableStateFlow(savedStateHandle[KEY_INPUT] ?: "")

    val cards = combine(allWords, _order) { words, order ->
        if (order.isEmpty()) words else order.mapNotNull { id -> words.firstOrNull { it.id == id } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val currentCard = combine(cards, _position) { list, position ->
        list.getOrNull(position)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val input = _input.asStateFlow()
    val position = _position.asStateFlow()

    val progress = combine(_position, cards) { currentPosition, list ->
        currentPosition to list.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0 to 0)

    val matchState = combine(currentCard, _input) { card, value ->
        when {
            card == null || value.isBlank() -> MatchState.Neutral
            AnswerChecker.isCorrect(value, card.translation) -> MatchState.Correct
            else -> MatchState.Incorrect
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MatchState.Neutral)

    val canMarkLearned = matchState.map { it == MatchState.Correct }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val canShuffle = cards.map { it.size > 1 }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val canGoNext = combine(cards, _position) { list, currentPosition ->
        list.isNotEmpty() && currentPosition < list.lastIndex
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 1)
    val messages = _messages.asSharedFlow()

    fun onInputChanged(value: String) {
        _input.value = value
        savedStateHandle[KEY_INPUT] = value
    }

    fun next() {
        val list = cards.value
        if (list.isEmpty()) return
        if (_position.value < list.lastIndex) {
            setPosition(_position.value + 1)
        } else {
            clearInput()
        }
    }

    fun shuffle() {
        val ids = cards.value.map { it.id }
        if (ids.size < 2) return

        val shuffled = ids.shuffled()
        _order.value = shuffled
        savedStateHandle[KEY_ORDER] = shuffled.toLongArray()
        setPosition(0)
    }

    fun markLearned() {
        val card = currentCard.value ?: return
        if (!AnswerChecker.isCorrect(_input.value, card.translation)) {
            sendMessage(R.string.error_wrong_translation)
            return
        }

        viewModelScope.launch {
            repository.setLearned(card.id, true)
            _messages.emit(message(R.string.message_marked_learned))
            next()
        }
    }

    private fun setPosition(value: Int) {
        _position.value = value
        savedStateHandle[KEY_POSITION] = value
        clearInput()
    }

    private fun clearInput() {
        _input.value = ""
        savedStateHandle[KEY_INPUT] = ""
    }

    private fun sendMessage(resId: Int) {
        viewModelScope.launch {
            _messages.emit(message(resId))
        }
    }

    private fun message(resId: Int): UiMessage =
        UiMessage(getApplication<Application>().getString(resId))

    companion object {
        private const val KEY_ORDER = "order"
        private const val KEY_POSITION = "position"
        private const val KEY_INPUT = "input"
    }
}
