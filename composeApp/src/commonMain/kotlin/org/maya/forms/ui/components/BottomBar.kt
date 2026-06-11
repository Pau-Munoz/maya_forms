package org.maya.forms.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.maya.forms.data.UpdateResult
import org.maya.forms.data.VersionService

@Composable
fun AppBottomBar(
    formName: String = "maya_forms",
    currentVersion: String = "0.1.0",
    buildCode: String = "2425-250428-07"
) {
    val scope = rememberCoroutineScope()
    var displayVersion by remember { mutableStateOf(currentVersion) }
    var isChecking by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var hasUpdate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val localVersion = VersionService.getLocalVersion() ?: currentVersion
        displayVersion = localVersion
        when (val result = VersionService.checkAndUpdate(localVersion)) {
            is UpdateResult.Updated -> {
                displayVersion = result.newVersion
                statusMessage = "✓ Actualizado a ${result.newVersion}"
                hasUpdate = false
            }
            is UpdateResult.AlreadyLatest -> {
                statusMessage = null
                hasUpdate = false
            }
            is UpdateResult.NoConnection -> {
                statusMessage = null
                hasUpdate = false
            }
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            statusMessage?.let {
                Text(
                    text = it,
                    fontSize = 11.sp,
                    color = if (it.startsWith("✓"))
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            Text(
                text = if (isChecking) "comprobando..."
                else "$formName  $displayVersion  |  $buildCode",
                fontSize = 11.sp,
                color = if (hasUpdate)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                modifier = Modifier.clickable {
                    scope.launch {
                        isChecking = true
                        statusMessage = null
                        when (val result = VersionService.checkAndUpdate(displayVersion)) {
                            is UpdateResult.Updated -> {
                                displayVersion = result.newVersion
                                statusMessage = "✓ Actualizado a ${result.newVersion}"
                                hasUpdate = false
                            }
                            is UpdateResult.AlreadyLatest -> {
                                statusMessage = "✓ Versión actualizada"
                                hasUpdate = false
                            }
                            is UpdateResult.NoConnection -> {
                                statusMessage = "⚠ Sin conexión"
                            }
                        }
                        isChecking = false
                    }
                }
            )
        }
    }
}