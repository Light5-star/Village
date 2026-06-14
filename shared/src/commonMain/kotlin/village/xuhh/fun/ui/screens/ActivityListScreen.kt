package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import village.xuhh.`fun`.api.HttpClientFactory
import village.xuhh.`fun`.model.Activity
import village.xuhh.`fun`.ui.theme.*

@Composable
fun ActivityListScreen(
    onActivityClick: (Long) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val api: ActivityApi = koinInject()
    val scope = rememberCoroutineScope()
    var activities by remember { mutableStateOf<List<Activity>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var currentPage by remember { mutableLongStateOf(1) }
    var hasMore by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    suspend fun loadPage(page: Long) {
        if (isLoading) return
        isLoading = true
        try {
            val response = api.getActivities(current = page)
            if (response.isSuccess && response.data != null) {
                val newItems = response.data.records
                if (page == 1L) activities = newItems
                else activities = activities + newItems
                hasMore = newItems.size >= 10
                currentPage = page
            }
        } catch (_: Exception) {
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { loadPage(1) }

    // 自动加载更多
    LaunchedEffect(listState) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= listState.layoutInfo.totalItemsCount - 2
        }.collect { nearEnd ->
            if (nearEnd && hasMore && !isLoading) {
                scope.launch { loadPage(currentPage + 1) }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "活动",
            onBack = onBack,
            actions = {
                TextButton(onClick = { scope.launch { loadPage(1) } }) { Text("刷新", color = AppColors.textPrimary) }
            }
        )

        if (isLoading && activities.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else if (activities.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("暂无活动", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary) }
        } else {
            LazyColumn(state = listState, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(activities) { activity ->
                    ActivityListItem(activity, onClick = { onActivityClick(activity.id ?: 0) })
                }
                if (isLoading) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AppColors.accent) }
                    }
                }
                if (!hasMore && activities.isNotEmpty()) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { Text("没有更多了", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityListItem(activity: Activity, onClick: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.height(100.dp).padding(0.dp)) {
            activity.coverImage?.let { img ->
                AsyncImage(
                    model = HttpClientFactory.BASE_URL + img,
                    contentDescription = activity.title,
                    modifier = Modifier.width(120.dp).fillMaxHeight(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Text(activity.title ?: "", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, color = AppColors.textPrimary)
                activity.location?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1, modifier = Modifier.padding(top = 2.dp), color = AppColors.textSecondary) }
                Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    activity.registrationFee?.let { fee ->
                        if (fee > 0) Text("¥$fee", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                        else Text("免费", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                    }
                    Text("${activity.currentParticipants ?: 0}/${activity.maxParticipants ?: 0}人", style = MaterialTheme.typography.labelSmall, color = AppColors.textSecondary)
                }
            }
        }
    }
}
