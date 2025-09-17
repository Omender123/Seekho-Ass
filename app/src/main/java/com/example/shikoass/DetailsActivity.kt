package com.example.shikoass

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.bumptech.glide.Glide
import com.example.shikoass.DataModels.Anime
import com.example.shikoass.ViewModel.DetailViewModel
import com.example.shikoass.databinding.ActivityDetailsBinding
import com.example.shikoass.databinding.ActivityMainBinding
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class DetailsActivity : AppCompatActivity() {
    private var _binding: ActivityDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels()
    private var exoPlayer: ExoPlayer? = null
    private var animeId: Int = -1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityDetailsBinding.inflate(layoutInflater)
        val view: View = binding.root
        setContentView(view)
        animeId = intent.getIntExtra("animeId", -1)

        setupToolbar()
        observeViewModel()

        if (animeId != -1) {
            viewModel.loadAnimeDetail(animeId)
        } else {
            showErrorAndExit("Invalid anime ID")
        }

    }

    private fun setupToolbar() {
        binding.toolbar.setOnClickListener {
            onBackPressed()
        }
    }

    private fun observeViewModel() {
        viewModel.anime.observe(this) { anime ->
            anime?.let {
                bindAnimeData(it)
                binding.collapsingToolbar.title = it.title
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.contentLayout.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(this) { errorMessage ->
            errorMessage?.let {
                showErrorSnackbar(it)
                viewModel.clearError()
            }
        }
    }

    private fun bindAnimeData(anime: Anime) {
        binding.apply {
            textTitle.text = anime.title
            textSynopsis.text = anime.synopsis ?: getString(R.string.no_synopsis_available)

            // Update chips
            chipRating.text = if (anime.score != null) "★ ${anime.score}" else "Not rated"
            textEpisodes.text = "${anime.episodes ?: "?"} Episodes"
            textYear.text = anime.year?.toString() ?: "Unknown"

            // Info section
            textStatus.text = "Status: ${anime.status ?: "Unknown"}"
            textDuration.text = "Duration: ${anime.duration ?: "Unknown"}"
            textStudios.text =
                "Studios: ${anime.studios?.joinToString(", ") { it.name } ?: "Unknown"}"

            // Setup genres
            setupGenres(anime)

            // Handle trailer or poster
            setupMediaPlayer(anime)

            // Setup favorite button
            setupFavoriteButton()
        }
    }

    private fun setupGenres(anime: Anime) {
        val flexboxLayout = binding.flexboxGenres
        flexboxLayout.removeAllViews()

        anime.genres?.forEach { genre ->
            val chip = Chip(this).apply {
                text = genre.name
                isClickable = false
                isCheckable = false
                setChipBackgroundColorResource(R.color.chip_background)
            }
            flexboxLayout.addView(chip)
        } ?: run {
            // If no genres, show default text
            binding.textGenres.text = "Genres: Unknown"
            binding.textGenres.visibility = View.VISIBLE
            flexboxLayout.visibility = View.GONE
        }
    }

    private fun setupMediaPlayer(anime: Anime) {
        val trailerUrl = anime.trailer?.embedUrl

        if (!trailerUrl.isNullOrEmpty()) {
            // Show video player
            binding.playerView.visibility = View.GONE
            binding.imagePoster.visibility = View.GONE
            binding.webview.visibility = View.VISIBLE

            initializePlayer(trailerUrl)
        } else {
            // Show poster image
            binding.playerView.visibility = View.GONE
            binding.imagePoster.visibility = View.VISIBLE
            binding.webview.visibility = View.GONE

            val imageUrl = anime.images?.jpg?.largeImageUrl ?: anime.images?.jpg?.imageUrl
            imageUrl?.let { url ->
                Glide.with(this)
                    .load(url)
                    .placeholder(R.drawable.placeholder_anime)
                    .error(R.drawable.placeholder_anime)
                    .centerCrop()
                    .into(binding.imagePoster)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun initializePlayer(videoUrl: String) {
        binding.webview.settings.javaScriptEnabled = true
        binding.webview.settings.domStorageEnabled = true
        binding.webview.settings.loadWithOverviewMode = true
        binding.webview.settings.useWideViewPort = true

        binding.webview.webChromeClient = WebChromeClient()
        binding.webview.webViewClient = WebViewClient()

        binding.webview.loadUrl(videoUrl)

//        exoPlayer = ExoPlayer.Builder(this).build().apply {
//            addListener(object : Player.Listener {
//                override fun onPlayerError(error: PlaybackException) {
//                    // Fallback to poster image on error
//                    binding.playerView.visibility = View.GONE
//                    binding.imagePoster.visibility = View.VISIBLE
//                }
//            })
//        }
//
//        binding.playerView.player = exoPlayer
//
//        val mediaItem = MediaItem.fromUri(Uri.parse(videoUrl))
//        exoPlayer?.setMediaItem(mediaItem)
//        exoPlayer?.prepare()
    }

    private fun setupFavoriteButton() {
        binding.fabFavorite.setOnClickListener {
            // TODO: Implement favorite functionality
            showSnackbar("Favorite functionality coming soon!")
        }
    }

    private fun showErrorSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAction("Retry") {
                viewModel.loadAnimeDetail(animeId)
            }
            .setActionTextColor(resources.getColor(R.color.white, null))
            .show()
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun showErrorAndExit(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAction("Go Back") {onBackPressed() }
            .show()
    }

    override fun onStart() {
        super.onStart()
       // exoPlayer?.playWhenReady = false
    }

    override fun onStop() {
        super.onStop()
       // exoPlayer?.playWhenReady = false
    }

    override fun onDestroy() {
        super.onDestroy()
//        exoPlayer?.release()
//        exoPlayer = null
        _binding = null
    }
}