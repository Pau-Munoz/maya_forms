package org.maya.forms.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.maya.forms.data.UserProfile
import org.maya.forms.data.UserService
import org.maya.forms.data.generateId
import org.maya.forms.data.validateDni
import org.maya.forms.data.validateEmail
import org.maya.forms.data.validateName
import org.maya.forms.data.validatePhone

@Composable
fun UserFormScreen(
    existingUser: UserProfile? = null,
    onSaved: (UserProfile) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(existingUser?.name ?: "") }
    var surname by remember { mutableStateOf(existingUser?.surname ?: "") }
    var dni by remember { mutableStateOf(existingUser?.dni ?: "") }
    var email by remember { mutableStateOf(existingUser?.email ?: "") }
    var phone by remember { mutableStateOf(existingUser?.phone ?: "") }

    var nameTouched by remember { mutableStateOf(false) }
    var surnameTouched by remember { mutableStateOf(false) }
    var dniTouched by remember { mutableStateOf(false) }
    var emailTouched by remember { mutableStateOf(false) }
    var phoneTouched by remember { mutableStateOf(false) }

    val nameError = nameTouched && !validateName(name)
    val surnameError = surnameTouched && !validateName(surname)
    val dniError = dniTouched && !validateDni(dni)
    val emailError = emailTouched && !validateEmail(email)
    val phoneError = phoneTouched && !validatePhone(phone)

    val isValid = validateName(name) && validateName(surname) &&
            validateDni(dni) && validateEmail(email) && validatePhone(phone)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (existingUser == null) "Crear perfil de usuario" else "Editar usuario",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = if (existingUser == null) "Introduce tus datos para continuar usando la aplicación."
            else "Modifica los datos del usuario.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )

        HorizontalDivider()

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            UserField(
                modifier = Modifier.weight(1f),
                label = "Nombre",
                value = name,
                onValue = { name = it; nameTouched = true },
                isError = nameError,
                errorText = "Nombre demasiado corto"
            )
            UserField(
                modifier = Modifier.weight(1f),
                label = "Apellidos",
                value = surname,
                onValue = { surname = it; surnameTouched = true },
                isError = surnameError,
                errorText = "Apellidos demasiado cortos"
            )
        }

        UserField(
            label = "DNI / NIE",
            value = dni,
            onValue = { dni = it; dniTouched = true },
            isError = dniError,
            errorText = "DNI o NIE no válido",
            placeholder = "12345678A"
        )

        UserField(
            label = "Correo electrónico",
            value = email,
            onValue = { email = it; emailTouched = true },
            isError = emailError,
            errorText = "Correo electrónico no válido",
            placeholder = "ejemplo@correo.com"
        )

        UserField(
            label = "Teléfono",
            value = phone,
            onValue = { phone = it; phoneTouched = true },
            isError = phoneError,
            errorText = "Teléfono no válido (debe empezar por 6, 7, 8 o 9)",
            placeholder = "600000000"
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (onCancel != null) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cancelar")
                }
            }
            Button(
                onClick = {
                    nameTouched = true; surnameTouched = true
                    dniTouched = true; emailTouched = true; phoneTouched = true
                    if (isValid) {
                        val user = UserProfile(
                            id      = existingUser?.id ?: generateId(),
                            name    = name.trim(),
                            surname = surname.trim(),
                            dni     = dni.trim().uppercase(),
                            email   = email.trim(),
                            phone   = phone.trim()
                        )
                        UserService.saveUser(user)
                        onSaved(user)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                enabled = isValid
            ) {
                Text("Guardar")
            }
        }
    }
}

@Composable
fun UserField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onValue: (String) -> Unit,
    isError: Boolean = false,
    errorText: String = "",
    placeholder: String = ""
) {
    Column(modifier = modifier) {
        Text(
            label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValue,
            isError = isError,
            placeholder = {
                Text(
                    placeholder,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        if (isError) {
            Text(
                errorText,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}