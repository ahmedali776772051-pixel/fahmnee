package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import kotlin.math.max
import kotlin.math.min

data class LoadedDocumentMedia(
    val fileName: String,
    val sourceType: String,
    val bitmaps: List<Bitmap>,
    val totalPages: Int
)

object DocumentProcessor {

    private const val MAX_DIM = 1440
    private const val MAX_PDF_PAGES = 4

    fun createCameraImageUri(context: Context): Uri {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File.createTempFile("lesson_", ".jpg", dir)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun resolveFileName(context: Context, uri: Uri, fallback: String): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    fun loadImageBitmap(context: Context, uri: Uri): Result<LoadedDocumentMedia> {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcMax = max(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (srcMax / sampleSize > MAX_DIM) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return Result.failure(IllegalStateException("تعذر قراءة الصورة المختارة."))

            val scaled = scaleDownIfNeeded(decoded, MAX_DIM)
            val name = resolveFileName(context, uri, "صورة درس")
            Result.success(
                LoadedDocumentMedia(
                    fileName = name,
                    sourceType = "image",
                    bitmaps = listOf(scaled),
                    totalPages = 1
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalStateException("تعذر تحميل الصورة: ${e.localizedMessage ?: "خطأ غير معروف"}"))
        }
    }

    fun loadPdfBitmaps(context: Context, uri: Uri): Result<LoadedDocumentMedia> {
        return try {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: return Result.failure(IllegalStateException("تعذر فتح ملف PDF."))
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val total = renderer.pageCount
                    if (total <= 0) {
                        return Result.failure(IllegalStateException("ملف PDF فارغ ولا يحتوي على صفحات."))
                    }
                    val count = min(total, MAX_PDF_PAGES)
                    val pages = mutableListOf<Bitmap>()
                    for (i in 0 until count) {
                        renderer.openPage(i).use { page ->
                            val scale = min(2.0f, MAX_DIM.toFloat() / max(page.width, page.height).toFloat())
                            val w = (page.width * scale).toInt().coerceAtLeast(1)
                            val h = (page.height * scale).toInt().coerceAtLeast(1)
                            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                            Canvas(bitmap).drawColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            pages.add(bitmap)
                        }
                    }
                    val name = resolveFileName(context, uri, "ملف PDF")
                    Result.success(
                        LoadedDocumentMedia(
                            fileName = name,
                            sourceType = "pdf",
                            bitmaps = pages,
                            totalPages = total
                        )
                    )
                }
            }
        } catch (e: SecurityException) {
            Result.failure(IllegalStateException("الملف محمي بكلمة مرور أو لا نملك صلاحية قراءته."))
        } catch (e: Exception) {
            Result.failure(IllegalStateException("تعذر قراءة ملف PDF: ${e.localizedMessage ?: "تأكد من سلامة الملف"}"))
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }
}
