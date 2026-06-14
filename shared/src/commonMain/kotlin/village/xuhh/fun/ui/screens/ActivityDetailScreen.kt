package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(activity?.title ?: "活动详情", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } }
            )
        },
        bottomBar = {
            activity?.let {
                BottomAppBar {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${it.currentParticipants ?: 0}/${it.maxParticipants ?: 0} 人", style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = { requireLogin { showRegDialog = true } },
                            enabled = it.status == 2 && !hasRegistered
                        ) {
                            Text(if (hasRegistered) "已报名" else "立即报名")
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (error != null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { Text(error!!, color = MaterialTheme.colorScheme.error) }
        } else if (activity != null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                activity!!.coverImage?.let { img ->
                    AsyncImage(
                        model = HttpClientFactory.BASE_URL + "/file/download/" + img,
                        contentDescription = activity!!.title,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(activity!!.title ?: "", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    activity!!.subtitle?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Spacer(Modifier.height(12.dp))
                    activity!!.location?.let { Text("地点：$it", style = MaterialTheme.typography.bodyMedium) }
                    activity!!.startTime?.let { Text("开始时间：$it", style = MaterialTheme.typography.bodyMedium) }
                    activity!!.endTime?.let { Text("结束时间：$it", style = MaterialTheme.typography.bodyMedium) }
                    activity!!.registrationFee?.let { if (it > 0) Text("报名费：¥$it", style = MaterialTheme.typography.bodyMedium) else Text("免费参加", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
                    activity!!.organizer?.let { Text("组织者：$it", style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(16.dp))
                    Text(activity!!.description ?: "", style = MaterialTheme.typography.bodyLarge)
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

        AlertDialog(
            onDismissRequest = { showRegDialog = false },
            title = { Text("活动报名") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("姓名") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("手机号") }, singleLine = true)
                    OutlinedTextField(value = count, onValueChange = { count = it }, label = { Text("参与人数") }, singleLine = true)
                    OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("备注") }, singleLine = true)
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
                }, enabled = name.isNotBlank() && phone.isNotBlank()) { Text("确认报名") }
            },
            dismissButton = { TextButton(onClick = { showRegDialog = false }) { Text("取消") } }
        )
    }
}
