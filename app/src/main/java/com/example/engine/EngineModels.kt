package com.example.engine

import com.example.chess.ChessMove
import com.example.chess.PieceColor

data class EngineLine(
    val multipvIndex: Int,
    val depth: Int,
    val cpWhite: Int,
    val mateIn: Int?, // Positive = White mates, Negative = Black mates
    val pvUci: List<String>,
    val pvSan: List<String>
)

data class EngineEval(
    val cpWhite: Int,
    val mateIn: Int?,
    val bestUci: String,
    val bestSan: String,
    val pvUci: List<String>,
    val pvSan: List<String>,
    val depth: Int,
    val nodes: Long
)

data class BestMoveResult(
    val move: ChessMove,
    val eval: EngineEval
)

sealed interface EngineStatus {
    data object Initializing : EngineStatus
    data object StockfishReady : EngineStatus
    data class LightweightFallback(val reason: String) : EngineStatus
}

fun formatScore(cpWhite: Int, mateIn: Int?): String {
    if (mateIn != null) {
        return if (mateIn > 0) "+M$mateIn" else "-M${kotlin.math.abs(mateIn)}"
    }
    val pawns = cpWhite / 100.0
    return if (pawns >= 0) "+%.1f".format(pawns) else "%.1f".format(pawns)
}

fun cpForSide(cpWhite: Int, side: PieceColor): Int =
    if (side == PieceColor.WHITE) cpWhite else -cpWhite
