package com.example.chess

data class TimeControlPreset(
    val id: String,
    val label: String,
    val initialSeconds: Int,
    val incrementSeconds: Int
) {
    val isUntimed: Boolean get() = initialSeconds <= 0

    companion object {
        val PRESETS = listOf(
            TimeControlPreset("untimed", "Untimed", 0, 0),
            TimeControlPreset("1+0", "1+0 Bullet", 60, 0),
            TimeControlPreset("3+0", "3+0 Blitz", 180, 0),
            TimeControlPreset("3+2", "3+2 Blitz", 180, 2),
            TimeControlPreset("5+0", "5+0 Blitz", 300, 0),
            TimeControlPreset("10+0", "10+0 Rapid", 600, 0),
            TimeControlPreset("15+10", "15+10 Rapid", 900, 10)
        )
    }
}

/**
 * Timestamp-accurate chess clock using monotonic millisecond deltas.
 */
data class ChessClockState(
    val whiteRemainingMs: Long,
    val blackRemainingMs: Long,
    val incrementMs: Long,
    val isUntimed: Boolean,
    val activeSide: PieceColor? = null,
    val lastTickEpochMs: Long? = null
) {
    fun currentRemaining(color: PieceColor, nowMs: Long): Long {
        val base = if (color == PieceColor.WHITE) whiteRemainingMs else blackRemainingMs
        if (isUntimed || activeSide != color || lastTickEpochMs == null) return base
        val elapsed = (nowMs - lastTickEpochMs).coerceAtLeast(0L)
        return (base - elapsed).coerceAtLeast(0L)
    }

    fun start(side: PieceColor, nowMs: Long): ChessClockState {
        if (isUntimed) return this
        return copy(activeSide = side, lastTickEpochMs = nowMs)
    }

    fun switchTurnAfterMove(movedSide: PieceColor, nowMs: Long): ChessClockState {
        if (isUntimed) return this
        val wAfter = if (movedSide == PieceColor.WHITE) {
            (currentRemaining(PieceColor.WHITE, nowMs) + incrementMs).coerceAtLeast(0L)
        } else whiteRemainingMs
        val bAfter = if (movedSide == PieceColor.BLACK) {
            (currentRemaining(PieceColor.BLACK, nowMs) + incrementMs).coerceAtLeast(0L)
        } else blackRemainingMs
        return copy(
            whiteRemainingMs = wAfter,
            blackRemainingMs = bAfter,
            activeSide = movedSide.opposite(),
            lastTickEpochMs = nowMs
        )
    }

    fun pause(nowMs: Long): ChessClockState {
        if (isUntimed || activeSide == null) return this
        return copy(
            whiteRemainingMs = currentRemaining(PieceColor.WHITE, nowMs),
            blackRemainingMs = currentRemaining(PieceColor.BLACK, nowMs),
            activeSide = null,
            lastTickEpochMs = null
        )
    }

    fun timedOutSide(nowMs: Long): PieceColor? {
        if (isUntimed || activeSide == null) return null
        return if (currentRemaining(activeSide, nowMs) <= 0L) activeSide else null
    }

    companion object {
        fun fromPreset(preset: TimeControlPreset): ChessClockState {
            val initialMs = preset.initialSeconds * 1000L
            return ChessClockState(
                whiteRemainingMs = initialMs,
                blackRemainingMs = initialMs,
                incrementMs = preset.incrementSeconds * 1000L,
                isUntimed = preset.isUntimed
            )
        }

        fun formatMs(ms: Long): String {
            val clamped = ms.coerceAtLeast(0L)
            val totalSeconds = clamped / 1000L
            val mins = totalSeconds / 60L
            val secs = totalSeconds % 60L
            return if (clamped < 10_000L && clamped > 0L) {
                val tenths = (clamped % 1000L) / 100L
                "%d:%02d.%d".format(mins, secs, tenths)
            } else {
                "%02d:%02d".format(mins, secs)
            }
        }
    }
}
