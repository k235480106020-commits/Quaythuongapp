package com.phanvanhai.luckywheel.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phanvanhai.luckywheel.ui.components.ConfirmDialog
import com.phanvanhai.luckywheel.ui.theme.BorderHairline
import com.phanvanhai.luckywheel.viewmodel.LuckyWheelUiState

@Composable
fun SettingsScreen(
    state: LuckyWheelUiState,
    onSoundChange: (Boolean) -> Unit,
    onConfettiChange: (Boolean) -> Unit,
    onAllowRepeatChange: (Boolean) -> Unit,
    onResetPrizes: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    var showClearHistoryConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Cài đặt",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tất cả tùy chọn được lưu tự động trên thiết bị.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Âm thanh & hiệu ứng
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                SettingToggleRow(
                    title = "Âm thanh khi quay",
                    subtitle = "Phát tiếng tích tắc và thông báo khi dừng",
                    checked = state.settings.soundEnabled,
                    onCheckedChange = onSoundChange
                )
                HorizontalDivider(color = BorderHairline, modifier = Modifier.padding(horizontal = 16.dp))
                SettingToggleRow(
                    title = "Hiệu ứng pháo hoa (confetti)",
                    subtitle = "Hiển thị pháo giấy chúc mừng khi trúng thưởng",
                    checked = state.settings.confettiEnabled,
                    onCheckedChange = onConfettiChange
                )
            }
        }

        // Chế độ quay
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "Chế độ quay",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.settings.allowRepeat,
                        onClick = { onAllowRepeatChange(true) }
                    )
                    Column(modifier = Modifier.padding(start = 4.dp)) {
                        Text("Cho phép trúng lặp lại", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "Xác suất bằng nhau giữa các ô. Phần thưởng giữ nguyên sau mỗi lượt.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = !state.settings.allowRepeat,
                        onClick = { onAllowRepeatChange(false) }
                    )
                    Column(modifier = Modifier.padding(start = 4.dp)) {
                        Text("Không cho phép trúng lặp lại", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            "Xác suất theo trọng số số lượng P(i) = q(i) / Σq(j). Trừ số lượng sau mỗi lượt.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quản lý dữ liệu
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Quản lý dữ liệu", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Đặt lại danh sách phần thưởng mẫu", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { showClearHistoryConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
                ) {
                    Text("Xóa toàn bộ lịch sử", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Thông tin tác giả
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Thông tin tác giả", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Họ và tên: Phan Văn Hải", fontSize = 14.sp)
                Text("MSSV: K235480106020 · Lớp: 59KMT", fontSize = 14.sp)
                Text("Học phần: Phát triển ứng dụng trên thiết bị di động (TEE0419)", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showResetConfirm) {
        ConfirmDialog(
            title = "Đặt lại danh sách phần thưởng?",
            message = "Danh sách hiện tại sẽ được thay bằng 8 phần thưởng mẫu ban đầu.",
            confirmText = "Đặt lại",
            onConfirm = {
                onResetPrizes()
                showResetConfirm = false
            },
            onDismiss = { showResetConfirm = false }
        )
    }

    if (showClearHistoryConfirm) {
        ConfirmDialog(
            title = "Xóa toàn bộ lịch sử?",
            message = "Tất cả lượt quay đã lưu sẽ bị xóa khỏi thiết bị.",
            confirmText = "Xóa lịch sử",
            isDestructive = true,
            onConfirm = {
                onClearHistory()
                showClearHistoryConfirm = false
            },
            onDismiss = { showClearHistoryConfirm = false }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
