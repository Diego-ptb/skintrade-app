package com.skintrades.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.skintrades.R
import com.skintrades.ui.i18n.LocalAppStrings

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: AuthViewModel
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var fullNameError by remember { mutableStateOf<String?>(null) }
    val registerState by viewModel.registerState.collectAsState()
    val strings = LocalAppStrings.current

    // Función para validar formato de email
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // Función de validación
    fun validateFields(): Boolean {
        var isValid = true

        // Validar username
        when {
            username.isBlank() -> {
                usernameError = strings.fieldRequired
                isValid = false
            }
            username.length < 3 -> {
                usernameError = strings.usernameTooShort
                isValid = false
            }
            else -> usernameError = null
        }

        // Validar email
        when {
            email.isBlank() -> {
                emailError = strings.fieldRequired
                isValid = false
            }
            !isValidEmail(email) -> {
                emailError = strings.invalidEmail
                isValid = false
            }
            else -> emailError = null
        }

        // Validar fullName
        if (fullName.isBlank()) {
            fullNameError = strings.fullNameRequired
            isValid = false
        } else {
            fullNameError = null
        }

        // Validar password
        when {
            password.isBlank() -> {
                passwordError = strings.fieldRequired
                isValid = false
            }
            password.length < 6 -> {
                passwordError = strings.passwordTooShort
                isValid = false
            }
            else -> passwordError = null
        }

        return isValid
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo de SkinTrades
        Image(
            painter = painterResource(id = R.drawable.skintrades_logo),
            contentDescription = "SkinTrades Logo",
            modifier = Modifier
                .size(150.dp)
                .padding(bottom = 16.dp)
        )
        
        Text(text = strings.registerTitle, style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                if (usernameError != null) {
                    usernameError = null
                }
            },
            label = { Text(strings.usernameLabel) },
            isError = usernameError != null,
            supportingText = {
                if (usernameError != null) {
                    Text(
                        text = usernameError!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                if (emailError != null) {
                    emailError = null
                }
            },
            label = { Text(strings.emailLabel) },
            isError = emailError != null,
            supportingText = {
                if (emailError != null) {
                    Text(
                        text = emailError!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                if (fullNameError != null) {
                    fullNameError = null
                }
            },
            label = { Text(strings.fullNameLabel) },
            isError = fullNameError != null,
            supportingText = {
                if (fullNameError != null) {
                    Text(
                        text = fullNameError!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                if (passwordError != null) {
                    passwordError = null
                }
            },
            label = { Text(strings.passwordLabel) },
            visualTransformation = PasswordVisualTransformation(),
            isError = passwordError != null,
            supportingText = {
                if (passwordError != null) {
                    Text(
                        text = passwordError!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (validateFields()) {
                    viewModel.register(username, email, password, fullName)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = registerState !is RegisterState.Loading
        ) {
            if (registerState is RegisterState.Loading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text(strings.registerButton)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.alreadyHaveAccountText,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(onClick = onNavigateToLogin) {
                Text(
                    text = strings.loginLinkText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (registerState is RegisterState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = (registerState as RegisterState.Error).message,
                color = MaterialTheme.colorScheme.error
            )
        }

        LaunchedEffect(registerState) {
            if (registerState is RegisterState.Success) {
                onRegisterSuccess()
            }
        }
    }
}

