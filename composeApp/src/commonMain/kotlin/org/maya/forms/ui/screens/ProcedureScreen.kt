package org.maya.forms.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maya.forms.data.Procedure
import org.maya.forms.data.Study
import org.maya.forms.ui.components.ProcedureCard
import org.maya.forms.ui.components.parseColor

@Composable
fun ProceduresScreen(
    study: Study,
    onBack: () -> Unit,
    onProcedureSelected: (Procedure) -> Unit
) {
    val accentColor = parseColor(study.generalInfo.color)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TextButton(
                onClick = onBack,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "ESTUDIOS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    letterSpacing = 1.5.sp
                )
            }
            Text(
                text = ">",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
            )
            Text(
                text = study.generalInfo.abbr,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor,
                letterSpacing = 1.5.sp
            )
        }

        if (study.procedures.isEmpty()) {
            Text(
                text = "No hay procedimientos disponibles.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(study.procedures) { procedure ->
                    ProcedureCard(
                        procedure = procedure,
                        accentColor = accentColor,
                        onAcceder = { onProcedureSelected(procedure) }
                    )
                }
            }
        }
    }
}