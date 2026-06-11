package org.maya.forms.data

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

actual fun generatePdf(
    user: UserProfile,
    course: CfCourse,
    selectedReq: Int,
    req3Text: String,
    modules: List<ModuleEntry>,
    attachedDocs: Set<Int>,
    attachedStudies: List<Pair<String, String>>
): String {
    val appData = System.getenv("APPDATA") ?: System.getProperty("java.io.tmpdir")
    val outputDir = File(appData, "MayaForms/docs").also { it.mkdirs() }
    val outputFile = File(outputDir, "convalidacion_${user.dni}_${System.currentTimeMillis()}.pdf")

    val document = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = document.startPage(pageInfo)
    val canvas = page.canvas

    val paint = Paint().apply {
        color = Color.BLACK
        textSize = 9f
        isAntiAlias = true
    }
    
    val boldPaint = Paint(paint).apply {
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textSize = 10f
    }
    
    val titlePaint = Paint(boldPaint).apply {
        textSize = 14f
    }
    


    val width = pageInfo.pageWidth.toFloat()
    val margin = 40f
    var y = 50f

    fun drawText(text: String, x: Float, yPos: Float, currentPaint: Paint = paint) {
        canvas.drawText(text, x, yPos, currentPaint)
    }

    fun drawTextBox(label: String, value: String, x: Float, yPos: Float) {
        drawText(label, x, yPos)
        val labelWidth = paint.measureText(label)
        val boxX = x + labelWidth + 4f
        drawText(value, boxX + 4f, yPos)
    }

    fun drawCheckbox(checked: Boolean, x: Float, yPos: Float) {
        if (checked) {
            drawText("[X]", x, yPos)
        } else {
            drawText("[  ]", x, yPos)
        }
    }


    val title = "Solicitud de convalidación de módulos por estudios en Formación Profesional"
    val titleWidth = titlePaint.measureText(title)
    drawText(title, (width - titleWidth) / 2f, y, titlePaint)
    y += 40f


    drawText("DATOS PERSONALES", margin + 20f, y, boldPaint)
    y += 20f

    drawTextBox("NIF/NIE/Pasaporte (1):", user.dni, margin + 40f, y)
    drawTextBox("NIA (2):", "", margin + 220f, y)
    drawTextBox("Nombre:", user.name, margin + 340f, y)
    y += 18f

    drawTextBox("Apellidos:", user.surname, margin + 40f, y)
    y += 18f

    drawTextBox("Domicilio:", "", margin + 40f, y)
    y += 18f

    drawTextBox("Código postal:", "", margin + 40f, y)
    drawTextBox("Localidad:", "", margin + 180f, y)
    drawTextBox("Provincia:", "", margin + 360f, y)
    y += 18f

    drawTextBox("Teléfono:", user.phone, margin + 40f, y)
    drawTextBox("Correo electrónico:", user.email, margin + 220f, y)
    y += 40f


    drawText("DATOS DEL INSTITUTO DE EDUCACIÓN SECUNDARIA O CENTRO DE FORMACIÓN", margin + 20f, y, boldPaint)
    y += 12f
    drawText("COMPETENTE", margin + 20f, y, boldPaint)
    y += 20f

    drawText("Denominación:   CENTRO ESPECÍFICO DE EDUCACIÓN A DISTANCIA", margin + 40f, y)
    y += 14f
    drawText("Dirección:   C/ Casa de la Misericòrdia, 34", margin + 40f, y)
    y += 14f
    drawText("Código postal: 46014             Localidad: València             Provincia: Valencia", margin + 40f, y)
    y += 14f
    drawText("Tlf. Fijo: 961206990", margin + 40f, y)
    y += 14f
    drawText("Correo electrónico: 46025799@edu.gva.es", margin + 40f, y)
    y += 40f


    drawText("CICLO FORMATIVO EN EL QUE SE ENCUENTRA MATRICULADO", margin + 20f, y, boldPaint)
    y += 14f
    drawText(course.label.uppercase(), margin + 40f, y, boldPaint)
    y += 40f


    drawText("ESTUDIOS QUE APORTA", margin + 20f, y, boldPaint)
    y += 20f

    drawCheckbox(selectedReq == 0, margin + 40f, y)
    drawText("Tener superados módulos profesionales de títulos de Formación Profesional del catálogo de la LOGSE/LOE o bien estar", margin + 55f, y)
    y += 10f
    drawText("en posesión de un título LOGSE/LOE, cuya convalidación está definida en las normas que regulan los títulos de Formación", margin + 55f, y)
    y += 10f
    drawText("Profesional del catálogo de la LFP.", margin + 55f, y)
    y += 16f

    drawCheckbox(false, margin + 40f, y)
    drawText("Tener superados módulos profesionales de diversos títulos Formación Profesional Básica.", margin + 55f, y)
    y += 16f

    drawCheckbox(selectedReq == 1, margin + 40f, y)
    drawText("Tener superados estudios que acrediten competencias profesionales.", margin + 55f, y)
    y += 16f

    drawCheckbox(selectedReq == 2, margin + 40f, y)
    drawTextBox("Tener superados otros estudios reglados (indíquese cuáles):", if (selectedReq == 2) req3Text else "", margin + 55f, y)
    y += 40f


    drawText("MÓDULOS PROFESIONALES QUE SOLICITA", margin + 20f, y, boldPaint)
    y += 20f

    for (module in modules) {
        val modCode = module.subject.code
        val modType = if (module.type.contains("Convali", ignoreCase = true)) "CO" else "AA"
        
        drawText("Módulo: $modCode", margin + 40f, y)
        drawText("Tipo (AA o CO): $modType", margin + 200f, y)
        y += 15f
    }

    y += 20f
    drawText("DOCUMENTACIÓN ADJUNTADA", margin + 20f, y, boldPaint)
    y += 20f

    val docLabels = mapOf(
        0 to "Certificación académica oficial",
        1 to "Certificación oficial o certificado de profesionalidad",
        2 to "Fotocopia compulsada del título",
        3 to "Tener superados otros estudios reglados"
    )
    docLabels.forEach { (index, label) ->
        drawCheckbox(attachedDocs.contains(index), margin + 40f, y)
        drawText(label, margin + 55f, y)
        y += 15f
    }

    if (attachedDocs.contains(3)) {
        y += 5f
        attachedStudies.forEachIndexed { i, (cycle, year) ->
            if (cycle.isNotEmpty() || year.isNotEmpty()) {
                drawText("  Ciclo ${i + 1}: $cycle   Año: $year", margin + 60f, y)
                y += 13f
            }
        }
    }

    document.finishPage(page)
    
    FileOutputStream(outputFile).use { out ->
        document.writeTo(out)
    }
    document.close()
    
    return outputFile.absolutePath
}