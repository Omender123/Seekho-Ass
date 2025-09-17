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
class HomeViewModel @Inject constructor(
    private val repository: AnimeRepository
) : ViewModel() {

    val animeList: LiveData<List<Anime>> = repository.getAllAnime()

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        refreshAnime()
    }

    fun refreshAnime() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            when (val result = repository.refreshAnime()) {
                is Resource.Success -> {
                    _loading.value = false
                }
                is Resource.Error -> {
                    _loading.value = false
                    _error.value = result.message
                }
                else -> {}
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}