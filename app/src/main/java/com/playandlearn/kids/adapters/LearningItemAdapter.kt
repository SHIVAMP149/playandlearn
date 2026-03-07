package com.playandlearn.kids.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.playandlearn.kids.R
import com.playandlearn.kids.databinding.ItemLearningBinding
import com.playandlearn.kids.models.LearningItem

class LearningItemAdapter(
    private val items: List<LearningItem>,
    private val onItemClick: (LearningItem) -> Unit
) : RecyclerView.Adapter<LearningItemAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemLearningBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LearningItem, position: Int) {
            binding.tvEmoji.text = item.emoji
            binding.tvName.text = item.name
            if (item.backgroundColor != 0) {
                binding.cardItem.setCardBackgroundColor(item.backgroundColor)
            }
            binding.root.setOnClickListener {
                val pulseAnim = AnimationUtils.loadAnimation(binding.root.context, R.anim.bounce)
                binding.root.startAnimation(pulseAnim)
                onItemClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLearningBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size
}
