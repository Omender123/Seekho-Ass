package com.example.shikoass.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.shikoass.DataModels.Anime
import com.example.shikoass.R
import com.example.shikoass.databinding.ItemAnimeBinding


class AnimeAdapter(
    private val onItemClick: (Anime) -> Unit,
    private val showImages: Boolean = true // For legal constraint handling
) : ListAdapter<Anime, AnimeAdapter.AnimeViewHolder>(AnimeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimeViewHolder {
        val binding = ItemAnimeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AnimeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AnimeViewHolder, position: Int) {
        val anime = getItem(position)
        holder.bind(anime)
    }

    inner class AnimeViewHolder(private val binding: ItemAnimeBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(anime: Anime) {
            binding.textTitle.text = anime.title
            binding.textEpisodes.text = if (anime.episodes != null) "${anime.episodes} episodes" else "Unknown episodes"
            binding.textRating.text = if (anime.score != null) "★ ${anime.score}" else "Not rated"

            if (showImages && anime.images?.jpg?.imageUrl != null) {
                Glide.with(binding.root.context)
                    .load(anime.images.jpg.imageUrl)
                    .placeholder(R.drawable.placeholder_anime)
                    .error(R.drawable.placeholder_anime)
                    .into(binding.imageAnime)
            } else {
                // Handle legal constraint - hide images
                binding.imageAnime.setImageResource(R.drawable.placeholder_anime)
            }

            binding.root.setOnClickListener {
                onItemClick(anime)
            }
        }
    }

    class AnimeDiffCallback : DiffUtil.ItemCallback<Anime>() {
        override fun areItemsTheSame(oldItem: Anime, newItem: Anime): Boolean {
            return oldItem.malId == newItem.malId
        }

        override fun areContentsTheSame(oldItem: Anime, newItem: Anime): Boolean {
            return oldItem == newItem
        }
    }
}