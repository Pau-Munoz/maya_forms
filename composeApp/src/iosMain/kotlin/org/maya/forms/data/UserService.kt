package org.maya.forms.data

actual object UserService {
    actual fun loadUsers(): List<UserProfile> = emptyList()
    actual fun saveUser(user: UserProfile) {}
    actual fun deleteUser(id: String) {}
}