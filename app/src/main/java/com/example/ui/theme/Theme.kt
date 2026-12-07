package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode

private val AeroLightColorScheme = lightColorScheme(
    primary = AeroCyanDeep,
    onPrimary = Color.White,
    primaryContainer = AeroSkyMist,
    onPrimaryContainer = LightOnSurface,
    secondary = AeroMint,
    onSecondary = Color.White,
    secondaryContainer = AeroMintSoft,
    onSecondaryContainer = LightOnSurface,
    tertiary = AeroCoral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDCE5),
    onTertiaryContainer = Color(0xFF4A0A1E),
    background = LightSurfaceBase,
    onBackground = LightOnSurface,
    surface = LightSurfaceBase,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline
)

private val AeroDarkColorScheme = darkColorScheme(
    primary = AbyssalPrimary,
    onPrimary = AbyssalBg,
    primaryContainer = Color(0xFF0A476B),
    onPrimaryContainer = AbyssalOnSurface,
    secondary = AbyssalSecondary,
    onSecondary = AbyssalBg,
    secondaryContainer = Color(0xFF0B4D46),
    onSecondaryContainer = AbyssalOnSurface,
    tertiary = AbyssalTertiary,
    onTertiary = AbyssalBg,
    tertiaryContainer = Color(0xFF5D1731),
    onTertiaryContainer = Color(0xFFFFDCE5),
    background = AbyssalBg,
    onBackground = AbyssalOnSurface,
    surface = AbyssalSurface,
    onSurface = AbyssalOnSurface,
    surfaceVariant = AbyssalSurfaceContainer,
    onSurfaceVariant = AbyssalOnSurfaceVariant,
    outline = AbyssalOutline
)

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun AquaDroidsTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT_AERO,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT_AERO -> false
        ThemeMode.DARK_ABYSSAL -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> AeroDarkColorScheme
        else -> AeroLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ExpressiveShapes,
        content = content
    )
}
