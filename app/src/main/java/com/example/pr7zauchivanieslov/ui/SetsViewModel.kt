package com.example.pr7zauchivanieslov.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pr7zauchivanieslov.R
import com.example.pr7zauchivanieslov.repository.FlashcardRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SetsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FlashcardRepository.create(application)

    val sets = repository.sets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 1)
    val messages = _messages.asSharedFlow()

    fun createSet(name: String) {
        viewModelScope.launch {
            val trimmed = name.trim()
            if (trimmed.isEmpty()) {
                _messages.emit(message(R.string.error_empty_set_name))
                return@launch
            }

            repository.createSet(trimmed)
            _messages.emit(message(R.string.message_set_created))
        }
    }

    fun importWords(setId: Long, uri: Uri) {
        viewModelScope.launch {
            if (setId < 0) {
                _messages.emit(message(R.string.error_invalid_set))
                return@launch
            }

            val result = runCatching { repository.importWords(setId, uri, getApplication<Application>().contentResolver) }
            result.fold(
                onSuccess = { count ->
                    if (count == 0) {
                        _messages.emit(message(R.string.error_no_valid_words))
                    } else {
                        _messages.emit(message(R.string.message_words_imported, count))
                    }
                },
                onFailure = {
                    _messages.emit(message(R.string.error_file_read))
                }
            )
        }
    }

    private fun message(resId: Int, vararg args: Any): UiMessage =
        UiMessage(getApplication<Application>().getString(resId, *args))
}
