package com.example.nameagepredictor.navigation

import android.net.Uri

object NavRoutes {
    const val START = "start"
    const val RESULT = "result"
    const val FAVORITES = "favorites"
}

// Hjälpfunktion för att skapa rutt med parametrar
fun resultRoute(name: String, photoUri: String): String {
    return "result?name=${Uri.encode(name)}&photoUri=${Uri.encode(photoUri)}"
}
