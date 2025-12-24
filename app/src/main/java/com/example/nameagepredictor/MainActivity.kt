package com.example.nameagepredictor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nameagepredictor.data.Repository
import com.example.nameagepredictor.data.local.AppDatabase
import com.example.nameagepredictor.data.remote.AgifyService
import com.example.nameagepredictor.navigation.NavRoutes
import com.example.nameagepredictor.navigation.resultRoute
import com.example.nameagepredictor.ui.screens.*
import com.example.nameagepredictor.ui.theme.NameAgePredictorTheme
import com.example.nameagepredictor.viewmodel.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Skapa databas + API
        val db = AppDatabase.get(this)
        val api = Retrofit.Builder()
            .baseUrl(AgifyService.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AgifyService::class.java)

        val repo = Repository(api, db.favoriteDao())

        setContent {
            NameAgePredictorTheme {
                val nav = rememberNavController()

                val resultVmFactory = remember { vmFactory { ResultViewModel(repo) } }
                val favoritesVmFactory = remember { vmFactory { FavoritesViewModel(repo) } }

                NavHost(navController = nav, startDestination = NavRoutes.START) {

                    // Startskärmen
                    composable(NavRoutes.START) {
                        StartScreen(onGoResult = { name, uri ->
                            nav.navigate(resultRoute(name, uri))
                        })
                    }

                    // Resultatskärmen
                    composable(
                        route = "${NavRoutes.RESULT}?name={name}&photoUri={photoUri}",
                        arguments = listOf(
                            navArgument("name") { type = NavType.StringType },
                            navArgument("photoUri") { type = NavType.StringType }
                        )
                    ) { backStack ->
                        val name = backStack.arguments?.getString("name") ?: ""
                        val uri = backStack.arguments?.getString("photoUri") ?: ""
                        val vm: ResultViewModel = viewModel(factory = resultVmFactory)
                        ResultScreen(
                            name = name,
                            photoUri = uri,
                            vm = vm,
                            onBack = { nav.popBackStack() },
                            onOpenFavorites = { nav.navigate(NavRoutes.FAVORITES) }
                        )
                    }

                    // Favoritskärmen
                    composable(NavRoutes.FAVORITES) {
                        val vm: FavoritesViewModel = viewModel(factory = favoritesVmFactory)
                        FavoritesScreen(vm = vm, onBack = { nav.popBackStack() })
                    }
                }
            }
        }
    }
}

// Hjälp-funktion för att skapa ViewModel utan Hilt
private fun <T : ViewModel> vmFactory(block: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        override fun <T2 : ViewModel> create(modelClass: Class<T2>): T2 {
            @Suppress("UNCHECKED_CAST")
            return block() as T2
        }
    }
