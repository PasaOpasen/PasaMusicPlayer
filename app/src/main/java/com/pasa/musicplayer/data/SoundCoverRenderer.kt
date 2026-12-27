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
            SoundCoverFamily.CROSSES -> drawCrosses(canvas, look, features, random)
            SoundCoverFamily.BLOCKS -> drawBlocks(canvas, look, features, random)
            SoundCoverFamily.TRIANGLES -> drawTriangles(canvas, look, features, random)
            SoundCoverFamily.SPIRALS -> drawSpirals(canvas, look, features, random)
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
        val wash = mix(look.accent, look.background, 0.28f)
        val deep = mix(look.ink, look.background, 0.18f)
        val layout = ((features.bass * 7f + features.tempo * 5f + features.lowMid * 3f) * 10f).toInt() % 3
        val corners = when (layout) {
            0 -> listOf(
                SIZE * (-0.08f + random.nextFloat() * 0.18f) to SIZE * (0.72f + random.nextFloat() * 0.28f),
                SIZE * (0.78f + random.nextFloat() * 0.28f) to SIZE * (0.78f + random.nextFloat() * 0.22f),
                SIZE * (0.82f + random.nextFloat() * 0.22f) to SIZE * (-0.06f + random.nextFloat() * 0.16f),
                SIZE * (-0.04f + random.nextFloat() * 0.12f) to SIZE * (0.08f + random.nextFloat() * 0.18f),
            )
            1 -> listOf(
                SIZE * (0.18f + random.nextFloat() * 0.16f) to SIZE * (-0.06f + random.nextFloat() * 0.12f),
                SIZE * (0.72f + random.nextFloat() * 0.18f) to SIZE * (0.12f + random.nextFloat() * 0.16f),
                SIZE * (0.08f + random.nextFloat() * 0.14f) to SIZE * (0.78f + random.nextFloat() * 0.18f),
                SIZE * (0.62f + random.nextFloat() * 0.22f) to SIZE * (0.86f + random.nextFloat() * 0.16f),
            )
            else -> listOf(
                SIZE * (0.46f + random.nextFloat() * 0.12f) to SIZE * (0.42f + random.nextFloat() * 0.16f),
                SIZE * (-0.06f + random.nextFloat() * 0.10f) to SIZE * (0.36f + random.nextFloat() * 0.20f),
                SIZE * (0.92f + random.nextFloat() * 0.12f) to SIZE * (0.58f + random.nextFloat() * 0.18f),
                SIZE * (0.28f + random.nextFloat() * 0.16f) to SIZE * (0.90f + random.nextFloat() * 0.12f),
            )
        }
        corners.forEachIndexed { index, (cx, cy) ->
            val radius = SIZE * (0.36f + features.bass * 0.16f + random.nextFloat() * 0.18f + layout * 0.03f)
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
        val washX = SIZE * (0.12f + random.nextFloat() * 0.28f + layout * 0.08f)
        val washY = if (layout == 1) SIZE * (0.08f + random.nextFloat() * 0.12f) else SIZE * (0.88f + random.nextFloat() * 0.10f)
        val washRadius = SIZE * (0.48f + random.nextFloat() * 0.16f)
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
            stroke.color = withAlpha(if (index % 3 == 0) look.accent else look.ink, 80 + random.nextInt(50))
            stroke.strokeWidth = 0.9f + random.nextFloat() * 0.8f
            val inset = SIZE * (-0.35f + index * 0.07f + random.nextFloat() * 0.04f)
            val top = if (layout == 1) SIZE * (0.02f + random.nextFloat() * 0.16f) else SIZE * (0.18f + random.nextFloat() * 0.2f)
            canvas.drawArc(
                inset,
                top,
                SIZE * (0.95f + random.nextFloat() * 0.25f),
                SIZE * (1.15f + random.nextFloat() * 0.2f),
                190f + random.nextFloat() * 20f + layout * 18f,
                70f + random.nextFloat() * 50f,
                false,
                stroke,
            )
        }
        val curves = 3 + look.lineCount / 5
        repeat(curves) { index ->
            stroke.color = withAlpha(if (index % 2 == 0) look.ink else look.accent, 90 + random.nextInt(40))
            stroke.strokeWidth = 0.8f + random.nextFloat() * 0.7f
            val path = Path()
            if (layout == 2) {
                val startX = SIZE * (0.10f + random.nextFloat() * 0.76f)
                path.moveTo(startX, -24f)
                path.cubicTo(
                    startX + (random.nextFloat() - 0.5f) * SIZE * 0.38f,
                    SIZE * (0.22f + random.nextFloat() * 0.16f),
                    startX + (random.nextFloat() - 0.5f) * SIZE * 0.42f,
                    SIZE * (0.58f + random.nextFloat() * 0.16f),
                    SIZE * (0.12f + random.nextFloat() * 0.76f),
                    SIZE + 24f,
                )
            } else {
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
            }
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
        val wash = mix(look.accent, look.background, 0.22f)
        val deep = mix(look.ink, look.background, 0.16f)
        val circles = 5 + look.blobCount
        repeat(circles) { index ->
            val radius = SIZE * (0.20f + index * 0.028f + features.bass * 0.08f + random.nextFloat() * 0.10f)
            val cx = SIZE * (random.nextFloat() * 1.16f - 0.08f)
            val cy = SIZE * (random.nextFloat() * 1.16f - 0.08f)
            fill.color = withAlpha(if (index % 2 == 0) wash else deep, 42 + random.nextInt(24))
            canvas.drawCircle(cx, cy, radius, fill)
        }
        fill.color = withAlpha(wash, 48)
        canvas.drawCircle(
            SIZE * (-0.04f + random.nextFloat() * 0.10f),
            SIZE * (0.84f + random.nextFloat() * 0.10f),
            SIZE * (0.38f + features.bass * 0.10f),
            fill,
        )
        val ringX = SIZE * (0.58f + random.nextFloat() * 0.14f)
        val ringY = SIZE * (0.30f + random.nextFloat() * 0.12f)
        stroke.strokeWidth = 1.2f
        repeat(4) { index ->
            stroke.color = withAlpha(if (index % 2 == 0) look.accent else look.highlight, 110 + index * 12)
            canvas.drawCircle(ringX, ringY, SIZE * (0.08f + index * 0.055f), stroke)
        }
        stroke.color = withAlpha(look.ink, 120)
        stroke.strokeWidth = 1.3f
        canvas.drawArc(
            SIZE * -0.18f,
            SIZE * (0.22f + random.nextFloat() * 0.08f),
            SIZE * (1.12f + random.nextFloat() * 0.08f),
            SIZE * 1.22f,
            198f,
            128f,
            false,
            stroke,
        )
        fill.color = withAlpha(look.accent, 180)
        repeat(10) { index ->
            val angle = index * (Math.PI.toFloat() * 2f / 10f) + random.nextFloat() * 0.2f
            canvas.drawCircle(
                ringX + cos(angle) * SIZE * 0.28f,
                ringY + sin(angle) * SIZE * 0.28f,
                2.2f + random.nextFloat() * 1.6f,
                fill,
            )
        }
        fill.color = withAlpha(look.ink, 140)
        canvas.drawCircle(SIZE * 0.22f, SIZE * 0.62f, 6f + random.nextFloat() * 3f, fill)
        canvas.drawCircle(SIZE * 0.16f, SIZE * 0.54f, 3.5f, fill)
    }

    private fun drawShards(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val fill = fillPaint()
        val stroke = strokePaint()
        val pale = mix(0xFFD6E4FF.toInt(), look.ink, 0.35f)
        val mode = when {
            features.tempo >= 0.62f -> 0
            features.bass >= 0.24f -> 1
            features.high >= 0.34f -> 2
            else -> 3
        }
        val bursts = when (mode) {
            0 -> 2
            1 -> 2 + if (features.dynamics > 0.40f) 1 else 0
            2 -> 4
            else -> 3 + if (features.dynamics > 0.40f) 1 else 0
        }
        repeat(bursts) {
            val ox = SIZE * (0.16f + random.nextFloat() * 0.68f)
            val oy = SIZE * (0.16f + random.nextFloat() * 0.68f)
            val rays = when (mode) {
                1 -> 10 + look.lineCount / 3
                2 -> 18 + look.lineCount / 2
                else -> 14 + look.lineCount / 2
            }
            val bias = if (mode == 0) features.tempo * Math.PI.toFloat() else random.nextFloat() * Math.PI.toFloat()
            repeat(rays) { index ->
                val angle = if (mode == 0) {
                    bias + (random.nextFloat() - 0.5f) * 0.9f
                } else {
                    random.nextFloat() * Math.PI.toFloat() * 2f
                }
                val length = SIZE * (
                    when (mode) {
                        1 -> 0.42f + features.bass * 0.22f
                        2 -> 0.22f + features.high * 0.18f
                        else -> 0.34f + features.density * 0.28f
                    } + random.nextFloat() * 0.36f
                    )
                drawShard(
                    canvas,
                    fill,
                    ox,
                    oy,
                    angle,
                    length,
                    (if (mode == 1) 6.4f else 3.6f) + features.loudness * 7f + random.nextFloat() * 6f,
                    shardColor(look, pale, index + mode),
                    185 + random.nextInt(60),
                )
            }
        }
        val scatter = when (mode) {
            1 -> 12 + look.lineCount / 2
            2 -> 28 + look.lineCount
            else -> 18 + look.lineCount
        }
        repeat(scatter) { index ->
            drawShard(
                canvas,
                fill,
                random.nextFloat() * SIZE,
                random.nextFloat() * SIZE,
                if (mode == 0) features.tempo * 2.4f + (random.nextFloat() - 0.5f) * 0.7f
                else random.nextFloat() * Math.PI.toFloat() * 2f,
                SIZE * (0.24f + random.nextFloat() * 0.46f),
                2.8f + random.nextFloat() * 6.2f,
                shardColor(look, pale, index + 3),
                165 + random.nextInt(75),
            )
        }
        val scratches = if (mode == 2) 56 + look.lineCount else 36 + look.lineCount
        repeat(scratches) { index ->
            stroke.color = withAlpha(
                when (index % 5) {
                    0 -> look.accent
                    1 -> look.ink
                    2 -> look.highlight
                    else -> pale
                },
                170 + random.nextInt(75),
            )
            stroke.strokeWidth = 0.9f + random.nextFloat() * 2.1f
            val path = Path()
            var x = random.nextFloat() * SIZE
            var y = random.nextFloat() * SIZE
            path.moveTo(x, y)
            repeat(2 + random.nextInt(5)) {
                if (mode == 0) {
                    x += SIZE * (0.08f + random.nextFloat() * 0.22f)
                    y += (random.nextFloat() - 0.5f) * SIZE * 0.18f
                } else {
                    x += (random.nextFloat() - 0.5f) * SIZE * 0.42f
                    y += (random.nextFloat() - 0.5f) * SIZE * 0.42f
                }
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
        val ice = mix(0xFFD6E8FF.toInt(), look.ink, 0.30f)
        val cyan = mix(0xFF4C7DFF.toInt(), look.accent, 0.35f)
        val bands = 5
        repeat(bands) { band ->
            val base = SIZE * (0.06f + band * 0.18f + random.nextFloat() * 0.03f)
            val lines = 18 + look.lineCount / 2
            val phase = band * 0.7f + random.nextFloat() * 0.4f
            val amp = 18f + features.dynamics * 22f + band * 2f
            repeat(lines) { index ->
                val y0 = base + index * 2.2f
                val iceLine = index % 5 == 0
                stroke.color = withAlpha(
                    when {
                        iceLine -> ice
                        index % 3 == 0 -> cyan
                        else -> look.ink
                    },
                    90 + index * 3,
                )
                stroke.strokeWidth = if (iceLine) 1.45f else 1.0f + features.loudness * 0.55f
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
            val glow = if (index == 1) cyan else ice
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
            fill.color = withAlpha(if (index == 1) 0xFFD8E8FF.toInt() else 0xFFE8F1FF.toInt(), 240)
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
            fill.color = withAlpha(ice, 180)
            canvas.drawCircle(x, y1 + 8f, 1.6f, fill)
        }
    }

    private fun drawCrosses(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val stroke = strokePaint()
        val fill = fillPaint()
        val count = 26 + look.lineCount
        repeat(count) { index ->
            val cx = SIZE * (0.04f + random.nextFloat() * 0.92f)
            val cy = SIZE * (0.04f + random.nextFloat() * 0.92f)
            val arm = 14f + features.density * 28f + random.nextFloat() * 42f + if (index % 5 == 0) 18f else 0f
            val thick = 1.8f + features.loudness * 3.8f + random.nextFloat() * 2.4f
            val angle = if (index % 3 == 0) 0f else random.nextFloat() * 90f
            canvas.save()
            canvas.rotate(angle, cx, cy)
            stroke.color = withAlpha(
                when (index % 3) {
                    0 -> look.accent
                    1 -> look.ink
                    else -> look.highlight
                },
                170 + random.nextInt(70),
            )
            stroke.strokeWidth = thick
            canvas.drawLine(cx - arm, cy, cx + arm, cy, stroke)
            canvas.drawLine(cx, cy - arm, cx, cy + arm, stroke)
            canvas.restore()
        }
        fill.color = withAlpha(look.accent, 80)
        canvas.drawCircle(SIZE * 0.22f, SIZE * 0.78f, 16f + features.bass * 18f, fill)
        stroke.color = withAlpha(look.highlight, 140)
        stroke.strokeWidth = 1.4f
        canvas.drawLine(SIZE * 0.08f, SIZE * 0.18f, SIZE * 0.92f, SIZE * 0.18f, stroke)
        canvas.drawLine(SIZE * 0.82f, SIZE * 0.08f, SIZE * 0.82f, SIZE * 0.92f, stroke)
    }

    private fun drawBlocks(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val fill = fillPaint()
        val stroke = strokePaint()
        val wash = mix(look.accent, look.background, 0.18f)
        val deep = mix(look.ink, look.background, 0.14f)
        val cols = 3
        val rows = 3
        repeat(cols * rows) { index ->
            val col = index % cols
            val row = index / cols
            val inset = SIZE * 0.04f
            val cellW = SIZE / cols
            val cellH = SIZE / rows
            val left = col * cellW + inset + random.nextFloat() * SIZE * 0.03f
            val top = row * cellH + inset + random.nextFloat() * SIZE * 0.03f
            val width = cellW - inset * 2f - random.nextFloat() * SIZE * 0.04f
            val height = cellH - inset * 2f - random.nextFloat() * SIZE * 0.04f
            fill.color = withAlpha(if ((col + row) % 2 == 0) wash else deep, 48 + random.nextInt(28))
            canvas.drawRect(left, top, left + width, top + height, fill)
        }
        fill.color = withAlpha(wash, 70)
        canvas.drawRect(SIZE * 0.08f, SIZE * 0.70f, SIZE * 0.40f, SIZE * 0.92f, fill)
        canvas.drawRect(SIZE * 0.58f, SIZE * 0.10f, SIZE * 0.90f, SIZE * 0.30f, fill)
        stroke.strokeWidth = 1.6f
        repeat(4 + look.blobCount / 2) { index ->
            val width = SIZE * (0.14f + random.nextFloat() * 0.20f)
            val height = SIZE * (0.10f + random.nextFloat() * 0.18f)
            val left = SIZE * (0.06f + random.nextFloat() * 0.64f)
            val top = SIZE * (0.06f + random.nextFloat() * 0.64f)
            stroke.color = withAlpha(if (index % 2 == 0) look.ink else look.highlight, 150 + random.nextInt(40))
            canvas.drawRect(left, top, left + width, top + height, stroke)
        }
        stroke.color = withAlpha(look.accent, 140)
        stroke.strokeWidth = 1.4f
        canvas.drawLine(SIZE * 0.06f, SIZE * 0.34f, SIZE * 0.94f, SIZE * 0.34f, stroke)
        canvas.drawLine(SIZE * 0.06f, SIZE * 0.66f, SIZE * 0.94f, SIZE * 0.66f, stroke)
        canvas.drawLine(SIZE * 0.34f, SIZE * 0.06f, SIZE * 0.34f, SIZE * 0.94f, stroke)
        canvas.drawLine(SIZE * 0.66f, SIZE * 0.06f, SIZE * 0.66f, SIZE * 0.94f, stroke)
    }

    private fun drawTriangles(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val fill = fillPaint()
        val stroke = strokePaint()
        val count = 28 + look.lineCount
        repeat(count) { index ->
            val cx = SIZE * random.nextFloat()
            val cy = SIZE * random.nextFloat()
            val size = 16f + features.dynamics * 34f + random.nextFloat() * 46f + if (index % 6 == 0) 22f else 0f
            val path = Path()
            val angle = random.nextFloat() * Math.PI.toFloat() * 2f
            repeat(3) { corner ->
                val a = angle + corner * (Math.PI.toFloat() * 2f / 3f)
                val x = cx + cos(a) * size
                val y = cy + sin(a) * size
                if (corner == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            if (index % 2 == 0) {
                fill.color = withAlpha(if (index % 4 == 0) look.accent else look.highlight, 80 + random.nextInt(50))
                canvas.drawPath(path, fill)
            }
            stroke.color = withAlpha(if (index % 2 == 0) look.ink else look.accent, 170 + random.nextInt(60))
            stroke.strokeWidth = 1.3f + features.loudness * 1.5f
            canvas.drawPath(path, stroke)
        }
    }

    private fun drawSpirals(
        canvas: Canvas,
        look: SoundCoverLook,
        features: SoundFeatures,
        random: Random,
    ) {
        val stroke = strokePaint()
        val fill = fillPaint()
        val spirals = 3 + look.blobCount / 2
        repeat(spirals) { spiral ->
            val cx = SIZE * (0.22f + random.nextFloat() * 0.56f)
            val cy = SIZE * (0.22f + random.nextFloat() * 0.56f)
            val turns = 3.2f + features.dynamics * 1.6f + random.nextFloat()
            val maxRadius = SIZE * (0.16f + features.loudness * 0.10f + random.nextFloat() * 0.12f)
            stroke.color = withAlpha(
                when (spiral % 3) {
                    0 -> look.accent
                    1 -> look.ink
                    else -> look.highlight
                },
                170 + random.nextInt(50),
            )
            stroke.strokeWidth = 1.3f + features.density * 1.8f
            val path = Path()
            val steps = 70
            repeat(steps) { step ->
                val t = step / (steps - 1f)
                val angle = t * turns * Math.PI.toFloat() * 2f + spiral * 0.7f
                val radius = maxRadius * t
                val x = cx + cos(angle) * radius
                val y = cy + sin(angle) * radius
                if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, stroke)
            fill.color = withAlpha(look.accent, 160)
            canvas.drawCircle(cx, cy, 3.2f + random.nextFloat() * 2f, fill)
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

    private fun drawGrain(canvas: Canvas, look: SoundCoverLook, random: Random) {
        val paint = fillPaint()
        repeat(2200) {
            paint.color = withAlpha(0xFFFFFFFF.toInt(), 8 + random.nextInt(16))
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
