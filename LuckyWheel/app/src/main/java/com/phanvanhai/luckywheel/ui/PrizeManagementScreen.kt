package com.phanvanhai.luckywheel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phanvanhai.luckywheel.data.WheelAlgorithm
import com.phanvanhai.luckywheel.model.Prize
import com.phanvanhai.luckywheel.ui.components.ConfirmDialog
import com.phanvanhai.luckywheel.ui.theme.BorderHairline
import com.phanvanhai.luckywheel.ui.theme.PurplePrimary
import com.phanvanhai.luckywheel.viewmodel.LuckyWheelUiState
import java.util.Locale

@Composable
fun PrizeManagementScreen(
    state: LuckyWheelUiState,
    onAddPrize: (String, Int?) -> Unit,
    onUpdatePrize: (String, String, Int?) -> Unit,
    onDeletePrize: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingPrize by remember { mutableStateOf<Prize?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDeletePrize by remember { mutableStateOf<Prize?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val probabilities = remember(state.activePrizes, state.settings.allowRepeat) {
        WheelAlgorithm.calculateProbabilities(state.activePrizes, state.settings.allowRepeat)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Quản lý phần thưởng",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${state.prizes.size} phần thưởng · ${state.activePrizes.size} đang hiển thị",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (state.prizes.isNotEmpty()) {
                IconButton(onClick = { showClearConfirm = true }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Xóa tất cả",
                        tint = Color(0xFFDC2626)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Thêm phần thưởng mới", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (state.prizes.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Chưa có phần thưởng nào. Nhấn \"Thêm phần thưởng mới\" để bắt đầu.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyColumn {
                    itemsIndexed(state.prizes, key = { _, p -> p.id }) { index, prize ->
                        val activeIdx = state.activePrizes.indexOfFirst { it.id == prize.id }
                        val probText = if (activeIdx >= 0 && activeIdx < probabilities.size) {
                            String.format(Locale.US, "%.1f%%", probabilities[activeIdx] * 100.0)
                        } else {
                            "0%"
                        }
                        val qtyText = if (prize.isUnlimited) {
                            "Không giới hạn"
                        } else {
                            "Còn ${prize.remainingQuantity ?: 0}/${prize.quantity ?: 0}"
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prize.name,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = if (activeIdx >= 0) MaterialTheme.colorScheme.onSurface else Color(0xFF94A3B8)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$qtyText · Tỷ lệ $probText",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(onClick = { editingPrize = prize }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Chỉnh sửa", tint = PurplePrimary)
                            }
                            IconButton(onClick = { pendingDeletePrize = prize }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Xóa", tint = Color(0xFFDC2626))
                            }
                        }

                        if (index < state.prizes.lastIndex) {
                            HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        PrizeEditorDialog(
            title = "Thêm phần thưởng",
            initialName = "",
            initialQuantity = "",
            onDismiss = { showAddDialog = false },
            onSave = { name, quantity ->
                onAddPrize(name, quantity)
                showAddDialog = false
            }
        )
    }

    editingPrize?.let { prize ->
        PrizeEditorDialog(
            title = "Chỉnh sửa phần thưởng",
            initialName = prize.name,
            initialQuantity = prize.remainingQuantity?.toString() ?: "",
            onDismiss = { editingPrize = null },
            onSave = { name, quantity ->
                onUpdatePrize(prize.id, name, quantity)
                editingPrize = null
            }
        )
    }

    pendingDeletePrize?.let { prize ->
        ConfirmDialog(
            title = "Xóa phần thưởng?",
            message = "Bạn có chắc muốn xóa \"${prize.name}\" khỏi danh sách vòng quay không?",
            confirmText = "Xóa",
            isDestructive = true,
            onConfirm = {
                onDeletePrize(prize.id)
                pendingDeletePrize = null
            },
            onDismiss = { pendingDeletePrize = null }
        )
    }

    if (showClearConfirm) {
        ConfirmDialog(
            title = "Xóa toàn bộ phần thưởng?",
            message = "Thao tác này sẽ xóa sạch tất cả phần thưởng hiện có trên vòng quay.",
            confirmText = "Xóa tất cả",
            isDestructive = true,
            onConfirm = {
                onClearAll()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}

@Composable
private fun PrizeEditorDialog(
    title: String,
    initialName: String,
    initialQuantity: String,
    onDismiss: () -> Unit,
    onSave: (String, Int?) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var quantityText by remember { mutableStateOf(initialQuantity) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên phần thưởng") },
                    placeholder = { Text("Ví dụ: Voucher trà sữa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input -> quantityText = input.filter { it.isDigit() } },
                    label = { Text("Số lượng (để trống = không giới hạn)") },
                    placeholder = { Text("Ví dụ: 5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val qty = quantityText.toIntOrNull()
                    onSave(name, qty)
                },
                enabled = name.trim().isNotEmpty()
            ) {
                Text("LƯU", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("HỦY")
            }
        }
    )
}
