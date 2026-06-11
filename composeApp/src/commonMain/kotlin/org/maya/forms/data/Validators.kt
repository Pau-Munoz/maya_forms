package org.maya.forms.data

import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
fun generateId(): String = kotlin.uuid.Uuid.random().toString()

fun validateDni(dni: String): Boolean {
    val letters = "TRWAGMYFPDXBNJZSQVHLCKE"
    val clean = dni.trim().uppercase()
    if (clean.length != 9) return false
    return if (clean[0].isLetter()) {
        val num = clean.substring(1, 8).toIntOrNull() ?: return false
        clean[8] == letters[num % 23]
    } else {
        val num = clean.substring(0, 8).toIntOrNull() ?: return false
        clean[8] == letters[num % 23]
    }
}

fun validateEmail(email: String): Boolean {
    return Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email.trim())
}

fun validatePhone(phone: String): Boolean {
    return Regex("^[6789]\\d{8}$").matches(phone.trim())
}

fun validateName(name: String): Boolean {
    return name.trim().length >= 2
}