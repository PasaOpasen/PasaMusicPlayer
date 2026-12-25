package com.pasa.musicplayer.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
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
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        repeat(look.blobCount) { index ->
            fill.color = withAlpha(if (index % 2 == 0) look.accent else look.ink, 48 + random.nextInt(50))
            val radius = SIZE * (0.16f + features.bass * 0.18f + random.nextFloat() * 0.12f)
            val cx = SIZE * (0.18f + random.nextFloat() * 0.64f)
            val cy = SIZE * (0.18f + random.nextFloat() * 0.64f)
            canvas.drawCircle(cx, cy, radius, fill)
        }
        repeat(look.lineCount) { index ->
            stroke.color = withAlpha(if (index % 3 == 0) look.accent else look.ink, 150 + random.nextInt(90))
            stroke.strokeWidth = look.stroke * (0.7f + random.nextFloat() * 0.8f)
            val path = Path()
            val startX = random.nextFloat() * SIZE
            val startY = random.nextFloat() * SIZE
            path.moveTo(startX, startY)
            if (look.curved) {
                path.cubicTo(
                    random.nextFloat() * SIZE,
                    random.nextFloat() * SIZE,
                    random.nextFloat() * SIZE,
                    random.nextFloat() * SIZE,
                    random.nextFloat() * SIZE,
                    random.nextFloat() * SIZE,
                )
            } else {
                val angle = random.nextFloat() * Math.PI.toFloat()
                val length = SIZE * (0.35f + random.nextFloat() * 0.7f)
                path.lineTo(
                    startX + cos(angle) * length,
                    startY + sin(angle) * length,
                )
                if (random.nextBoolean()) {
                    path.lineTo(
                        random.nextFloat() * SIZE,
                        random.nextFloat() * SIZE,
                    )
                }
            }
            canvas.drawPath(path, stroke)
        }
        return bitmap
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)
}
