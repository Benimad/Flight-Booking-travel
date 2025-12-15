package com.example.kidslearning.ui.adapters

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.kidslearning.R
import com.example.kidslearning.data.models.Letter
import com.example.kidslearning.databinding.ItemLetterTileBinding
import com.example.kidslearning.utils.AnimationHelper
import com.example.kidslearning.utils.ColorUtils
import com.example.kidslearning.utils.HapticFeedbackHelper

/**
 * Enhanced Adapter for displaying letters in a grid with animations
 * Uses rainbow colors and provides tactile feedback
 */
class LetterAdapter(
    private val onLetterClick: (Letter) -> Unit
) : ListAdapter<Letter, LetterAdapter.LetterViewHolder>(LetterDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LetterViewHolder {
        val binding = ItemLetterTileBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LetterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LetterViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class LetterViewHolder(
        private val binding: ItemLetterTileBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(letter: Letter, position: Int) {
            // Set letter text
            binding.letterText.text = letter.character

            // Use ColorUtils for rainbow colors
            val color = ColorUtils.getRainbowColor(position)
            binding.colorBackground.setBackgroundColor(color)

            // For now, hide status icon (will be shown when progress tracking is integrated)
            // Future: integrate with LetterProgress to show learning status
            binding.statusIcon.visibility = View.GONE

            // Enhanced click listener with animations and haptic feedback
            binding.root.setOnClickListener {
                AnimationHelper.pulse(it)
                HapticFeedbackHelper.mediumTap(it)
                onLetterClick(letter)
            }

            // Touch feedback animations
            binding.root.setOnTouchListener { view, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        AnimationHelper.scaleDownButton(view.context, view)
                        HapticFeedbackHelper.lightTap(view)
                    }

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        AnimationHelper.scaleUpButton(view.context, view)
                    }
                }
                false // Return false to allow click event to propagate
            }

            // Entry animation for new items
            animateEntry()
        }

        private fun animateEntry() {
            // Stagger animation based on position
            binding.root.alpha = 0f
            binding.root.scaleX = 0.8f
            binding.root.scaleY = 0.8f

            binding.root.postDelayed({
                binding.root.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .start()
            }, (bindingAdapterPosition * 50L).coerceAtMost(1000L))
        }
    }

    class LetterDiffCallback : DiffUtil.ItemCallback<Letter>() {
        override fun areItemsTheSame(oldItem: Letter, newItem: Letter): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Letter, newItem: Letter): Boolean {
            return oldItem == newItem
        }
    }
}
