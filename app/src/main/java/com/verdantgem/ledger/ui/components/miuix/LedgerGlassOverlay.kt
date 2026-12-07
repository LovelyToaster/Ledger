package com.verdantgem.ledger.ui.components.miuix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.colorControls
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.material.EdgeStrokes
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.edgeStroke
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The page backdrop shared by the navigation bar and Miuix overlay surfaces. */
internal val LocalLedgerGlassBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** Marks controls drawn inside a glass overlay so their own chrome stays translucent. */
internal val LocalLedgerGlassControlsEnabled = compositionLocalOf { false }

@Composable
internal fun ledgerFloatingBarGlassModifier(backdrop: LayerBackdrop?, shape: Shape): Modifier =
    ledgerGlassOverlayModifier(
        backdrop = backdrop,
        shape = shape,
        surfaceColor = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.60f),
        blurRadius = 14.dp,
        saturation = 2.4f,
        chromaticAberration = 0.85f,
        useTextureBlur = false,
    )

/**
 * The same liquid-glass pipeline used by the floating navigation bar.
 *
 * Keeping this in one wrapper is important: dialogs, sheets and quick record
 * must not drift into subtly different blur/noise implementations.
 */
@Composable
internal fun ledgerGlassOverlayModifier(
    backdrop: LayerBackdrop?,
    shape: Shape,
    // Keep popup glass identical to the already-tuned floating navigation bar.
    // OverlayDialog supplies the dim layer underneath; the backdrop itself is
    // seeded with an opaque surface in LedgerMiuixScaffold, so this lower
    // surface alpha no longer causes transparent-row color bands.
    surfaceColor: Color = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.58f),
    blurRadius: Dp = 20.dp,
    saturation: Float = 2.2f,
    chromaticAberration: Float = 0.85f,
    useTextureBlur: Boolean = false,
): Modifier {
    if (backdrop == null) return Modifier
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    // Use the app's dark surface instead of lifting it with a light material tint.
    val glassSurface = if (isDark) {
        MiuixTheme.colorScheme.surface.copy(alpha = surfaceColor.alpha)
    } else {
        surfaceColor
    }
    val edgeStroke = if (isDark) GlassEdgeStrokes.MiddleDark else EdgeStrokes.Default
    // A static surface reflection, independent of backdrop sampling and motion.
    val reflection = remember(isDark) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.035f else 0.16f),
                Color.White.copy(alpha = if (isDark) 0.01f else 0.04f),
                Color.Transparent,
                Color.White.copy(alpha = if (isDark) 0.015f else 0.05f),
            ),
        )
    }

    // This is the shared liquid-glass path used by both the popup surfaces and
    // the floating navigation bar. Keep the texture-blur branch available as
    // an explicit fallback for surfaces that need anti-banded blur only.
    if (!useTextureBlur) {
        return Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                padding = maxOf(padding, 40.dp.toPx())
                colorControls(
                    // Preserve dark background blacks instead of raising their luminance.
                    brightness = if (isDark) 0f else 0.10f,
                    contrast = if (isDark) 1f else 1.08f,
                    saturation = saturation,
                )
                blur(blurRadius.toPx(), blurRadius.toPx())
                ledgerGlassLens(
                    refractionHeight = 8.dp.toPx(),
                    refractionAmount = 8.dp.toPx(),
                    chromaticAberration = chromaticAberration,
                )
            },
            onDrawSurface = {
                // Mix with the blurred backdrop before the surface tint,
                // using canvas blending without an additional shader pass.
                // Neutral soft light preserves the backdrop's hue. Fixed colored
                // gradients would tint even a completely empty background.
                drawRect(
                    Color.White.copy(alpha = if (isDark) 0.10f else 0.30f),
                    blendMode = BlendMode.Softlight,
                )
                drawRect(glassSurface)
                drawRect(reflection)
                // A broad local light bloom adds depth without resampling the backdrop.
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.02f else 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.12f),
                        radius = (size.maxDimension * 0.75f).coerceAtLeast(1f),
                    ),
                )
            },
        ).edgeStroke(shape = shape, stroke = edgeStroke)
    }

    // Use Miuix's complete texture-blur path for large, frequently invalidated
    // overlays. It includes the library's noise dithering, which prevents the
    // quantized blur surface from turning into an intermittent horizontal band
    // while the popup is being laid out or moved.
    val colors = remember(glassSurface, saturation) {
        BlurColors(
            blendColors = listOf(BlendColorEntry(glassSurface)),
            saturation = saturation,
        )
    }

    return Modifier.textureBlur(
        backdrop = backdrop,
        shape = shape,
        blurRadius = blurRadius.value,
        // Miuix's default dither is specifically intended to avoid blur
        // banding. Keep the value explicit so it cannot be lost in a future
        // dependency update or a helper default change.
        noiseCoefficient = 0.0045f,
        colors = colors,
    ).edgeStroke(shape = shape, stroke = edgeStroke)
}
