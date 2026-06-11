package org.maya.forms

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Maya_Forms",
    ) {
        App()
    }
}