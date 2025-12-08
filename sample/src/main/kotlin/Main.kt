import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import compose.icons.FeatherIcons
import compose.icons.feathericons.*
import fr.vyxs.compose.windows.api.*

/**
 * Demo showcasing the NEW WindowsDecorations API:
 * - Integration with standard Compose Desktop Window {}
 * - Custom title bar with PlusButton
 * - Native Minimize / Maximize / Close controls
 * - Shared state between title bar and content
 * - LocalWindowsAppController for window control from anywhere
 */
fun main() = application {
    Window(onCloseRequest = ::exitApplication) {
        WindowsDecorations(
            config = {
                title("Compose Windows — Demo")
                size(1000, 680)
                resizable(true)
                cornerRadius(6.dp)
                titleBarColor(Color(0xFF202020))
                titleBarHeight(40.dp)
            },
            titleBar = {
                start {
                    Row(
                        Modifier.fillMaxHeight().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(FeatherIcons.Monitor, contentDescription = "App", tint = Color(0xFFE6E6E6))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Compose Windows",
                            color = Color(0xFFE6E6E6),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                end {
                    // État partagé entre titleBar et content
                    var counter by remember { mutableStateOf(0) }

                    Row(
                        modifier = Modifier.fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlusButton(onClick = { counter++ })
                        MinimizeButton { Icon(FeatherIcons.Minus, "Minimize", tint = Color(0xFFE6E6E6)) }
                        MaximizeButton { Icon(FeatherIcons.Square, "Maximize", tint = Color(0xFFE6E6E6)) }
                        CloseButton { Icon(FeatherIcons.X, "Close", tint = Color(0xFFFFEEEE)) }
                    }
                }
            }
        ) {
            DemoContent()
        }
    }
}


@Composable
private fun DemoContent() {
    // Accès au contrôleur via CompositionLocal
    val controller = LocalWindowsAppController.current
    var counter by remember { mutableStateOf(0) }

    MaterialTheme {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F7F7))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text("Hello World!", fontSize = 28.sp, color = Color(0xFF222222), fontWeight = FontWeight.Bold)
            Text(
                "This window uses a custom title bar and keeps native Windows features (Snap, Min/Max/Close).",
                fontSize = 14.sp,
                color = Color(0xFF444444)
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { counter++ }) {
                    Icon(FeatherIcons.PlusCircle, contentDescription = "Increment")
                    Spacer(Modifier.width(8.dp))
                    Text("Increment")
                }
                Button(onClick = { counter = 0 }) {
                    Icon(FeatherIcons.RotateCcw, contentDescription = "Reset")
                    Spacer(Modifier.width(8.dp))
                    Text("Reset")
                }
                Text("Counter: $counter", fontSize = 16.sp, color = Color(0xFF222222))
            }

            Spacer(Modifier.height(8.dp))

            // Démonstration de LocalWindowsAppController
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { controller?.minimize() }) {
                    Icon(FeatherIcons.Minus, contentDescription = "Minimize")
                    Spacer(Modifier.width(8.dp))
                    Text("Minimize via Controller")
                }
                Button(onClick = { controller?.toggleMaximize() }) {
                    Icon(FeatherIcons.Square, contentDescription = "Maximize")
                    Spacer(Modifier.width(8.dp))
                    Text("Toggle Maximize")
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Try dragging the title bar and snapping the window to edges or corners.",
                fontSize = 12.sp,
                color = Color(0xFF666666)
            )
            Text(
                "Use LocalWindowsAppController.current to control the window from anywhere!",
                fontSize = 12.sp,
                color = Color(0xFF666666)
            )
        }
    }
}

/**
 * Custom "+" action for the title bar using FeatherIcons.PlusCircle.
 * Uses LocalTitleBarColor for automatic color adaptation.
 */
@Composable
private fun PlusButton(
    onClick: () -> Unit,
    background: Color = LocalTitleBarColor.current
) {
    TitleBarButton(
        onClick = onClick,
        backgroundColor = background
    ) {
        Icon(FeatherIcons.PlusCircle, contentDescription = "Plus", tint = Color(0xFFE6E6E6))
    }
}
