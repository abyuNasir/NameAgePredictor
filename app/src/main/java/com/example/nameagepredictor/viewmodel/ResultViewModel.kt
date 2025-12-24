package com.example.nameagepredictor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nameagepredictor.data.Repository
import com.example.nameagepredictor.data.local.Favorite
import com.example.nameagepredictor.data.remote.AgifyResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ResultUiState(
    val loading: Boolean = false,
    val name: String = "",
    val photoUri: String = "",
    val data: AgifyResponse? = null,
    val error: String? = null
)

class ResultViewModel(private val repo: Repository) : ViewModel() {
    private val _state = MutableStateFlow(ResultUiState())
    val state: StateFlow<ResultUiState> = _state

    fun load(name: String, photoUri: String) {
        _state.value = _state.value.copy(loading = true, name = name, photoUri = photoUri, error = null)
        viewModelScope.launch {
            try {
                val res = repo.predict(name)
                _state.value = _state.value.copy(loading = false, data = res)
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Något gick fel")
            }
        }
    }

    fun saveFavorite() {
        val s = _state.value
        val d = s.data ?: return
        viewModelScope.launch {
            repo.saveFavorite(
                Favorite(
                    name = s.name,
                    age = d.age,
                    count = d.count,
                    photoUri = s.photoUri
                )
            )
        }
    }
}
