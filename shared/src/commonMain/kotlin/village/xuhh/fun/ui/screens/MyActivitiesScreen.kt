package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import village.xuhh.`fun`.api.ActivityRegistrationApi
import village.xuhh.`fun`.model.ActivityRegistration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyActivitiesScreen(onBack: () -> Unit = {}) {
    val api: ActivityRegistrationApi = koinInject()
    val scope = rememberCoroutineScope()
    var registrations by remember { mutableStateOf<List<ActivityRegistration>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = api.getMyRegistrations()
                if (response.isSuccess && response.data != null) {
                    registrations = response.data.records ?: emptyList()
                } else {
                    error = response.message ?: "加载失败"
                }
            } catch (e: Exception) {
                error = e.message
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的活动") },
                navigationIcon = { TextButton(onClick = onBack) { Text("返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        when {
            isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(error ?: "加载失败", color = MaterialTheme.colorScheme.error)
            }
            registrations.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("暂无报名记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                registrations.forEach { reg ->
                    RegistrationCard(reg)
                }
            }
        }
    }
}

@Composable
private fun RegistrationCard(reg: ActivityRegistration) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("报名编号: ${reg.registrationNo ?: "-"}", style = MaterialTheme.typography.titleSmall)
            Text("参与者: ${reg.participantName ?: "-"}", style = MaterialTheme.typography.bodyMedium)
            Text("人数: ${reg.participantCount ?: 1}", style = MaterialTheme.typography.bodySmall)

            reg.registrationFee?.let { fee ->
                if (fee > 0) Text("费用: ¥${(fee * 100).toInt() / 100.0}", style = MaterialTheme.typography.bodySmall)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip("审核", reg.status, mapOf(1 to "待审核", 2 to "已通过", 3 to "已拒绝", 4 to "已取消"))
                StatusChip("支付", reg.paymentStatus, mapOf(0 to "待支付", 1 to "已支付", 2 to "已退款"))
                StatusChip("签到", reg.checkInStatus, mapOf(0 to "未签到", 1 to "已签到"))
            }

            reg.createdAt?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun StatusChip(label: String, status: Int?, statusMap: Map<Int, String>) {
    val text = statusMap[status] ?: "未知"
    val color = when (status) {
        2, 1 -> MaterialTheme.colorScheme.primary
        3, 4 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    AssistChip(
        onClick = {},
        label = { Text("$label: $text", style = MaterialTheme.typography.labelSmall, color = color) }
    )
}
