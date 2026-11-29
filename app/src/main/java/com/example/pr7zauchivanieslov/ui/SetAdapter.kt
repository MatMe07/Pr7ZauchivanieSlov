package com.example.pr7zauchivanieslov.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pr7zauchivanieslov.R
import com.example.pr7zauchivanieslov.data.SetSummary
import com.example.pr7zauchivanieslov.databinding.ItemSetBinding

class SetAdapter(
    private val onTrain: (SetSummary) -> Unit,
    private val onAddWord: (SetSummary) -> Unit,
    private val onImport: (SetSummary) -> Unit
) : ListAdapter<SetSummary, SetAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSetBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding, onTrain, onAddWord, onImport)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemSetBinding,
        private val onTrain: (SetSummary) -> Unit,
        private val onAddWord: (SetSummary) -> Unit,
        private val onImport: (SetSummary) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SetSummary) {
            binding.setNameText.text = item.name
            binding.setProgressText.text = binding.root.context.getString(
                R.string.set_progress,
                item.learnedCount,
                item.wordCount
            )
            binding.trainButton.setOnClickListener { onTrain(item) }
            binding.addWordButton.setOnClickListener { onAddWord(item) }
            binding.importButton.setOnClickListener { onImport(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<SetSummary>() {
        override fun areItemsTheSame(oldItem: SetSummary, newItem: SetSummary): Boolean =
            oldItem.setId == newItem.setId

        override fun areContentsTheSame(oldItem: SetSummary, newItem: SetSummary): Boolean =
            oldItem == newItem
    }
}
