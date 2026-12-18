package com.example.ctis487_project.ui.game

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.R
import com.example.ctis487_project.data.model.Word
import com.example.ctis487_project.databinding.ItemCardBinding

/**
 * Shows one word card (item_card.xml) per position.
 * The card layout has 5 option slots; unused slots are hidden
 * (the JSON contract gives 4 options).
 */
class CardAdapter(
    private val words: List<Word>,
    private val onOptionClick: (position: Int, option: String) -> Unit
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    // position -> chosen option (null = "I don't know"). Present = card answered.
    private val selections = mutableMapOf<Int, String?>()

    inner class CardViewHolder(val binding: ItemCardBinding) :
        RecyclerView.ViewHolder(binding.root) {
        val optionViews = listOf(
            binding.tvOption1, binding.tvOption2, binding.tvOption3,
            binding.tvOption4, binding.tvOption5
        )
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val binding = ItemCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CardViewHolder(binding)
    }

    override fun getItemCount() = words.size

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val word = words[position]
        val answered = selections.containsKey(position)
        val chosen = selections[position]

        holder.binding.tvTargetWord.text = word.word

        holder.optionViews.forEachIndexed { i, tv ->
            val option = word.options.getOrNull(i)
            if (option == null) {
                tv.visibility = View.GONE
                tv.setOnClickListener(null)
                return@forEachIndexed
            }
            tv.visibility = View.VISIBLE
            tv.text = option
            tv.setBackgroundResource(
                when {
                    !answered -> R.drawable.bg_option
                    option == word.answer -> R.drawable.bg_option_correct
                    option == chosen -> R.drawable.bg_option_wrong
                    else -> R.drawable.bg_option
                }
            )
            tv.setOnClickListener {
                val pos = holder.bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) onOptionClick(pos, option)
            }
            // after setOnClickListener, which turns clickable back on
            tv.isClickable = !answered
        }
    }

    /** Marks the card as answered and redraws it with correct/wrong colors. */
    fun reveal(position: Int, chosen: String?) {
        selections[position] = chosen
        notifyItemChanged(position)
    }
}
