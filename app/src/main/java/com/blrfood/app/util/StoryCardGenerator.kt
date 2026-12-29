package com.blrfood.app.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.blrfood.app.model.Restaurant
import java.io.File
import java.io.FileOutputStream

object StoryCardGenerator {

    fun renderStoryBitmap(
        places: List<Restaurant>,
        hasCustomWishlist: Boolean
    ): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Luxury Deep Espresso -> Terracotta Gradient Background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#15110E"),
                    Color.parseColor("#26150F"),
                    Color.parseColor("#4A1B0C")
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Outer Accent Frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 14f
            color = Color.parseColor("#C84C1C")
        }
        canvas.drawRect(40f, 40f, width - 40f, height - 40f, framePaint)

        // 3. Top Header Tag
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFA27B")
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🍛 BLRfood.com • BENGALURU CULINARY TRAIL", width / 2f, 160f, tagPaint)

        // 4. Main Heading
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 72f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val heading = if (hasCustomWishlist) "My Bangalore Food Trail" else "Bengaluru Top Dining Trail"
        canvas.drawText(heading, width / 2f, 270f, headingPaint)

        // 5. Subtitle
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4C7BA")
            textSize = 36f
            typeface = Typeface.SANS_SERIF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("100% Curated & Authenticated by City Food Critics", width / 2f, 345f, subPaint)

        // 6. Divider Line
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFA27B")
            strokeWidth = 4f
        }
        canvas.drawLine(width / 2f - 200f, 390f, width / 2f + 200f, 390f, dividerPaint)

        // 7. Restaurant Cards
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 255, 255, 255)
        }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(46, 255, 255, 255)
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C84C1C")
        }
        val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBBF24")
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val dishPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8DDD2")
            textSize = 29f
            typeface = Typeface.SANS_SERIF
            textAlign = Paint.Align.LEFT
        }

        val items = places.take(4)
        val startY = 460f
        val cardHeight = 250f
        val cardGap = 40f

        items.forEachIndexed { i, item ->
            val cardTop = startY + i * (cardHeight + cardGap)
            val rect = RectF(100f, cardTop, width - 100f, cardTop + cardHeight)
            canvas.drawRoundRect(rect, 24f, 24f, cardFillPaint)
            canvas.drawRoundRect(rect, 24f, 24f, cardBorderPaint)

            canvas.drawCircle(170f, cardTop + 74f, 36f, badgePaint)
            canvas.drawText("${i + 1}", 170f, cardTop + 86f, numPaint)

            val shortName = if (item.name.length > 26) item.name.take(25) + "…" else item.name
            canvas.drawText(shortName, 230f, cardTop + 80f, titlePaint)

            val meta = "★ ${"%.1f".format(item.rating)}  •  ${item.area}  •  ${item.priceForTwo}"
            val shortMeta = if (meta.length > 38) meta.take(37) + "…" else meta
            canvas.drawText(shortMeta, 230f, cardTop + 140f, metaPaint)

            val dishes = "✨ Must-Try: ${item.mustTry.take(2).joinToString(", ")}"
            val shortDishes = if (dishes.length > 42) dishes.take(41) + "…" else dishes
            canvas.drawText(shortDishes, 230f, cardTop + 198f, dishPaint)
        }

        // 8. Footer
        val footerMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFA27B")
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Explore 60+ verified spots on blrfood.com", width / 2f, 1750f, footerMainPaint)

        val footerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.SANS_SERIF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Interactive Maps • Live Hours • Critic Reviews", width / 2f, 1810f, footerSubPaint)

        return bitmap
    }

    fun saveStoryToCacheAndGetUri(context: Context, bitmap: Bitmap): Uri {
        val dir = File(context.cacheDir, "stories").apply { mkdirs() }
        val file = File(dir, "BLRfood-Trail-${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun saveStoryToGallery(context: Context, bitmap: Bitmap): Boolean {
        val filename = "BLRfood-Trail-${System.currentTimeMillis()}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/BLRfood")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return try {
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
