package org.sjhstudio.diary.core.platform

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder as PlatformImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.os.Build
import androidx.annotation.RequiresApi
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.roundToInt

actual object ImageDecoder {
    /**
     * 메모리가 모자라면 false를 돌려줘 "읽지 못한 사진" 안내로 이어짐
     * 큰 사진(4800만 화소 등)은 줄이는 동안 수십 MB를 써 저사양 기기에서 메모리 부족이 날 수 있음
     * 메모리 부족은 Exception이 아닌 Error라 바깥 안전망이 못 잡고 앱이 꺼지므로 여기서 잡음
     */
    actual fun writeThumbnail(source: String, target: String, maxSide: Int, quality: Int): Boolean = try {
        shrink(source, target, maxSide, quality)
    } catch (_: OutOfMemoryError) {
        File(target).delete()
        false
    }

    private fun shrink(source: String, target: String, maxSide: Int, quality: Int): Boolean {
        val decoded =
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) decodeScaled(source, maxSide) else decodeSampled(source, maxSide))
                ?: return false
        val bitmap = decoded.bitmap
        // 반올림으로 남은 1px 맞추기와 방향 돌리기를 한 번에
        val scale = minOf(1f, maxSide.toFloat() / max(bitmap.width, bitmap.height))
        val matrix = (if (decoded.upright) Matrix() else orientation(source)).apply { postScale(scale, scale) }
        val result = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        // JPEG에는 투명이 없어 그대로 쓰면 투명한 곳이 검게 나와 흰 바탕에 올림
        val opaque = if (result.hasAlpha()) onWhite(result) else result
        return try {
            // 쓰지 못한 것은 공간 같은 쓰기 문제라 읽을 수 없는 그림과 다르게 알림
            File(target).outputStream().use { opaque.compress(Bitmap.CompressFormat.JPEG, quality, it) }.also {
                if (!it) throw IOException("JPEG를 쓰지 못함")
            }
        } finally {
            if (opaque !== result) opaque.recycle()
            if (result !== bitmap) result.recycle()
            bitmap.recycle()
        }
    }

    /** 푼 그림. [upright]면 방향(EXIF)이 이미 반영됨 */
    private class Decoded(val bitmap: Bitmap, val upright: Boolean)

    /** 긴 변이 [maxSide]가 되게 풀면서 바로 줄임. 방향(EXIF)은 ImageDecoder가 반영 */
    @RequiresApi(Build.VERSION_CODES.P)
    private fun decodeScaled(source: String, maxSide: Int): Decoded? = try {
        val bitmap =
            PlatformImageDecoder.decodeBitmap(PlatformImageDecoder.createSource(File(source))) { decoder, info, _ ->
                val width = info.size.width
                val height = info.size.height
                val scale = maxSide.toFloat() / max(width, height)
                if (scale < 1f) decoder.setTargetSize(max(1, (width * scale).roundToInt()), max(1, (height * scale).roundToInt()))
                // 하드웨어 비트맵은 돌리고 흰 바탕에 올릴 수 없음
                decoder.allocator = PlatformImageDecoder.ALLOCATOR_SOFTWARE
            }
        Decoded(bitmap, upright = true)
    } catch (_: IOException) {
        // 읽기 실패와 깨진 그림(DecodeException도 IOException)
        null
    }

    /**
     * API 28 아래. 2의 거듭제곱으로 덜 읽은 뒤 밀도 비율로 [maxSide]까지 줄임
     * 거듭제곱만으로는 긴 변 2,560~5,119px 사진을 원본 크기로 풀게 됨
     */
    private fun decodeSampled(source: String, maxSide: Int): Decoded? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source, bounds)
        val longSide = max(bounds.outWidth, bounds.outHeight)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (longSide / (sample * 2) >= maxSide) sample *= 2
        val options =
            BitmapFactory.Options().apply {
                inSampleSize = sample
                if (longSide > maxSide) {
                    inDensity = longSide
                    inTargetDensity = maxSide * sample
                }
            }
        return BitmapFactory.decodeFile(source, options)?.let { Decoded(it, upright = false) }
    }

    private fun onWhite(image: Bitmap): Bitmap {
        val flat = Bitmap.createBitmap(image.width, image.height, Bitmap.Config.ARGB_8888)
        Canvas(flat).apply {
            drawColor(Color.WHITE)
            drawBitmap(image, 0f, 0f, null)
        }
        return flat
    }

    actual fun size(path: String): ImageSize? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        return if (bounds.outWidth > 0 && bounds.outHeight > 0) ImageSize(bounds.outWidth, bounds.outHeight) else null
    }

    /** EXIF 방향을 행렬로 바꿈. EXIF가 없는 그림(PNG 등)은 그대로 */
    private fun orientation(source: String): Matrix {
        val matrix = Matrix()
        val value =
            runCatching { ExifInterface(source).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
                .getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        when (value) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)

            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)

            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)

            ExifInterface.ORIENTATION_TRANSPOSE -> matrix.apply {
                postRotate(90f)
                postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)

            ExifInterface.ORIENTATION_TRANSVERSE -> matrix.apply {
                postRotate(-90f)
                postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(-90f)
        }
        return matrix
    }
}
