package org.maya.forms.ui.screens

import androidx.compose.runtime.Composable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maya.forms.data.AppDataService
import org.maya.forms.data.Study
import org.maya.forms.data.VersionService
import org.maya.forms.ui.components.StudyCard

@Composable
fun StudiesScreen(onStudySelected: (Study) -> Unit) {
    var studies by remember { mutableStateOf<List<Study>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            VersionService.downloadAndSave()
            studies = AppDataService.loadStudies()
        } catch (e: Exception) {
            println("Error: ${e.message}")
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "ESTUDIOS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            letterSpacing = 1.5.sp
        )

        if (isLoading) {
            CircularProgressIndicator()
        } else if (studies.isEmpty()) {
            Text(
                text = "No se pudieron cargar los estudios. Comprueba la conexión.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(studies) { study ->
                    StudyCard(
                        study = study,
                        onAcceder = { onStudySelected(study) }
                    )
                }
            }
        }
    }
}