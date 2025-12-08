package fr.vyxs.compose.windows.api

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposePanel
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import com.formdev.flatlaf.FlatDarkLaf
import fr.vyxs.compose.windows.runtime.TitleBarLayout
import java.awt.Dimension
import java.awt.Frame
import javax.swing.JFrame
import javax.swing.SwingUtilities
import javax.swing.UIManager
import kotlin.math.roundToInt

// ═══════════════════════════════════════════════════════════════════════════════
// DSL Marker
// ═══════════════════════════════════════════════════════════════════════════════

@DslMarker
annotation class WindowsDecorationsDsl

// ═══════════════════════════════════════════════════════════════════════════════
// CompositionLocal pour le contrôle de la fenêtre
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Controller exposé via CompositionLocal pour interagir avec la fenêtre
 * depuis n'importe quel composable de l'application.
 */
@Stable
class WindowsAppController internal constructor(
    private val closeAction: () -> Unit,
    private val isClosingState: State<Boolean>,
    private val minimizeAction: () -> Unit,
    private val toggleMaximizeAction: () -> Unit
) {
    fun close() = closeAction()
    val isClosing: Boolean by isClosingState
    fun minimize() = minimizeAction()
    fun toggleMaximize() = toggleMaximizeAction()
}

/**
 * CompositionLocal fournissant l'accès au contrôleur de fenêtre.
 */
val LocalWindowsAppController: ProvidableCompositionLocal<WindowsAppController?> =
    staticCompositionLocalOf { null }

/**
 * CompositionLocal pour la couleur de la barre de titre.
 */
val LocalTitleBarColor: ProvidableCompositionLocal<Color> =
    staticCompositionLocalOf { Color(0xFF202020) }

// ═══════════════════════════════════════════════════════════════════════════════
// Configuration de la fenêtre (DSL)
// ═══════════════════════════════════════════════════════════════════════════════

@WindowsDecorationsDsl
class WindowsDecorationsConfig internal constructor() {
    var title: String = "App"

    var width: Int = 900
        set(value) {
            val v = value.coerceAtLeast(0)
            field = if (minWidth != null) v.coerceAtLeast(minWidth!!) else v
        }

    var height: Int = 600
        set(value) {
            val v = value.coerceAtLeast(0)
            field = if (minHeight != null) v.coerceAtLeast(minHeight!!) else v
        }

    var minWidth: Int? = null
        set(value) {
            val v = value?.coerceAtLeast(0)
            field = v
            if (v != null && width < v) width = v
        }

    var minHeight: Int? = null
        set(value) {
            val v = value?.coerceAtLeast(0)
            field = v
            if (v != null && height < v) height = v
        }

    var resizable: Boolean = true
    var cornerRadius: Dp = 2.dp
    var titleBarColor: Color = Color(0xFF202020)
    var titleBarHeight: Dp = 40.dp

    fun title(value: String) { title = value }
    fun size(w: Int, h: Int) { width = w; height = h }
    fun size(w: Dp, h: Dp) { size(w.value.roundToInt(), h.value.roundToInt()) }
    fun minSize(w: Int, h: Int) { minWidth = w; minHeight = h }
    fun minSize(w: Dp, h: Dp) { minSize(w.value.roundToInt(), h.value.roundToInt()) }
    fun minWidth(px: Int) { minWidth = px }
    fun minHeight(px: Int) { minHeight = px }
    fun resizable(value: Boolean) { resizable = value }
    fun cornerRadius(radius: Dp) { cornerRadius = radius }
    fun titleBarColor(color: Color) { titleBarColor = color }
    fun titleBarHeight(height: Dp) { titleBarHeight = height }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Actions natives de la fenêtre
// ═══════════════════════════════════════════════════════════════════════════════

@Stable
class WindowActions internal constructor(
    val minimize: () -> Unit,
    val toggleMaximize: () -> Unit,
    val close: () -> Unit
)

// ═══════════════════════════════════════════════════════════════════════════════
// Scope pour la title bar (slots start/center/end)
// ═══════════════════════════════════════════════════════════════════════════════

@WindowsDecorationsDsl
class TitleBarScope internal constructor(
    val titleBarColor: Color,
    val actions: WindowActions
) {
    internal var startContent: (@Composable () -> Unit)? = null
    internal var centerContent: (@Composable () -> Unit)? = null
    internal var endContent: (@Composable () -> Unit)? = null

    fun start(content: @Composable () -> Unit) { startContent = content }
    fun center(content: @Composable () -> Unit) { centerContent = content }
    fun end(content: @Composable () -> Unit) { endContent = content }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Point d'entrée principal: WindowsDecorations
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * Applique des décorations Windows personnalisées à une fenêtre Compose Desktop.
 * Préserve les comportements natifs Windows (Snap, minimize, maximize, close).
 */
@Composable
fun FrameWindowScope.WindowsDecorations(
    config: WindowsDecorationsConfig.() -> Unit = {},
    titleBar: TitleBarScope.() -> Unit = {},
    content: @Composable () -> Unit
) {
    // Construire la configuration
    val decorationsConfig = remember { WindowsDecorationsConfig().apply(config) }

    // État de fermeture
    val isClosingState = remember { mutableStateOf(false) }

    // Créer les actions (liées à la fenêtre)
    val windowActions = remember(window) {
        WindowActions(
            minimize = {
                (window as? JFrame)?.let { frame ->
                    frame.extendedState = frame.extendedState or Frame.ICONIFIED
                }
            },
            toggleMaximize = {
                (window as? JFrame)?.let { frame ->
                    val state = frame.extendedState
                    frame.extendedState = if ((state and Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH) {
                        Frame.NORMAL
                    } else {
                        Frame.MAXIMIZED_BOTH
                    }
                }
            },
            close = {
                isClosingState.value = true
                window.dispose()
            }
        )
    }

    // Créer le contrôleur (unique par fenêtre)
    val controller = remember(window) {
        WindowsAppController(
            closeAction = windowActions.close,
            isClosingState = isClosingState,
            minimizeAction = windowActions.minimize,
            toggleMaximizeAction = windowActions.toggleMaximize
        )
    }

    // Construire le scope de la title bar
    val titleBarScope = remember(decorationsConfig.titleBarColor, windowActions) {
        TitleBarScope(decorationsConfig.titleBarColor, windowActions).apply(titleBar)
    }

    // Installer la titlebar native FlatLaf avec ComposePanel (une seule fois)
    DisposableEffect(window) {
        val frame = window as? JFrame
        if (frame != null) {
            SwingUtilities.invokeLater {
                // Configurer FlatLaf et la fenêtre
                setupFlatLaf(decorationsConfig)
                applyWindowConfiguration(frame, decorationsConfig)

                // Créer le ComposePanel pour la titlebar
                val titleBarPanel = ComposePanel().apply {
                    val awtColor = java.awt.Color(decorationsConfig.titleBarColor.toArgb(), true)
                    background = awtColor
                    isOpaque = true

                    setContent {
                        CompositionLocalProvider(
                            LocalWindowsAppController provides controller,
                            LocalTitleBarColor provides decorationsConfig.titleBarColor
                        ) {
                            TitleBarLayout(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(decorationsConfig.titleBarColor),
                                startContent = titleBarScope.startContent,
                                centerContent = titleBarScope.centerContent,
                                endContent = titleBarScope.endContent
                            )
                        }
                    }
                }

                // Installer le ComposePanel comme titlebar native FlatLaf
                frame.rootPane.putClientProperty("JRootPane.titleBar", titleBarPanel)
            }
        }

        onDispose {
            // Cleanup si nécessaire
        }
    }

    // Fournir le contrôleur au contenu principal
    CompositionLocalProvider(
        LocalWindowsAppController provides controller,
        LocalTitleBarColor provides decorationsConfig.titleBarColor
    ) {
        // Contenu principal uniquement (pas de titlebar ici)
        Box(Modifier.fillMaxSize()) {
            content()
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Configuration FlatLaf et fenêtre native
// ═══════════════════════════════════════════════════════════════════════════════

private fun setupFlatLaf(config: WindowsDecorationsConfig) {
    System.setProperty("flatlaf.useWindowDecorations", "true")
    FlatDarkLaf.setup()

    val cornerRadiusPx = config.cornerRadius.value.roundToInt()
    UIManager.put("Component.arc", cornerRadiusPx)
    UIManager.put("Button.arc", cornerRadiusPx)
    UIManager.put("TextComponent.arc", cornerRadiusPx)
    UIManager.put("TitlePane.unifiedBackground", true)
}

private fun applyWindowConfiguration(frame: JFrame, config: WindowsDecorationsConfig) {
    frame.title = config.title
    frame.isResizable = config.resizable

    // Contraintes de taille minimale
    val mw = config.minWidth
    val mh = config.minHeight
    if (mw != null || mh != null) {
        frame.minimumSize = Dimension((mw ?: 0).coerceAtLeast(0), (mh ?: 0).coerceAtLeast(0))
    }

    // Taille initiale
    frame.setSize(config.width, config.height)
    frame.setLocationRelativeTo(null)

    // Propriétés du rootPane pour FlatLaf
    val root = frame.rootPane
    val titleBarHeightPx = config.titleBarHeight.value.roundToInt()
    val awtColor = java.awt.Color(config.titleBarColor.toArgb(), true)

    root.putClientProperty("FlatLaf.fullWindowContent", true)
    root.putClientProperty("JRootPane.titleBarShowIcon", false)
    root.putClientProperty("JRootPane.titleBarShowTitle", false)
    root.putClientProperty("JRootPane.titleBarShowIconify", false)
    root.putClientProperty("JRootPane.titleBarShowMaximize", false)
    root.putClientProperty("JRootPane.titleBarShowClose", false)
    root.putClientProperty("JRootPane.titleBarHeight", titleBarHeightPx)
    root.putClientProperty("JRootPane.titleBarBackground", awtColor)

    frame.background = awtColor
}
