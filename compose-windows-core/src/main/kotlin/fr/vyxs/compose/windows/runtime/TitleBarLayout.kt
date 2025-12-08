package fr.vyxs.compose.windows.runtime

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Layout interne pour la barre de titre avec 3 slots: start, center, end.
 * Le slot center est centré horizontalement, start est aligné à gauche, end à droite.
 */
@Composable
internal fun TitleBarLayout(
    modifier: Modifier = Modifier,
    startContent: (@Composable () -> Unit)? = null,
    centerContent: (@Composable () -> Unit)? = null,
    endContent: (@Composable () -> Unit)? = null
) {
    Box(modifier = modifier) {
        // Start slot (aligné à gauche)
        if (startContent != null) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically
            ) {
                startContent()
            }
        }

        // Center slot (centré)
        if (centerContent != null) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically
            ) {
                centerContent()
            }
        }

        // End slot (aligné à droite)
        if (endContent != null) {
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                endContent()
            }
        }
    }
}
