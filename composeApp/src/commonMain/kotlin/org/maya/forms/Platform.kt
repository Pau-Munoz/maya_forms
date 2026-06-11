package org.maya.forms

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform