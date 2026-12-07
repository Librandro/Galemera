package com.sosauce.cinnamon.features.favorites.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sosauce.cinnamon.core.ui.components.searchbars.CuteSearchbar2

@Composable
fun FavoritesScreen(onNavigate: (com.sosauce.cinnamon.app.navigation.Screen) -> Unit = {}) {
    Box(Modifier.fillMaxSize()) {
        Text("Favoris", modifier = Modifier.align(Alignment.Center))
        CuteSearchbar2(onNavigate = onNavigate, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
    }
}
