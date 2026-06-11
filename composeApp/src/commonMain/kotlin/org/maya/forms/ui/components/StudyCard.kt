package org.maya.forms.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maya.forms.data.Study

@Composable
fun StudyCard(
    study: Study,
    onAcceder: () -> Unit
) {
    val cardColor = parseColor(study.generalInfo.color)

    Card(
        modifier = Modifier
            .width(180.dp)
            .border(
                width = 1.5.dp,
                color = cardColor.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = cardColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = study.generalInfo.icon ?: study.generalInfo.abbr,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = cardColor
                        )
                    }
                }

                Column {
                    Text(
                        text = study.generalInfo.abbr,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = study.generalInfo.name,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Button(
                onClick = onAcceder,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = cardColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "Acceder →", fontSize = 13.sp, color = Color.White)
            }
        }
    }
}

fun parseColor(hex: String): Color {
    return try {
        val clean = hex.trimStart('#')
        val value = clean.toLong(16)
        Color(
            red   = ((value shr 16) and 0xFF) / 255f,
            green = ((value shr 8)  and 0xFF) / 255f,
            blue  = (value          and 0xFF) / 255f
        )
    } catch (e: Exception) {
        Color.Gray
    }
}