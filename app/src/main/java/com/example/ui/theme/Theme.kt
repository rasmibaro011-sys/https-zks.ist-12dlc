package com.example.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RedCoreDarkColorScheme = darkColorScheme(
    primary = RedMagicCrimson,
    onPrimary = TextPrimary,
    primaryContainer = RedMagicCrimsonDeep,
    onPrimaryContainer = TextPrimary,
    secondary = CyberCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = CyberCyanDim,
    onSecondaryContainer = TextPrimary,
    tertiary = DiabloAmber,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = CarbonArmor,
    onSurface = TextPrimary,
    surfaceVariant = TitaniumPlate,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = CarbonArmor,
    surfaceContainer = TitaniumPlate,
    surfaceContainerHigh = SlateBevel,
    outline = GunmetalBorder,
    outlineVariant = SlateBevel,
    error = RedMagicCrimsonGlow,
    onError = ObsidianVoid
)

val RedCoreShapes = Shapes(
    extraSmall = CutCornerShape(4.dp),
    small = CutCornerShape(8.dp),
    medium = CutCornerShape(12.dp),
    large = CutCornerShape(16.dp),
    extraLarge = CutCornerShape(20.dp)
)

@Composable
fun RedCoreTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RedCoreDarkColorScheme,
        typography = RedCoreTypography,
        shapes = RedCoreShapes,
        content = content
    )
}
