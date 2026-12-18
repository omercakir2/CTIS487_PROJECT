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
 * After a wrong answer the card flips to its back face (meaning + synonyms).
 */
class CardAdapter(
    private val words: List<Word>,
    private val onOptionClick: (position: Int, option: String) -> Unit
) : RecyclerView.Adapter<CardAdapter.CardViewHolder>() {

    // position -> chosen option (null = "I don't know"). Present = card answered.
    private val selections = mutableMapOf<Int, String?>()
    private val flipped = mutableSetOf<Int>()   // cards showing their back face

    companion object {
        private const val PAYLOAD_REVEAL = "reveal"
        private const val PAYLOAD_FLIP = "flip"
    }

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
        val b = holder.binding

        // A recycled card may still be slid away by the swipe animation
        b.root.translationX = 0f

        b.tvTargetWord.text = word.word
        bindOptions(holder, position)

        // Back face content
        b.tvBackWord.text = word.word
        b.tvBackAnswer.text = word.answer
        b.tvBackMeaning.text = word.meaning
        b.tvBackSynonyms.text = word.synonyms.joinToString(" · ")

        // Recycled views may still be rotated: reset, then show the right face
        val isFlipped = position in flipped
        b.cardRoot.rotationY = 0f
        b.cardBack.rotationY = 0f
        b.cardRoot.visibility = if (isFlipped) View.INVISIBLE else View.VISIBLE
        b.cardBack.visibility = if (isFlipped) View.VISIBLE else View.GONE
    }

    // Partial update: only recolor options or run the flip, keep the same view
    override fun onBindViewHolder(holder: CardViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            onBindViewHolder(holder, position)
            return
        }
        val b = holder.binding
        if (PAYLOAD_REVEAL in payloads) bindOptions(holder, position)
        if (PAYLOAD_FLIP in payloads) {
            if (position in flipped) CardFlipAnimator.flip(b.cardRoot, b.cardBack)
            else CardFlipAnimator.flip(b.cardBack, b.cardRoot)
        }
    }

    private fun bindOptions(holder: CardViewHolder, position: Int) {
        val word = words[position]
        val answered = selections.containsKey(position)
        val chosen = selections[position]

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

    /** Marks the card as answered and recolors its options (correct/wrong). */
    fun reveal(position: Int, chosen: String?) {
        selections[position] = chosen
        notifyItemChanged(position, PAYLOAD_REVEAL)
    }

    /**
     * Turns the card to its other face (front <-> back) with the flip animation.
     * Returns false if a flip is already running (nothing happens).
     */
    fun toggleFlip(position: Int): Boolean {
        if (CardFlipAnimator.isRunning) return false
        if (!flipped.add(position)) flipped.remove(position)
        notifyItemChanged(position, PAYLOAD_FLIP)
        return true
    }
}
