package com.example.a216718_rimaniza_lab1

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import com.example.a216718_rimaniza_lab1.ui.theme.WellNestTheme

internal val LocalWellNestDark = compositionLocalOf { false }
@Composable private fun adaptive(light: Long, dark: Long) = Color(if (LocalWellNestDark.current) dark else light)
internal val Pink: Color @Composable get() = adaptive(0xFFF6C6D8, 0xFF563747)
internal val LightPink: Color @Composable get() = adaptive(0xFFFCE9F0, 0xFF392A35)
internal val DarkPink: Color @Composable get() = adaptive(0xFFC66A89, 0xFFF2AAC6)
internal val Blue: Color @Composable get() = adaptive(0xFFC7DDF2, 0xFF34475C)
internal val LightBlue: Color @Composable get() = adaptive(0xFFEAF3FA, 0xFF26394A)
internal val DeepBlue: Color @Composable get() = adaptive(0xFF7FA9C9, 0xFF52799C)
internal val Ink: Color @Composable get() = adaptive(0xFF34343A, 0xFFF5EDF3)
internal val Muted: Color @Composable get() = adaptive(0xFF777782, 0xFFC8C0CD)

@Composable
internal fun WellNestAdaptiveTheme(dark: Boolean, content: @Composable () -> Unit) {
    WellNestTheme {
        CompositionLocalProvider(LocalWellNestDark provides dark) {
            MaterialTheme(colorScheme = if (dark) darkColorScheme(
                primary = Color(0xFFF2AAC6), onPrimary = Color(0xFF442535),
                background = Color(0xFF191820), onBackground = Color(0xFFF5EDF3),
                surface = Color(0xFF24232D), onSurface = Color(0xFFF5EDF3),
                surfaceVariant = Color(0xFF343340), onSurfaceVariant = Color(0xFFD8D0DC)
            ) else lightColorScheme(primary = Color(0xFF9D4669), secondary = Color(0xFF4E7898), background = Color(0xFFFFF9FB), surface = Color(0xFFFFFBFD)), content = content)
        }
    }
}
