# Compose Windows
[![Maven Central](https://img.shields.io/maven-central/v/fr.vyxs.compose.windows/compose-windows-core.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/fr.vyxs.compose.windows/compose-windows-core)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)


A tiny library to build a **Windows-style title bar** in Compose Desktop while keeping **native window behaviors** (Snap, minimize, maximize, close). Seamlessly integrates with standard `Window {}` from Compose Desktop.

> JVM 21 · Compose Multiplatform · Windows 10/11

![Windows Snap demo](docs/media/snap.gif)

---

## Installation

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("fr.vyxs.compose.windows:compose-windows-core:0.3.0")
}
```

Requires:

* Kotlin 2.2+
* Compose 1.8+
* JVM toolchain 21

---

## Quick start

Integrate directly with standard Compose Desktop `Window`:

```kotlin
fun main() = application {
    Window(onCloseRequest = ::exitApplication) {
        WindowsDecorations(
            config = {
                title("My App")
                size(960, 640)
                cornerRadius(6.dp)
                titleBarColor(Color(0xFF202020))
                titleBarHeight(40.dp)
            },
            titleBar = {
                start {
                    Row(Modifier.fillMaxHeight().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Apps, null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("My App", color = Color.White)
                    }
                }
                end {
                    MinimizeButton { Icon(Icons.Default.Minimize, null, tint = Color.White) }
                    MaximizeButton { Icon(Icons.Default.CropSquare, null, tint = Color.White) }
                    CloseButton { Icon(Icons.Default.Close, null, tint = Color(0xFFFFEEEE)) }
                }
            }
        ) {
            // Your app content
            AppContent()
        }
    }
}
```

---

## Window control via `LocalWindowsAppController`

Control the window from anywhere in your app using `CompositionLocal`:

```kotlin
@Composable
fun MyScreen() {
    val controller = LocalWindowsAppController.current

    Button(onClick = { controller?.close() }) {
        Text("Exit App")
    }

    Button(onClick = { controller?.minimize() }) {
        Text("Minimize")
    }

    Button(onClick = { controller?.toggleMaximize() }) {
        Text("Toggle Maximize")
    }

    // Check if window is closing (for cleanup, animations, etc.)
    if (controller?.isClosing == true) {
        Text("Closing...")
    }
}
```

---

## API overview

### Main entry point

```kotlin
@Composable
fun FrameWindowScope.WindowsDecorations(
    config: WindowsDecorationsConfig.() -> Unit = {},
    titleBar: TitleBarScope.() -> Unit = {},
    content: @Composable () -> Unit
)
```

### Configuration

```kotlin
class WindowsDecorationsConfig {
    var title: String
    var width: Int; var height: Int
    var minWidth: Int?; var minHeight: Int?
    var resizable: Boolean
    var cornerRadius: Dp
    var titleBarColor: Color
    var titleBarHeight: Dp

    // DSL helpers
    fun title(value: String)
    fun size(w: Int, h: Int)
    fun size(w: Dp, h: Dp)
    fun minSize(w: Int, h: Int)
    fun minSize(w: Dp, h: Dp)
    fun resizable(value: Boolean)
    fun cornerRadius(radius: Dp)
    fun titleBarColor(color: Color)
    fun titleBarHeight(height: Dp)
}
```

### Title bar slots

```kotlin
class TitleBarScope {
    val titleBarColor: Color      // For custom button colors
    val actions: WindowActions    // Direct access to window actions

    fun start(content: @Composable () -> Unit)   // Left slot
    fun center(content: @Composable () -> Unit)  // Center slot
    fun end(content: @Composable () -> Unit)     // Right slot
}
```

### Window controller

```kotlin
class WindowsAppController {
    fun close()            // Close the window
    fun minimize()         // Minimize the window
    fun toggleMaximize()   // Toggle maximize/restore
    val isClosing: Boolean // True when window is closing
}

// Access from any composable
val LocalWindowsAppController: ProvidableCompositionLocal<WindowsAppController?>
```

### Title bar buttons

```kotlin
@Composable fun MinimizeButton(content: @Composable () -> Unit)
@Composable fun MaximizeButton(content: @Composable () -> Unit)
@Composable fun CloseButton(content: @Composable () -> Unit)
@Composable fun TitleBarButton(onClick: () -> Unit, content: @Composable () -> Unit)

// For custom button colors
val LocalTitleBarColor: ProvidableCompositionLocal<Color>
```

### Color helpers

```kotlin
Color.darker(factor: Float)     // Blend toward black
Color.lighter(factor: Float)    // Blend toward white
Color.tintRed(intensity: Float) // Soft red tint (for close button hover)
Color.grayscale(): Float        // Luminance value
```

---

## Notes & limits

* Designed and tested on **Windows** (Snap support requires native window decorations via FlatLaf).
* Uses **FlatLaf** to enable custom window decorations while preserving OS behaviors.
* Works with Compose Desktop; Linux/macOS are not primary targets.
* When you place composables inside `start {}`, `center {}`, or `end {}`, that area of the title bar **cannot be used to drag the window**. Only empty space is draggable.

### Future improvements

* Allowing drag even when elements like `center { Text("title") }` are present.
* `Modifier.windowsDraggableTitleBar()` for custom drag areas.

---

## Migration from 0.2.x

The API has been completely redesigned for native Compose Desktop integration:

### Before (0.2.x)

```kotlin
fun main() = WindowsApp({ title("App"); size(900, 600) }) {
    titleBar {
        end {
            Minimize { Icon(...) }
            Maximize { Icon(...) }
            Close { Icon(...) }
        }
    }
    content {
        AppUI()
    }
}
```

### After (0.3.0+)

```kotlin
fun main() = application {
    Window(onCloseRequest = ::exitApplication) {
        WindowsDecorations(
            config = { title("App"); size(900, 600) },
            titleBar = {
                end {
                    MinimizeButton { Icon(...) }
                    MaximizeButton { Icon(...) }
                    CloseButton { Icon(...) }
                }
            }
        ) {
            AppUI()
        }
    }
}
```

**Key changes:**
- `WindowsApp` removed; use standard `Window {}` + `WindowsDecorations`
- `WindowsAppScope` removed
- `Minimize()`, `Maximize()`, `Close()` renamed to `MinimizeButton()`, `MaximizeButton()`, `CloseButton()`
- `content {}` block removed; pass content directly to `WindowsDecorations`
- New `LocalWindowsAppController` for window control from anywhere
- `TitleBarScope.actions` available for direct window actions

---

## Development

Run the sample app:

```bash
./gradlew :sample:run
```

Publish locally:

```bash
./gradlew publishToMavenLocal
```

Release to Maven Central (example):

```bash
./gradlew publish
```

Provide standard `signing.*` and `ossrh*` properties via `gradle.properties` or environment variables.

---

## License

Apache-2.0 © Vyxs

**TL;DR**: You can freely use, modify, and redistribute this library (even commercially). You must keep the license notice, but there is **no warranty**: the library is provided *"as is"*. Contributors grant a patent license too, so you're safe to use it in your projects.
