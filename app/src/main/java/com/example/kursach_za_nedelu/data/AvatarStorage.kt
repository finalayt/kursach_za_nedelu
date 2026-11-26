package com.example.kursach_za_nedelu.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Сохраняет выбранную аватарку во внутреннее хранилище приложения (уменьшенной копией). */
object AvatarStorage {
    private const val MAX_SIDE = 512

    /** Возвращает путь к сохранённому файлу или null, если не получилось. */
    suspend fun save(context: Context, userId: Long, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val bitmap = decode(context, uri) ?: return@withContext null
                val dir = File(context.filesDir, "avatars").apply { mkdirs() }
                // имя с временем, чтобы интерфейс заметил смену файла
                val file = File(dir, "avatar_${userId}_${System.currentTimeMillis()}.jpg")
                file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
                // старые аватарки этого пользователя удаляем
                dir.listFiles { f -> f.name.startsWith("avatar_${userId}_") && f != file }
                    ?.forEach { it.delete() }
                file.absolutePath
            } catch (e: Exception) {
                null
            }
        }

    private fun decode(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder сам учитывает поворот фото
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val scale = MAX_SIDE.toFloat() / maxOf(w, h)
                if (scale < 1f) {
                    decoder.setTargetSize(
                        (w * scale).toInt().coerceAtLeast(1),
                        (h * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        }
    }
}
