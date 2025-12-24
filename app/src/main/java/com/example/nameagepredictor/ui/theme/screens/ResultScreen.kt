package com.example.nameagepredictor.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.nameagepredictor.viewmodel.ResultViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    name: String,
    photoUri: String,
    vm: ResultViewModel,
    onBack: () -> Unit,
    onOpenFavorites: () -> Unit
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) {
        vm.load(name, photoUri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resultat") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tillbaka")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenFavorites) {
                        Icon(Icons.Default.Favorite, contentDescription = "Favoriter")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = photoUri,
                contentDescription = null,
                modifier = Modifier
                    .size(200.dp)
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                state.loading -> Text("Laddar resultat...", textAlign = TextAlign.Center)
                state.error != null -> Text(
                    "Fel: ${state.error}",
                    color = MaterialTheme.colorScheme.error
                )
                state.data != null -> {
                    val data = state.data!! // ✅ Viktigt: tvingar icke-null så cast-problemet försvinner
                    Text(
                        text = "Namn: ${state.name}\nÅlder: ${data.age}\nAntal: ${data.count}",
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(onClick = { vm.saveFavorite() }) {
                        Text("Lägg till i favoriter ❤️")
                    }
                }
            }
        }
    }
}
