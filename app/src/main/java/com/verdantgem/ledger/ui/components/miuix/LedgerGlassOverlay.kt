package com.verdantgem.ledger.ui.components.miuix

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.colorControls
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.highlight.Highlight
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** The page backdrop shared by the navigation bar and Miuix overlay surfaces. */
internal val LocalLedgerGlassBackdrop = compositionLocalOf<LayerBackdrop?> { null }

/** Marks controls drawn inside a glass overlay so their own chrome stays translucent. */
internal val LocalLedgerGlassControlsEnabled = compositionLocalOf { false }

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
    surfaceColor: Color = MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.90f),
    blurRadius: Dp = 4.dp,
    saturation: Float = 1.5f,
    chromaticAberration: Float = 0.2f,
    useTextureBlur: Boolean = false,
): Modifier {
    if (backdrop == null) return Modifier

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
                    brightness = 0f,
                    contrast = 1f,
                    saturation = saturation,
                )
                blur(blurRadius.toPx(), blurRadius.toPx())
                ledgerGlassLens(
                    refractionHeight = 24.dp.toPx(),
                    refractionAmount = 24.dp.toPx(),
                    chromaticAberration = chromaticAberration,
                )
            },
            highlight = { Highlight.Default },
            onDrawSurface = { drawRect(surfaceColor) },
        )
    }

    // Use Miuix's complete texture-blur path for large, frequently invalidated
    // overlays. It includes the library's noise dithering, which prevents the
    // quantized blur surface from turning into an intermittent horizontal band
    // while the popup is being laid out or moved.
    val colors = remember(surfaceColor, saturation) {
        BlurColors(
            blendColors = listOf(BlendColorEntry(surfaceColor)),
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
        highlight = Highlight.Default,
    )
}
