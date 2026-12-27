package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AmirDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = CrispWhite,
    primaryContainer = NavyBlue,
    onPrimaryContainer = IceBlue,
    secondary = SoftBlue,
    onSecondary = DarkNavy,
    secondaryContainer = NavyCard,
    onSecondaryContainer = IceBlue,
    tertiary = BrightBlue,
    onTertiary = DeepBlack,
    background = NearBlack,
    onBackground = CrispWhite,
    surface = DarkNavy,
    onSurface = CrispWhite,
    surfaceVariant = NavySurface,
    onSurfaceVariant = MutedSlateBlue,
    surfaceContainerLowest = DeepBlack,
    surfaceContainerLow = NearBlack,
    surfaceContainer = DarkNavy,
    surfaceContainerHigh = NavySurface,
    surfaceContainerHighest = NavyCard,
    outline = NavyBorder,
    outlineVariant = DimSlateBlue,
    error = GentleErrorBorder,
    onError = DeepBlack,
    errorContainer = GentleErrorSurface,
    onErrorContainer = GentleErrorText,
)

private val AmirShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = AmirDarkColorScheme,
        typography = AppTypography,
        shapes = AmirShapes,
        content = content,
    )
}
