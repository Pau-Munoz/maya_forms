package org.maya.forms.data

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

actual object VersionService {
    private const val JSON_URL =
        "https://raw.githubusercontent.com/CEED-Informatica/maya_forms_info/main/data_info_46025799.json"

    private val client = HttpClient()

    private val localFile: File
        get() {
            val appData = System.getenv("APPDATA") ?: System.getProperty("user.home")
            return File(appData, "MayaForms/data_info_46025799.json")
                .also { it.parentFile.mkdirs() }
        }

    actual fun getLocalVersion(): String? {
        if (!localFile.exists()) return null
        return Regex(""""version"\s*:\s*"([^"]+)"""")
            .find(localFile.readText())?.groupValues?.get(1)
    }

    actual suspend fun fetchLatestVersion(): String? {
        return try {
            val text = client.get(JSON_URL) {
                header("User-Agent", "MayaForms-App")
            }.bodyAsText()
            Regex(""""version"\s*:\s*"([^"]+)"""").find(text)?.groupValues?.get(1)
        } catch (e: Exception) {
            println("Error: ${e.message}")
            null
        }
    }

    actual suspend fun downloadAndSave(): Boolean {
        return try {
            val text = client.get(JSON_URL) {
                header("User-Agent", "MayaForms-App")
            }.bodyAsText()
            withContext(Dispatchers.IO) { localFile.writeText(text) }
            true
        } catch (e: Exception) {
            false
        }
    }

    actual suspend fun checkAndUpdate(currentVersion: String): UpdateResult {
        val latest = fetchLatestVersion() ?: return UpdateResult.NoConnection
        return if (latest != currentVersion) {
            if (downloadAndSave()) UpdateResult.Updated(latest) else UpdateResult.NoConnection
        } else {
            UpdateResult.AlreadyLatest
        }
    }
}