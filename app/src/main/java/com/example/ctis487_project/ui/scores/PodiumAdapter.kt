package com.example.ctis487_project.ui.scores

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.R
import com.example.ctis487_project.data.model.ScoreEntity
import com.example.ctis487_project.databinding.ItemPodiumBinding
import com.example.ctis487_project.databinding.ItemPodiumTopBinding

/**
 * One RecyclerView, two item layouts:
 *  - positions 0..2 (top 3)  -> item_podium_top.xml  (VIEW_TYPE_TOP)
 *  - position 3 and below    -> item_podium.xml      (VIEW_TYPE_NORMAL)
 */
class PodiumAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var scores = emptyList<ScoreEntity>()

    companion object {
        private const val VIEW_TYPE_TOP = 0
        private const val VIEW_TYPE_NORMAL = 1
        private const val TOP_COUNT = 3
    }

    // ViewHolder for the top 3 card (item_podium_top.xml)
    class TopViewHolder(val binding: ItemPodiumTopBinding) : RecyclerView.ViewHolder(binding.root)

    // ViewHolder for the normal row (item_podium.xml)
    class PodiumViewHolder(val binding: ItemPodiumBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun submit(newScores: List<ScoreEntity>) {
        scores = newScores
        notifyDataSetChanged()
    }

    // Decides which layout a position uses
    override fun getItemViewType(position: Int): Int =
        if (position < TOP_COUNT) VIEW_TYPE_TOP else VIEW_TYPE_NORMAL

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_TOP) {
            TopViewHolder(ItemPodiumTopBinding.inflate(inflater, parent, false))
        } else {
            PodiumViewHolder(ItemPodiumBinding.inflate(inflater, parent, false))
        }
    }

    override fun getItemCount() = scores.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = scores[position]
        when (holder) {
            is TopViewHolder -> bindTop(holder, item, position)
            is PodiumViewHolder -> bindNormal(holder, item, position)
        }
    }

    private fun bindTop(holder: TopViewHolder, item: ScoreEntity, position: Int) {
        val b = holder.binding
        val context = b.root.context

        val (circle, colorRes) = when (position) {
            0 -> R.drawable.bg_rank_gold to R.color.gold
            1 -> R.drawable.bg_rank_silver to R.color.silver
            else -> R.drawable.bg_rank_bronze to R.color.bronze
        }
        val medalColor = ContextCompat.getColor(context, colorRes)

        b.tvRank.text = (position + 1).toString()
        b.tvRank.setBackgroundResource(circle)
        b.tvName.text = item.playerName
        b.tvDetail.text = "${item.correctCount} correct · ${item.wrongCount} wrong"
        b.tvPoints.text = item.score.toString()
        b.cardTop.strokeColor = medalColor
        b.ivTrophy.imageTintList = ColorStateList.valueOf(medalColor)
    }

    private fun bindNormal(holder: PodiumViewHolder, item: ScoreEntity, position: Int) {
        val b = holder.binding
        b.tvRank.text = (position + 1).toString()
        b.tvName.text = item.playerName
        b.tvPoints.text = item.score.toString()
        b.tvRank.setBackgroundResource(R.drawable.bg_rank_default)
    }
}