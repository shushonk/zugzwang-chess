package com.example.chess

import kotlin.math.exp

enum class MoveClassification(val label: String, val symbol: String) {
    BOOK("Book", "B"),
    BRILLIANT("Brilliant", "!!"),
    GREAT("Great", "!"),
    BEST("Best", "★"),
    GOOD("Good", "✓"),
    INACCURACY("Inaccuracy", "?!"),
    MISTAKE("Mistake", "?"),
    BLUNDER("Blunder", "??")
}

data class MoveReviewItem(
    val ply: Int,
    val moveColor: PieceColor,
    val san: String,
    val uci: String,
    val evalBeforeWhiteCp: Int,
    val evalAfterWhiteCp: Int,
    val bestUci: String,
    val bestSan: String,
    val winProbLoss: Double,
    val classification: MoveClassification,
    val explanation: String
)

data class GameReviewResult(
    val items: List<MoveReviewItem>,
    val whiteAccuracy: Double,
    val blackAccuracy: Double,
    val whiteCounts: Map<MoveClassification, Int>,
    val blackCounts: Map<MoveClassification, Int>,
    val evalSeriesWhiteCp: List<Int>
)

object ReviewAnalyzer {
    /**
     * Lichess win-probability curve:
     * winProb(cp) = 50 + 50 * (2 / (1 + exp(-0.00368208 * cp)) - 1)
     */
    fun winProb(cpFromMoverPerspective: Double): Double {
        return 50.0 + 50.0 * (2.0 / (1.0 + exp(-0.00368208 * cpFromMoverPerspective)) - 1.0)
    }

    /**
     * Lichess-style accuracy formula:
     * 103.1668 * exp(-0.04354 * avgWinProbLoss) - 3.1669
     */
    fun accuracyFromAvgWinProbLoss(avgWinProbLoss: Double): Double {
        val loss = avgWinProbLoss.coerceAtLeast(0.0)
        return (103.1668 * exp(-0.04354 * loss) - 3.1669).coerceIn(0.0, 100.0)
    }

    fun classifyMove(
        playedUci: String,
        bestUci: String,
        moverWinProbBefore: Double,
        moverWinProbAfter: Double,
        secondBestWinProbDrop: Double = 6.0,
        isBookMove: Boolean = false,
        isSacrificeKeepingAdvantage: Boolean = false
    ): Pair<MoveClassification, Double> {
        if (isBookMove) return MoveClassification.BOOK to 0.0

        val loss = (moverWinProbBefore - moverWinProbAfter).coerceAtLeast(0.0)

        if (isSacrificeKeepingAdvantage && loss < 2.0 && moverWinProbAfter >= 48.0) {
            return MoveClassification.BRILLIANT to loss
        }

        val isTopMove = playedUci.equals(bestUci, ignoreCase = true)
        if (isTopMove) {
            return if (secondBestWinProbDrop >= 8.0 && moverWinProbBefore in 25.0..85.0) {
                MoveClassification.GREAT to loss
            } else {
                MoveClassification.BEST to loss
            }
        }

        val cls = when {
            loss < 2.0 -> MoveClassification.GOOD
            loss < 5.0 -> MoveClassification.INACCURACY
            loss < 10.0 -> MoveClassification.MISTAKE
            else -> MoveClassification.BLUNDER
        }
        return cls to loss
    }

    fun formatCp(whiteCp: Int): String {
        if (whiteCp >= 29000) return "+M"
        if (whiteCp <= -29000) return "-M"
        val pawns = whiteCp / 100.0
        return if (pawns >= 0) "+%.1f".format(pawns) else "%.1f".format(pawns)
    }

    fun buildExplanation(
        classification: MoveClassification,
        san: String,
        bestSan: String,
        evalBeforeWhiteCp: Int,
        evalAfterWhiteCp: Int,
        winProbLoss: Double
    ): String {
        return when (classification) {
            MoveClassification.BOOK -> "$san is standard opening theory."
            MoveClassification.BRILLIANT -> "$san is a brilliant tactical sacrifice maintaining a strong edge."
            MoveClassification.GREAT -> "$san is the only strong move in a critical position."
            MoveClassification.BEST -> "$san is the top engine choice (${formatCp(evalAfterWhiteCp)})."
            MoveClassification.GOOD -> "$san is solid. Engine slightly preferred $bestSan (${formatCp(evalBeforeWhiteCp)})."
            MoveClassification.INACCURACY,
            MoveClassification.MISTAKE,
            MoveClassification.BLUNDER -> {
                "Better was $bestSan (${formatCp(evalBeforeWhiteCp)}). " +
                    "$san drops ${"%.1f".format(winProbLoss)}% win probability (${formatCp(evalAfterWhiteCp)})."
            }
        }
    }

    fun summarize(items: List<MoveReviewItem>, initialEvalWhiteCp: Int = 20): GameReviewResult {
        val whiteItems = items.filter { it.moveColor == PieceColor.WHITE }
        val blackItems = items.filter { it.moveColor == PieceColor.BLACK }

        val whiteAcc = if (whiteItems.isEmpty()) 100.0 else {
            whiteItems.map { accuracyFromAvgWinProbLoss(it.winProbLoss) }.average()
        }
        val blackAcc = if (blackItems.isEmpty()) 100.0 else {
            blackItems.map { accuracyFromAvgWinProbLoss(it.winProbLoss) }.average()
        }

        val wCounts = MoveClassification.entries.associateWith { cls ->
            whiteItems.count { it.classification == cls }
        }
        val bCounts = MoveClassification.entries.associateWith { cls ->
            blackItems.count { it.classification == cls }
        }
        val series = buildList {
            add(initialEvalWhiteCp)
            items.forEach { add(it.evalAfterWhiteCp) }
        }

        return GameReviewResult(
            items = items,
            whiteAccuracy = whiteAcc,
            blackAccuracy = blackAcc,
            whiteCounts = wCounts,
            blackCounts = bCounts,
            evalSeriesWhiteCp = series
        )
    }
}
