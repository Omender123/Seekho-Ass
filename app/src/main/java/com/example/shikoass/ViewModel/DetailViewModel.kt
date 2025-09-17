package com.example.shikoass.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shikoass.DataModels.Anime
import com.example.shikoass.Repositories.AnimeRepository
import com.example.shikoass.Utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: AnimeRepository
) : ViewModel() {

    private val _anime = MutableLiveData<Anime?>()
    val anime: LiveData<Anime?> = _anime

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadAnimeDetail(animeId: Int) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            when (val result = repository.getAnimeDetail(animeId)) {
                is Resource.Success -> {
                    _anime.value = result.data
                    _loading.value = false
                }
                is Resource.Error -> {
                    _error.value = result.message
                    _loading.value = false
                }
                else -> {}
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
