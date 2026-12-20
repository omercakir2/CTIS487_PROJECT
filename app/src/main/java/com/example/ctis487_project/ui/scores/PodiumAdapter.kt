package com.example.ctis487_project.ui.scores

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ctis487_project.R
import com.example.ctis487_project.data.model.ScoreEntity
import com.example.ctis487_project.databinding.ItemPodiumBinding

class PodiumAdapter : RecyclerView.Adapter<PodiumAdapter.PodiumViewHolder>() {

    private var scores = emptyList<ScoreEntity>()

    class PodiumViewHolder(val binding: ItemPodiumBinding) : RecyclerView.ViewHolder(binding.root)


    fun submit(newScores: List<ScoreEntity>) {
        scores = newScores
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PodiumViewHolder {
        val binding = ItemPodiumBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PodiumViewHolder(binding)
    }

    override fun getItemCount() = scores.size

    override fun onBindViewHolder(holder: PodiumViewHolder, position: Int) {
        val item = scores[position]
        val b = holder.binding
        b.tvRank.text = (position + 1).toString()
        b.tvName.text = item.playerName
        b.tvPoints.text = item.score.toString()
        b.tvRank.setBackgroundResource(
            when (position) {
                0 -> R.drawable.bg_rank_gold
                1 -> R.drawable.bg_rank_silver
                2 -> R.drawable.bg_rank_bronze
                else -> R.drawable.bg_rank_default
            }
        )
    }
}