package com.example.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class VividTone {
    EMERALD,
    OCEAN,
    INDIGO,
    AMBER,
    CORAL,
    TEAL,
    VIOLET,
    ROYAL_BLUE,
    PRIMARY,
}

data class VividPalette3d(
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val glow: Color,
    val onAccent: Color,
)

@Composable
fun vividPaletteFor(tone: VividTone): VividPalette3d {
    val primary = MaterialTheme.colorScheme.primary
    return when (tone) {
        VividTone.EMERALD -> VividPalette3d(
            top = VividEmeraldTop,
            mid = VividEmeraldMid,
            bottom = VividEmeraldBottom,
            glow = VividEmeraldGlow,
            onAccent = Color.White,
        )
        VividTone.OCEAN -> VividPalette3d(
            top = VividOceanTop,
            mid = VividOceanMid,
            bottom = VividOceanBottom,
            glow = VividOceanGlow,
            onAccent = Color.White,
        )
        VividTone.INDIGO -> VividPalette3d(
            top = VividIndigoTop,
            mid = VividIndigoMid,
            bottom = VividIndigoBottom,
            glow = VividIndigoGlow,
            onAccent = Color.White,
        )
        VividTone.AMBER -> VividPalette3d(
            top = VividAmberTop,
            mid = VividAmberMid,
            bottom = VividAmberBottom,
            glow = VividAmberGlow,
            onAccent = Color(0xFF281600),
        )
        VividTone.CORAL -> VividPalette3d(
            top = VividCoralTop,
            mid = VividCoralMid,
            bottom = VividCoralBottom,
            glow = VividCoralGlow,
            onAccent = Color.White,
        )
        VividTone.TEAL -> VividPalette3d(
            top = VividTealTop,
            mid = VividTealMid,
            bottom = VividTealBottom,
            glow = VividTealGlow,
            onAccent = Color.White,
        )
        VividTone.VIOLET -> VividPalette3d(
            top = VividVioletTop,
            mid = VividVioletMid,
            bottom = VividVioletBottom,
            glow = VividVioletGlow,
            onAccent = Color.White,
        )
        VividTone.ROYAL_BLUE -> VividPalette3d(
            top = VividRoyalBlueTop,
            mid = VividRoyalBlueMid,
            bottom = VividRoyalBlueBottom,
            glow = VividRoyalBlueGlow,
            onAccent = Color.White,
        )
        VividTone.PRIMARY -> {
            val top = lerp(primary, Color.White, 0.22f)
            val bottom = lerp(primary, Color.Black, 0.28f)
            val onAccent = if (primary.luminance() > 0.45f) Color(0xFF0E1712) else Color.White
            VividPalette3d(
                top = top,
                mid = primary,
                bottom = bottom,
                glow = primary,
                onAccent = onAccent,
            )
        }
    }
}

/**
 * Adds tactile 3D surface elevation, convex opaque shading, top specular highlight rim,
 * and deeper bottom bevel edge without changing layout measurement bounds.
 */
@Composable
fun Modifier.tactile3dSurface(
    shape: Shape = fluentCardShape(),
    baseColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    elevation: Dp = 8.dp,
    accentGlow: Color? = null,
    selected: Boolean = false,
): Modifier {
    val isDark = isDarkAppTheme()
    val solidBase = baseColor.copy(alpha = 1f)
    val topColor = if (isDark) {
        lerp(solidBase, Color.White, 0.06f)
    } else {
        lerp(solidBase, Color.White, 0.45f)
    }
    val bottomColor = if (isDark) {
        lerp(solidBase, Color.Black, 0.14f)
    } else {
        lerp(solidBase, Color(0xFFE2E8F0), 0.35f)
    }

    val topRim = when {
        selected -> MaterialTheme.colorScheme.primary
        isDark -> Color.White.copy(alpha = 0.20f)
        else -> Color.White.copy(alpha = 0.92f)
    }
    val midRim = when {
        selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
        isDark -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        else -> Color(0xFFCBD5E1).copy(alpha = 0.70f)
    }
    val bottomBevel = when {
        selected -> lerp(MaterialTheme.colorScheme.primary, Color.Black, 0.30f)
        isDark -> Color.Black.copy(alpha = 0.65f)
        else -> Color(0xFF94A3B8).copy(alpha = 0.48f)
    }

    val shadowSpot = accentGlow ?: if (isDark) Color.Black else Color(0xFF1E293B).copy(alpha = 0.42f)
    val shadowAmbient = accentGlow ?: if (isDark) Color.Black else Color(0xFF334155).copy(alpha = 0.30f)

    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = shadowAmbient,
            spotColor = shadowSpot,
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(topColor, solidBase, bottomColor),
            ),
            shape = shape,
        )
        .border(
            border = BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                brush = Brush.verticalGradient(listOf(topRim, midRim, bottomBevel)),
            ),
            shape = shape,
        )
        .drawWithContent {
            drawContent()
            val strokePx = 1.dp.toPx()
            // Subtle top specular glint bar inside upper rim
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.75f),
                        Color.Transparent,
                    ),
                ),
                start = Offset(size.width * 0.08f, strokePx * 1.1f),
                end = Offset(size.width * 0.92f, strokePx * 1.1f),
                strokeWidth = strokePx,
            )
        }
}

/**
 * Rich vibrant 3D full-color hero surface with 3D diagonal gradient, top specular sheen,
 * bottom 3D bevel, and colored glow shadow.
 */
@Composable
fun Modifier.tactile3dHeroSurface(
    tone: VividTone,
    shape: Shape = fluentCardShape(defaultRadius = 22.dp),
    elevation: Dp = 12.dp,
): Modifier {
    val palette = vividPaletteFor(tone)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = palette.glow.copy(alpha = 0.55f),
            spotColor = palette.glow.copy(alpha = 0.70f),
        )
        .clip(shape)
        .background(
            brush = Brush.linearGradient(
                colors = listOf(palette.top, palette.mid, palette.bottom),
            ),
            shape = shape,
        )
        .border(
            border = BorderStroke(
                width = 1.25.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.16f),
                        Color.Black.copy(alpha = 0.36f),
                    ),
                ),
            ),
            shape = shape,
        )
        .drawWithContent {
            drawContent()
            // Soft 3D glossy highlight orb in top-right corner
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.86f, size.height * 0.14f),
                    radius = size.minDimension * 0.72f,
                ),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.86f, size.height * 0.14f),
            )
            // Subtle inner bottom 3D lip shadow
            val lipH = 2.dp.toPx()
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.18f),
                topLeft = Offset(0f, size.height - lipH),
                size = androidx.compose.ui.geometry.Size(size.width, lipH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
        }
}

/**
 * Tactile 3D pill/control modifier with convex gradient, crisp top highlight, and shadow.
 */
@Composable
fun Modifier.tactile3dControl(
    shape: Shape = fluentControlShape(),
    baseColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    elevation: Dp = 4.dp,
    selected: Boolean = false,
    selectedTone: VividTone? = null,
): Modifier {
    if (selected && selectedTone != null) {
        return this.tactile3dHeroSurface(tone = selectedTone, shape = shape, elevation = elevation)
    }
    return this.tactile3dSurface(
        shape = shape,
        baseColor = baseColor,
        elevation = elevation,
        selected = selected,
    )
}

/**
 * Vibrant 3D full-color glossy icon medallion/squircle.
 */
@Composable
fun Tactile3dIconTile(
    tone: VividTone,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    shape: Shape = RoundedCornerShape(14.dp),
    elevation: Dp = 6.dp,
    icon: ImageVector? = null,
    @DrawableRes iconRes: Int? = null,
    iconSize: Dp = 22.dp,
    contentDescription: String? = null,
    tintDrawableWhite: Boolean = false,
) {
    val palette = vividPaletteFor(tone)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = palette.glow.copy(alpha = 0.55f),
                spotColor = palette.glow.copy(alpha = 0.72f),
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(palette.top, palette.mid, palette.bottom),
                ),
                shape = shape,
            )
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.62f),
                            Color.White.copy(alpha = 0.14f),
                            Color.Black.copy(alpha = 0.34f),
                        ),
                    ),
                ),
                shape = shape,
            )
            .drawWithContent {
                drawContent()
                // Crisp inner 3D glossy dome arc at top
                drawArc(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.32f), Color.Transparent),
                    ),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(size.toPx() * 0.12f, size.toPx() * 0.06f),
                    size = androidx.compose.ui.geometry.Size(size.toPx() * 0.76f, size.toPx() * 0.36f),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            },
    ) {
        when {
            icon != null -> Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = palette.onAccent,
                modifier = Modifier.size(iconSize),
            )
            iconRes != null -> Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = if (tintDrawableWhite) palette.onAccent else Color.Unspecified,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

/**
 * Full-color 3D tactile action button with glossy gradient, shadow, and bottom 3D bevel.
 */
@Composable
fun Tactile3dButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: VividTone = VividTone.PRIMARY,
    enabled: Boolean = true,
    shape: Shape = fluentControlShape(defaultRadius = 14.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val palette = vividPaletteFor(tone)
    val interactionSource = remember { MutableInteractionSource() }
    val bgBrush = if (enabled) {
        Brush.verticalGradient(listOf(palette.top, palette.mid, palette.bottom))
    } else {
        val disabledBg = MaterialTheme.colorScheme.surfaceContainerHigh
        Brush.verticalGradient(listOf(disabledBg, disabledBg))
    }
    val contentColor = if (enabled) palette.onAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    val borderBrush = if (enabled) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.56f),
                Color.White.copy(alpha = 0.14f),
                Color.Black.copy(alpha = 0.38f),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.colorScheme.outlineVariant,
            ),
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = palette.glow.copy(alpha = 0.50f),
                        spotColor = palette.glow.copy(alpha = 0.68f),
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(brush = bgBrush, shape = shape)
            .border(border = BorderStroke(1.1.dp, borderBrush), shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

/**
 * Glossy 3D pill badge for status labels, metrics, and counters.
 */
@Composable
fun Tactile3dPillBadge(
    tone: VividTone,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(999.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = vividPaletteFor(tone)
    Surface(
        shape = shape,
        color = Color.Transparent,
        contentColor = palette.onAccent,
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = shape,
                clip = false,
                ambientColor = palette.glow.copy(alpha = 0.40f),
                spotColor = palette.glow.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(listOf(palette.top, palette.mid, palette.bottom)),
                shape = shape,
            )
            .border(
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.25f),
                        ),
                    ),
                ),
                shape = shape,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}
