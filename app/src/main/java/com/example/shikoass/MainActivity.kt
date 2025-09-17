package com.example.shikoass

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shikoass.Adapter.AnimeAdapter
import com.example.shikoass.ViewModel.HomeViewModel
import com.example.shikoass.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var animeAdapter: AnimeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        val view: View = binding.root
        setContentView(view)


        setupRecyclerView()
        setupSwipeRefresh()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        animeAdapter = AnimeAdapter(
            onItemClick = { anime ->
                val i = Intent(this@MainActivity, DetailsActivity::class.java)

                i.putExtra("animeId", anime.malId)

                startActivity(i)
            },
            showImages = true // Can be toggled based on legal constraints
        )

        binding.recyclerView.apply {
            adapter = animeAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)

            // Add item decoration for spacing
            addItemDecoration(androidx.recyclerview.widget.DividerItemDecoration(
                this@MainActivity,
                androidx.recyclerview.widget.DividerItemDecoration.VERTICAL
            ))
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.apply {
            setColorSchemeResources(
                R.color.purple_200,
                R.color.purple_500,
                R.color.purple_700
            )
            setOnRefreshListener {
                viewModel.refreshAnime()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.animeList.observe(this@MainActivity) { animeList ->
            animeAdapter.submitList(animeList)
            updateEmptyState(animeList.isEmpty())
        }

        viewModel.loading.observe(this@MainActivity) { isLoading ->
            binding.swipeRefresh.isRefreshing = isLoading
        }

        viewModel.error.observe(this@MainActivity) { errorMessage ->
            errorMessage?.let {
                showErrorSnackbar(it)
                viewModel.clearError()
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showErrorSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAction("Retry") {
                viewModel.refreshAnime()
            }
            .setActionTextColor(resources.getColor(R.color.white, null))
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}