package com.example.nameagepredictor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nameagepredictor.data.Repository
import com.example.nameagepredictor.data.local.Favorite
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(private val repo: Repository) : ViewModel() {

    val favorites = repo.favoritesFlow().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun delete(f: Favorite) {
        viewModelScope.launch { repo.deleteFavorite(f) }
    }
}
