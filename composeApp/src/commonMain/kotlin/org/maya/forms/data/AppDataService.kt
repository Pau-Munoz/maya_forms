package org.maya.forms.data

expect object AppDataService {
    fun loadStudies(): List<Study>
}