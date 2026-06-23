package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import village.xuhh.`fun`.viewmodel.AuthViewModel
import village.xuhh.`fun`.viewmodel.AuthUiState
import village.xuhh.`fun`.ui.theme.*

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onBack: () -> Unit = {},
    showBackButton: Boolean = true
) {
    val viewModel: AuthViewModel = koinInject()
    val uiState by viewModel.uiState.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }

    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Success -> onLoginSuccess()
            is AuthUiState.RegisterSuccess -> {
                isRegisterMode = false
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = if (isRegisterMode) "注册" else "登录",
            onBack = if (showBackButton) onBack else null
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            Text(
                "新桃源智界",
                style = MaterialTheme.typography.headlineLarge,
                color = AppColors.textPrimary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(48.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("用户名") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AppColors.textPrimary,
                    unfocusedTextColor = AppColors.textPrimary,
                    focusedBorderColor = AppColors.accent,
                    unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
                    focusedLabelColor = AppColors.accent,
                    unfocusedLabelColor = AppColors.textSecondary,
                    cursorColor = AppColors.accent
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("密码") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AppColors.textPrimary,
                    unfocusedTextColor = AppColors.textPrimary,
                    focusedBorderColor = AppColors.accent,
                    unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
                    focusedLabelColor = AppColors.accent,
                    unfocusedLabelColor = AppColors.textSecondary,
                    cursorColor = AppColors.accent
                ),
                shape = RoundedCornerShape(12.dp)
            )

            if (isRegisterMode) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("邮箱（选填）") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppColors.textPrimary,
                        unfocusedTextColor = AppColors.textPrimary,
                        focusedBorderColor = AppColors.accent,
                        unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
                        focusedLabelColor = AppColors.accent,
                        unfocusedLabelColor = AppColors.textSecondary,
                        cursorColor = AppColors.accent
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            if (uiState is AuthUiState.Loading) {
                CircularProgressIndicator(color = AppColors.accent)
            } else {
                GlassButton(
                    text = if (isRegisterMode) "注册" else "登录",
                    onClick = {
                        if (isRegisterMode) {
                            viewModel.register(username, password, email.ifBlank { null })
                        } else {
                            viewModel.login(username, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    enabled = username.isNotBlank() && password.isNotBlank()
                )
            }

            if (uiState is AuthUiState.Error) {
                Spacer(Modifier.height(12.dp))
                Text((uiState as AuthUiState.Error).message, color = AppColors.accentWarm)
            }

            Spacer(Modifier.height(16.dp))

            TextButton(onClick = {
                isRegisterMode = !isRegisterMode
                viewModel.resetState()
            }) {
                Text(
                    if (isRegisterMode) "已有账号？去登录" else "没有账号？去注册",
                    color = AppColors.textSecondary
                )
            }
        }
    }
}
