package com.sosauce.cinnamon.app.navigation

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.sosauce.cinnamon.core.ui.components.searchbars.CuteSearchbar2
import com.sosauce.cinnamon.core.utils.LocalScreen
import com.sosauce.cinnamon.features.camera.presentation.CameraScreen
import com.sosauce.cinnamon.features.favorites.presentation.FavoritesScreen
import com.sosauce.cinnamon.features.gallery.presentation.GalleryScreen

@Composable
fun Nav(intent: Intent?) {
    val backStack = rememberNavBackStack(Screen.Camera)
    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            entry<Screen.Camera> { key ->
                CompositionLocalProvider(LocalScreen provides key) {
                    CameraScreen(onNavigate = { backStack.add(it) })
                }
            }
            entry<Screen.Gallery> { key ->
                CompositionLocalProvider(LocalScreen provides key) {
                    GalleryScreen(onNavigate = { backStack.add(it) })
                }
            }
            entry<Screen.Favorites> { key ->
                CompositionLocalProvider(LocalScreen provides key) {
                    FavoritesScreen(onNavigate = { backStack.add(it) })
                }
            }
            entry<Screen.Settings> { key ->
                CompositionLocalProvider(LocalScreen provides key) {
                    Box(Modifier.fillMaxSize()) {
                        Text("Paramètres", modifier = Modifier.align(Alignment.Center))
                        CuteSearchbar2(
                            onNavigate = { backStack.add(it) },
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).navigationBarsPadding()
                        )
                    }
                }
            }
        }
    )
}
