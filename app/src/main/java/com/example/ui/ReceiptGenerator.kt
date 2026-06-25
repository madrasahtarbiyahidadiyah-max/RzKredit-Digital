package com.example.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptGenerator {

    private fun formatRupiah(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        return format.format(amount).replace("Rp", "Rp ").replace(",00", "")
    }

    fun generateReceipt(
        nama: String,
        pokok: Double,
        tenor: Int,
        sisaTenor: Int,
        sisaTagihan: Double,
        angsuran: Double
    ): Bitmap {
        val width = 600
        val height = 750
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Paints
        val bgPaint = Paint().apply { color = 0xFF060D1B.toInt() }
        val borderPaint = Paint().apply {
            color = 0xFF0EA5E9.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val textPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF0EA5E9.toInt()
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtextPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF94A3B8.toInt()
            textSize = 13f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val dashPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF1E293B.toInt()
            strokeWidth = 2f
            style = Paint.Style.STROKE
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(10f, 10f), 0f)
        }
        val labelPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF94A3B8.toInt()
            textSize = 16f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFFFFFFF.toInt()
            textSize = 17f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val highlightValPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF0EA5E9.toInt()
            textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        // Draw background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Draw outer border
        canvas.drawRect(15f, 15f, (width - 15).toFloat(), (height - 15).toFloat(), borderPaint)

        // Draw Header
        canvas.drawText("RZ-KREDIT // BUKTI RESMI", (width / 2).toFloat(), 70f, textPaint)
        canvas.drawText("SISTEM PENCATATAN FINANSIAL TERVERIFIKASI", (width / 2).toFloat(), 95f, subtextPaint)

        // Separator 1
        canvas.drawLine(40f, 125f, (width - 40).toFloat(), 125f, dashPaint)

        // Date and Time
        val sdfDate = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))
        val sdfTime = SimpleDateFormat("HH:mm", Locale("in", "ID"))
        val now = Date()
        val dateStr = sdfDate.format(now) + " (" + sdfTime.format(now) + " WIB)"

        labelPaint.color = 0xFF64748B.toInt()
        labelPaint.textSize = 15f
        canvas.drawText("Waktu Terbit :", 40f, 165f, labelPaint)

        valPaint.color = 0xFFF8FAFC.toInt()
        valPaint.textSize = 15f
        canvas.drawText(dateStr, (width - 40).toFloat(), 165f, valPaint)

        // Separator 2
        canvas.drawLine(40f, 190f, (width - 40).toFloat(), 190f, dashPaint)

        // Rows
        var y = 240f
        fun drawRow(label: String, value: String, isHighlight: Boolean = false) {
            labelPaint.color = 0xFF94A3B8.toInt()
            labelPaint.textSize = 16f
            canvas.drawText(label, 40f, y, labelPaint)

            if (isHighlight) {
                canvas.drawText(value, (width - 40).toFloat(), y, highlightValPaint)
            } else {
                valPaint.color = 0xFFFFFFFF.toInt()
                valPaint.textSize = 17f
                canvas.drawText(value, (width - 40).toFloat(), y, valPaint)
            }
            y += 45f
        }

        drawRow("Nama Debitur", nama.uppercase(), isHighlight = true)
        drawRow("Plafon Pinjaman", formatRupiah(pokok))
        drawRow("Tenor Keseluruhan", "$tenor Bulan")
        drawRow("Sisa Tenor Berjalan", "$sisaTenor Bulan")
        drawRow("Angsuran Per Bulan", formatRupiah(angsuran))

        // Separator 3
        canvas.drawLine(40f, y, (width - 40).toFloat(), y, dashPaint)
        y += 45f

        // Total Tunggakan highlight box
        val boxRect = RectF(40f, y - 35f, (width - 40).toFloat(), y + 60f)
        val boxBgPaint = Paint().apply { color = 0x1E0EA5E9.toInt() }
        val boxBorderPaint = Paint().apply {
            color = 0xFF0EA5E9.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRect(boxRect, boxBgPaint)
        canvas.drawRect(boxRect, boxBorderPaint)

        val boxLabelPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF0EA5E9.toInt()
            textSize = 16f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boxValPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFFFFFFFF.toInt()
            textSize = 25f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("TOTAL TUNGGAKAN :", 60f, y + 16f, boxLabelPaint)
        canvas.drawText(formatRupiah(sisaTagihan), (width - 60).toFloat(), y + 18f, boxValPaint)

        // Footer
        val footerPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF475569.toInt()
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Dokumen ini sah diterbitkan oleh RzKredit Mobile Server.", (width / 2).toFloat(), (height - 65).toFloat(), footerPaint)
        canvas.drawText("https://rzkredit.com // RzFinTech", (width / 2).toFloat(), (height - 45).toFloat(), footerPaint)

        return bitmap
    }
}
