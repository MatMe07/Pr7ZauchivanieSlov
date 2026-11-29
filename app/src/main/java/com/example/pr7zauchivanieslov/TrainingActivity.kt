package com.example.pr7zauchivanieslov

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.pr7zauchivanieslov.databinding.ActivityTrainingBinding
import com.example.pr7zauchivanieslov.ui.MatchState
import com.example.pr7zauchivanieslov.ui.TrainingViewModel
import com.example.pr7zauchivanieslov.ui.UiMessage
import com.example.pr7zauchivanieslov.ui.showMessage
import com.example.pr7zauchivanieslov.util.EXTRA_SET_ID
import kotlinx.coroutines.launch

class TrainingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrainingBinding
    private val viewModel: TrainingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrainingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.getLongExtra(EXTRA_SET_ID, -1L) < 0) {
            showMessage(UiMessage(getString(R.string.error_invalid_set)))
            finish()
            return
        }

        binding.translationInput.setText(viewModel.input.value)
        binding.translationInput.doAfterTextChanged { text ->
            viewModel.onInputChanged(text?.toString().orEmpty())
        }

        binding.learnedButton.setOnClickListener { viewModel.markLearned() }
        binding.shuffleButton.setOnClickListener { viewModel.shuffle() }
        binding.nextButton.setOnClickListener { viewModel.next() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.currentCard.collect { card ->
                        binding.wordText.text = card?.word.orEmpty()
                        binding.wordText.isVisible = card != null
                        binding.emptyText.isVisible = card == null
                        binding.translationLayout.isVisible = card != null
                    }
                }
                launch {
                    viewModel.progress.collect { (position, total) ->
                        binding.progressText.isVisible = total > 0
                        if (total > 0) {
                            binding.progressText.text = getString(
                                R.string.card_progress,
                                position + 1,
                                total
                            )
                        }
                    }
                }
                launch {
                    viewModel.input.collect { value ->
                        if (binding.translationInput.text?.toString() != value) {
                            binding.translationInput.setText(value)
                        }
                    }
                }
                launch {
                    viewModel.matchState.collect { renderMatch(it) }
                }
                launch {
                    viewModel.canMarkLearned.collect { binding.learnedButton.isEnabled = it }
                }
                launch {
                    viewModel.canShuffle.collect { binding.shuffleButton.isEnabled = it }
                }
                launch {
                    viewModel.canGoNext.collect { binding.nextButton.isEnabled = it }
                }
                launch {
                    viewModel.messages.collect { showMessage(it) }
                }
            }
        }
    }

    private fun renderMatch(state: MatchState) {
        val textRes = when (state) {
            MatchState.Neutral -> R.string.status_neutral
            MatchState.Correct -> R.string.status_correct
            MatchState.Incorrect -> R.string.status_incorrect
        }
        val colorRes = when (state) {
            MatchState.Neutral -> R.color.neutral_light
            MatchState.Correct -> R.color.correct_light
            MatchState.Incorrect -> R.color.incorrect_light
        }
        binding.statusText.text = getString(textRes)
        binding.statusText.setTextColor(ContextCompat.getColor(this, colorRes))
    }
}
