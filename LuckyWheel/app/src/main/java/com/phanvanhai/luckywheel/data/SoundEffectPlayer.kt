package com.phanvanhai.luckywheel.data

import android.media.AudioManager
import android.media.ToneGenerator

/**
 * Bộ phát âm thanh nhẹ 100% offline bằng ToneGenerator.
 * Bọc try/catch an toàn để không gây lỗi trên máy ảo hoặc thiết bị không có phần cứng âm thanh.
 */
class SoundEffectPlayer {

    private var toneGenerator: ToneGenerator? = null

    init {
        runCatching {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        }
    }

    fun playTick() {
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 28)
        }
    }

    fun playWin() {
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 260)
        }
    }

    fun release() {
        runCatching {
            toneGenerator?.release()
        }
        toneGenerator = null
    }
}
