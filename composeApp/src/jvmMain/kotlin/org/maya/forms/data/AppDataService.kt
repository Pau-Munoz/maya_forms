package org.maya.forms.data

import kotlinx.serialization.json.*
import java.io.File

actual object AppDataService {
    private val json = Json { ignoreUnknownKeys = true }

    actual fun loadStudies(): List<Study> {
        val appData = System.getenv("APPDATA") ?: System.getProperty("user.home")
        val file = File(appData, "MayaForms/data_info_46025799.json")
        if (!file.exists()) return emptyList()

        return try {
            val root = json.parseToJsonElement(file.readText()).jsonObject
            parseStudies(root)
        } catch (e: Exception) {
            println("Error: ${e.message}")
            emptyList()
        }
    }
}