package village.xuhh.`fun`.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject
import village.xuhh.`fun`.model.Address
import village.xuhh.`fun`.viewmodel.AddressViewModel
import village.xuhh.`fun`.ui.theme.*

@Composable
fun AddressScreen(onBack: () -> Unit = {}) {
    val viewModel: AddressViewModel = koinInject()
    val addresses by viewModel.addresses.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingAddress by remember { mutableStateOf<Address?>(null) }

    LaunchedEffect(Unit) { viewModel.loadAddresses() }

    Column(modifier = Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "收货地址",
            onBack = onBack,
            actions = { TextButton(onClick = { showAddDialog = true }) { Text("新增", color = AppColors.textPrimary) } }
        )

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AppColors.accent) }
        } else if (addresses.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("暂无收货地址", style = MaterialTheme.typography.bodyLarge, color = AppColors.textSecondary) }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(addresses) { address ->
                    AddressCard(
                        address,
                        onSetDefault = { viewModel.setDefault(address.id ?: 0) },
                        onEdit = { editingAddress = address },
                        onDelete = { viewModel.deleteAddress(address.id ?: 0) }
                    )
                }
            }
        }
    }

    if (showAddDialog || editingAddress != null) {
        AddressEditDialog(
            address = editingAddress,
            onDismiss = { showAddDialog = false; editingAddress = null },
            onSave = { addr ->
                if (editingAddress != null) {
                    viewModel.updateAddress(editingAddress!!.id ?: 0, addr) { editingAddress = null }
                } else {
                    viewModel.addAddress(addr) { showAddDialog = false }
                }
            }
        )
    }
}

@Composable
private fun AddressCard(address: Address, onSetDefault: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(address.receiverName ?: "", style = MaterialTheme.typography.titleSmall, color = AppColors.textPrimary)
                Spacer(Modifier.width(12.dp))
                Text(address.receiverPhone ?: "", style = MaterialTheme.typography.bodySmall, color = AppColors.textSecondary)
                if (address.isDefault == true) {
                    Spacer(Modifier.width(8.dp))
                    Text("默认", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                }
            }
            Text("${address.province}${address.city}${address.district}${address.detailAddress}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp), color = AppColors.textSecondary)
            Row(modifier = Modifier.padding(top = 8.dp).fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (address.isDefault != true) TextButton(onClick = onSetDefault) { Text("设为默认", color = AppColors.accent) }
                TextButton(onClick = onEdit) { Text("编辑", color = AppColors.textPrimary) }
                TextButton(onClick = onDelete) { Text("删除", color = AppColors.accentWarm) }
            }
        }
    }
}

@Composable
private fun AddressEditDialog(address: Address?, onDismiss: () -> Unit, onSave: (Address) -> Unit) {
    var name by remember { mutableStateOf(address?.receiverName ?: "") }
    var phone by remember { mutableStateOf(address?.receiverPhone ?: "") }
    var province by remember { mutableStateOf(address?.province ?: "") }
    var city by remember { mutableStateOf(address?.city ?: "") }
    var district by remember { mutableStateOf(address?.district ?: "") }
    var detail by remember { mutableStateOf(address?.detailAddress ?: "") }
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AppColors.textPrimary, unfocusedTextColor = AppColors.textPrimary,
        focusedBorderColor = AppColors.accent, unfocusedBorderColor = AppColors.glassBorder.copy(alpha = 0.3f),
        focusedLabelColor = AppColors.accent, unfocusedLabelColor = AppColors.textSecondary,
        cursorColor = AppColors.accent
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (address == null) "新增地址" else "编辑地址", color = AppColors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("收货人") }, singleLine = true, colors = textFieldColors)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("手机号") }, singleLine = true, colors = textFieldColors)
                OutlinedTextField(value = province, onValueChange = { province = it }, label = { Text("省份") }, singleLine = true, colors = textFieldColors)
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("城市") }, singleLine = true, colors = textFieldColors)
                OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("区县") }, singleLine = true, colors = textFieldColors)
                OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("详细地址") }, singleLine = true, colors = textFieldColors)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(Address(
                    receiverName = name, receiverPhone = phone,
                    province = province, city = city, district = district, detailAddress = detail
                ))
            }, enabled = name.isNotBlank() && phone.isNotBlank() && province.isNotBlank() && city.isNotBlank() && detail.isNotBlank()) { Text("保存", color = AppColors.accent) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消", color = AppColors.textSecondary) } }
    )
}
