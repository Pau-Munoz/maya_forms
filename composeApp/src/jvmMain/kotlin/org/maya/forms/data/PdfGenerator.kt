package org.maya.forms.data

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDType1Font
import org.apache.pdfbox.pdmodel.font.Standard14Fonts
import java.io.File

actual fun generatePdf(
    user: UserProfile,
    course: CfCourse,
    selectedReq: Int,
    req3Text: String,
    modules: List<ModuleEntry>,
    attachedDocs: Set<Int>,
    attachedStudies: List<Pair<String, String>>
): String {
    val appData = System.getenv("APPDATA") ?: System.getProperty("user.home")
    val outputDir = File(appData, "MayaForms/docs").also { it.mkdirs() }
    val outputFile = File(outputDir, "convalidacion_${user.dni}_${System.currentTimeMillis()}.pdf")

    val document = PDDocument()
    val page = PDPage(PDRectangle.A4)
    document.addPage(page)

    val boldFont = PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD)
    val normalFont = PDType1Font(Standard14Fonts.FontName.HELVETICA)
    
    val width = page.mediaBox.width
    val height = page.mediaBox.height
    val margin = 40f
    
    var y = height - 50f

    PDPageContentStream(document, page).use { cs ->
        
        fun drawText(text: String, font: PDType1Font, size: Float, x: Float, yPos: Float) {
            cs.beginText()
            cs.setFont(font, size)
            cs.newLineAtOffset(x, yPos)
            cs.showText(text)
            cs.endText()
        }

        fun drawTextBox(label: String, value: String, x: Float, yPos: Float, labelFont: PDType1Font = normalFont) {
            drawText(label, labelFont, 9f, x, yPos)
            val labelWidth = labelFont.getStringWidth(label) / 1000f * 9f
            val boxX = x + labelWidth + 4f
            drawText(value, normalFont, 9f, boxX + 4f, yPos)
        }

        fun drawCheckbox(checked: Boolean, x: Float, yPos: Float) {
            if (checked) {
                drawText("[X]", normalFont, 10f, x, yPos)
            } else {
                drawText("[  ]", normalFont, 10f, x, yPos)
            }
        }


        val title = "Solicitud de convalidación de módulos por estudios en Formación Profesional"
        val titleWidth = boldFont.getStringWidth(title) / 1000f * 14f
        drawText(title, boldFont, 14f, (width - titleWidth) / 2f, y + 7f)
        y -= 40f


        drawText("DATOS PERSONALES", normalFont, 10f, margin + 20f, y)
        y -= 20f

        drawTextBox("NIF/NIE/Pasaporte (1):", user.dni, margin + 40f, y)
        drawTextBox("NIA (2):", "", margin + 220f, y)
        drawTextBox("Nombre:", user.name, margin + 340f, y)
        y -= 18f

        drawTextBox("Apellidos:", user.surname, margin + 40f, y)
        y -= 18f

        drawTextBox("Domicilio:", "", margin + 40f, y)
        y -= 18f

        drawTextBox("Código postal:", "", margin + 40f, y)
        drawTextBox("Localidad:", "", margin + 180f, y)
        drawTextBox("Provincia:", "", margin + 360f, y)
        y -= 18f

        drawTextBox("Teléfono:", user.phone, margin + 40f, y)
        drawTextBox("Correo electrónico:", user.email, margin + 220f, y)
        y -= 40f


        drawText("DATOS DEL INSTITUTO DE EDUCACIÓN SECUNDARIA O CENTRO DE FORMACIÓN", normalFont, 10f, margin + 20f, y)
        y -= 12f
        drawText("COMPETENTE", normalFont, 10f, margin + 20f, y)
        y -= 20f

        drawText("Denominación:   CENTRO ESPECÍFICO DE EDUCACIÓN A DISTANCIA", normalFont, 9f, margin + 40f, y)
        y -= 14f
        drawText("Dirección:   C/ Casa de la Misericòrdia, 34", normalFont, 9f, margin + 40f, y)
        y -= 14f
        drawText("Código postal: 46014             Localidad: València             Provincia: Valencia", normalFont, 9f, margin + 40f, y)
        y -= 14f
        drawText("Tlf. Fijo: 961206990", normalFont, 9f, margin + 40f, y)
        y -= 14f
        drawText("Correo electrónico: 46025799@edu.gva.es", normalFont, 9f, margin + 40f, y)
        y -= 40f


        drawText("CICLO FORMATIVO EN EL QUE SE ENCUENTRA MATRICULADO", normalFont, 10f, margin + 20f, y)
        y -= 14f
        drawText(course.label.uppercase(), boldFont, 10f, margin + 40f, y)
        y -= 40f


        drawText("ESTUDIOS QUE APORTA", normalFont, 10f, margin + 20f, y)
        y -= 20f

        drawCheckbox(selectedReq == 0, margin + 40f, y)
        drawText("Tener superados módulos profesionales de títulos de Formación Profesional del catálogo de la LOGSE/LOE o bien estar", normalFont, 8f, margin + 55f, y)
        y -= 10f
        drawText("en posesión de un título LOGSE/LOE, cuya convalidación está definida en las normas que regulan los títulos de Formación", normalFont, 8f, margin + 55f, y)
        y -= 10f
        drawText("Profesional del catálogo de la LFP.", normalFont, 8f, margin + 55f, y)
        y -= 16f

        drawCheckbox(false, margin + 40f, y)
        drawText("Tener superados módulos profesionales de diversos títulos Formación Profesional Básica.", normalFont, 8f, margin + 55f, y)
        y -= 16f

        drawCheckbox(selectedReq == 1, margin + 40f, y)
        drawText("Tener superados estudios  que acrediten competencias profesionales.", normalFont, 8f, margin + 55f, y)
        y -= 16f

        drawCheckbox(selectedReq == 2, margin + 40f, y)
        drawTextBox("Tener superados otros estudios reglados (indíquese cuáles):", if (selectedReq == 2) req3Text else "", margin + 55f, y)
        y -= 40f


        drawText("MÓDULOS PROFESIONALES QUE SOLICITA", normalFont, 10f, margin + 20f, y)
        y -= 20f

        for (module in modules) {
            val modCode = module.subject.code
            val modType = if (module.type.contains("Convali", ignoreCase = true)) "CO" else "AA"
            
            drawText("Módulo: $modCode", normalFont, 9f, margin + 40f, y)
            drawText("Tipo (AA o CO): $modType", normalFont, 9f, margin + 200f, y)
            y -= 15f
        }

        y -= 20f
        drawText("DOCUMENTACIÓN ADJUNTADA", normalFont, 10f, margin + 20f, y)
        y -= 20f

        val docLabels = mapOf(
            0 to "Certificación académica oficial",
            1 to "Certificación oficial o certificado de profesionalidad",
            2 to "Fotocopia compulsada del título",
            3 to "Tener superados otros estudios reglados"
        )
        docLabels.forEach { (index, label) ->
            drawCheckbox(attachedDocs.contains(index), margin + 40f, y)
            drawText(label, normalFont, 9f, margin + 55f, y)
            y -= 15f
        }

        if (attachedDocs.contains(3)) {
            y -= 5f
            attachedStudies.forEachIndexed { i, (cycle, year) ->
                if (cycle.isNotEmpty() || year.isNotEmpty()) {
                    drawText("  Ciclo ${i + 1}: $cycle   Año: $year", normalFont, 9f, margin + 60f, y)
                    y -= 13f
                }
            }
        }

    }

    document.save(outputFile)
    document.close()
    return outputFile.absolutePath
}
