package com.phanvanhai.luckywheel.model

import java.util.UUID

/**
 * Đại diện cho một phần thưởng trên vòng quay may mắn.
 * - quantity == null nghĩa là không giới hạn số lượng (dùng trong chế độ cho phép trúng lặp lại).
 * - remainingQuantity theo dõi số lượng còn lại khi bật chế độ không trúng lặp lại.
 */
data class Prize(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: Int? = null,
    val remainingQuantity: Int? = quantity
) {
    val isUnlimited: Boolean
        get() = quantity == null

    fun isAvailable(allowRepeat: Boolean): Boolean {
        return if (allowRepeat) {
            true
        } else {
            isUnlimited || (remainingQuantity ?: 0) > 0
        }
    }
}

/**
 * Bản ghi lịch sử của mỗi lượt quay thành công.
 */
data class SpinHistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val spinOrder: Int,
    val prizeName: String,
    val timestampMillis: Long,
    val status: String
)

/**
 * Cấu hình người dùng được lưu bằng DataStore Preferences.
 */
data class AppSettings(
    val soundEnabled: Boolean = true,
    val confettiEnabled: Boolean = true,
    val allowRepeat: Boolean = true
)

enum class AppTab {
    WHEEL,
    PRIZES,
    HISTORY,
    SETTINGS
}

object DefaultPrizes {
    fun createSampleList(): List<Prize> = listOf(
        Prize(id = "p1", name = "Giải đặc biệt", quantity = 1, remainingQuantity = 1),
        Prize(id = "p2", name = "Giải nhất", quantity = 2, remainingQuantity = 2),
        Prize(id = "p3", name = "Giải nhì", quantity = 3, remainingQuantity = 3),
        Prize(id = "p4", name = "Giải ba", quantity = 5, remainingQuantity = 5),
        Prize(id = "p5", name = "Voucher đồ uống", quantity = 8, remainingQuantity = 8),
        Prize(id = "p6", name = "Gấu bông", quantity = 4, remainingQuantity = 4),
        Prize(id = "p7", name = "Móc khóa", quantity = 10, remainingQuantity = 10),
        Prize(id = "p8", name = "Chúc bạn may mắn lần sau", quantity = null, remainingQuantity = null)
    )
}
