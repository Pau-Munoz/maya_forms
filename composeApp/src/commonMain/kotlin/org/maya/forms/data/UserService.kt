package org.maya.forms.data

expect object UserService {
    fun loadUsers(): List<UserProfile>
    fun saveUser(user: UserProfile)
    fun deleteUser(id: String)
}