package org.maya.forms.data

import kotlinx.serialization.json.*
import java.io.File

actual object UserService {
    private val json = Json { ignoreUnknownKeys = true }

    private val usersFile: File
        get() {
            val appData = System.getenv("APPDATA") ?: System.getProperty("user.home")
            return File(appData, "MayaForms/users.json").also { it.parentFile.mkdirs() }
        }

    actual fun loadUsers(): List<UserProfile> {
        if (!usersFile.exists()) return emptyList()
        return try {
            val array = json.parseToJsonElement(usersFile.readText()).jsonArray
            array.mapNotNull { element ->
                val obj = element.jsonObject
                UserProfile(
                    id      = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null,
                    name    = obj["name"]?.jsonPrimitive?.content ?: "",
                    surname = obj["surname"]?.jsonPrimitive?.content ?: "",
                    dni     = obj["dni"]?.jsonPrimitive?.content ?: "",
                    email   = obj["email"]?.jsonPrimitive?.content ?: "",
                    phone   = obj["phone"]?.jsonPrimitive?.content ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    actual fun saveUser(user: UserProfile) {
        val users = loadUsers().toMutableList()
        val index = users.indexOfFirst { it.id == user.id }
        if (index >= 0) users[index] = user else users.add(user)
        usersFile.writeText(buildUsersJson(users))
    }

    actual fun deleteUser(id: String) {
        val users = loadUsers().filter { it.id != id }
        usersFile.writeText(buildUsersJson(users))
    }

    private fun buildUsersJson(users: List<UserProfile>): String {
        val array = buildJsonArray {
            users.forEach { u ->
                addJsonObject {
                    put("id", u.id)
                    put("name", u.name)
                    put("surname", u.surname)
                    put("dni", u.dni)
                    put("email", u.email)
                    put("phone", u.phone)
                }
            }
        }
        return array.toString()
    }
}