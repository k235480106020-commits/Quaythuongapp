package com.phanvanhai.luckywheel.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.phanvanhai.luckywheel.data.LuckyWheelRepository
import com.phanvanhai.luckywheel.data.SoundEffectPlayer
import com.phanvanhai.luckywheel.data.WheelAlgorithm
import com.phanvanhai.luckywheel.model.AppSettings
import com.phanvanhai.luckywheel.model.AppTab
import com.phanvanhai.luckywheel.model.DefaultPrizes
import com.phanvanhai.luckywheel.model.Prize
import com.phanvanhai.luckywheel.model.SpinHistoryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

data class SpinAnimationRequest(
    val requestId: Long,
    val prizeId: String,
    val prizeName: String,
    val targetRotationDegrees: Float,
    val durationMillis: Int
)

data class LuckyWheelUiState(
    val isLoading: Boolean = true,
    val currentTab: AppTab = AppTab.WHEEL,
    val prizes: List<Prize> = emptyList(),
    val activePrizes: List<Prize> = emptyList(),
    val history: List<SpinHistoryItem> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val isSpinning: Boolean = false,
    val currentRotationDegrees: Float = 0f,
    val pendingSpinRequest: SpinAnimationRequest? = null,
    val lastWonPrize: Prize? = null,
    val showWinnerDialog: Boolean = false,
    val snackbarMessage: String? = null
)

class LuckyWheelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LuckyWheelRepository(application.applicationContext)
    private val soundPlayer = SoundEffectPlayer()
    private val spinMutex = Mutex()
    private var spinRequestCounter = 0L

    private val _uiState = MutableStateFlow(LuckyWheelUiState())
    val uiState: StateFlow<LuckyWheelUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            repository.stateFlow.collect { stored ->
                _uiState.update { current ->
                    val active = WheelAlgorithm.getActivePrizes(stored.prizes, stored.settings.allowRepeat)
                    current.copy(
                        isLoading = false,
                        prizes = stored.prizes,
                        activePrizes = active,
                        history = stored.history.sortedByDescending { it.spinOrder },
                        settings = stored.settings,
                        snackbarMessage = current.snackbarMessage ?: stored.recoveryMessage
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    /**
     * Bắt đầu một lượt quay:
     * - Dùng Mutex và cờ isSpinning để khóa tuyệt đối việc bấm liên tục.
     * - Kiểm tra danh sách trống hoặc đã hết phần thưởng.
     * - Chọn kết quả TRƯỚC rồi tính góc quay tương ứng.
     */
    fun requestSpin() {
        viewModelScope.launch {
            spinMutex.withLock {
                val state = _uiState.value
                if (state.isSpinning) return@withLock

                if (state.prizes.isEmpty()) {
                    _uiState.update {
                        it.copy(snackbarMessage = "Danh sách đang trống. Hãy bổ sung phần thưởng trước khi quay!")
                    }
                    return@withLock
                }

                val active = WheelAlgorithm.getActivePrizes(state.prizes, state.settings.allowRepeat)
                if (active.isEmpty()) {
                    _uiState.update {
                        it.copy(snackbarMessage = "Tất cả phần thưởng đã hết! Hãy thêm hoặc đặt lại phần thưởng để tiếp tục.")
                    }
                    return@withLock
                }

                val target = WheelAlgorithm.calculateSpinTarget(
                    currentRotationDegrees = state.currentRotationDegrees,
                    activePrizes = active,
                    allowRepeat = state.settings.allowRepeat
                )

                spinRequestCounter += 1L
                _uiState.update {
                    it.copy(
                        isSpinning = true,
                        showWinnerDialog = false,
                        pendingSpinRequest = SpinAnimationRequest(
                            requestId = spinRequestCounter,
                            prizeId = target.prize.id,
                            prizeName = target.prize.name,
                            targetRotationDegrees = target.targetRotationDegrees,
                            durationMillis = target.durationMillis
                        )
                    )
                }
            }
        }
    }

    /**
     * Được gọi khi hoạt ảnh vòng quay đã dừng hẳn tại targetRotationDegrees.
     */
    fun onSpinAnimationFinished(requestId: Long, finalRotationDegrees: Float) {
        viewModelScope.launch {
            spinMutex.withLock {
                val state = _uiState.value
                val request = state.pendingSpinRequest ?: return@withLock
                if (request.requestId != requestId) return@withLock

                val allowRepeat = state.settings.allowRepeat
                val wonPrize = state.prizes.find { it.id == request.prizeId }
                    ?: Prize(id = request.prizeId, name = request.prizeName)

                val updatedPrizes = if (!allowRepeat && wonPrize.quantity != null) {
                    state.prizes.map { prize ->
                        if (prize.id == wonPrize.id) {
                            val nextRemaining = ((prize.remainingQuantity ?: 0) - 1).coerceAtLeast(0)
                            prize.copy(remainingQuantity = nextRemaining)
                        } else {
                            prize
                        }
                    }
                } else {
                    state.prizes
                }

                val nextOrder = (state.history.maxOfOrNull { it.spinOrder } ?: 0) + 1
                val statusLabel = if (!allowRepeat && wonPrize.quantity != null) {
                    val left = ((wonPrize.remainingQuantity ?: 0) - 1).coerceAtLeast(0)
                    if (left == 0) "Đã hết quà" else "Còn lại $left"
                } else {
                    "Đã quay trúng"
                }

                val newRecord = SpinHistoryItem(
                    id = UUID.randomUUID().toString(),
                    spinOrder = nextOrder,
                    prizeName = wonPrize.name,
                    timestampMillis = System.currentTimeMillis(),
                    status = statusLabel
                )
                val updatedHistory = listOf(newRecord) + state.history

                if (state.settings.soundEnabled) {
                    soundPlayer.playWin()
                }

                repository.saveSpinOutcome(
                    updatedPrizes = updatedPrizes,
                    updatedHistory = updatedHistory
                )

                val updatedActive = WheelAlgorithm.getActivePrizes(updatedPrizes, allowRepeat)

                _uiState.update {
                    it.copy(
                        isSpinning = false,
                        currentRotationDegrees = finalRotationDegrees,
                        pendingSpinRequest = null,
                        prizes = updatedPrizes,
                        activePrizes = updatedActive,
                        history = updatedHistory,
                        lastWonPrize = wonPrize,
                        showWinnerDialog = true
                    )
                }
            }
        }
    }

    fun playTickIfEnabled() {
        if (_uiState.value.settings.soundEnabled) {
            soundPlayer.playTick()
        }
    }

    fun dismissWinnerDialog() {
        _uiState.update { it.copy(showWinnerDialog = false) }
    }

    fun spinAgainFromDialog() {
        _uiState.update { it.copy(showWinnerDialog = false) }
        requestSpin()
    }

    fun addPrize(name: String, quantity: Int?) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Vui lòng nhập tên phần thưởng.") }
            return
        }
        val safeQuantity = quantity?.coerceAtLeast(1)
        val newPrize = Prize(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            quantity = safeQuantity,
            remainingQuantity = safeQuantity
        )
        val updated = _uiState.value.prizes + newPrize
        viewModelScope.launch {
            repository.savePrizes(updated)
            _uiState.update { it.copy(snackbarMessage = "Đã thêm phần thưởng \"$trimmed\".") }
        }
    }

    fun updatePrize(prizeId: String, name: String, quantity: Int?) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Tên phần thưởng không được để trống.") }
            return
        }
        val safeQuantity = quantity?.coerceAtLeast(0)
        val updated = _uiState.value.prizes.map { prize ->
            if (prize.id == prizeId) {
                prize.copy(
                    name = trimmed,
                    quantity = safeQuantity,
                    remainingQuantity = safeQuantity
                )
            } else {
                prize
            }
        }
        viewModelScope.launch {
            repository.savePrizes(updated)
            _uiState.update { it.copy(snackbarMessage = "Đã cập nhật \"$trimmed\".") }
        }
    }

    fun deletePrize(prizeId: String) {
        val target = _uiState.value.prizes.find { it.id == prizeId }
        val updated = _uiState.value.prizes.filterNot { it.id == prizeId }
        viewModelScope.launch {
            repository.savePrizes(updated)
            _uiState.update {
                it.copy(snackbarMessage = "Đã xóa \"${target?.name ?: "phần thưởng"}\".")
            }
        }
    }

    fun clearAllPrizes() {
        viewModelScope.launch {
            repository.savePrizes(emptyList())
            _uiState.update { it.copy(snackbarMessage = "Đã xóa toàn bộ danh sách phần thưởng.") }
        }
    }

    fun resetSamplePrizes() {
        viewModelScope.launch {
            repository.savePrizes(DefaultPrizes.createSampleList())
            _uiState.update {
                it.copy(
                    currentRotationDegrees = 0f,
                    snackbarMessage = "Đã đặt lại danh sách 8 phần thưởng mẫu."
                )
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.saveHistory(emptyList())
            _uiState.update { it.copy(snackbarMessage = "Đã xóa toàn bộ lịch sử trúng thưởng.") }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        updateSettings(_uiState.value.settings.copy(soundEnabled = enabled))
    }

    fun setConfettiEnabled(enabled: Boolean) {
        updateSettings(_uiState.value.settings.copy(confettiEnabled = enabled))
    }

    fun setAllowRepeat(allowRepeat: Boolean) {
        updateSettings(_uiState.value.settings.copy(allowRepeat = allowRepeat))
    }

    private fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            repository.saveSettings(settings)
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }
}
