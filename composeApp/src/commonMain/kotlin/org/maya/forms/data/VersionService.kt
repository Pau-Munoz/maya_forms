package org.maya.forms.data

expect object VersionService {
    suspend fun fetchLatestVersion(): String?
    suspend fun downloadAndSave(): Boolean
    suspend fun checkAndUpdate(currentVersion: String): UpdateResult
    fun getLocalVersion(): String?
}