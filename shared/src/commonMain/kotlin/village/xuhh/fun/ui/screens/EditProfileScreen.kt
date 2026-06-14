package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import village.xuhh.`fun`.viewmodel.ProfileViewModel
import village.xuhh.`fun`.ui.theme.*

@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val viewModel: ProfileViewModel = koinInject()
    val user by viewModel.user.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val success by viewModel.profileUpdateSuccess.collectAsState()

    var realName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AppColors.textPrimary, unfocusedTextColor = AppColors.textPrimary,
        focusedBorderColor = AppColors.accent, unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
        focusedLabelColor = AppColors.accent, unfocusedLabelColor = AppColors.textSecondary,
        cursorColor = AppColors.accent
    )

    LaunchedEffect(user) {
        user?.let {
            if (realName.isEmpty() && email.isEmpty() && phone.isEmpty()) {
                realName = it.realName ?: ""
                email = it.email ?: ""
                phone = it.phone ?: ""
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadUserInfo()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(title = "编辑资料", onBack = onBack)

        Column(
            modifier = Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = realName,
                onValueChange = { realName = it; viewModel.clearError() },
                label = { Text("真实姓名") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; viewModel.clearError() },
                label = { Text("邮箱") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; viewModel.clearError() },
                label = { Text("手机号") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )

            error?.let {
                Text(it, color = AppColors.accentWarm, style = MaterialTheme.typography.bodySmall)
            }

            if (success) {
                Text("资料更新成功", color = AppColors.accentSecondary, style = MaterialTheme.typography.bodyMedium)
            }

            GlassButton(
                text = if (isLoading) "保存中..." else "保存",
                onClick = { viewModel.updateProfile(realName, email, phone) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )
        }
    }
}
