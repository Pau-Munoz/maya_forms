package org.maya.forms.data

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.json.*

object CourseService {
    private const val FAMILIES_URL = "https://raw.githubusercontent.com/CEED-Informatica/maya_forms/refs/heads/main/src-tauri/resources/studies/CF/families.json"
    private const val COURSES_URL = "https://raw.githubusercontent.com/CEED-Informatica/maya_forms/refs/heads/main/src-tauri/resources/studies/CF/courses.json"

    private val client = HttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchFamilies(): List<CfFamily> {
        return try {
            val text = client.get(FAMILIES_URL) {
                header("User-Agent", "MayaForms-App")
            }.bodyAsText()
            val array = json.parseToJsonElement(text).jsonArray
            array.mapNotNull { element ->
                val obj = element.jsonObject
                CfFamily(
                    id    = obj["id"]?.jsonPrimitive?.content ?: "",
                    value = obj["value"]?.jsonPrimitive?.content ?: "",
                    label = obj["label"]?.jsonPrimitive?.content ?: ""
                )
            }
        } catch (e: Exception) {
            println("Error familias: ${e.message}")
            emptyList()
        }
    }

    suspend fun fetchCourses(): List<CfCourse> {
        return try {
            val text = client.get(COURSES_URL) {
                header("User-Agent", "MayaForms-App")
            }.bodyAsText()
            val array = json.parseToJsonElement(text).jsonArray
            array.mapNotNull { element ->
                val obj = element.jsonObject
                CfCourse(
                    value  = obj["value"]?.jsonPrimitive?.content ?: "",
                    abbr   = obj["abbr"]?.jsonPrimitive?.content ?: "",
                    level  = obj["level"]?.jsonPrimitive?.content ?: "",
                    family = obj["family"]?.jsonPrimitive?.content ?: "",
                    code   = obj["code"]?.jsonPrimitive?.content ?: "",
                    label  = obj["label"]?.jsonPrimitive?.content ?: ""
                )
            }
        } catch (e: Exception) {
            println("Error cursos: ${e.message}")
            emptyList()
        }
    }

    private const val SUBJECTS_URL = "https://raw.githubusercontent.com/CEED-Informatica/maya_forms/refs/heads/main/src-tauri/resources/studies/CF/subjects.json"

    suspend fun fetchSubjects(): List<CfSubject> {
        return try {
            val text = client.get(SUBJECTS_URL) {
                header("User-Agent", "MayaForms-App")
            }.bodyAsText()
            val array = json.parseToJsonElement(text).jsonArray
            array.mapNotNull { element ->
                val obj = element.jsonObject
                val value = obj["value"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                CfSubject(
                    value  = value,
                    code   = obj["code"]?.jsonPrimitive?.content ?: "",
                    name   = obj["name"]?.jsonPrimitive?.content ?: "",
                    abbr   = obj["abbr"]?.jsonPrimitive?.content ?: "",
                    year   = obj["year"]?.jsonPrimitive?.intOrNull ?: 1,
                    course = obj["course"]?.jsonPrimitive?.content ?: "",
                    valid  = obj["valid"]?.jsonPrimitive?.booleanOrNull ?: false
                )
            }
        } catch (e: Exception) {
            println("Error subjects: ${e.message}")
            emptyList()
        }
    }
}