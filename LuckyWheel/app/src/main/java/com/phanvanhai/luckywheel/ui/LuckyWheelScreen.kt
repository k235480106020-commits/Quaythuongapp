package com.phanvanhai.luckywheel.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phanvanhai.luckywheel.model.AppTab
import com.phanvanhai.luckywheel.ui.components.LuckyWheelCanvas
import com.phanvanhai.luckywheel.ui.theme.AmberGold
import com.phanvanhai.luckywheel.ui.theme.OrangeAccent
import com.phanvanhai.luckywheel.ui.theme.PurplePrimary
import com.phanvanhai.luckywheel.viewmodel.LuckyWheelUiState

@Composable
fun LuckyWheelScreen(
    state: LuckyWheelUiState,
    rotationDegrees: Float,
    onSpinClick: () -> Unit,
    onNavigate: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val hasActivePrizes = state.activePrizes.isNotEmpty()
    val modeText = if (state.settings.allowRepeat) {
        "Cho phép trúng lặp lại"
    } else {
        "Không cho phép trúng lặp lại"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo + Tên ứng dụng
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        brush = Brush.linearGradient(listOf(PurplePrimary, OrangeAccent)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(AmberGold, shape = CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "LUCKY WHEEL",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = PurplePrimary,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "VÒNG QUAY MAY MẮN",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Quay ngay – Nhận quà liền tay!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${state.activePrizes.size} ô đang quay · $modeText",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Vòng quay ở trung tâm
        LuckyWheelCanvas(
            prizes = state.activePrizes,
            rotationDegrees = rotationDegrees,
            modifier = Modifier.widthIn(max = 360.dp)
        )

        if (state.prizes.isNotEmpty() && !hasActivePrizes && !state.settings.allowRepeat) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = Color(0xFFFFEDD5),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Chương trình đã kết thúc: tất cả phần thưởng đã hết. Vào Quản lý phần thưởng để bổ sung thêm.",
                    fontSize = 13.sp,
                    color = Color(0xFF9A3412),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Nút QUAY NGAY chính
        Button(
            onClick = onSpinClick,
            enabled = !state.isSpinning,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrangeAccent,
                disabledContainerColor = Color(0xFFCBD5E1)
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (state.isSpinning) "ĐANG QUAY..." else "QUAY NGAY",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3 nút điều hướng chức năng chính
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onNavigate(AppTab.PRIZES) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Phần thưởng", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }

            OutlinedButton(
                onClick = { onNavigate(AppTab.HISTORY) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lịch sử", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }

            OutlinedButton(
                onClick = { onNavigate(AppTab.SETTINGS) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cài đặt", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Thông tin tác giả ở cuối màn hình
        Text(
            text = "Phan Văn Hải · MSSV: K235480106020 · Lớp: 59KMT · TEE0419",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
