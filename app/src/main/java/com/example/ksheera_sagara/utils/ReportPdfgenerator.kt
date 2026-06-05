package com.example.ksheera_sagara.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.ksheera_sagara.R
import com.example.ksheera_sagara.ui.report.ReportUiState
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportPdfGenerator {

    fun exportReport(
        context: Context,
        state: ReportUiState
    ) {

        val pdfDocument = PdfDocument()

        val paint = Paint()
        val titlePaint = Paint()

        titlePaint.textSize = 24f
        titlePaint.isFakeBoldText = true

        paint.textSize = 16f

        val pageInfo = PdfDocument.PageInfo.Builder(
            1080,
            1920,
            1
        ).create()

        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas
        drawProfessionalReport(
            context = context,
            canvas = canvas,
            state = state
        )

        pdfDocument.finishPage(page)



        val fileName =
            "Ksheera_Report_${System.currentTimeMillis()}.pdf"

        try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                val resolver = context.contentResolver

                val contentValues = ContentValues().apply {

                    put(
                        MediaStore.MediaColumns.DISPLAY_NAME,
                        fileName
                    )

                    put(
                        MediaStore.MediaColumns.MIME_TYPE,
                        "application/pdf"
                    )

                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS +
                                "/KsheeraSagaraReports"
                    )
                }

                val uri = resolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    contentValues
                )

                uri?.let {

                    resolver.openOutputStream(it)?.use { stream ->

                        pdfDocument.writeTo(stream)
                    }
                }

            } else {

                val directory = File(
                    Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS
                    ),
                    "KsheeraSagaraReports"
                )

                if (!directory.exists()) {
                    directory.mkdirs()
                }

                val file = File(directory, fileName)

                pdfDocument.writeTo(
                    FileOutputStream(file)
                )
            }

            Toast.makeText(
                context,
                "PDF saved to Downloads",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {

            Toast.makeText(
                context,
                "Failed: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }

        pdfDocument.close()
    }
    fun createReportPdfFile(
        context: Context,
        state: ReportUiState
    ): File {

        val pdfDocument = PdfDocument()

        val pageInfo =
            PdfDocument.PageInfo.Builder(
                1240,
                2200,
                1
            ).create()

        val page =
            pdfDocument.startPage(pageInfo)

        val canvas =
            page.canvas

        drawProfessionalReport(
            context = context,
            canvas = canvas,
            state = state
        )

        pdfDocument.finishPage(page)

        val fileName =
            "Ksheera_Report_${System.currentTimeMillis()}.pdf"

        val file =
            File(
                context.cacheDir,
                fileName
            )

        FileOutputStream(file).use {

            pdfDocument.writeTo(it)
        }

        pdfDocument.close()

        return file
    }
    fun shareReportPdf(
        context: Context,
        state: ReportUiState
    ) {
        val pdfFile = createReportPdfFile(context, state)

        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Ksheera Sagara Report")
            putExtra(Intent.EXTRA_TEXT, "Sharing the latest dairy report.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(shareIntent, "Share Report")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun parseCurrency(value: String): Double {
        return value
            .replace("₹", "")
            .replace(",", "")
            .trim()
            .toDoubleOrNull() ?: 0.0
    }

    private fun calculateProfit(
        state: ReportUiState
    ): String {

        val income = parseCurrency(state.totalIncome)

        val expense = parseCurrency(state.totalExpense)

        return "₹%.2f".format(
            income - expense
        )
    }
    private fun drawProfessionalReport(
        context: Context,
        canvas: android.graphics.Canvas,
        state: ReportUiState
    ) {

        var y = 80

        val headerPaint = Paint().apply {
            textSize = 38f
            isFakeBoldText = true
            color = Color.parseColor("#1F2A3D")
        }

        val sectionPaint = Paint().apply {
            textSize = 24f
            isFakeBoldText = true
            color = Color.parseColor("#2E7D5A")
        }

        val bodyPaint = Paint().apply {
            textSize = 18f
            color = Color.parseColor("#24324A")
        }
        val incomePaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
            color = Color.parseColor("#16A34A")
        }

        val expensePaint = Paint().apply {
            textSize = 18f
            isFakeBoldText = true
            color = Color.parseColor("#DC2626")
        }

        val profitPaint = Paint().apply {
            textSize = 22f
            isFakeBoldText = true
            color = Color.parseColor("#2E7D5A")
        }

        val smallPaint = Paint().apply {
            textSize = 14f
            color = Color.parseColor("#6B7C93")
        }

        val cardPaint = Paint().apply {
            color = Color.parseColor("#E8F5E9")
        }
        val snapshotY = y + 310

        val logo =
            BitmapFactory.decodeResource(
                context.resources,
                R.drawable.logo
            )

        val scaledLogo =
            Bitmap.createScaledBitmap(
                logo,
                130,
                130,
                true
            )

        canvas.drawBitmap(
            scaledLogo,
            60f,
            y.toFloat(),
            null
        )

        canvas.drawText(
            "KSHEERA-SAGARA",
            230f,
            130f,
            headerPaint
        )

        canvas.drawText(
            "Dairy Farm Performance Report",
            230f,
            180f,
            bodyPaint
        )

        canvas.drawText(
            "Generated On",
            80f,
            (snapshotY + 110).toFloat(),
            bodyPaint
        )

        canvas.drawText(
            SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            ).format(Date()),
            800f,
            (snapshotY + 110).toFloat(),
            bodyPaint
        )
        canvas.drawText(
            "Net Profit",
            80f,
            (snapshotY + 150).toFloat(),
            bodyPaint
        )

        canvas.drawText(
            calculateProfit(state),
            800f,
            (snapshotY + 150).toFloat(),
            profitPaint
        )

        y = 280

        canvas.drawLine(
            60f,
            y.toFloat(),
            1150f,
            y.toFloat(),
            bodyPaint
        )

        y += 50

        canvas.drawRoundRect(
            50f,
            y.toFloat(),
            1180f,
            (y + 280).toFloat(),
            24f,
            24f,
            cardPaint
        )

        canvas.drawText(
            "FARM OVERVIEW",
            80f,
            (y + 60).toFloat(),
            sectionPaint
        )

        canvas.drawText(
            "Gross Farm Income",
            80f,
            (y + 120).toFloat(),
            bodyPaint
        )

        canvas.drawText(
            state.totalIncome,
            800f,
            (y + 120).toFloat(),
            incomePaint
        )

        canvas.drawText(
            "Operating Expense",
            80f,
            (y + 180).toFloat(),
            bodyPaint
        )

        canvas.drawText(
            state.totalExpense,
            800f,
            (y + 180).toFloat(),
            expensePaint
        )

        canvas.drawText(
            "Net Profit",
            80f,
            (y + 240).toFloat(),
            bodyPaint
        )

        canvas.drawText(
            calculateProfit(state),
            800f,
            (y + 240).toFloat(),
            profitPaint
        )


        canvas.drawRoundRect(
            50f,
            snapshotY.toFloat(),
            1180f,
            (snapshotY + 180).toFloat(),
            24f,
            24f,
            cardPaint
        )

        canvas.drawText(
            "REPORT SNAPSHOT",
            80f,
            (snapshotY + 50).toFloat(),
            sectionPaint
        )

        canvas.drawText(
            "Generated On",
            80f,
            (snapshotY + 110).toFloat(),
            bodyPaint
        )

        canvas.drawText(
            SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            ).format(Date()),
            800f,
            (snapshotY + 110).toFloat(),
            bodyPaint
        )
        canvas.drawText(
            "Net Profit",
            80f,
            (snapshotY + 150).toFloat(),
            bodyPaint
        )

        canvas.drawText(
            calculateProfit(state),
            800f,
            (snapshotY + 150).toFloat(),
            profitPaint
        )
        y += 540

        canvas.drawText(
            "INCOME ANALYSIS",
            60f,
            y.toFloat(),
            sectionPaint
        )

        y += 50

        canvas.drawText(
            "Cow Name",
            80f,
            y.toFloat(),
            bodyPaint
        )

        canvas.drawText(
            "Income",
            850f,
            y.toFloat(),
            bodyPaint
        )

        y += 35

        canvas.drawLine(
            80f,
            y.toFloat(),
            1100f,
            y.toFloat(),
            bodyPaint
        )

        y += 40

        state.incomeByCow.forEach {

            canvas.drawText(
                it.label,
                80f,
                y.toFloat(),
                bodyPaint
            )

            canvas.drawText(
                "₹${it.value.toInt()}",
                850f,
                y.toFloat(),
                incomePaint
            )

            y += 40
        }

        y += 40
        val sortedIncome =
            state.incomeByCow
                .sortedByDescending {
                    it.value
                }

        if (sortedIncome.isNotEmpty()) {

            y += 20

            canvas.drawText(
                "TOP PERFORMERS",
                60f,
                y.toFloat(),
                sectionPaint
            )

            y += 50

            sortedIncome.take(3)
                .forEachIndexed { index, item ->

                    val medal =
                        when(index) {
                            0 -> "🥇"
                            1 -> "🥈"
                            else -> "🥉"
                        }

                    canvas.drawText(
                        "$medal ${item.label}",
                        80f,
                        y.toFloat(),
                        bodyPaint
                    )

                    canvas.drawText(
                        "₹${item.value.toInt()}",
                        850f,
                        y.toFloat(),
                        incomePaint
                    )

                    y += 40
                }

            y += 40
        }
        canvas.drawText(
            "EXPENSE ANALYSIS",
            60f,
            y.toFloat(),
            sectionPaint
        )

        y += 50

        canvas.drawText(
            "Category",
            80f,
            y.toFloat(),
            bodyPaint
        )

        canvas.drawText(
            "Amount",
            850f,
            y.toFloat(),
            bodyPaint
        )

        y += 35

        canvas.drawLine(
            80f,
            y.toFloat(),
            1100f,
            y.toFloat(),
            bodyPaint
        )

        y += 40

        state.expenseShare.forEach {

            canvas.drawText(
                it.label,
                80f,
                y.toFloat(),
                bodyPaint
            )

            canvas.drawText(
                "₹${it.value.toInt()}",
                850f,
                y.toFloat(),
                expensePaint
            )

            y += 40
        }

        y += 50

        canvas.drawText(
            "MONTHLY TREND SUMMARY",
            60f,
            y.toFloat(),
            sectionPaint
        )

        y += 50

        state.monthlyTrends.forEach {

            canvas.drawText(
                "${it.month}  |  Income ₹${it.income.toInt()}  |  Expense ₹${it.expense.toInt()}",
                80f,
                y.toFloat(),
                bodyPaint
            )

            y += 35
        }

        y += 50

        val topCow =
            state.incomeByCow.maxByOrNull {
                it.value
            }

        val topExpense =
            state.expenseShare.maxByOrNull {
                it.value
            }

        canvas.drawText(
            "KEY INSIGHTS",
            60f,
            y.toFloat(),
            sectionPaint
        )

        y += 50

        canvas.drawText(
            "• Highest Earning Cow: ${topCow?.label ?: "-"}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 35

        canvas.drawText(
            "• Largest Expense Category: ${topExpense?.label ?: "-"}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 35

        canvas.drawText(
            "• Net Profit: ${calculateProfit(state)}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 80
        y += 20

        canvas.drawText(
            "REPORT CONCLUSION",
            60f,
            y.toFloat(),
            sectionPaint
        )

        y += 50

        canvas.drawText(
            "The farm generated ${state.totalIncome}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 30

        canvas.drawText(
            "against operating expenses of ${state.totalExpense}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 30

        canvas.drawText(
            "resulting in a net profit of ${calculateProfit(state)}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 50

        canvas.drawText(
            "Top Performing Cow: ${topCow?.label ?: "-"}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 30

        canvas.drawText(
            "Largest Expense Category: ${topExpense?.label ?: "-"}",
            80f,
            y.toFloat(),
            bodyPaint
        )

        y += 50
        canvas.drawLine(
            60f,
            y.toFloat(),
            1150f,
            y.toFloat(),
            bodyPaint
        )

        y += 40

        canvas.drawText(
            "Generated by Ksheera-Sagara",
            60f,
            y.toFloat(),
            smallPaint
        )

        canvas.drawText(
            "Page 1",
            1050f,
            y.toFloat(),
            smallPaint
        )
    }

}