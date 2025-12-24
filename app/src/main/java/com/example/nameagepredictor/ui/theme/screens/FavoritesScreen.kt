package com.example.nameagepredictor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.nameagepredictor.data.local.Favorite
import com.example.nameagepredictor.viewmodel.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    vm: FavoritesViewModel,
    onBack: () -> Unit
) {
    val items by vm.favorites.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoriter") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Tillbaka")
                    }
                }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Column(Modifier.padding(padding).padding(16.dp)) {
                Text("Inga favoriter sparade än.")
            }
        } else {
            LazyColumn(
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                items(items) { fav ->
                    FavoriteCard(fav, onDelete = { vm.delete(fav) })
                }
            }
        }
    }
}

@Composable
fun FavoriteCard(f: Favorite, onDelete: () -> Unit) {
    Card {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AsyncImage(model = f.photoUri, contentDescription = null, modifier = Modifier.fillMaxWidth().height(180.dp))
            Text("Namn: ${f.name}")
            Text("Ålder: ${f.age ?: "-"}   •   Count: ${f.count ?: "-"}")
            OutlinedButton(onClick = onDelete) { Text("Ta bort") }
        }
    }
}
