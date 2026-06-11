package org.maya.forms.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maya.forms.ui.components.parseColor
import org.maya.forms.data.CfCourse
import org.maya.forms.data.CfFamily
import org.maya.forms.data.CfSubject
import org.maya.forms.data.CourseService
import org.maya.forms.data.ModuleEntry
import org.maya.forms.data.Procedure
import org.maya.forms.data.Study
import org.maya.forms.data.UserProfile
import org.maya.forms.data.generatePdf

data class AttachedStudy(val cycle: String = "", val year: String = "")

@Composable
fun FormScreen(
    user: UserProfile,
    study: Study,
    procedure: Procedure,
    onBack: () -> Unit
) {
    val accentColor = parseColor(study.generalInfo.color)

    var families by remember { mutableStateOf<List<CfFamily>>(emptyList()) }
    var courses by remember { mutableStateOf<List<CfCourse>>(emptyList()) }
    var subjects by remember { mutableStateOf<List<CfSubject>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var selectedFamily by remember { mutableStateOf<CfFamily?>(null) }
    var selectedLevel by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<CfCourse?>(null) }

    var selectedSubject by remember { mutableStateOf<CfSubject?>(null) }
    var selectedType by remember { mutableStateOf("") }
    var moduleList by remember { mutableStateOf<List<ModuleEntry>>(emptyList()) }

    var selectedReq by remember { mutableStateOf(-1) }
    var req3Text by remember { mutableStateOf("") }

    var attachedDocs by remember { mutableStateOf(setOf<Int>()) }
    var attachedStudies by remember { mutableStateOf(List(3) { AttachedStudy() }) }

    var section1Expanded by remember { mutableStateOf(true) }
    var section2Expanded by remember { mutableStateOf(false) }
    var section3Expanded by remember { mutableStateOf(false) }
    var section4Expanded by remember { mutableStateOf(false) }

    val allLevels = listOf(
        "GB" to "Básica",
        "GM" to "Medio",
        "GS" to "Superior",
        "GE" to "Especialización"
    )

    val levels = if (selectedFamily == null) emptyList()
    else allLevels.filter { level ->
        courses.any { it.family == selectedFamily!!.value && it.level == level.first }
    }

    val filteredCourses = courses.filter {
        it.family == (selectedFamily?.value ?: "") && it.level == selectedLevel
    }

    val filteredSubjects = subjects.filter {
        it.course == (selectedCourse?.value ?: "") && it.valid
    }

    val validationTypes = listOf("Convalidación", "Aprobado con anterioridad")

    LaunchedEffect(Unit) {
        families = CourseService.fetchFamilies()
        courses = CourseService.fetchCourses()
        subjects = CourseService.fetchSubjects()
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Text("ESTUDIOS", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), letterSpacing = 1.5.sp)
            }
            Text(">", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Text(study.generalInfo.abbr, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f), letterSpacing = 1.5.sp)
            }
            Text(">", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
            Text(procedure.name.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = accentColor, letterSpacing = 1.5.sp)
        }

        CollapsibleSection(
            number = 1,
            title = "Ciclo Formativo",
            subtitle = "Selección del ciclo formativo que se está cursando actualmente en el centro",
            accentColor = accentColor,
            isExpanded = section1Expanded,
            onToggle = { section1Expanded = !section1Expanded }
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = accentColor)
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Familia", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                        FormCombo(
                            placeholder = "una familia",
                            selected = selectedFamily?.label ?: "",
                            options = families.map { it.label },
                            accentColor = accentColor,
                            onSelected = { label ->
                                selectedFamily = families.firstOrNull { it.label == label }
                                selectedLevel = ""
                                selectedCourse = null
                                selectedSubject = null
                                moduleList = emptyList()
                            }
                        )
                        Text("Familia formativa", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 4.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Grado", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                        FormCombo(
                            placeholder = "un grado",
                            selected = allLevels.firstOrNull { it.first == selectedLevel }?.second ?: "",
                            options = levels.map { it.second },
                            accentColor = accentColor,
                            enabled = selectedFamily != null,
                            onSelected = { label ->
                                selectedLevel = allLevels.firstOrNull { it.second == label }?.first ?: ""
                                selectedCourse = null
                                selectedSubject = null
                                moduleList = emptyList()
                            }
                        )
                        Text("Tipo de grado", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 4.dp))
                    }
                    Column(modifier = Modifier.weight(2f)) {
                        Text("Ciclo", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                        FormCombo(
                            placeholder = "un ciclo formativo",
                            selected = selectedCourse?.label ?: "",
                            options = filteredCourses.map { it.label },
                            accentColor = accentColor,
                            enabled = selectedLevel.isNotEmpty(),
                            onSelected = { label ->
                                selectedCourse = filteredCourses.firstOrNull { it.label == label }
                                selectedSubject = null
                                moduleList = emptyList()
                            }
                        )
                        Text("Ciclo Formativo que se está cursando", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        CollapsibleSection(
            number = 2,
            title = "Requisitos convalidaciones por estudios",
            subtitle = "Indique el requisito/s que reune para solicitar la convalidación",
            accentColor = accentColor,
            isExpanded = section2Expanded,
            onToggle = { section2Expanded = !section2Expanded }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedReq == 0) accentColor.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = selectedReq == 0,
                            onCheckedChange = { selectedReq = if (it) 0 else -1 },
                            colors = CheckboxDefaults.colors(checkedColor = accentColor)
                        )
                        Column {
                            Text(
                                text = "Tener módulos profesionales o títulos LOGSE/LOE",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tener superados módulos profesionales de títulos de Formación Profesional del catálogo de la LOGSE/LOE o bien estar en posesión de un título LOGSE/LOE, cuya convalidación está definida en las normas que regulan los títulos de Formación Profesional del catálogo de la LFP",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedReq == 1) accentColor.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = selectedReq == 1,
                            onCheckedChange = { selectedReq = if (it) 1 else -1 },
                            colors = CheckboxDefaults.colors(checkedColor = accentColor)
                        )
                        Text(
                            text = "Tener superados estudios que acrediten competencias profesionales.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedReq == 2) accentColor.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Checkbox(
                                checked = selectedReq == 2,
                                onCheckedChange = { selectedReq = if (it) 2 else -1; if (!it) req3Text = "" },
                                colors = CheckboxDefaults.colors(checkedColor = accentColor)
                            )
                            Text(
                                text = "Tener superados otros estudios reglados.",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AnimatedVisibility(visible = selectedReq == 2) {
                            Column(modifier = Modifier.padding(start = 48.dp, top = 8.dp)) {
                                Text(
                                    text = "Otros estudios",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                                OutlinedTextField(
                                    value = req3Text,
                                    onValueChange = { req3Text = it },
                                    placeholder = {
                                        Text(
                                            "Escribe el requisito",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = accentColor,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                    ),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                                )
                                Text(
                                    text = "Indica que otros estudios reglados alegas como requisito",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        CollapsibleSection(
            number = 3,
            title = "Módulos",
            subtitle = "Módulos que se desean convalidar o aprobar con anterioridad",
            accentColor = accentColor,
            isExpanded = section3Expanded,
            onToggle = { section3Expanded = !section3Expanded }
        ) {
            if (selectedCourse == null) {
                Text(
                    text = "Selecciona primero un ciclo formativo en la sección 1.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(2f)) {
                            Text("Módulo", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                            FormCombo(
                                placeholder = "un módulo",
                                selected = selectedSubject?.let { "${it.code} - ${it.name}" } ?: "",
                                options = filteredSubjects.map { "${it.code} - ${it.name}" },
                                accentColor = accentColor,
                                onSelected = { label ->
                                    selectedSubject = filteredSubjects.firstOrNull { "${it.code} - ${it.name}" == label }
                                }
                            )
                            Text("Código y nombre del módulo", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 4.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tipo de convalidación", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                            FormCombo(
                                placeholder = "tipo",
                                selected = selectedType,
                                options = validationTypes,
                                accentColor = accentColor,
                                enabled = selectedSubject != null,
                                onSelected = { selectedType = it }
                            )
                            Text("Convalidación/Aprobado con anterioridad", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 4.dp))
                        }
                    }

                    Button(
                        onClick = {
                            if (selectedSubject != null && selectedType.isNotEmpty()) {
                                moduleList = moduleList + ModuleEntry(selectedSubject!!, selectedType)
                                selectedSubject = null
                                selectedType = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedSubject != null && selectedType.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = accentColor
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Añadir módulo", fontSize = 13.sp)
                    }

                    if (moduleList.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        moduleList.forEachIndexed { index, entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.subject.code} - ${entry.subject.name}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = entry.type,
                                        fontSize = 11.sp,
                                        color = accentColor
                                    )
                                }
                                IconButton(onClick = {
                                    moduleList = moduleList.toMutableList().also { it.removeAt(index) }
                                }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        CollapsibleSection(
            number = 4,
            title = "Documentación adjuntada",
            subtitle = "Indique la documentación que adjunta a la solicitud",
            accentColor = accentColor,
            isExpanded = section4Expanded,
            onToggle = { section4Expanded = !section4Expanded }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (attachedDocs.contains(0)) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = attachedDocs.contains(0),
                            onCheckedChange = { attachedDocs = if (it) attachedDocs + 0 else attachedDocs - 0 },
                            colors = CheckboxDefaults.colors(checkedColor = accentColor)
                        )
                        Column {
                            Text("Certificación académica oficial", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            Text("Certificación académica oficial (original o fotocopia compulsada) en la que consten los módulos profesionales cursados, la convocatoria en la que han sido superados y la calificación obtenida.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), lineHeight = 16.sp)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (attachedDocs.contains(1)) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = attachedDocs.contains(1),
                            onCheckedChange = { attachedDocs = if (it) attachedDocs + 1 else attachedDocs - 1 },
                            colors = CheckboxDefaults.colors(checkedColor = accentColor)
                        )
                        Column {
                            Text("Certificación oficial o certificado de profesionalidad.", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            Text("Certificación oficial de la Administración competente según el R.D.1224/2009 o certificado de profesionalidad establecido a partir del R.D. 34/2008.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), lineHeight = 16.sp)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (attachedDocs.contains(2)) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Checkbox(
                            checked = attachedDocs.contains(2),
                            onCheckedChange = { attachedDocs = if (it) attachedDocs + 2 else attachedDocs - 2 },
                            colors = CheckboxDefaults.colors(checkedColor = accentColor)
                        )
                        Column {
                            Text("Fotocopia compulsada del título.", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            Text("O fotocopia del antiguo Libro de Calificaciones de Formación Profesional.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), lineHeight = 16.sp)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (attachedDocs.contains(3)) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Checkbox(
                                checked = attachedDocs.contains(3),
                                onCheckedChange = { attachedDocs = if (it) attachedDocs + 3 else attachedDocs - 3 },
                                colors = CheckboxDefaults.colors(checkedColor = accentColor)
                            )
                            Text("Tener superados otros estudios reglados.", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                        }

                        if (attachedDocs.contains(3)) {
                            val yearOptions = (1980..2026).map { it.toString() }.reversed()
                            val courseOptions = courses.map { it.label }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 48.dp, end = 12.dp, bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                attachedStudies.forEachIndexed { index, study ->
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(2f)) {
                                            Text("Ciclo", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                                            FormCombo(
                                                placeholder = "Selecciona un ciclo",
                                                selected = study.cycle,
                                                options = courseOptions,
                                                accentColor = accentColor,
                                                enabled = true,
                                                onSelected = { newValue ->
                                                    val newList = attachedStudies.toMutableList()
                                                    newList[index] = study.copy(cycle = newValue)
                                                    attachedStudies = newList
                                                }
                                            )
                                            Text("Ciclo formativo finalizado en el CEED", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 4.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Año", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
                                            FormCombo(
                                                placeholder = "Año",
                                                selected = study.year,
                                                options = yearOptions,
                                                accentColor = accentColor,
                                                enabled = true,
                                                onSelected = { newValue ->
                                                    val newList = attachedStudies.toMutableList()
                                                    newList[index] = study.copy(year = newValue)
                                                    attachedStudies = newList
                                                }
                                            )
                                            Text("Año de finalización", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.padding(top = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Cancelar")
            }
            Button(
                onClick = { 
                    if (selectedCourse != null) {
                        try {
                            generatePdf(
                                    user,
                                    selectedCourse!!,
                                    selectedReq,
                                    req3Text,
                                    moduleList,
                                    attachedDocs,
                                    attachedStudies.map { it.cycle to it.year }
                                )
                            onBack()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = selectedCourse != null && moduleList.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Enviar →", color = Color.White)
            }
        }
    }
}

@Composable
fun CollapsibleSection(
    number: Int,
    title: String,
    subtitle: String,
    accentColor: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(number.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    Column {
                        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
                IconButton(onClick = onToggle, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormCombo(
    placeholder: String,
    selected: String,
    options: List<String>,
    accentColor: Color,
    enabled: Boolean = true,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded }
    ) {
        OutlinedTextField(
            value = if (selected.isEmpty()) "" else selected,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            placeholder = {
                Text("Selecciona $placeholder", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                disabledBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
        )
        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option, fontSize = 13.sp, color = if (option == selected) accentColor else MaterialTheme.colorScheme.onSurface)
                    },
                    onClick = { onSelected(option); expanded = false }
                )
            }
        }
    }
}