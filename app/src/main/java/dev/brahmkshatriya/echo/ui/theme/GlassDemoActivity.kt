package dev.brahmkshatriya.echo.ui.theme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Preview/host for the Glass + Liquid design system.
 *
 * Not part of the normal navigation graph; launch it with:
 * `adb shell am start -n dev.brahmkshatriya.echo.nightly/dev.brahmkshatriya.echo.ui.theme.GlassDemoActivity`
 */
class GlassDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var style by remember { mutableStateOf(EchoStyle.Liquid) }
            EchoTheme(style = style, darkTheme = true) {
                LiquidBackground(darkTheme = true) {
                    GlassDemoScreen(style = style, onStyleChange = { style = it })
                }
            }
        }
    }
}