package org.maya.forms.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maya.forms.data.Procedure
import org.maya.forms.data.Study
import org.maya.forms.data.Subtype
import org.maya.forms.ui.components.parseColor

@Composable
fun SubtypesScreen(
    study: Study,
    procedure: Procedure,
    onBack: () -> Unit,
    onAcceder: () -> Unit
) {
    val accentColor = parseColor(study.generalInfo.color)
    var expandedKey by remember { mutableStateOf<String?>(procedure.subtypes.firstOrNull()?.key) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Text(
                    text = "ESTUDIOS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    letterSpacing = 1.5.sp
                )
            }
            Text(">", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Text(
                    text = study.generalInfo.abbr,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    letterSpacing = 1.5.sp
                )
            }
            Text(">", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f))
            Text(
                text = procedure.name.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor,
                letterSpacing = 1.5.sp
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(procedure.subtypes) { subtype ->
                SubtypeAccordion(
                    subtype = subtype,
                    accentColor = accentColor,
                    isExpanded = expandedKey == subtype.key,
                    onToggle = {
                        expandedKey = if (expandedKey == subtype.key) null else subtype.key
                    },
                    onAcceder = onAcceder
                )
            }
        }
    }
}

@Composable
fun SubtypeAccordion(
    subtype: Subtype,
    accentColor: Color,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onAcceder: () -> Unit
) {
    var showDocs by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = 1.5.dp, color = accentColor.copy(alpha = 0.5f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = subtype.description,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onToggle, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp
                        else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = accentColor.copy(alpha = 0.2f))

                    if (subtype.initDate.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            DateChip(label = "Inicio", date = formatDate(subtype.initDate), color = Color(0xFF3AAE6C))
                            DateChip(label = "Fin", date = formatDate(subtype.endDate), color = Color(0xFF3AAE6C))
                        }
                    }

                    if (subtype.info.isNotEmpty()) {
                        Text(
                            text = cleanHtml(subtype.info),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            lineHeight = 20.sp
                        )
                    }

                    if (subtype.documentation.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showDocs = !showDocs },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text("¿Qué documentos necesito?", fontSize = 12.sp)
                        }

                        if (showDocs) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                subtype.documentation.forEach { doc ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("•", color = accentColor, fontSize = 13.sp)
                                        Column {
                                            Text(
                                                text = doc.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (doc.description.isNotEmpty()) {
                                                Text(
                                                    text = doc.description,
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onAcceder,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Acceder al formulario →", fontSize = 13.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DateChip(label: String, date: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = color.copy(alpha = 0.15f)
        ) {
            Text(text = "📅", modifier = Modifier.padding(4.dp), fontSize = 12.sp)
        }
        Column {
            Text(label, fontSize = 10.sp, color = color, fontWeight = FontWeight.Bold)
            Text(date, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

fun formatDate(date: String): String {
    if (date.isEmpty()) return ""
    val parts = date.split("-")
    if (parts.size != 3) return date
    val months = listOf("enero","febrero","marzo","abril","mayo","junio",
        "julio","agosto","septiembre","octubre","noviembre","diciembre")
    val month = parts[1].toIntOrNull()?.minus(1) ?: return date
    return "${parts[2]} de ${months[month]} de ${parts[0]}"
}

fun cleanHtml(html: String): String {
    return html
        .replace(Regex("<strong>(.*?)</strong>"), "$1")
        .replace(Regex("<p>(.*?)</p>"), "$1\n")
        .replace(Regex("<[^>]+>"), "")
        .trim()
}