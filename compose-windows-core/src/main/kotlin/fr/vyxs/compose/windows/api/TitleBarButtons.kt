package fr.vyxs.compose.windows.api

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import fr.vyxs.compose.windows.runtime.lighter
import fr.vyxs.compose.windows.runtime.tintRed

/**
 * Bouton générique pour la barre de titre avec hover/press feedback.
 *
 * @param onClick Action à exécuter au clic
 * @param modifier Modifier pour personnaliser le bouton
 * @param width Largeur du bouton (défaut: 46.dp)
 * @param height Hauteur du bouton (défaut: 40.dp, correspond à titleBarHeight par défaut)
 * @param backgroundColor Couleur de fond normale
 * @param hoverBackgroundColor Couleur de fond au survol
 * @param pressedBackgroundColor Couleur de fond quand pressé
 * @param content Contenu du bouton (icône, texte, etc.)
 */
@Composable
fun TitleBarButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 46.dp,
    height: Dp = 40.dp,
    backgroundColor: Color = LocalTitleBarColor.current,
    hoverBackgroundColor: Color = backgroundColor.lighter(0.10f),
    pressedBackgroundColor: Color = backgroundColor.lighter(0.18f),
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()

    val fill = when {
        pressed -> pressedBackgroundColor
        hovered -> hoverBackgroundColor
        else -> backgroundColor
    }

    Box(
        modifier = modifier
            .size(width, height)
            .background(fill)
            .hoverable(interaction)
            .pointerInput(onClick) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Bouton Minimize pour la barre de titre.
 * Utilise automatiquement LocalWindowsAppController pour l'action.
 *
 * @param modifier Modifier pour personnaliser le bouton
 * @param backgroundColor Couleur de fond normale (défaut: couleur de la title bar)
 * @param content Contenu du bouton (icône). Par défaut, affiche un trait horizontal.
 */
@Composable
fun MinimizeButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalTitleBarColor.current,
    hoverBackgroundColor: Color = backgroundColor.lighter(0.10f),
    pressedBackgroundColor: Color = backgroundColor.lighter(0.18f),
    content: @Composable () -> Unit
) {
    val controller = LocalWindowsAppController.current

    TitleBarButton(
        onClick = { controller?.minimize() },
        modifier = modifier,
        backgroundColor = backgroundColor,
        hoverBackgroundColor = hoverBackgroundColor,
        pressedBackgroundColor = pressedBackgroundColor,
        content = content
    )
}

/**
 * Bouton Maximize/Restore pour la barre de titre.
 * Utilise automatiquement LocalWindowsAppController pour l'action.
 *
 * @param modifier Modifier pour personnaliser le bouton
 * @param backgroundColor Couleur de fond normale (défaut: couleur de la title bar)
 * @param content Contenu du bouton (icône). Par défaut, affiche un carré.
 */
@Composable
fun MaximizeButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalTitleBarColor.current,
    hoverBackgroundColor: Color = backgroundColor.lighter(0.10f),
    pressedBackgroundColor: Color = backgroundColor.lighter(0.18f),
    content: @Composable () -> Unit
) {
    val controller = LocalWindowsAppController.current

    TitleBarButton(
        onClick = { controller?.toggleMaximize() },
        modifier = modifier,
        backgroundColor = backgroundColor,
        hoverBackgroundColor = hoverBackgroundColor,
        pressedBackgroundColor = pressedBackgroundColor,
        content = content
    )
}

/**
 * Bouton Close pour la barre de titre.
 * Utilise automatiquement LocalWindowsAppController pour l'action.
 * Par défaut, le hover a une teinte rouge (comportement Windows standard).
 *
 * @param modifier Modifier pour personnaliser le bouton
 * @param backgroundColor Couleur de fond normale (défaut: couleur de la title bar)
 * @param content Contenu du bouton (icône). Par défaut, affiche une croix.
 */
@Composable
fun CloseButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = LocalTitleBarColor.current,
    hoverBackgroundColor: Color = backgroundColor.tintRed().lighter(0.10f),
    pressedBackgroundColor: Color = backgroundColor.tintRed().lighter(0.18f),
    content: @Composable () -> Unit
) {
    val controller = LocalWindowsAppController.current

    TitleBarButton(
        onClick = { controller?.close() },
        modifier = modifier,
        backgroundColor = backgroundColor,
        hoverBackgroundColor = hoverBackgroundColor,
        pressedBackgroundColor = pressedBackgroundColor,
        content = content
    )
}
