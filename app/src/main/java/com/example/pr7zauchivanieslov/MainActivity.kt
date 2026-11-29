package com.example.pr7zauchivanieslov

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pr7zauchivanieslov.databinding.ActivityMainBinding
import com.example.pr7zauchivanieslov.databinding.DialogSetNameBinding
import com.example.pr7zauchivanieslov.ui.SetAdapter
import com.example.pr7zauchivanieslov.ui.SetsViewModel
import com.example.pr7zauchivanieslov.ui.UiMessage
import com.example.pr7zauchivanieslov.ui.showMessage
import com.example.pr7zauchivanieslov.util.EXTRA_SET_ID
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: SetsViewModel by viewModels()
    private var importSetId: Long = -1L

    private val adapter = SetAdapter(
        onTrain = { openScreen(TrainingActivity::class.java, it.setId) },
        onAddWord = { openScreen(AddWordActivity::class.java, it.setId) },
        onImport = { importWords(it.setId) }
    )

    private val openDocument = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@registerForActivityResult
        if (importSetId < 0) {
            showMessage(UiMessage(getString(R.string.error_invalid_set)))
            return@registerForActivityResult
        }
        viewModel.importWords(importSetId, uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        importSetId = savedInstanceState?.getLong(KEY_IMPORT_SET_ID, -1L) ?: -1L
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.setsRecycler.layoutManager = LinearLayoutManager(this)
        binding.setsRecycler.adapter = adapter

        binding.newSetButton.setOnClickListener { showCreateSetDialog() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.sets.collect { sets ->
                        adapter.submitList(sets)
                        binding.emptyText.isVisible = sets.isEmpty()
                    }
                }
                launch {
                    viewModel.messages.collect { showMessage(it) }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_IMPORT_SET_ID, importSetId)
    }

    private fun openScreen(target: Class<out android.app.Activity>, setId: Long) {
        startActivity(Intent(this, target).putExtra(EXTRA_SET_ID, setId))
    }

    private fun importWords(setId: Long) {
        importSetId = setId
        try {
            openDocument.launch(arrayOf("text/plain"))
        } catch (e: ActivityNotFoundException) {
            showMessage(UiMessage(getString(R.string.error_no_file_app)))
        }
    }

    private fun showCreateSetDialog() {
        val dialogBinding = DialogSetNameBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.title_new_set)
            .setView(dialogBinding.root)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.button_create, null)
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.isEnabled = false

            dialogBinding.setNameInput.doAfterTextChanged { text ->
                positiveButton.isEnabled = !text.isNullOrBlank()
                dialogBinding.setNameLayout.error = null
            }

            positiveButton.setOnClickListener {
                val name = dialogBinding.setNameInput.text?.toString().orEmpty()
                if (name.isBlank()) {
                    dialogBinding.setNameLayout.error = getString(R.string.error_empty_set_name)
                    return@setOnClickListener
                }
                viewModel.createSet(name)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    companion object {
        private const val KEY_IMPORT_SET_ID = "importSetId"
    }
}
