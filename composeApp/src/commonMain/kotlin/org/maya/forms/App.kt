package org.maya.forms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.maya.forms.data.Procedure
import org.maya.forms.data.Study
import org.maya.forms.data.UserProfile
import org.maya.forms.data.UserService
import org.maya.forms.ui.components.AppBottomBar
import org.maya.forms.ui.components.AppTopBar
import org.maya.forms.ui.components.UserPanel
import org.maya.forms.ui.screens.*
import org.maya.forms.ui.theme.AppTheme

sealed class Screen {
    object Loading : Screen()
    object UserForm : Screen()
    object UserSelect : Screen()
    object Studies : Screen()
    data class Procedures(val study: Study) : Screen()
    data class Subtypes(val study: Study, val procedure: Procedure) : Screen()
    data class Form(val study: Study, val procedure: Procedure) : Screen()
    object AddUser : Screen()
}

@Composable
fun App() {
    var isDarkMode by remember { mutableStateOf(true) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Loading) }
    var currentUser by remember { mutableStateOf<UserProfile?>(null) }
    var allUsers by remember { mutableStateOf<List<UserProfile>>(emptyList()) }
    var showUserPanel by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val users = UserService.loadUsers()
        allUsers = users
        currentScreen = when {
            users.isEmpty() -> Screen.UserForm
            users.size == 1 -> { currentUser = users[0]; Screen.Studies }
            else -> Screen.UserSelect
        }
    }

    AppTheme(darkTheme = isDarkMode) {
        Scaffold(
            topBar = {
                if (currentScreen !is Screen.UserForm &&
                    currentScreen !is Screen.UserSelect &&
                    currentScreen !is Screen.AddUser &&
                    currentScreen !is Screen.Loading
                ) {
                    AppTopBar(
                        isDarkMode = isDarkMode,
                        onToggleTheme = { isDarkMode = !isDarkMode },
                        userName = currentUser?.let { "${it.name} ${it.surname}" } ?: "",
                        onUserClick = { showUserPanel = true }
                    )
                }
            },
            bottomBar = {
                if (currentScreen !is Screen.UserForm &&
                    currentScreen !is Screen.UserSelect &&
                    currentScreen !is Screen.AddUser &&
                    currentScreen !is Screen.Loading
                ) {
                    AppBottomBar(
                        formName = "maya_forms",
                        currentVersion = "0.1.0",
                        buildCode = "2425-250428-07"
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                when (val screen = currentScreen) {
                    is Screen.Loading -> {}
                    is Screen.UserForm -> {
                        UserFormScreen(
                            onSaved = { user ->
                                allUsers = UserService.loadUsers()
                                currentUser = user
                                currentScreen = Screen.Studies
                            }
                        )
                    }
                    is Screen.AddUser -> {
                        UserFormScreen(
                            onSaved = { _ ->
                                allUsers = UserService.loadUsers()
                                currentScreen = Screen.Studies
                            },
                            onCancel = { currentScreen = Screen.Studies }
                        )
                    }
                    is Screen.UserSelect -> {
                        UserSelectScreen(
                            users = allUsers,
                            onUserSelected = { user ->
                                currentUser = user
                                currentScreen = Screen.Studies
                            },
                            onCreateNew = { currentScreen = Screen.UserForm }
                        )
                    }
                    is Screen.Studies -> {
                        StudiesScreen(
                            onStudySelected = { study ->
                                currentScreen = Screen.Procedures(study)
                            }
                        )
                    }
                    is Screen.Procedures -> {
                        ProceduresScreen(
                            study = screen.study,
                            onBack = { currentScreen = Screen.Studies },
                            onProcedureSelected = { procedure ->
                                currentScreen = Screen.Subtypes(screen.study, procedure)
                            }
                        )
                    }
                    is Screen.Subtypes -> {
                        SubtypesScreen(
                            study = screen.study,
                            procedure = screen.procedure,
                            onBack = { currentScreen = Screen.Procedures(screen.study) },
                            onAcceder = {
                                currentScreen = Screen.Form(screen.study, screen.procedure)
                            }
                        )
                    }
                    is Screen.Form -> {
                        FormScreen(
                            user = currentUser!!,
                            study = screen.study,
                            procedure = screen.procedure,
                            onBack = { currentScreen = Screen.Subtypes(screen.study, screen.procedure) }
                        )
                    }
                }
            }

            if (showUserPanel && currentUser != null) {
                UserPanel(
                    currentUser = currentUser!!,
                    allUsers = allUsers,
                    onDismiss = { showUserPanel = false },
                    onAddUser = {
                        showUserPanel = false
                        currentScreen = Screen.AddUser
                    },
                    onDeleteUser = { user ->
                        UserService.deleteUser(user.id)
                        allUsers = UserService.loadUsers()
                        if (user.id == currentUser?.id) {
                            showUserPanel = false
                            currentUser = null
                            currentScreen = Screen.UserForm
                        }
                    },
                    onSwitchUser = { user ->
                        currentUser = user
                        showUserPanel = false
                    }
                )
            }
        }
    }
}