package com.example.pr7zauchivanieslov.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.pr7zauchivanieslov.R
import com.example.pr7zauchivanieslov.repository.FlashcardRepository
import com.example.pr7zauchivanieslov.util.EXTRA_SET_ID
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddWordViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = FlashcardRepository.create(application)
    private val setId: Long = savedStateHandle[EXTRA_SET_ID] ?: -1L

    private val _word = MutableStateFlow(savedStateHandle[KEY_WORD] ?: "")
    private val _translation = MutableStateFlow(savedStateHandle[KEY_TRANSLATION] ?: "")

    val word = _word.asStateFlow()
    val translation = _translation.asStateFlow()

    val canSave = combine(_word, _translation) { word, translation ->
        word.isNotBlank() && translation.isNotBlank()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 1)
    val messages = _messages.asSharedFlow()

    private val _saved = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val saved = _saved.asSharedFlow()

    fun onWordChanged(value: String) {
        _word.value = value
        savedStateHandle[KEY_WORD] = value
    }

    fun onTranslationChanged(value: String) {
        _translation.value = value
        savedStateHandle[KEY_TRANSLATION] = value
    }

    fun save() {
        viewModelScope.launch {
            if (setId < 0) {
                _messages.emit(message(R.string.error_invalid_set))
                return@launch
            }
            if (!canSave.value) {
                _messages.emit(message(R.string.error_empty_fields))
                return@launch
            }

            repository.addWord(setId, _word.value, _translation.value)
            _word.value = ""
            _translation.value = ""
            savedStateHandle[KEY_WORD] = ""
            savedStateHandle[KEY_TRANSLATION] = ""
            _messages.emit(message(R.string.message_word_added))
            _saved.emit(Unit)
        }
    }

    private fun message(resId: Int): UiMessage =
        UiMessage(getApplication<Application>().getString(resId))

    companion object {
        private const val KEY_WORD = "word"
        private const val KEY_TRANSLATION = "translation"
    }
}
