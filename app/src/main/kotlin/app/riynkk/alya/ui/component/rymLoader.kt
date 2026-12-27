```kotlin
/**
 * Alya Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 *
 * Alya's loading animations built around the AL monogram:
 * - [rymLoader]: The A and L breathe gently along their diagonal slash while
 *   three pulse bars shimmer inside the gap, a mini equalizer dances below,
 *   and twin tapered arcs orbit smoothly around the logo.
 * - [rymDownloadLoader]: The AL monogram fills cleanly from top to bottom in
 *   sync with a hairline circular progress arc, glowing head dot, and subtle
 *   completion pulse.
 *
 * Signatures are drop-in compatible with CircularProgressIndicator so existing
 * call sites keep working without changes.
 */

package app.riynkk.alya.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** The monogram's parts, parsed once for the whole app. */
private object LogoPaths {
    private fun parse(d: String) = PathParser().parsePathString(d).toPath()

    val partA by lazy { parse(rymLogoShapes.PART_A) }
    val partL by lazy { parse(rymLogoShapes.PART_L) }
    val chevron by lazy {
        Path().apply {
            moveTo(-22f, -10f)
            lineTo(0f, 12f)
            lineTo(22f, -10f)
        }
    }
}

/** Length of one full orbital loop in [rymLoader]. */
private const val LOOP_SECONDS = 3.2f

/** Length of one full download fill cycle in [rymDownloadLoader]. */
private const val DOWNLOAD_SECONDS = 2.4f

/** Default monogram crimson color when the caller wants the brand color directly. */
val AlyaCrimson = Color(0xFFA83540)

@Composable
fun rymLoader(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    // Compatibility with CircularProgressIndicator call sites — ignored.
    strokeWidth: Dp = Dp.Unspecified,
    trackColor: Color = Color.Unspecified,
    strokeCap: StrokeCap = StrokeCap.Round,
) {
    val base = if (color.isSpecified) color else MaterialTheme.colorScheme.primary
    val palette = remember(base) { LoaderPalette(base) }

    val seconds by produceState(0f) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { value = (it - start) / 1_000_000_000f }
    }

    Canvas(modifier = modifier.size(44.dp)) {
        val side = size.minDimension
        val k = side / rymLogoShapes.VIEW_SIZE
        withTransform({
            translate((size.width - side) / 2f, (size.height - side) / 2f)
            scale(k, k, pivot = Offset.Zero)
            translate(-rymLogoShapes.VIEW_LEFT, -rymLogoShapes.VIEW_TOP)
        }) {
            drawAlLoader(seconds, palette)
        }
    }
}

@Composable
fun rymDownloadLoader(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    // Compatibility with CircularProgressIndicator call sites — ignored.
    strokeWidth: Dp = Dp.Unspecified,
) {
    val base = if (color.isSpecified) color else MaterialTheme.colorScheme.primary
    val palette = remember(base) { LoaderPalette(base) }

    val seconds by produceState(0f) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { value = (it - start) / 1_000_000_000f }
    }

    Canvas(modifier = modifier.size(44.dp)) {
        val side = size.minDimension
        val k = side / rymLogoShapes.VIEW_SIZE
        withTransform({
            translate((size.width - side) / 2f, (size.height - side) / 2f)
            scale(k, k, pivot = Offset.Zero)
            translate(-rymLogoShapes.VIEW_LEFT, -rymLogoShapes.VIEW_TOP)
        }) {
            drawAlDownload(seconds, palette)
        }
    }
}

private class LoaderPalette(base: Color) {
    val bright = lerp(base, Color.White, 0.16f)
    val deep = lerp(base, Color.Black, 0.35f)
    val accent = lerp(base, Color.White, 0.62f)
    val glow = base
}

private fun DrawScope.drawAlLoader(t: Float, c: LoaderPalette) {
    val u = (t % LOOP_SECONDS) / LOOP_SECONDS
    val theta = u * 2f * PI.toFloat()
    val cx = 512f
    val cy = 512f

    val beatSlow = 0.5f + 0.5f * sin(2f * theta - PI.toFloat() / 2f)

    // 1. Soft atmospheric radial glow breathing behind the monogram.
    val glowRadius = 380f + 60f * beatSlow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(
                c.glow.copy(alpha = 0.24f + 0.14f * beatSlow),
                c.glow.copy(alpha = 0.08f + 0.04f * beatSlow),
                Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = glowRadius,
        ),
        radius = glowRadius,
        center = Offset(cx, cy),
    )

    // 2. Faint outer hairline track + twin tapered orbital arcs.
    val orbitR = 395f
    drawCircle(
        color = c.bright.copy(alpha = 0.12f),
        radius = orbitR,
        center = Offset(cx, cy),
        style = Stroke(width = 4f),
    )
    drawTaperedArc(cx, cy, orbitR, theta - 0.9f, 1.85f, 15f, c.bright.copy(alpha = 0.92f))
    drawTaperedArc(cx, cy, orbitR, theta + PI.toFloat() - 0.75f, 1.55f, 12f, c.accent.copy(alpha = 0.72f))

    // 3. AL monogram breathing cleanly along the diagonal slash (~27°).
    val diagRad = 27f * PI.toFloat() / 180f
    val ux = sin(diagRad)
    val uy = cos(diagRad)
    val sep = 14f * beatSlow.pow(1.4f)
    val logoScale = 0.72f + 0.032f * beatSlow
    val logoBrush = Brush.verticalGradient(listOf(c.bright, c.deep), startY = 180f, endY = 840f)

    drawContext.canvas.saveLayer(Rect(0f, 0f, 1024f, 1024f), Paint())
    withTransform({
        translate(cx - ux * sep, cy - uy * sep)
        scale(logoScale, logoScale, Offset.Zero)
        translate(-cx, -cy)
    }) {
        drawPath(LogoPaths.partA, logoBrush)
    }
    withTransform({
        translate(cx + ux * sep, cy + uy * sep)
        scale(logoScale, logoScale, Offset.Zero)
        translate(-cx, -cy)
    }) {
        drawPath(LogoPaths.partL, logoBrush)
    }

    // Traveling specular sheen across the monogram once per half-cycle.
    val sheenU = (u * 2f) % 1f
    if (sheenU < 0.55f) {
        val sx = (cx - 320f) + 640f * easeInOut(sheenU / 0.55f)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.30f), Color.Transparent),
                start = Offset(sx - 90f, cy - 200f),
                end = Offset(sx + 90f, cy + 200f),
            ),
            topLeft = Offset(0f, 0f),
            size = Size(1024f, 1024f),
            blendMode = BlendMode.SrcAtop,
        )
    }
    drawContext.canvas.restore()

    // 4. Three glowing pulse bars tucked along the diagonal slash gap.
    withTransform({
        translate(cx + 22f, cy - 38f)
        rotate(24f, Offset.Zero)
    }) {
        val offsets = floatArrayOf(-56f, 0f, 56f)
        offsets.forEachIndexed { idx, offY ->
            val wave = 0.5f + 0.5f * sin(2f * theta + idx * 1.15f)
            val halfLen = 10f + 18f * wave
            drawLine(
                color = c.accent.copy(alpha = 0.55f + 0.40f * wave),
                start = Offset(0f, offY - halfLen),
                end = Offset(0f, offY + halfLen),
                strokeWidth = 9f,
                cap = StrokeCap.Round,
            )
        }
    }

    // 5. Mini 3-bar equalizer dancing beneath the monogram.
    val eqX = floatArrayOf(-44f, 0f, 44f)
    eqX.forEachIndexed { i, dx ->
        val wave = 0.5f + 0.5f * sin(4f * theta - i * 0.95f)
        val halfH = 6f + 15f * wave
        drawLine(
            color = c.bright.copy(alpha = 0.45f + 0.48f * wave),
            start = Offset(cx + dx, cy + 295f - halfH),
            end = Offset(cx + dx, cy + 295f + halfH),
            strokeWidth = 11f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawAlDownload(t: Float, c: LoaderPalette) {
    val u = (t % DOWNLOAD_SECONDS) / DOWNLOAD_SECONDS
    val cx = 512f
    val cy = 512f

    val fillP = easeInOut(ramp(u, 0.04f, 0.68f))
    val fadeOut = easeInOut(ramp(u, 0.84f, 0.99f))
    val pulse = sin(PI.toFloat() * ramp(u, 0.68f, 0.84f))
    val activeAlpha = 1f - fadeOut

    // Soft ambient radial glow.
    val glowAlpha = 0.16f + 0.14f * fillP * activeAlpha + 0.22f * pulse
    drawCircle(
        brush = Brush.radialGradient(
            listOf(c.glow.copy(alpha = glowAlpha), c.glow.copy(alpha = glowAlpha * 0.35f), Color.Transparent),
            center = Offset(cx, cy),
            radius = 440f,
        ),
        radius = 440f,
        center = Offset(cx, cy),
    )

    // Hairline circular progress track.
    val ringR = 395f
    val arcRect = Size(ringR * 2f, ringR * 2f)
    val arcTopLeft = Offset(cx - ringR, cy - ringR)
    drawCircle(
        color = c.bright.copy(alpha = 0.16f),
        radius = ringR,
        center = Offset(cx, cy),
        style = Stroke(width = 14f, cap = StrokeCap.Round),
    )

    // Active progress arc + glowing tip dot.
    if (fillP > 0.005f && activeAlpha > 0.01f) {
        val sweepDeg = fillP * 360f
        val arcColor = lerp(c.bright, c.accent, pulse)
        drawArc(
            color = arcColor.copy(alpha = 0.95f * activeAlpha),
            startAngle = -90f,
            sweepAngle = sweepDeg,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcRect,
            style = Stroke(width = 14f + 6f * pulse, cap = StrokeCap.Round),
        )
        if (fillP < 0.995f) {
            val endRad = (-90f + sweepDeg) * PI.toFloat() / 180f
            val tip = Offset(cx + ringR * cos(endRad), cy + ringR * sin(endRad))
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = 0.95f * activeAlpha),
                        c.bright.copy(alpha = 0.45f * activeAlpha),
                        Color.Transparent,
                    ),
                    center = tip,
                    radius = 38f,
                ),
                radius = 38f,
                center = tip,
            )
        }
    }

    // Centered AL monogram: dimmed ghost layer + top-to-bottom progress fill layer.
    val logoScale = 0.72f + 0.025f * pulse
    val logoBrush = Brush.verticalGradient(listOf(c.bright, c.deep), startY = 180f, endY = 840f)

    // Ghost AL (always visible).
    withTransform({
        translate(cx, cy - 8f)
        scale(logoScale, logoScale, Offset.Zero)
        translate(-cx, -cy)
    }) {
        drawPath(LogoPaths.partA, logoBrush, alpha = 0.24f)
        drawPath(LogoPaths.partL, logoBrush, alpha = 0.24f)
    }

    // Filled AL clipped top-to-bottom.
    if (fillP > 0.005f && activeAlpha > 0.01f) {
        val logoTop = cy - 235f
        val logoBottom = cy + 235f
        val edgeY = logoTop + (logoBottom - logoTop) * fillP

        drawContext.canvas.saveLayer(Rect(0f, 0f, 1024f, 1024f), Paint().apply { alpha = activeAlpha })
        withTransform({
            translate(cx, cy - 8f)
            scale(logoScale, logoScale, Offset.Zero)
            translate(-cx, -cy)
        }) {
            drawPath(LogoPaths.partA, logoBrush)
            drawPath(LogoPaths.partL, logoBrush)
        }
        // Bright leading edge or completion flash inside the monogram shapes.
        if (pulse > 0.01f) {
            drawRect(
                color = c.accent.copy(alpha = 0.42f * pulse),
                topLeft = Offset(0f, 0f),
                size = Size(1024f, 1024f),
                blendMode = BlendMode.SrcAtop,
            )
        } else {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.60f)),
                    startY = edgeY - 68f,
                    endY = edgeY + 6f,
                ),
                topLeft = Offset(0f, edgeY - 68f),
                size = Size(1024f, 74f),
                blendMode = BlendMode.SrcAtop,
            )
        }
        // Clip cleanly to top..edgeY.
        drawRect(
            color = Color.White,
            topLeft = Offset(0f, 0f),
            size = Size(1024f, edgeY),
            blendMode = BlendMode.DstIn,
        )
        drawContext.canvas.restore()
    }

    // Ultra-minimal slender chevron gently gliding downward inside the bottom of the ring.
    val chevP = (t % 1.2f) / 1.2f
    val chevA = sin(PI.toFloat() * chevP) * activeAlpha * (1f - pulse)
    if (chevA > 0.02f) {
        val dy = -18f + 24f * easeInOut(chevP)
        translate(cx, cy + 286f + dy) {
            drawPath(
                path = LogoPaths.chevron,
                color = c.accent.copy(alpha = 0.78f * chevA),
                style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

private fun DrawScope.drawTaperedArc(
    cx: Float,
    cy: Float,
    radius: Float,
    startRad: Float,
    spanRad: Float,
    maxWidth: Float,
    color: Color,
) {
    val segs = 28
    val arcSize = Size(radius * 2f, radius * 2f)
    val topLeft = Offset(cx - radius, cy - radius)
    val sweepDeg = (spanRad / segs) * 180f / PI.toFloat()
    for (i in 0 until segs) {
        val tm = (i + 0.5f) / segs
        val w = maxWidth * sin(PI.toFloat() * tm)
        val a = color.alpha * sin(PI.toFloat() * tm).pow(0.85f)
        if (w < 0.8f || a < 0.01f) continue
        val startDeg = (startRad + spanRad * (i.toFloat() / segs)) * 180f / PI.toFloat()
        drawArc(
            color = color.copy(alpha = a),
            startAngle = startDeg,
            sweepAngle = sweepDeg + 0.8f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = w, cap = StrokeCap.Round),
        )
    }
}

private fun ramp(u: Float, a: Float, b: Float) = ((u - a) / (b - a)).coerceIn(0f, 1f)

private fun easeInOut(x: Float) =
    if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).let { it * it * it } / 2f
```