package com.verdantgem.ledger.ui.components.miuix

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.blur.BackdropEffectScope
import top.yukonga.miuix.kmp.blur.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.runtimeShaderEffect

/**
 * Miuix Example-style rounded glass refraction with a restrained chromatic rim.
 * The effect is kept separate from textureBlur so the backdrop remains stable
 * while the page scrolls.
 */
internal fun BackdropEffectScope.ledgerGlassLens(
    refractionHeight: Float,
    refractionAmount: Float,
    chromaticAberration: Float = 0.2f,
) {
    if (!isRuntimeShaderSupported() || refractionHeight <= 0f || refractionAmount <= 0f) return

    padding = maxOf(padding, refractionAmount)
    val radii = roundedRectCornerRadii() ?: return
    val scale = downscaleFactor.coerceAtLeast(1).toFloat()
    val shaderKey = if (chromaticAberration > 0f) {
        "LedgerGlassLensDispersion"
    } else {
        "LedgerGlassLens"
    }
    val shader = if (chromaticAberration > 0f) {
        LEDGER_GLASS_LENS_DISPERSION_SHADER
    } else {
        LEDGER_GLASS_LENS_SHADER
    }

    runtimeShaderEffect(
        key = shaderKey,
        shaderString = shader,
        uniformShaderName = "content",
    ) {
        setFloatUniform("size", size.width / scale, size.height / scale)
        setFloatUniform("offset", -padding / scale, -padding / scale)
        setFloatUniform("cornerRadii", FloatArray(radii.size) { radii[it] / scale })
        setFloatUniform("refractionHeight", refractionHeight / scale)
        setFloatUniform("refractionAmount", -refractionAmount / scale)
        setFloatUniform("depthEffect", 0f)
        if (chromaticAberration > 0f) {
            setFloatUniform("chromaticAberration", chromaticAberration)
        }
    }
}

private fun BackdropEffectScope.roundedRectCornerRadii(): FloatArray? {
    val shape = shape as? CornerBasedShape ?: return null
    val maxRadius = size.minDimension / 2f
    val isLtr = layoutDirection == LayoutDirection.Ltr
    val topLeft = if (isLtr) shape.topStart.toPx(size, this) else shape.topEnd.toPx(size, this)
    val topRight = if (isLtr) shape.topEnd.toPx(size, this) else shape.topStart.toPx(size, this)
    val bottomRight = if (isLtr) shape.bottomEnd.toPx(size, this) else shape.bottomStart.toPx(size, this)
    val bottomLeft = if (isLtr) shape.bottomStart.toPx(size, this) else shape.bottomEnd.toPx(size, this)
    return floatArrayOf(
        topLeft.coerceAtMost(maxRadius),
        topRight.coerceAtMost(maxRadius),
        bottomRight.coerceAtMost(maxRadius),
        bottomLeft.coerceAtMost(maxRadius),
    )
}

private const val LEDGER_GLASS_LENS_SDF = """
float radiusAt(float2 coord, float4 radii) {
    if (coord.x >= 0.0) {
        return coord.y <= 0.0 ? radii.y : radii.z;
    }
    return coord.y <= 0.0 ? radii.x : radii.w;
}

float roundedRectDistance(float2 coord, float2 halfSize, float radius) {
    float2 corner = abs(coord) - (halfSize - float2(radius));
    float outside = length(max(corner, 0.0)) - radius;
    float inside = min(max(corner.x, corner.y), 0.0);
    return outside + inside;
}

float2 roundedRectGradient(float2 coord, float2 halfSize, float radius) {
    float2 corner = abs(coord) - (halfSize - float2(radius));
    if (corner.x >= 0.0 || corner.y >= 0.0) {
        return sign(coord) * normalize(max(corner, 0.0));
    }
    float useX = step(corner.y, corner.x);
    return sign(coord) * float2(useX, 1.0 - useX);
}

float lensCurve(float x) {
    return 1.0 - sqrt(1.0 - x * x);
}

// Preserve the backdrop sample at the boundary. Refraction peaks inside the
// rim and returns to zero at both ends, so entering content is visible at once.
float edgeRefraction(float distance, float height) {
    float depth = clamp(-distance / height, 0.0, 1.0);
    return lensCurve(1.0 - depth) * depth;
}
"""

private const val LEDGER_GLASS_LENS_SHADER = """
uniform shader content;
uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float depthEffect;

$LEDGER_GLASS_LENS_SDF

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centered = (coord + offset) - halfSize;
    float radius = radiusAt(centered, cornerRadii);
    float distance = roundedRectDistance(centered, halfSize, radius);
    if (-distance >= refractionHeight) return content.eval(coord);

    distance = min(distance, 0.0);
    float amount = edgeRefraction(distance, refractionHeight) * refractionAmount;
    float gradientRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 gradient = normalize(
        roundedRectGradient(centered, halfSize, gradientRadius) +
            depthEffect * normalize(centered)
    );
    return content.eval(coord + amount * gradient);
}
"""

private const val LEDGER_GLASS_LENS_DISPERSION_SHADER = """
uniform shader content;
uniform float2 size;
uniform float2 offset;
uniform float4 cornerRadii;
uniform float refractionHeight;
uniform float refractionAmount;
uniform float depthEffect;
uniform float chromaticAberration;

$LEDGER_GLASS_LENS_SDF

half4 main(float2 coord) {
    float2 halfSize = size * 0.5;
    float2 centered = (coord + offset) - halfSize;
    float radius = radiusAt(centered, cornerRadii);
    float distance = roundedRectDistance(centered, halfSize, radius);
    if (-distance >= refractionHeight) return content.eval(coord);

    distance = min(distance, 0.0);
    float amount = edgeRefraction(distance, refractionHeight) * refractionAmount;
    float gradientRadius = min(radius * 1.5, min(halfSize.x, halfSize.y));
    float2 gradient = normalize(
        roundedRectGradient(centered, halfSize, gradientRadius) +
            depthEffect * normalize(centered)
    );
    float2 refracted = coord + amount * gradient;
    float dispersion = chromaticAberration * (centered.x * centered.y) /
        (halfSize.x * halfSize.y);
    float2 offsetColor = amount * gradient * dispersion;

    // Multiple samples are what give the original liquid-glass edge its
    // subtle prism/dispersion instead of looking like plain frosted glass.
    half4 result = half4(0.0);
    half4 red = content.eval(refracted + offsetColor);
    result.r += red.r / 3.5;
    result.a += red.a / 7.0;

    half4 orange = content.eval(refracted + offsetColor * (2.0 / 3.0));
    result.r += orange.r / 3.5;
    result.g += orange.g / 7.0;
    result.a += orange.a / 7.0;

    half4 yellow = content.eval(refracted + offsetColor * (1.0 / 3.0));
    result.r += yellow.r / 3.5;
    result.g += yellow.g / 3.5;
    result.a += yellow.a / 7.0;

    half4 green = content.eval(refracted);
    result.g += green.g / 3.5;
    result.a += green.a / 7.0;

    half4 cyan = content.eval(refracted - offsetColor * (1.0 / 3.0));
    result.g += cyan.g / 3.5;
    result.b += cyan.b / 3.0;
    result.a += cyan.a / 7.0;

    half4 blue = content.eval(refracted - offsetColor * (2.0 / 3.0));
    result.b += blue.b / 3.0;
    result.a += blue.a / 7.0;

    half4 purple = content.eval(refracted - offsetColor);
    result.r += purple.r / 7.0;
    result.b += purple.b / 3.0;
    result.a += purple.a / 7.0;
    return result;
}
"""
