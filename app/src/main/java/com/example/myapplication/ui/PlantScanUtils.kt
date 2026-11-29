package com.example.myapplication.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.camera.core.ImageProxy
import androidx.core.graphics.get
import androidx.core.graphics.scale
import kotlin.math.max
import kotlin.math.roundToInt

enum class ScanImageSource {
    CAMERA,
    GALLERY
}

data class PlantScanResult(
    val title: String,
    val subtitle: String,
    val healthScore: Int,
    val healthLabel: String,
    val badgeText: String,
    val isHealthy: Boolean,
    val isPlantDetected: Boolean,
    val spadEstimate: String,
    val nitrogenStatus: String,
    val foliageCoverage: String,
    val recommendation: String,
    val source: ScanImageSource
)

/**
 * Converts a CameraX [ImageProxy] into an upright, bounded-resolution [Bitmap]
 * and guarantees [ImageProxy.close] is called.
 */
fun imageProxyToRotatedBitmap(
    imageProxy: ImageProxy,
    maxDimension: Int = 1080
): Bitmap {
    return try {
        val rawBitmap = imageProxy.toBitmap()
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees.toFloat()

        val rotated = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(
                rawBitmap,
                0,
                0,
                rawBitmap.width,
                rawBitmap.height,
                matrix,
                true
            )
        } else {
            rawBitmap
        }
        if (rotated !== rawBitmap) {
            rawBitmap.recycle()
        }

        val scaled = scaleBitmapDown(rotated, maxDimension)
        if (scaled !== rotated) {
            rotated.recycle()
        }
        scaled
    } finally {
        imageProxy.close()
    }
}

/**
 * Loads a gallery or document [Uri] as a software ARGB_8888 [Bitmap] scaled down
 * to at most [maxDimension] on its longest edge so pixel sampling is safe and memory-light.
 */
fun loadScaledBitmapFromUri(
    context: Context,
    uri: Uri,
    maxDimension: Int = 1080
): Bitmap? {
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                // Software allocator is required because pixel sampling reads pixel data directly.
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                val longest = max(width, height)
                if (longest > maxDimension && longest > 0) {
                    val scale = maxDimension.toFloat() / longest.toFloat()
                    val targetWidth = max(1, (width * scale).roundToInt())
                    val targetHeight = max(1, (height * scale).roundToInt())
                    decoder.setTargetSize(targetWidth, targetHeight)
                }
            }
        } else {
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            val rawWidth = boundsOptions.outWidth
            val rawHeight = boundsOptions.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) {
                return@runCatching null
            }

            var sampleSize = 1
            while (max(rawWidth / sampleSize, rawHeight / sampleSize) > maxDimension * 2) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@runCatching null

            val scaled = scaleBitmapDown(decoded, maxDimension)
            if (scaled !== decoded) {
                decoded.recycle()
            }
            scaled
        }
    }.getOrNull()
}

private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val longest = max(bitmap.width, bitmap.height)
    if (longest <= maxDimension || longest <= 0) {
        return bitmap
    }
    val scale = maxDimension.toFloat() / longest.toFloat()
    val targetWidth = max(1, (bitmap.width * scale).roundToInt())
    val targetHeight = max(1, (bitmap.height * scale).roundToInt())
    return bitmap.scale(targetWidth, targetHeight)
}

/**
 * Performs fast preliminary HSV pixel sampling inside the central 70% frame
 * to give realistic test diagnostics before full cloud/on-device AI integration.
 */
fun analyzePlantBitmapPreview(
    bitmap: Bitmap,
    source: ScanImageSource
): PlantScanResult {
    val needsSoftwareCopy = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        bitmap.config == Bitmap.Config.HARDWARE
    val readableBitmap = if (needsSoftwareCopy) {
        bitmap.copy(Bitmap.Config.ARGB_8888, false)
    } else {
        bitmap
    }

    try {
        val width = readableBitmap.width
        val height = readableBitmap.height
        if (width <= 0 || height <= 0) {
            return undetectedLeafResult(coveragePercent = 0, source = source)
        }

        val startX = (width * 0.15f).toInt().coerceIn(0, width - 1)
        val endX = (width * 0.85f).toInt().coerceIn(startX + 1, width)
        val startY = (height * 0.15f).toInt().coerceIn(0, height - 1)
        val endY = (height * 0.85f).toInt().coerceIn(startY + 1, height)

        val stepX = max(1, (endX - startX) / 64)
        val stepY = max(1, (endY - startY) / 64)

        var totalSamples = 0
        var greenSamples = 0
        var yellowSamples = 0
        var brownSamples = 0
        val hsv = FloatArray(3)

        var y = startY
        while (y < endY) {
            var x = startX
            while (x < endX) {
                val pixel = readableBitmap[x, y]
                val r = android.graphics.Color.red(pixel)
                val g = android.graphics.Color.green(pixel)
                val b = android.graphics.Color.blue(pixel)
                android.graphics.Color.RGBToHSV(r, g, b, hsv)

                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]

                when {
                    hue in 65f..165f && sat >= 0.20f && value in 0.15f..0.95f -> greenSamples++
                    hue in 35f..65f && sat >= 0.25f && value >= 0.25f -> yellowSamples++
                    hue in 10f..35f && sat >= 0.25f && value in 0.12f..0.75f -> brownSamples++
                }
                totalSamples++
                x += stepX
            }
            y += stepY
        }

        if (totalSamples == 0) {
            return undetectedLeafResult(coveragePercent = 0, source = source)
        }

        val greenRatio = greenSamples.toFloat() / totalSamples
        val yellowRatio = yellowSamples.toFloat() / totalSamples
        val brownRatio = brownSamples.toFloat() / totalSamples
        val foliageRatio = greenRatio + yellowRatio + brownRatio
        val coveragePercent = (foliageRatio * 100f).roundToInt().coerceIn(0, 100)

        if (foliageRatio < 0.08f) {
            return undetectedLeafResult(coveragePercent = coveragePercent, source = source)
        }

        val healthyShare = (greenRatio / foliageRatio).coerceIn(0f, 1f)
        val yellowShare = (yellowRatio / foliageRatio).coerceIn(0f, 1f)
        val brownShare = (brownRatio / foliageRatio).coerceIn(0f, 1f)

        return when {
            healthyShare >= 0.72f && brownRatio < 0.12f -> {
                val normalized = ((healthyShare - 0.72f) / 0.28f).coerceIn(0f, 1f)
                val score = (84 + normalized * 13f).roundToInt().coerceIn(84, 97)
                val spad = 38.0f + normalized * 8.5f
                PlantScanResult(
                    title = "Tanaman Terindikasi Sehat",
                    subtitle = "Mode Uji Visual • Siap Integrasi AI",
                    healthScore = score,
                    healthLabel = "$score% Sangat Sehat",
                    badgeText = "Optimal",
                    isHealthy = true,
                    isPlantDetected = true,
                    spadEstimate = String.format(java.util.Locale.US, "%.1f", spad),
                    nitrogenStatus = "Normal",
                    foliageCoverage = "$coveragePercent%",
                    recommendation = "Dominasi pigmen hijau daun terlihat merata dan segar. Pertahankan jadwal penyiraman serta nutrisi EC di rentang ideal.",
                    source = source
                )
            }
            yellowRatio >= brownRatio -> {
                val severity = yellowShare.coerceIn(0f, 1f)
                val score = (78 - severity * 20f).roundToInt().coerceIn(58, 78)
                val spad = (35.0f - severity * 9.0f).coerceIn(26.0f, 35.0f)
                PlantScanResult(
                    title = "Indikasi Klorosis Daun",
                    subtitle = "Mode Uji Visual • Perlu Cek Nutrisi",
                    healthScore = score,
                    healthLabel = "$score% Perlu Perhatian",
                    badgeText = "Waspada",
                    isHealthy = false,
                    isPlantDetected = true,
                    spadEstimate = String.format(java.util.Locale.US, "%.1f", spad),
                    nitrogenStatus = "Rendah",
                    foliageCoverage = "$coveragePercent%",
                    recommendation = "Terdeteksi area daun menguning. Periksa kecukupan unsur Nitrogen, pH media, dan level EC nutrisi tanaman Anda.",
                    source = source
                )
            }
            else -> {
                val severity = brownShare.coerceIn(0f, 1f)
                val score = (64 - severity * 22f).roundToInt().coerceIn(42, 64)
                val spad = (32.0f - severity * 10.0f).coerceIn(22.0f, 32.0f)
                PlantScanResult(
                    title = "Indikasi Bercak / Stres Daun",
                    subtitle = "Mode Uji Visual • Perlu Pemeriksaan",
                    healthScore = score,
                    healthLabel = "$score% Stres / Bercak",
                    badgeText = "Periksa",
                    isHealthy = false,
                    isPlantDetected = true,
                    spadEstimate = String.format(java.util.Locale.US, "%.1f", spad),
                    nitrogenStatus = "Waspada",
                    foliageCoverage = "$coveragePercent%",
                    recommendation = "Terdeteksi area kecokelatan atau kering pada daun. Periksa kemungkinan bercak jamur, kelembapan berlebih, atau paparan panas, lalu lanjut ke Rekomendasi AI.",
                    source = source
                )
            }
        }
    } finally {
        if (needsSoftwareCopy && readableBitmap !== bitmap) {
            readableBitmap.recycle()
        }
    }
}

private fun undetectedLeafResult(
    coveragePercent: Int,
    source: ScanImageSource
): PlantScanResult {
    return PlantScanResult(
        title = "Daun Tidak Terdeteksi",
        subtitle = "Objek belum dikenali sebagai daun",
        healthScore = 0,
        healthLabel = "Tidak Terdeteksi",
        badgeText = "Ulangi",
        isHealthy = false,
        isPlantDetected = false,
        spadEstimate = "-",
        nitrogenStatus = "-",
        foliageCoverage = "$coveragePercent%",
        recommendation = "Arahkan daun tanaman lebih dekat ke tengah bingkai atau upload foto daun dengan pencahayaan yang lebih jelas.",
        source = source
    )
}
