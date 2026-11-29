package com.example.pr7zauchivanieslov

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.pr7zauchivanieslov.databinding.ActivityAddWordBinding
import com.example.pr7zauchivanieslov.ui.AddWordViewModel
import com.example.pr7zauchivanieslov.ui.UiMessage
import com.example.pr7zauchivanieslov.ui.showMessage
import com.example.pr7zauchivanieslov.util.EXTRA_SET_ID
import kotlinx.coroutines.launch

class AddWordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddWordBinding
    private val viewModel: AddWordViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddWordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.getLongExtra(EXTRA_SET_ID, -1L) < 0) {
            showMessage(UiMessage(getString(R.string.error_invalid_set)))
            finish()
            return
        }

        binding.wordInput.setText(viewModel.word.value)
        binding.translationInput.setText(viewModel.translation.value)
        binding.saveButton.isEnabled = viewModel.canSave.value

        binding.wordInput.doAfterTextChanged { text ->
            viewModel.onWordChanged(text?.toString().orEmpty())
            binding.wordLayout.error = null
        }
        binding.translationInput.doAfterTextChanged { text ->
            viewModel.onTranslationChanged(text?.toString().orEmpty())
            binding.translationLayout.error = null
        }

        binding.saveButton.setOnClickListener { viewModel.save() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.canSave.collect { binding.saveButton.isEnabled = it }
                }
                launch {
                    viewModel.messages.collect { showMessage(it) }
                }
                launch {
                    viewModel.saved.collect {
                        binding.wordInput.text?.clear()
                        binding.translationInput.text?.clear()
                        binding.wordInput.requestFocus()
                    }
                }
            }
        }
    }
}
