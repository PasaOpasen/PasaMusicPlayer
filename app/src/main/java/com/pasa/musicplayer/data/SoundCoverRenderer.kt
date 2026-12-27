package com.pasa.musicplayer.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import com.pasa.musicplayer.domain.SoundCoverFamily
import com.pasa.musicplayer.domain.SoundCoverLook
import com.pasa.musicplayer.domain.SoundFeatures
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

object SoundCoverRenderer {
    const val SIZE = 512

    fun render(features: SoundFeatures, random: Random = Random.Default): Bitmap {
        val look = SoundCoverLook.from(features)
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(look.background)
        when (look.family) {
            SoundCoverFamily.ORGANIC -> drawOrganic(canvas, look, features, random)
            SoundCoverFamily.GEOMETRY -> drawGeometry(canvas, look, features, random)
            SoundCoverFamily.SHARDS -> drawShards(canvas, look, features, random)
            SoundCoverFamily.WAVES -> drawWaves(canvas, look, features, random)
        }
        drawGrain(canvas, look, random)
        return bitmap
    }

    private fun drawOrganic(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val fill = fillPaint()
        val stroke = strokePaint()
        val wash = brown(look, 0.42f + features.bass * 0.18f)
        val deep = brown(look, 0.28f + features.loudness * 0.12f)
        val corners = listOf(
            SIZE * (-0.08f + random.nextFloat() * 0.18f) to SIZE * (0.72f + random.nextFloat() * 0.28f),
            SIZE * (0.78f + random.nextFloat() * 0.28f) to SIZE * (0.78f + random.nextFloat() * 0.22f),
            SIZE * (0.82f + random.nextFloat() * 0.22f) to SIZE * (-0.06f + random.nextFloat() * 0.16f),
            SIZE * (-0.04f + random.nextFloat() * 0.12f) to SIZE * (0.08f + random.nextFloat() * 0.18f),
        )
        corners.forEachIndexed { index, (cx, cy) ->
            val radius = SIZE * (0.42f + features.bass * 0.18f + random.nextFloat() * 0.16f)
            fill.shader = RadialGradient(
                cx,
                cy,
                radius,
                withAlpha(if (index % 2 == 0) deep else wash, 150),
                withAlpha(look.background, 0),
                Shader.TileMode.CLAMP,
            )
            canvas.drawCircle(cx, cy, radius, fill)
        }
        val washX = SIZE * (0.18f + random.nextFloat() * 0.2f)
        val washY = SIZE * (0.92f + random.nextFloat() * 0.08f)
        val washRadius = SIZE * (0.55f + random.nextFloat() * 0.12f)
        fill.shader = RadialGradient(
            washX,
            washY,
            washRadius,
            withAlpha(deep, 120),
            withAlpha(look.background, 0),
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(washX, washY, washRadius, fill)
        fill.shader = null
        val arcs = 5 + look.lineCount / 3
        repeat(arcs) { index ->
            stroke.color = withAlpha(if (index % 3 == 0) look.accent else look.ink, 70 + random.nextInt(50))
            stroke.strokeWidth = 0.9f + random.nextFloat() * 0.8f
            val inset = SIZE * (-0.35f + index * 0.07f + random.nextFloat() * 0.04f)
            canvas.drawArc(
                inset,
                SIZE * (0.18f + random.nextFloat() * 0.2f),
                SIZE * (0.95f + random.nextFloat() * 0.25f),
                SIZE * (1.15f + random.nextFloat() * 0.2f),
                190f + random.nextFloat() * 20f,
                70f + random.nextFloat() * 50f,
                false,
                stroke,
            )
        }
        val curves = 3 + look.lineCount / 5
        repeat(curves) { index ->
            stroke.color = withAlpha(if (index % 2 == 0) look.ink else look.accent, 80 + random.nextInt(40))
            stroke.strokeWidth = 0.8f + random.nextFloat() * 0.7f
            val path = Path()
            val startY = SIZE * (0.12f + random.nextFloat() * 0.76f)
            path.moveTo(-24f, startY)
            path.cubicTo(
                SIZE * (0.22f + random.nextFloat() * 0.16f),
                startY + (random.nextFloat() - 0.5f) * SIZE * 0.38f,
                SIZE * (0.58f + random.nextFloat() * 0.16f),
                startY + (random.nextFloat() - 0.5f) * SIZE * 0.42f,
                SIZE + 24f,
                SIZE * (0.14f + random.nextFloat() * 0.72f),
            )
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawGeometry(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val fill = fillPaint()
        val stroke = strokePaint()
        val clusterX = SIZE * (0.62f + random.nextFloat() * 0.16f)
        val clusterY = SIZE * (0.22f + random.nextFloat() * 0.14f)
        val circles = 3 + look.blobCount
        repeat(circles) { index ->
            val radius = SIZE * (0.10f + index * 0.045f + features.bass * 0.04f + random.nextFloat() * 0.04f)
            val cx = clusterX + (random.nextFloat() - 0.5f) * SIZE * 0.16f - index * 8f
            val cy = clusterY + index * SIZE * 0.07f + (random.nextFloat() - 0.5f) * 18f
            fill.color = withAlpha(
                if (index % 2 == 0) look.accent else look.ink,
                42 + random.nextInt(28),
            )
            canvas.drawCircle(cx, cy, radius, fill)
        }
        fill.color = withAlpha(look.accent, 50)
        canvas.drawCircle(
            SIZE * (-0.02f + random.nextFloat() * 0.08f),
            SIZE * (0.86f + random.nextFloat() * 0.08f),
            SIZE * (0.34f + features.bass * 0.08f),
            fill,
        )
        stroke.color = withAlpha(look.accent, 130)
        stroke.strokeWidth = 1.3f
        canvas.drawArc(
            SIZE * -0.22f,
            SIZE * (0.28f + random.nextFloat() * 0.08f),
            SIZE * (1.08f + random.nextFloat() * 0.08f),
            SIZE * 1.28f,
            198f,
            118f,
            false,
            stroke,
        )
        stroke.color = withAlpha(look.ink, 70)
        stroke.strokeWidth = 1f
        val curve = Path()
        curve.moveTo(SIZE * (0.18f + random.nextFloat() * 0.1f), -8f)
        curve.cubicTo(
            SIZE * (0.12f + random.nextFloat() * 0.08f),
            SIZE * 0.32f,
            SIZE * (0.28f + random.nextFloat() * 0.1f),
            SIZE * 0.62f,
            SIZE * (0.22f + random.nextFloat() * 0.12f),
            SIZE + 8f,
        )
        canvas.drawPath(curve, stroke)
        fill.color = withAlpha(look.accent, 170)
        canvas.drawCircle(clusterX + SIZE * 0.08f, clusterY + SIZE * 0.28f, 5f + random.nextFloat() * 3f, fill)
        fill.color = withAlpha(look.ink, 90)
        canvas.drawCircle(SIZE * 0.28f, SIZE * 0.48f, 7f + random.nextFloat() * 4f, fill)
        canvas.drawCircle(SIZE * 0.18f, SIZE * 0.40f, 4f, fill)
    }

    private fun drawShards(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val fill = fillPaint()
        val stroke = strokePaint()
        val white = 0xFFF4F7FA.toInt()
        val bursts = 3 + if (features.dynamics > 0.40f) 1 else 0
        repeat(bursts) {
            val ox = SIZE * (0.16f + random.nextFloat() * 0.68f)
            val oy = SIZE * (0.16f + random.nextFloat() * 0.68f)
            val rays = 14 + look.lineCount / 2
            repeat(rays) { index ->
                val angle = random.nextFloat() * Math.PI.toFloat() * 2f
                val length = SIZE * (0.34f + features.density * 0.28f + random.nextFloat() * 0.42f)
                drawShard(
                    canvas,
                    fill,
                    ox,
                    oy,
                    angle,
                    length,
                    4.2f + features.loudness * 8f + random.nextFloat() * 7f,
                    shardColor(look, white, index),
                    185 + random.nextInt(60),
                )
            }
        }
        repeat(22 + look.lineCount) { index ->
            drawShard(
                canvas,
                fill,
                random.nextFloat() * SIZE,
                random.nextFloat() * SIZE,
                random.nextFloat() * Math.PI.toFloat() * 2f,
                SIZE * (0.28f + random.nextFloat() * 0.50f),
                3.2f + random.nextFloat() * 6.5f,
                shardColor(look, white, index + 3),
                165 + random.nextInt(75),
            )
        }
        repeat(48 + look.lineCount) { index ->
            stroke.color = withAlpha(
                when (index % 5) {
                    0 -> look.accent
                    1 -> look.ink
                    2 -> look.highlight
                    else -> white
                },
                170 + random.nextInt(75),
            )
            stroke.strokeWidth = 0.9f + random.nextFloat() * 2.1f
            val path = Path()
            var x = random.nextFloat() * SIZE
            var y = random.nextFloat() * SIZE
            path.moveTo(x, y)
            repeat(2 + random.nextInt(5)) {
                x += (random.nextFloat() - 0.5f) * SIZE * 0.42f
                y += (random.nextFloat() - 0.5f) * SIZE * 0.42f
                path.lineTo(x, y)
            }
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawWaves(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val stroke = strokePaint()
        val fill = fillPaint()
        val gold = mix(0xFFE6C56A.toInt(), look.accent, 0.35f)
        val cyan = mix(0xFF7FE7FF.toInt(), look.highlight, 0.40f)
        val bands = 5
        repeat(bands) { band ->
            val base = SIZE * (0.06f + band * 0.18f + random.nextFloat() * 0.03f)
            val lines = 18 + look.lineCount / 2
            val phase = band * 0.7f + random.nextFloat() * 0.4f
            val amp = 18f + features.dynamics * 22f + band * 2f
            repeat(lines) { index ->
                val y0 = base + index * 2.2f
                val goldLine = index % 5 == 0
                stroke.color = withAlpha(
                    when {
                        goldLine -> gold
                        index % 3 == 0 -> cyan
                        else -> look.ink
                    },
                    90 + index * 3,
                )
                stroke.strokeWidth = if (goldLine) 1.45f else 1.0f + features.loudness * 0.55f
                val path = Path()
                path.moveTo(0f, y0)
                var x = 0f
                while (x <= SIZE) {
                    val wave = sin((x / SIZE) * Math.PI.toFloat() * (2.4f + band * 0.35f) + phase)
                    val drift = sin((x / SIZE) * Math.PI.toFloat() * 1.1f + band) * 6f
                    path.lineTo(x, y0 + wave * amp + drift)
                    x += 6f
                }
                canvas.drawPath(path, stroke)
            }
        }
        repeat(3) { index ->
            val cx = SIZE * (0.18f + random.nextFloat() * 0.64f)
            val cy = SIZE * (0.22f + random.nextFloat() * 0.56f)
            val radius = 14f + random.nextFloat() * 12f
            val glow = if (index == 1) cyan else gold
            fill.shader = RadialGradient(
                cx,
                cy,
                radius * 2.8f,
                withAlpha(glow, 230),
                withAlpha(look.background, 0),
                Shader.TileMode.CLAMP,
            )
            canvas.drawCircle(cx, cy, radius * 2.8f, fill)
            fill.shader = null
            fill.color = withAlpha(if (index == 1) 0xFFD8FBFF.toInt() else 0xFFFFF1B0.toInt(), 240)
            canvas.drawCircle(cx, cy, radius * 0.38f, fill)
            stroke.color = withAlpha(glow, 170)
            stroke.strokeWidth = 1.1f
            canvas.drawCircle(cx, cy, radius, stroke)
            canvas.drawCircle(cx, cy, radius * 1.45f, stroke)
            fill.color = withAlpha(glow, 200)
            repeat(18) { dot ->
                val angle = dot * (Math.PI.toFloat() * 2f / 18f)
                canvas.drawCircle(
                    cx + cos(angle) * radius * 1.85f,
                    cy + sin(angle) * radius * 1.85f,
                    1.4f,
                    fill,
                )
            }
        }
        stroke.strokeWidth = 1f
        repeat(10) { index ->
            val x = SIZE * random.nextFloat()
            val y1 = SIZE * random.nextFloat() * 0.35f
            val y2 = SIZE * (0.45f + random.nextFloat() * 0.5f)
            stroke.color = withAlpha(if (index % 2 == 0) cyan else look.ink, 90)
            canvas.drawLine(x, y1, x + (random.nextFloat() - 0.5f) * 18f, y2, stroke)
            fill.color = withAlpha(gold, 180)
            canvas.drawCircle(x, y1 + 8f, 1.6f, fill)
        }
    }

    private fun drawShard(
        canvas: Canvas,
        fill: Paint,
        cx: Float,
        cy: Float,
        angle: Float,
        length: Float,
        width: Float,
        color: Int,
        alpha: Int,
    ) {
        val dx = cos(angle)
        val dy = sin(angle)
        val path = Path()
        path.moveTo(cx - dx * length * 0.15f, cy - dy * length * 0.15f)
        path.lineTo(cx + dy * width, cy - dx * width)
        path.lineTo(cx + dx * length, cy + dy * length)
        path.lineTo(cx - dy * width * 0.35f, cy + dx * width * 0.35f)
        path.close()
        fill.color = withAlpha(color, alpha)
        canvas.drawPath(path, fill)
    }

    private fun shardColor(look: SoundCoverLook, white: Int, index: Int): Int = when (index % 6) {
        0, 1 -> look.accent
        2 -> look.ink
        3 -> look.highlight
        else -> white
    }

    private fun mix(left: Int, right: Int, amount: Float): Int {
        val t = amount.coerceIn(0f, 1f)
        fun channel(shift: Int): Int {
            val a = (left shr shift) and 0xFF
            val b = (right shr shift) and 0xFF
            return (a + (b - a) * t).toInt().coerceIn(0, 255)
        }
        return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
    }

    private fun brown(look: SoundCoverLook, lightness: Float): Int {
        val hue = 32f
        return SoundCoverLook.hsl(hue, 0.38f, lightness.coerceIn(0.18f, 0.62f)).let { color ->
            if (look.background == color) look.accent else color
        }
    }

    private fun drawGrain(canvas: Canvas, look: SoundCoverLook, random: Random) {
        val paint = fillPaint()
        val dark = look.family == SoundCoverFamily.SHARDS || look.family == SoundCoverFamily.WAVES
        val count = if (dark) 2200 else 5200
        repeat(count) {
            paint.color = withAlpha(
                if (dark) 0xFFFFFFFF.toInt() else look.ink,
                if (dark) 8 + random.nextInt(16) else 14 + random.nextInt(22),
            )
            canvas.drawPoint(random.nextFloat() * SIZE, random.nextFloat() * SIZE, paint)
        }
    }

    private fun fillPaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private fun strokePaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}
