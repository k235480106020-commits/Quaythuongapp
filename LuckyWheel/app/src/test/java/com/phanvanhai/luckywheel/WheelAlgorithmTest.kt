package com.phanvanhai.luckywheel

import com.phanvanhai.luckywheel.data.WheelAlgorithm
import com.phanvanhai.luckywheel.model.DefaultPrizes
import com.phanvanhai.luckywheel.model.Prize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WheelAlgorithmTest {

    @Test
    fun targetRotationLandsInsideWinnerSliceForAllCounts() {
        listOf(1, 2, 3, 5, 8, 12).forEach { count ->
            for (winner in 0 until count) {
                listOf(0f, 37.5f, 192.3f, 725f).forEach { startRotation ->
                    val target = WheelAlgorithm.computeTargetRotation(
                        currentRotationDegrees = startRotation,
                        prizeCount = count,
                        winnerIndex = winner,
                        extraTurns = 6,
                        jitterRatio = 0.2f
                    )
                    assertTrue(
                        "Góc đích phải quay tiến >= 5 vòng",
                        target >= startRotation + 5f * 360f
                    )
                    val landedIndex = WheelAlgorithm.getIndexAtTopPointer(target, count)
                    assertEquals(
                        "Kim chỉ phải dừng đúng ô $winner với N=$count (start=$startRotation)",
                        winner,
                        landedIndex
                    )
                }
            }
        }
    }

    @Test
    fun weightedSelectionRespectsRemainingQuantities() {
        val prizes = listOf(
            Prize(id = "a", name = "A", quantity = 1, remainingQuantity = 1),
            Prize(id = "b", name = "B", quantity = 3, remainingQuantity = 3),
            Prize(id = "c", name = "C", quantity = 6, remainingQuantity = 6)
        )
        // Tổng trọng số = 10 -> [0..0.1) => A, [0.1..0.4) => B, [0.4..1.0) => C
        assertEquals(0, WheelAlgorithm.pickWinnerIndex(prizes, allowRepeat = false, randomUnit = 0.05))
        assertEquals(1, WheelAlgorithm.pickWinnerIndex(prizes, allowRepeat = false, randomUnit = 0.25))
        assertEquals(2, WheelAlgorithm.pickWinnerIndex(prizes, allowRepeat = false, randomUnit = 0.75))
    }

    @Test
    fun exhaustedPrizesAreExcludedWhenRepeatDisabled() {
        val prizes = listOf(
            Prize(id = "1", name = "Hết quà", quantity = 2, remainingQuantity = 0),
            Prize(id = "2", name = "Còn quà", quantity = 2, remainingQuantity = 1),
            Prize(id = "3", name = "Không giới hạn", quantity = null, remainingQuantity = null)
        )
        val activeNoRepeat = WheelAlgorithm.getActivePrizes(prizes, allowRepeat = false)
        assertEquals(listOf("2", "3"), activeNoRepeat.map { it.id })

        val activeAllowRepeat = WheelAlgorithm.getActivePrizes(prizes, allowRepeat = true)
        assertEquals(3, activeAllowRepeat.size)
    }

    @Test
    fun defaultSampleListContainsEightPrizes() {
        val samples = DefaultPrizes.createSampleList()
        assertEquals(8, samples.size)
    }
}
