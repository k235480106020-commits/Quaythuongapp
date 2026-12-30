package com.phanvanhai.luckywheel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.phanvanhai.luckywheel.data.WheelAlgorithm
import com.phanvanhai.luckywheel.model.AppTab
import com.phanvanhai.luckywheel.ui.HistoryScreen
import com.phanvanhai.luckywheel.ui.LuckyWheelScreen
import com.phanvanhai.luckywheel.ui.PrizeManagementScreen
import com.phanvanhai.luckywheel.ui.SettingsScreen
import com.phanvanhai.luckywheel.ui.components.WinnerDialog
import com.phanvanhai.luckywheel.ui.theme.CanvasBgBottom
import com.phanvanhai.luckywheel.ui.theme.CanvasBgTop
import com.phanvanhai.luckywheel.ui.theme.LuckyWheelTheme
import com.phanvanhai.luckywheel.viewmodel.LuckyWheelViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LuckyWheelTheme {
                LuckyWheelApp()
            }
        }
    }
}

@Composable
private fun LuckyWheelApp(
    viewModel: LuckyWheelViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val rotationAnim = remember { Animatable(0f) }
    var lastTickSliceIndex by remember { mutableIntStateOf(-1) }

    // Hiển thị thông báo Snackbar
    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    // Đồng bộ góc xoay khi đặt lại vòng quay
    LaunchedEffect(state.currentRotationDegrees, state.isSpinning) {
        if (!state.isSpinning && state.pendingSpinRequest == null) {
            rotationAnim.snapTo(state.currentRotationDegrees)
        }
    }

    // Chạy hoạt ảnh quay mượt với easing giảm tốc tự nhiên và phát âm thanh khi kim đi qua từng ô
    LaunchedEffect(state.pendingSpinRequest?.requestId) {
        val request = state.pendingSpinRequest ?: return@LaunchedEffect
        val prizeCount = state.activePrizes.size
        lastTickSliceIndex = WheelAlgorithm.getIndexAtTopPointer(rotationAnim.value, prizeCount)

        rotationAnim.animateTo(
            targetValue = request.targetRotationDegrees,
            animationSpec = tween(
                durationMillis = request.durationMillis,
                easing = CubicBezierEasing(0.16f, 0.85f, 0.22f, 1.0f)
            )
        ) {
            val currentIdx = WheelAlgorithm.getIndexAtTopPointer(value, prizeCount)
            if (currentIdx != lastTickSliceIndex && prizeCount > 1) {
                lastTickSliceIndex = currentIdx
                viewModel.playTickIfEnabled()
            }
        }

        viewModel.onSpinAnimationFinished(
            requestId = request.requestId,
            finalRotationDegrees = request.targetRotationDegrees
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = state.currentTab == AppTab.WHEEL,
                    onClick = { viewModel.selectTab(AppTab.WHEEL) },
                    icon = { Icon(Icons.Rounded.Casino, contentDescription = null) },
                    label = { Text("Vòng quay") }
                )
                NavigationBarItem(
                    selected = state.currentTab == AppTab.PRIZES,
                    onClick = { viewModel.selectTab(AppTab.PRIZES) },
                    icon = { Icon(Icons.Rounded.CardGiftcard, contentDescription = null) },
                    label = { Text("Phần thưởng") }
                )
                NavigationBarItem(
                    selected = state.currentTab == AppTab.HISTORY,
                    onClick = { viewModel.selectTab(AppTab.HISTORY) },
                    icon = { Icon(Icons.Rounded.History, contentDescription = null) },
                    label = { Text("Lịch sử") }
                )
                NavigationBarItem(
                    selected = state.currentTab == AppTab.SETTINGS,
                    onClick = { viewModel.selectTab(AppTab.SETTINGS) },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text("Cài đặt") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(CanvasBgTop, CanvasBgBottom)))
                .padding(innerPadding)
        ) {
            when (state.currentTab) {
                AppTab.WHEEL -> LuckyWheelScreen(
                    state = state,
                    rotationDegrees = rotationAnim.value,
                    onSpinClick = viewModel::requestSpin,
                    onNavigate = viewModel::selectTab
                )
                AppTab.PRIZES -> PrizeManagementScreen(
                    state = state,
                    onAddPrize = viewModel::addPrize,
                    onUpdatePrize = viewModel::updatePrize,
                    onDeletePrize = viewModel::deletePrize,
                    onClearAll = viewModel::clearAllPrizes
                )
                AppTab.HISTORY -> HistoryScreen(
                    state = state,
                    onClearHistory = viewModel::clearHistory
                )
                AppTab.SETTINGS -> SettingsScreen(
                    state = state,
                    onSoundChange = viewModel::setSoundEnabled,
                    onConfettiChange = viewModel::setConfettiEnabled,
                    onAllowRepeatChange = viewModel::setAllowRepeat,
                    onResetPrizes = viewModel::resetSamplePrizes,
                    onClearHistory = viewModel::clearHistory
                )
            }
        }
    }

    if (state.showWinnerDialog && state.lastWonPrize != null) {
        WinnerDialog(
            prize = state.lastWonPrize!!,
            confettiEnabled = state.settings.confettiEnabled,
            onDismiss = viewModel::dismissWinnerDialog,
            onSpinAgain = viewModel::spinAgainFromDialog
        )
    }
}
