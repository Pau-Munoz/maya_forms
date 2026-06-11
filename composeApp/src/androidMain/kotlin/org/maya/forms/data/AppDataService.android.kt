package org.maya.forms.data

import kotlinx.serialization.json.*
import org.maya.forms.AppContextHolder
import java.io.File

actual object AppDataService {
    private val json = Json { ignoreUnknownKeys = true }

    actual fun loadStudies(): List<Study> {
        val file = File(AppContextHolder.context.filesDir, "data_info_46025799.json")
        if (!file.exists()) return emptyList()

        return try {
            val root = json.parseToJsonElement(file.readText()).jsonObject
            parseStudies(root)
        } catch (e: Exception) {
            emptyList()
        }
    }
}