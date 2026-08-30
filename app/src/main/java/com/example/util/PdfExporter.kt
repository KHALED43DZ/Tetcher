package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.model.ExamDocument
import com.example.data.model.QuestionItem
import com.example.data.model.QuestionType
import java.io.File
import java.io.FileOutputStream
import java.io.FileInputStream

object PdfExporter {

    // A4 dimensions in points (1 pt = 1/72 inch)
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    private const val MARGIN_X = 36f // 0.5 inch margins
    private const val MARGIN_Y = 32f

    fun generateExamPdf(context: Context, exam: ExamDocument): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        drawExamPage(canvas, exam)

        pdfDocument.finishPage(page)

        val outputDir = File(context.cacheDir, "generated_exams").apply { mkdirs() }
        val sanitizedTitle = exam.title.replace(Regex("[^a-zA-Z0-9\\u0600-\\u06FF_-]"), "_")
        val file = File(outputDir, "Exam_${sanitizedTitle}_${System.currentTimeMillis()}.pdf")

        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return file
    }

    private fun drawExamPage(canvas: Canvas, exam: ExamDocument) {
        val usableWidth = PAGE_WIDTH - (MARGIN_X * 2)

        // Background: Clean white page
        val bgPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        // 1. Decorative border
        if (exam.settings.showBorderFrame) {
            drawDecorativeBorder(canvas)
        }

        var currentY = MARGIN_Y + 12f

        // 2. Administrative Header
        currentY = drawAdministrativeHeader(canvas, exam, MARGIN_X + 8f, currentY, usableWidth - 16f)

        // 3. Student Identification Bar
        currentY = drawStudentBar(canvas, exam, MARGIN_X + 8f, currentY, usableWidth - 16f)

        // 4. Questions
        val contentWidth = usableWidth - 16f
        val leftX = MARGIN_X + 8f

        for ((index, question) in exam.questions.withIndex()) {
            if (currentY > PAGE_HEIGHT - 60f) break // Protect page boundaries
            currentY = drawQuestion(canvas, question, index + 1, leftX, currentY, contentWidth, exam.settings.showPointBadges)
            currentY += 8f
        }

        // 5. Footer
        drawFooter(canvas, exam)
    }

    private fun drawDecorativeBorder(canvas: Canvas) {
        val outerBorderPaint = Paint().apply {
            color = Color.parseColor("#064E3B") // Deep emerald
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = true
        }

        val innerBorderPaint = Paint().apply {
            color = Color.parseColor("#D97706") // Gold/amber accent
            style = Paint.Style.STROKE
            strokeWidth = 0.6f
            isAntiAlias = true
        }

        val outerMargin = 16f
        val innerMargin = 20f

        canvas.drawRect(
            outerMargin,
            outerMargin,
            PAGE_WIDTH - outerMargin,
            PAGE_HEIGHT - outerMargin,
            outerBorderPaint
        )

        canvas.drawRect(
            innerMargin,
            innerMargin,
            PAGE_WIDTH - innerMargin,
            PAGE_HEIGHT - innerMargin,
            innerBorderPaint
        )
    }

    private fun drawAdministrativeHeader(
        canvas: Canvas,
        exam: ExamDocument,
        x: Float,
        startY: Float,
        width: Float
    ): Float {
        val header = exam.header
        val columnWidth = width / 3f

        // Text Paints
        val boldHeaderPaint = TextPaint().apply {
            color = Color.parseColor("#064E3B")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val regularHeaderPaint = TextPaint().apply {
            color = Color.parseColor("#1F2937")
            textSize = 8.5f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }

        val centerTitlePaint = TextPaint().apply {
            color = Color.parseColor("#064E3B")
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        // Column 1 (Right): Ministry & Directorate & School (RTL)
        val rightText = buildString {
            append(header.ministry)
            if (header.directorate.isNotBlank()) append("\n${header.directorate}")
            if (header.schoolName.isNotBlank()) append("\n${header.schoolName}")
        }
        val rightLayout = createRtlStaticLayout(rightText, boldHeaderPaint, columnWidth.toInt())

        // Column 2 (Center): Subject, Term & Level Badge Box
        val centerBadgePaint = Paint().apply {
            color = Color.parseColor("#F0FDF4") // Light emerald tint
            style = Paint.Style.FILL
        }
        val centerBadgeBorder = Paint().apply {
            color = Color.parseColor("#059669")
            style = Paint.Style.STROKE
            strokeWidth = 1f
            isAntiAlias = true
        }

        val centerBoxRect = RectF(x + columnWidth + 6f, startY, x + (columnWidth * 2) - 6f, startY + 48f)
        canvas.drawRoundRect(centerBoxRect, 6f, 6f, centerBadgePaint)
        canvas.drawRoundRect(centerBoxRect, 6f, 6f, centerBadgeBorder)

        val centerText = "${header.term}\nمادة: ${header.subject}\n${header.levelGrade}"
        val centerLayout = createCenteredStaticLayout(centerText, centerTitlePaint, (columnWidth - 16f).toInt())

        // Column 3 (Left): Year, Duration & Score
        val leftText = buildString {
            append("السنة الدراسية: ${header.academicYear}\n")
            append("المدة: ${header.duration}\n")
            append("العلامة الكاملة: / ${header.totalScoreScale.toInt()} ن")
        }
        val leftLayout = createRtlStaticLayout(leftText, regularHeaderPaint, columnWidth.toInt())

        val maxHeight = maxOf(rightLayout.height, centerLayout.height + 10, leftLayout.height)

        // Draw Right Column
        canvas.save()
        canvas.translate(x + (columnWidth * 2), startY)
        rightLayout.draw(canvas)
        canvas.restore()

        // Draw Center Column
        canvas.save()
        canvas.translate(x + columnWidth + 8f, startY + 4f)
        centerLayout.draw(canvas)
        canvas.restore()

        // Draw Left Column
        canvas.save()
        canvas.translate(x, startY)
        leftLayout.draw(canvas)
        canvas.restore()

        val bottomY = startY + maxHeight + 8f

        // Separator line
        val linePaint = Paint().apply {
            color = Color.parseColor("#064E3B")
            strokeWidth = 1.2f
        }
        canvas.drawLine(x, bottomY, x + width, bottomY, linePaint)

        return bottomY + 6f
    }

    private fun drawStudentBar(canvas: Canvas, exam: ExamDocument, x: Float, startY: Float, width: Float): Float {
        val studentPaint = TextPaint().apply {
            color = Color.parseColor("#374151")
            textSize = 8.5f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }

        val boxPaint = Paint().apply {
            color = Color.parseColor("#F9FAFB")
            style = Paint.Style.FILL
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#E5E7EB")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        val boxRect = RectF(x, startY, x + width, startY + 18f)
        canvas.drawRoundRect(boxRect, 4f, 4f, boxPaint)
        canvas.drawRoundRect(boxRect, 4f, 4f, borderPaint)

        val text = exam.header.examCodeOrGroup
        val layout = createRtlStaticLayout(text, studentPaint, width.toInt() - 12)

        canvas.save()
        canvas.translate(x + 6f, startY + 3f)
        layout.draw(canvas)
        canvas.restore()

        return startY + 22f
    }

    private fun drawQuestion(
        canvas: Canvas,
        question: QuestionItem,
        questionIndex: Int,
        x: Float,
        startY: Float,
        width: Float,
        showPoints: Boolean
    ): Float {
        var currentY = startY

        // 1. Question Title & Points badge
        val titlePaint = TextPaint().apply {
            color = Color.parseColor("#064E3B")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val titleText = if (question.title.isNotBlank()) question.title else "الوضعية $questionIndex"
        val titleLayout = createRtlStaticLayout(titleText, titlePaint, (width - 70).toInt())

        canvas.save()
        canvas.translate(x, currentY)
        titleLayout.draw(canvas)
        canvas.restore()

        // Draw points badge on the left side
        if (showPoints && question.points > 0) {
            val pointsStr = String.format("%.1f", question.points).replace(".0", "") + " ن"
            val badgePaint = Paint().apply {
                color = Color.parseColor("#FEF3C7") // light amber
                style = Paint.Style.FILL
            }
            val badgeBorder = Paint().apply {
                color = Color.parseColor("#D97706")
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            }
            val badgeTextPaint = Paint().apply {
                color = Color.parseColor("#92400E")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }

            val badgeRect = RectF(x, currentY, x + 40f, currentY + 16f)
            canvas.drawRoundRect(badgeRect, 3f, 3f, badgePaint)
            canvas.drawRoundRect(badgeRect, 3f, 3f, badgeBorder)
            canvas.drawText(pointsStr, badgeRect.centerX(), badgeRect.centerY() + 3f, badgeTextPaint)
        }

        currentY += maxOf(titleLayout.height.toFloat(), 16f) + 4f

        // 2. Instruction
        if (question.instruction.isNotBlank()) {
            val instructionPaint = TextPaint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 9.5f
                typeface = Typeface.DEFAULT
                isAntiAlias = true
            }
            val instLayout = createRtlStaticLayout(question.instruction, instructionPaint, width.toInt())
            canvas.save()
            canvas.translate(x, currentY)
            instLayout.draw(canvas)
            canvas.restore()
            currentY += instLayout.height + 4f
        }

        // 3. Quran Verse Snippet (Framed in ornamental box with authentic HarfBuzz shaping)
        if (question.quranVerseSnippet.isNotBlank()) {
            val quranTextPaint = TextPaint().apply {
                color = Color.parseColor("#042F2E") // Deep Quranic ink
                textSize = 12f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD) // Elegant serif font with diacritics
                isAntiAlias = true
            }

            val verseLayout = createCenteredStaticLayout(question.quranVerseSnippet, quranTextPaint, (width - 24).toInt())

            val boxHeight = verseLayout.height + 16f
            val quranBox = RectF(x, currentY, x + width, currentY + boxHeight)

            val boxFill = Paint().apply {
                color = Color.parseColor("#FDFCF7") // Parchment / Mushaf paper tone
                style = Paint.Style.FILL
            }
            val boxStroke = Paint().apply {
                color = Color.parseColor("#059669") // Emerald line
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }

            canvas.drawRoundRect(quranBox, 6f, 6f, boxFill)
            canvas.drawRoundRect(quranBox, 6f, 6f, boxStroke)

            canvas.save()
            canvas.translate(x + 12f, currentY + 8f)
            verseLayout.draw(canvas)
            canvas.restore()

            currentY += boxHeight + 4f

            // Ref text
            if (question.surahAndAyahRef.isNotBlank()) {
                val refPaint = TextPaint().apply {
                    color = Color.parseColor("#059669")
                    textSize = 8f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                    isAntiAlias = true
                }
                val refLayout = createRtlStaticLayout("[ ${question.surahAndAyahRef} ]", refPaint, width.toInt())
                canvas.save()
                canvas.translate(x + 8f, currentY)
                refLayout.draw(canvas)
                canvas.restore()
                currentY += refLayout.height + 4f
            }
        }

        // 4. Sub questions / Tasks
        if (question.subQuestions.isNotEmpty()) {
            val subPaint = TextPaint().apply {
                color = Color.parseColor("#111827")
                textSize = 9.2f
                typeface = Typeface.DEFAULT
                isAntiAlias = true
            }

            for (sub in question.subQuestions) {
                if (sub.isNotBlank()) {
                    val subLayout = createRtlStaticLayout(sub, subPaint, (width - 12).toInt())
                    canvas.save()
                    canvas.translate(x + 6f, currentY)
                    subLayout.draw(canvas)
                    canvas.restore()
                    currentY += subLayout.height + 3f
                }
            }
        }

        // 5. MCQ Options
        if (question.type == QuestionType.MULTIPLE_CHOICE && question.mcqOptions.isNotEmpty()) {
            val optPaint = TextPaint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 9f
                typeface = Typeface.DEFAULT
                isAntiAlias = true
            }

            for (opt in question.mcqOptions) {
                if (opt.text.isNotBlank()) {
                    val optLayout = createRtlStaticLayout("❑  " + opt.text, optPaint, (width - 16).toInt())
                    canvas.save()
                    canvas.translate(x + 12f, currentY)
                    optLayout.draw(canvas)
                    canvas.restore()
                    currentY += optLayout.height + 3f
                }
            }
        }

        // 6. Matching Pairs
        if (question.type == QuestionType.MATCHING && question.matchingPairs.isNotEmpty()) {
            val halfWidth = (width - 40f) / 2f
            val itemPaint = TextPaint().apply {
                color = Color.parseColor("#1F2937")
                textSize = 8.5f
                typeface = Typeface.DEFAULT
                isAntiAlias = true
            }

            val dotPaint = Paint().apply {
                color = Color.parseColor("#059669")
                style = Paint.Style.FILL
            }

            for (pair in question.matchingPairs) {
                val rightLayout = createRtlStaticLayout(pair.rightText, itemPaint, halfWidth.toInt())
                val leftLayout = createRtlStaticLayout(pair.leftText, itemPaint, halfWidth.toInt())
                val rowHeight = maxOf(rightLayout.height, leftLayout.height) + 4f

                // Right item
                canvas.save()
                canvas.translate(x + width - halfWidth, currentY)
                rightLayout.draw(canvas)
                canvas.restore()

                // Right connector dot
                canvas.drawCircle(x + width - halfWidth - 6f, currentY + 8f, 2.5f, dotPaint)

                // Left connector dot
                canvas.drawCircle(x + halfWidth + 6f, currentY + 8f, 2.5f, dotPaint)

                // Left item
                canvas.save()
                canvas.translate(x, currentY)
                leftLayout.draw(canvas)
                canvas.restore()

                currentY += rowHeight
            }
        }

        // 7. Rubric Criteria Table (For Integrated Situations)
        if (question.type == QuestionType.INTEGRATED_SITUATION && question.rubricCriteria.isNotEmpty()) {
            currentY += 4f
            val tableWidth = width
            val col1W = tableWidth * 0.25f // Criterion
            val col2W = tableWidth * 0.60f // Indicators
            val col3W = tableWidth * 0.15f // Points

            val thPaint = Paint().apply {
                color = Color.parseColor("#E5E7EB")
                style = Paint.Style.FILL
            }
            val borderPaint = Paint().apply {
                color = Color.parseColor("#9CA3AF")
                style = Paint.Style.STROKE
                strokeWidth = 0.6f
            }
            val thTextPaint = TextPaint().apply {
                color = Color.parseColor("#111827")
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val tdTextPaint = TextPaint().apply {
                color = Color.parseColor("#374151")
                textSize = 7.5f
                typeface = Typeface.DEFAULT
                isAntiAlias = true
            }

            // Draw Table Header
            val thRect = RectF(x, currentY, x + tableWidth, currentY + 14f)
            canvas.drawRect(thRect, thPaint)
            canvas.drawRect(thRect, borderPaint)

            canvas.drawText("المعيار", x + tableWidth - 10f, currentY + 10f, thTextPaint)
            canvas.drawText("المؤشرات وعناصر الإجابة", x + tableWidth - col1W - 10f, currentY + 10f, thTextPaint)
            canvas.drawText("العلامة", x + 10f, currentY + 10f, thTextPaint)

            currentY += 14f

            for (crit in question.rubricCriteria) {
                val nameLayout = createRtlStaticLayout(crit.name, tdTextPaint, (col1W - 8).toInt())
                val indLayout = createRtlStaticLayout(crit.indicators, tdTextPaint, (col2W - 8).toInt())
                val ptsStr = String.format("%.1f", crit.maxPoints).replace(".0", "") + " ن"

                val rowHeight = maxOf(nameLayout.height, indLayout.height) + 6f
                val rowRect = RectF(x, currentY, x + tableWidth, currentY + rowHeight)
                canvas.drawRect(rowRect, borderPaint)

                // Divider lines
                canvas.drawLine(x + tableWidth - col1W, currentY, x + tableWidth - col1W, currentY + rowHeight, borderPaint)
                canvas.drawLine(x + col3W, currentY, x + col3W, currentY + rowHeight, borderPaint)

                canvas.save()
                canvas.translate(x + tableWidth - col1W + 4f, currentY + 3f)
                nameLayout.draw(canvas)
                canvas.restore()

                canvas.save()
                canvas.translate(x + col3W + 4f, currentY + 3f)
                indLayout.draw(canvas)
                canvas.restore()

                canvas.drawText(ptsStr, x + 8f, currentY + 10f, tdTextPaint)

                currentY += rowHeight
            }
        }

        return currentY
    }

    private fun drawFooter(canvas: Canvas, exam: ExamDocument) {
        val footerPaint = TextPaint().apply {
            color = Color.parseColor("#4B5563")
            textSize = 8.5f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }

        val footerY = PAGE_HEIGHT - MARGIN_Y - 4f

        // Top line
        val linePaint = Paint().apply {
            color = Color.parseColor("#D1D5DB")
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN_X, footerY - 8f, PAGE_WIDTH - MARGIN_X, footerY - 8f, linePaint)

        // Center message
        val centerLayout = createCenteredStaticLayout(exam.settings.footerMessage, footerPaint, (PAGE_WIDTH - 120))
        canvas.save()
        canvas.translate(60f, footerY)
        centerLayout.draw(canvas)
        canvas.restore()

        // Page number
        val pageLayout = createRtlStaticLayout(exam.settings.pageNumberingText, footerPaint, 80)
        canvas.save()
        canvas.translate(MARGIN_X, footerY)
        pageLayout.draw(canvas)
        canvas.restore()
    }

    private fun createRtlStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        val safeWidth = maxOf(width, 20)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, 1.15f)
                .setIncludePad(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, safeWidth, Layout.Alignment.ALIGN_NORMAL, 1.15f, 0f, true)
        }
    }

    private fun createCenteredStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        val safeWidth = maxOf(width, 20)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, 1.25f)
                .setIncludePad(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, safeWidth, Layout.Alignment.ALIGN_CENTER, 1.25f, 0f, true)
        }
    }

    fun sharePdf(context: Context, file: File, title: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "مشاركة ورقة الاختبار (PDF)")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun printExam(context: Context, exam: ExamDocument) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "Exam_${exam.title}"

        val adapter = object : PrintDocumentAdapter() {
            private var generatedFile: File? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }

                val info = PrintDocumentInfo.Builder(jobName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()

                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    val file = generateExamPdf(context, exam)
                    generatedFile = file

                    FileInputStream(file).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }

        printManager.print(jobName, adapter, PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build())
    }
}
