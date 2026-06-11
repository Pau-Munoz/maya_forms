package org.maya.forms.data

import kotlinx.serialization.json.*


data class StudyInfo(
    val name: String,
    val abbr: String,
    val help: String,
    val color: String,
    val icon: String?
)

data class CfSubject(
    val value: String,
    val code: String,
    val name: String,
    val abbr: String,
    val year: Int,
    val course: String,
    val valid: Boolean
)

data class StudyType(
    val abbr: String,
    val name: String,
    val level: String,
    val family: String
)

data class Study(
    val generalInfo: StudyInfo,
    val procedures: List<Procedure> = emptyList(),
    val types: List<StudyType> = emptyList()
)

data class Procedure(
    val type: String,
    val name: String,
    val description: String,
    val subtypes: List<Subtype> = emptyList()
)

data class Subtype(
    val key: String,
    val description: String,
    val info: String = "",
    val initDate: String = "",
    val endDate: String = "",
    val documentation: List<DocumentItem> = emptyList(),
    val deliveryUrl: Map<String, String> = emptyMap()
)

data class DocumentItem(
    val name: String,
    val description: String,
    val several: Boolean = false
)

data class CfFamily(
    val id: String,
    val value: String,
    val label: String
)

data class CfCourse(
    val value: String,
    val abbr: String,
    val level: String,
    val family: String,
    val code: String,
    val label: String
)

sealed class UpdateResult {
    data class Updated(val newVersion: String) : UpdateResult()
    object AlreadyLatest : UpdateResult()
    object NoConnection : UpdateResult()
}

fun parseStudies(root: JsonObject): List<Study> {
    val studies = root["studies"]?.jsonArray ?: return emptyList()
    return studies.mapNotNull { element ->
        val obj = element.jsonObject
        val generalInfo = obj["GENERAL_INFO"]?.jsonObject ?: return@mapNotNull null
        val types = obj["TYPES"]?.jsonArray?.mapNotNull { t ->
            val tObj = t.jsonObject
            StudyType(
                abbr   = tObj["abbr"]?.jsonPrimitive?.content ?: "",
                name   = tObj["name"]?.jsonPrimitive?.content ?: "",
                level  = tObj["level"]?.jsonPrimitive?.content ?: "",
                family = tObj["family"]?.jsonPrimitive?.content ?: ""
            )
        } ?: emptyList()
        Study(
            generalInfo = StudyInfo(
                name  = generalInfo["name"]?.jsonPrimitive?.content ?: "",
                abbr  = generalInfo["abbr"]?.jsonPrimitive?.content ?: "",
                help  = generalInfo["help"]?.jsonPrimitive?.content ?: "",
                color = generalInfo["color"]?.jsonPrimitive?.content ?: "#CCCCCC",
                icon  = generalInfo["icon"]?.jsonPrimitive?.contentOrNull
            ),
            procedures = parseProcedures(obj["PROCEDURES"]?.jsonArray),
            types = types
        )
    }
}

fun parseProcedures(array: JsonArray?): List<Procedure> {
    if (array == null) return emptyList()
    return array.mapNotNull { element ->
        val obj = element.jsonObject
        val info = obj["info"]?.jsonObject ?: return@mapNotNull null
        Procedure(
            type = obj["type"]?.jsonPrimitive?.content ?: "",
            name = info["name"]?.jsonPrimitive?.content ?: "",
            description = info["description"]?.jsonPrimitive?.content ?: "",
            subtypes = parseSubtypes(obj["subtypes"]?.jsonArray)
        )
    }
}

fun parseSubtypes(array: JsonArray?): List<Subtype> {
    if (array == null) return emptyList()
    return array.mapNotNull { element ->
        val sObj = element.jsonObject
        val key = sObj.keys.firstOrNull() ?: return@mapNotNull null
        val data = sObj[key]?.jsonObject ?: return@mapNotNull null
        val docs = data["documentation"]?.jsonArray?.mapNotNull { d ->
            val dObj = d.jsonObject
            DocumentItem(
                name = dObj["name"]?.jsonPrimitive?.content ?: "",
                description = dObj["description"]?.jsonPrimitive?.content ?: "",
                several = dObj["several"]?.jsonPrimitive?.booleanOrNull ?: false
            )
        } ?: emptyList()
        val delivery = data["delivery"]?.jsonObject?.mapValues { entry ->
            entry.value.jsonPrimitive.content
        } ?: emptyMap()
        Subtype(
            key = key,
            description = data["description"]?.jsonPrimitive?.content ?: "",
            info = data["info"]?.jsonPrimitive?.contentOrNull ?: "",
            initDate = data["init_date"]?.jsonPrimitive?.contentOrNull ?: "",
            endDate = data["end_date"]?.jsonPrimitive?.contentOrNull ?: "",
            documentation = docs,
            deliveryUrl = delivery
        )
    }
}

data class UserProfile(
    val id: String,
    val name: String,
    val surname: String,
    val dni: String,
    val email: String,
    val phone: String
)

data class ModuleEntry(
    val subject: CfSubject,
    val type: String
)