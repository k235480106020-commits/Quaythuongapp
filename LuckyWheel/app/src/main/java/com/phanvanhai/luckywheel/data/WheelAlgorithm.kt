package com.phanvanhai.luckywheel.data

import com.phanvanhai.luckywheel.model.Prize
import java.security.SecureRandom
import kotlin.math.floor

/**
 * Thuật toán lựa chọn ngẫu nhiên chính xác và tính toán góc quay cho vòng quay may mắn.
 *
 * Nguyên tắc:
 * 1. Luôn chọn phần thưởng TRƯỚC khi bắt đầu hoạt ảnh quay.
 * 2. Chế độ cho phép lặp lại: xác suất bằng nhau (1 / N).
 * 3. Chế độ không lặp lại (có số lượng): xác suất tỷ lệ thuận với số lượng còn lại
 *    P(i) = q(i) / Σq(j), sử dụng thuật toán cộng dồn trọng số (cumulative weights).
 * 4. Góc quay đích đảm bảo kim chỉ tại 12 giờ (270° trong hệ tọa độ Canvas)
 *    nằm hoàn toàn bên trong ô của phần thưởng đã chọn.
 */
object WheelAlgorithm {

    private val secureRandom = SecureRandom()

    data class SpinTarget(
        val prizeIndex: Int,
        val prize: Prize,
        val targetRotationDegrees: Float,
        val extraTurns: Int,
        val durationMillis: Int
    )

    /**
     * Lọc ra danh sách phần thưởng hợp lệ hiển thị trên vòng quay theo chế độ quay hiện tại.
     */
    fun getActivePrizes(prizes: List<Prize>, allowRepeat: Boolean): List<Prize> {
        return prizes.filter { it.isAvailable(allowRepeat) }
    }

    /**
     * Tính xác suất (0..1) của từng phần thưởng trong danh sách đang hoạt động.
     */
    fun calculateProbabilities(activePrizes: List<Prize>, allowRepeat: Boolean): List<Double> {
        if (activePrizes.isEmpty()) return emptyList()
        if (allowRepeat) {
            val equal = 1.0 / activePrizes.size.toDouble()
            return List(activePrizes.size) { equal }
        }

        val weights = activePrizes.map { prize ->
            if (prize.isUnlimited) 1 else (prize.remainingQuantity ?: 0).coerceAtLeast(0)
        }
        val totalWeight = weights.sum()
        if (totalWeight <= 0) {
            val equal = 1.0 / activePrizes.size.toDouble()
            return List(activePrizes.size) { equal }
        }
        return weights.map { it.toDouble() / totalWeight.toDouble() }
    }

    /**
     * Lựa chọn chỉ số phần thưởng bằng SecureRandom.
     * - Với allowRepeat = true: chọn đều ngẫu nhiên.
     * - Với allowRepeat = false: cộng dồn trọng số theo số lượng còn lại q(i).
     */
    fun pickWinnerIndex(
        activePrizes: List<Prize>,
        allowRepeat: Boolean,
        randomUnit: Double? = null
    ): Int {
        require(activePrizes.isNotEmpty()) { "Danh sách phần thưởng đang trống" }
        if (activePrizes.size == 1) return 0

        if (allowRepeat) {
            return if (randomUnit != null) {
                val clamped = randomUnit.coerceIn(0.0, 0.999999999)
                floor(clamped * activePrizes.size).toInt()
            } else {
                secureRandom.nextInt(activePrizes.size)
            }
        }

        val weights = activePrizes.map { prize ->
            if (prize.isUnlimited) 1 else (prize.remainingQuantity ?: 0).coerceAtLeast(0)
        }
        val totalWeight = weights.sum()
        if (totalWeight <= 0) {
            return if (randomUnit != null) {
                floor(randomUnit.coerceIn(0.0, 0.999999999) * activePrizes.size).toInt()
            } else {
                secureRandom.nextInt(activePrizes.size)
            }
        }

        val target = if (randomUnit != null) {
            floor(randomUnit.coerceIn(0.0, 0.999999999) * totalWeight).toInt()
        } else {
            secureRandom.nextInt(totalWeight)
        }

        var cumulative = 0
        for (index in weights.indices) {
            cumulative += weights[index]
            if (target < cumulative) {
                return index
            }
        }
        return activePrizes.lastIndex
    }

    /**
     * Tính toán góc dừng chính xác để ô prizeIndex dừng dưới kim chỉ 12 giờ (270°).
     */
    fun calculateSpinTarget(
        currentRotationDegrees: Float,
        activePrizes: List<Prize>,
        allowRepeat: Boolean
    ): SpinTarget {
        val winnerIndex = pickWinnerIndex(activePrizes, allowRepeat)
        val extraTurns = 5 + secureRandom.nextInt(4) // 5 đến 8 vòng
        val durationMillis = 4200 + secureRandom.nextInt(1600) // 4.2 đến 5.8 giây
        // Dao động nhẹ an toàn bên trong ô (-0.25..+0.25 của độ rộng ô) để không sát mép viền
        val jitterRatio = (secureRandom.nextDouble() * 0.5 - 0.25).toFloat()

        val targetRotation = computeTargetRotation(
            currentRotationDegrees = currentRotationDegrees,
            prizeCount = activePrizes.size,
            winnerIndex = winnerIndex,
            extraTurns = extraTurns,
            jitterRatio = jitterRatio
        )

        return SpinTarget(
            prizeIndex = winnerIndex,
            prize = activePrizes[winnerIndex],
            targetRotationDegrees = targetRotation,
            extraTurns = extraTurns,
            durationMillis = durationMillis
        )
    }

    fun computeTargetRotation(
        currentRotationDegrees: Float,
        prizeCount: Int,
        winnerIndex: Int,
        extraTurns: Int,
        jitterRatio: Float = 0f
    ): Float {
        require(prizeCount > 0) { "Số phần thưởng phải lớn hơn 0" }
        val safeIndex = winnerIndex.coerceIn(0, prizeCount - 1)
        val safeJitter = jitterRatio.coerceIn(-0.35f, 0.35f)
        val sweepAngle = 360f / prizeCount.toFloat()

        // Tâm của ô safeIndex sau khi xoay góc rotation là: rotation + (safeIndex + 0.5) * sweepAngle
        // Muốn đặt trùng kim chỉ 12 giờ (270°):
        // desiredMod = (270 - (safeIndex + 0.5 + safeJitter) * sweepAngle) mod 360
        val desiredMod = normalizeAngle(270f - (safeIndex + 0.5f + safeJitter) * sweepAngle)
        val currentMod = normalizeAngle(currentRotationDegrees)
        val delta = normalizeAngle(desiredMod - currentMod)

        return currentRotationDegrees + extraTurns * 360f + delta
    }

    /**
     * Hàm kiểm tra ngược: với góc xoay rotationDegrees và prizeCount ô,
     * kim chỉ tại 12 giờ (270°) đang nằm ở ô số mấy?
     */
    fun getIndexAtTopPointer(rotationDegrees: Float, prizeCount: Int): Int {
        if (prizeCount <= 0) return -1
        if (prizeCount == 1) return 0
        val sweepAngle = 360f / prizeCount.toFloat()
        val pointerAngleInWheel = normalizeAngle(270f - rotationDegrees)
        val index = floor(pointerAngleInWheel / sweepAngle).toInt()
        return index.coerceIn(0, prizeCount - 1)
    }

    fun normalizeAngle(degrees: Float): Float {
        val mod = degrees % 360f
        return if (mod < 0f) mod + 360f else mod
    }
}
