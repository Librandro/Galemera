package com.sosauce.cinnamon.core.ui.components.searchbars

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sosauce.cinnamon.R
import com.sosauce.cinnamon.app.navigation.Screen
import com.sosauce.cinnamon.core.ui.components.ScreenSelection

@Composable
fun CuteSearchbar2(
    modifier: Modifier = Modifier,
    textFieldState: TextFieldState = rememberTextFieldState(),
    sortingMenu: @Composable (() -> Unit)? = null,
    navigationButton: @Composable (() -> Unit)? = null,
    fab: @Composable (() -> Unit)? = null,
    backButton: @Composable (() -> Unit)? = null,
    barModifier: Modifier = Modifier,
    fabRowModifier: Modifier = Modifier,
    onNavigate: (Screen) -> Unit,
    onCapture: () -> Unit = {},
    onModeChange: (String) -> Unit = {},
) {
    Column(
        modifier = modifier
            .navigationBarsPadding()
            .fillMaxWidth(0.9f)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column {
            Row(
                modifier = fabRowModifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                navigationButton?.invoke()
                Spacer(Modifier.weight(1f))
                fab?.invoke()
            }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = 8.dp,
                modifier = barModifier
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            var selected by remember { mutableStateOf("Photo") }
                            listOf("Vidéo" to R.drawable.videocam, "Photo" to R.drawable.add_photo, "Égoportrait" to R.drawable.eye).forEach { (label, icon) ->
                                val isSelected = selected == label
                                val weight by animateFloatAsState(
                                    targetValue = if (isSelected) 2.2f else 1f,
                                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                                )
                                Button(
                                    onClick = { if (isSelected) onCapture() else { selected = label; onModeChange(label) } },
                                    modifier = Modifier.weight(weight),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    if (isSelected) Text(label) else Icon(painter = painterResource(icon), contentDescription = label)
                                }
                            }
                            IconButton(
                                onClick = { onNavigate(com.sosauce.cinnamon.app.navigation.Screen.Settings) },
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(
                                    painter = painterResource(com.sosauce.cinnamon.R.drawable.settings_filled),
                                    contentDescription = stringResource(com.sosauce.cinnamon.R.string.settings)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        navigationButton?.invoke()
                        SharedTransitionLayout(modifier = Modifier.weight(1f)) {
                            ScreenSelection(
                                onNavigate = onNavigate,
                                dismiss = {}
                            )
                        }
                    }
                }
            }
        }
    }
}
