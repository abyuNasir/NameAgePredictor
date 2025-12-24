package com.example.nameagepredictor.data

import com.example.nameagepredictor.data.local.Favorite
import com.example.nameagepredictor.data.local.FavoriteDao
import com.example.nameagepredictor.data.remote.AgifyService

class Repository(
    private val api: AgifyService,
    private val dao: FavoriteDao
) {
    // Hämta data från API:t
    suspend fun predict(name: String) = api.predictAge(name)

    // Lagra och läsa favoriter lokalt
    fun favoritesFlow() = dao.observeAll()
    suspend fun saveFavorite(f: Favorite) = dao.insert(f)
    suspend fun deleteFavorite(f: Favorite) = dao.delete(f)
}
