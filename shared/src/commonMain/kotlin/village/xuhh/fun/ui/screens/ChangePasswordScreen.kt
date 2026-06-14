package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import village.xuhh.`fun`.viewmodel.ProfileViewModel
import village.xuhh.`fun`.ui.theme.*

@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    val viewModel: ProfileViewModel = koinInject()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val success by viewModel.passwordChangeSuccess.collectAsState()

    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AppColors.textPrimary, unfocusedTextColor = AppColors.textPrimary,
        focusedBorderColor = AppColors.accent, unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
        focusedLabelColor = AppColors.accent, unfocusedLabelColor = AppColors.textSecondary,
        cursorColor = AppColors.accent
    )

    LaunchedEffect(success) {
        if (success) {
            oldPassword = ""
            newPassword = ""
            confirmPassword = ""
            viewModel.clearSuccess()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(title = "修改密码", onBack = onBack)

        Column(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = oldPassword,
                onValueChange = { oldPassword = it; localError = null; viewModel.clearError() },
                label = { Text("当前密码") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it; localError = null; viewModel.clearError() },
                label = { Text("新密码") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; localError = null; viewModel.clearError() },
                label = { Text("确认新密码") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )

            (localError ?: error)?.let {
                Text(it, color = AppColors.accentWarm, style = MaterialTheme.typography.bodySmall)
            }

            if (success) {
                Text("密码修改成功", color = AppColors.accentSecondary, style = MaterialTheme.typography.bodyMedium)
            }

            GlassButton(
                text = if (isLoading) "修改中..." else "确认修改",
                onClick = {
                    when {
                        oldPassword.isBlank() -> localError = "请输入当前密码"
                        newPassword.isBlank() -> localError = "请输入新密码"
                        newPassword.length < 6 -> localError = "新密码至少6位"
                        newPassword != confirmPassword -> localError = "两次密码不一致"
                        oldPassword == newPassword -> localError = "新密码不能与旧密码相同"
                        else -> viewModel.changePassword(oldPassword, newPassword)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )
        }
    }
}
