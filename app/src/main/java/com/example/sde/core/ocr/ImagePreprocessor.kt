package com.example.sde.core.ocr

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import kotlin.math.abs

/**
 * تجهيز الصورة قبل OCR: تحويل إلى رمادي، تصحيح الميل، ثم صورة ثنائية للكشف عن الجداول.
 */
object ImagePreprocessor {

    private const val MIN_CORRECTION_DEGREES = 0.3f

    class Prepared(
        /** الصورة الرمادية بعد تصحيح الميل، وهي التي تُمرر إلى Tesseract. */
        val gray: Bitmap,
        /** نسخة ثنائية من الصورة نفسها، تُستخدم لكشف الجداول. */
        val binary: BinaryImage,
        val skewDegrees: Float,
    )

    fun prepare(source: Bitmap): Prepared {
        val gray = toGrayscale(source)
        val firstBinary = binarize(gray)
        val angle = SkewEstimator.estimateDegrees(firstBinary)
        if (abs(angle) < MIN_CORRECTION_DEGREES) {
            return Prepared(gray, firstBinary, 0f)
        }
        // الزاوية الموجبة تعني ميلًا لأسفل نحو اليمين، فنديرها بعكسها لتصحيح الميل
        val straightened = rotate(gray, -angle)
        return Prepared(straightened, binarize(straightened), angle)
    }

    fun toGrayscale(source: Bitmap): Bitmap {
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val y = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
            pixels[i] = (0xFF shl 24) or (y shl 16) or (y shl 8) or y
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    fun binarize(gray: Bitmap): BinaryImage {
        val w = gray.width
        val h = gray.height
        val pixels = IntArray(w * h)
        gray.getPixels(pixels, 0, w, 0, 0, w, h)
        val histogram = IntArray(256)
        for (p in pixels) histogram[p and 0xFF]++
        val threshold = Otsu.threshold(histogram)
        return BinaryImage.build(w, h) { x, y -> (pixels[y * w + x] and 0xFF) <= threshold }
    }

    /** تحويل الصورة الثنائية إلى Bitmap أبيض وأسود، لتجربة قراءة ثانية بها. */
    fun toBitmap(binary: BinaryImage): Bitmap {
        val w = binary.width
        val h = binary.height
        val black = 0xFF000000.toInt()
        val white = 0xFFFFFFFF.toInt()
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                pixels[y * w + x] = if (binary.isDark(x, y)) black else white
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    /** تدوير مع الحفاظ على الأبعاد الأصلية، والخلفية بيضاء بدل الشفافية. */
    fun rotate(bitmap: Bitmap, degrees: Float): Bitmap {
        val out = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        canvas.rotate(degrees, bitmap.width / 2f, bitmap.height / 2f)
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        return out
    }
}
