package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ActivityApi
import village.xuhh.`fun`.api.ActivityRegistrationApi
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Activity
import village.xuhh.`fun`.model.ActivityRegistration
import village.xuhh.`fun`.ui.theme.*
import village.xuhh.`fun`.ui.util.formatHtmlContent

@Composable
fun ActivityDetailScreen(
    id: Long,
    onBack: () -> Unit,
    requireLogin: ((() -> Unit) -> Unit)
) {
    val api: ActivityApi = koinInject()
    val regApi: ActivityRegistrationApi = koinInject()
    val scope = rememberCoroutineScope()
    var activity by remember { mutableStateOf<Activity?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var hasRegistered by remember { mutableStateOf(false) }
    var showRegDialog by remember { mutableStateOf(false) }

    suspend fun loadData() {
        try {
            val response = api.getActivity(id)
            if (response.isSuccess) activity = response.data
        } catch (e: Exception) {
            error = e.message
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(id) { loadData() }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "活动详情",
            onBack = onBack
        )

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else if (error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(error!!, color = AppColors.accentWarm) }
        } else if (activity != null) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                activity!!.coverImage?.let { img ->
                    AsyncImage(
                        model = HttpClientFactory.BASE_URL + img,
                        contentDescription = activity!!.title,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(activity!!.title ?: "", style = MaterialTheme.typography.headlineSmall, color = AppColors.textPrimary)
                    Spacer(Modifier.height(8.dp))
                    activity!!.subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AppColors.textSecondary) }
                    Spacer(Modifier.height(12.dp))
                    activity!!.location?.let { Text("地点：$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary) }
                    activity!!.startTime?.let { Text("开始时间：$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary) }
                    activity!!.endTime?.let { Text("结束时间：$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary) }
                    activity!!.registrationFee?.let { if (it > 0) Text("报名费：¥$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary) else Text("免费参加", style = MaterialTheme.typography.bodyMedium, color = AppColors.accent) }
                    activity!!.organizer?.let { Text("组织者：$it", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary) }
                    Spacer(Modifier.height(16.dp))
                    GlassDivider()
                    Spacer(Modifier.height(16.dp))
                    Text(formatHtmlContent(activity!!.description ?: ""), style = MaterialTheme.typography.bodyLarge, color = AppColors.textPrimary)
                }
            }

            // 底部操作栏
            activity?.let {
                GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.15f, cornerRadius = 0.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${it.currentParticipants ?: 0}/${it.maxParticipants ?: 0} 人", style = MaterialTheme.typography.bodyMedium, color = AppColors.textPrimary)
                        GlassButton(
                            text = if (hasRegistered) "已报名" else "立即报名",
                            onClick = { requireLogin { showRegDialog = true } },
                            enabled = it.status == 2 && !hasRegistered
                        )
                    }
                }
            }
        }
    }

    // 报名对话框
    if (showRegDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var count by remember { mutableStateOf("1") }
        var remarks by remember { mutableStateOf("") }
        val textFieldColors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = AppColors.textPrimary, unfocusedTextColor = AppColors.textPrimary,
            focusedBorderColor = AppColors.accent, unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
            focusedLabelColor = AppColors.accent, unfocusedLabelColor = AppColors.textSecondary,
            cursorColor = AppColors.accent
        )

        AlertDialog(
            onDismissRequest = { showRegDialog = false },
            title = { Text("活动报名", color = AppColors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("姓名") }, singleLine = true, colors = textFieldColors)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("手机号") }, singleLine = true, colors = textFieldColors)
                    OutlinedTextField(value = count, onValueChange = { count = it }, label = { Text("参与人数") }, singleLine = true, colors = textFieldColors)
                    OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("备注") }, singleLine = true, colors = textFieldColors)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try {
                            regApi.register(ActivityRegistration(
                                activityId = id,
                                participantName = name,
                                participantPhone = phone,
                                participantCount = count.toIntOrNull() ?: 1,
                                remarks = remarks.ifBlank { null }
                            ))
                            hasRegistered = true
                            showRegDialog = false
                        } catch (_: Exception) {}
                    }
                }, enabled = name.isNotBlank() && phone.isNotBlank()) { Text("确认报名", color = AppColors.accent) }
            },
            dismissButton = { TextButton(onClick = { showRegDialog = false }) { Text("取消", color = AppColors.textSecondary) } }
        )
    }
}
