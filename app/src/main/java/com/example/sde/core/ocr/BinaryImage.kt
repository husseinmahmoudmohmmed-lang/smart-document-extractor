package com.example.sde.core.ocr

/** صورة ثنائية: true تعني بكسل داكن (حبر أو خط). مستقلة عن Android لتسهيل الاختبار. */
class BinaryImage(
    val width: Int,
    val height: Int,
    private val data: BooleanArray,
) {
    init {
        require(width > 0 && height > 0) { "invalid size" }
        require(data.size == width * height) { "data size mismatch" }
    }

    fun isDark(x: Int, y: Int): Boolean = data[y * width + x]

    companion object {
        fun build(width: Int, height: Int, dark: (x: Int, y: Int) -> Boolean): BinaryImage {
            val data = BooleanArray(width * height)
            for (y in 0 until height) for (x in 0 until width) data[y * width + x] = dark(x, y)
            return BinaryImage(width, height, data)
        }
    }
}
