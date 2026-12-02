package com.example.engine

import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.ChessPosition
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Fast built-in alpha-beta + quiescence chess engine with PeSTO tapered piece-square tables,
 * MVV-LVA move ordering, killer moves, transposition table, and MultiPV support.
 */
class ZugzwangSearchEngine {
    companion object {
        private const val INF = 100_000
        private const val MATE_SCORE = 90_000
        private const val MAX_PLY = 64
        private const val TT_SIZE = 1 shl 15 // 32768 entries

        private val MG_VALUE = intArrayOf(82, 337, 365, 477, 1025, 0)
        private val EG_VALUE = intArrayOf(94, 281, 297, 512, 936, 0)
        private val PHASE_WEIGHT = intArrayOf(0, 1, 1, 2, 4, 0)

        // PeSTO tables indexed by White perspective (rank 7 at top row 0..7, mapped via sq.rank)
        private val MG_PAWN = intArrayOf(
            0, 0, 0, 0, 0, 0, 0, 0,
            98, 134, 61, 95, 68, 126, 34, -11,
            -6, 7, 26, 31, 65, 56, 25, -20,
            -14, 13, 6, 21, 23, 12, 17, -23,
            -27, -2, -5, 12, 17, 6, 10, -25,
            -26, -4, -4, -10, 3, 3, 33, -12,
            -35, -1, -20, -23, -15, 24, 38, -22,
            0, 0, 0, 0, 0, 0, 0, 0
        )

        private val EG_PAWN = intArrayOf(
            0, 0, 0, 0, 0, 0, 0, 0,
            178, 173, 158, 134, 147, 132, 165, 187,
            94, 100, 85, 67, 56, 53, 82, 84,
            32, 24, 13, 5, -2, 4, 17, 17,
            13, 9, -3, -7, -7, -8, 3, -1,
            4, 7, -6, 1, 0, -5, -1, -8,
            13, 8, 8, 10, 13, 0, 2, -7,
            0, 0, 0, 0, 0, 0, 0, 0
        )

        private val MG_KNIGHT = intArrayOf(
            -167, -89, -34, -49, 61, -97, -15, -107,
            -73, -41, 72, 36, 23, 62, 7, -17,
            -47, 60, 37, 65, 84, 129, 73, 44,
            -9, 17, 19, 53, 37, 69, 18, 22,
            -13, 4, 16, 13, 28, 19, 21, -8,
            -23, -9, 12, 10, 19, 17, 25, -16,
            -29, -53, -12, -3, -1, 18, -14, -19,
            -105, -21, -58, -33, -17, -28, -19, -23
        )

        private val EG_KNIGHT = intArrayOf(
            -58, -38, -13, -28, -31, -27, -63, -99,
            -25, -8, -25, -2, -9, -25, -24, -52,
            -24, -20, 10, 9, -1, -9, -19, -41,
            -17, 3, 22, 22, 22, 11, 8, -18,
            -18, -6, 16, 25, 16, 17, 4, -18,
            -23, -3, -1, 15, 10, -3, -20, -22,
            -42, -20, -10, -5, -2, -20, -23, -44,
            -29, -51, -23, -15, -22, -18, -50, -64
        )

        private val MG_BISHOP = intArrayOf(
            -29, 4, -82, -37, -25, -42, 7, -8,
            -26, 16, -18, -13, 30, 59, 18, -47,
            -16, 37, 43, 40, 35, 50, 37, -2,
            -4, 5, 19, 50, 37, 37, 7, -2,
            -6, 13, 13, 26, 34, 12, 10, 4,
            0, 15, 15, 15, 14, 27, 18, 10,
            4, 15, 16, 0, 7, 21, 33, 1,
            -33, -3, -14, -21, -13, -12, -39, -21
        )

        private val EG_BISHOP = intArrayOf(
            -14, -21, -11, -8, -7, -9, -17, -24,
            -8, -4, 7, -12, -3, -13, -4, -14,
            2, -8, 0, -1, -2, 6, 0, 4,
            -3, 9, 12, 9, 14, 10, 3, 2,
            -6, 3, 13, 19, 7, 10, -3, -9,
            -12, -3, 8, 10, 13, 3, -7, -15,
            -14, -18, -7, -1, 4, -9, -15, -27,
            -23, -9, -23, -5, -9, -16, -5, -17
        )

        private val MG_ROOK = intArrayOf(
            32, 42, 32, 51, 63, 9, 31, 43,
            27, 32, 58, 62, 80, 67, 26, 44,
            -5, 19, 26, 36, 17, 45, 61, 16,
            -24, -11, 7, 26, 24, 35, -8, -20,
            -36, -26, -12, -1, 9, -7, 6, -23,
            -45, -25, -16, -17, 3, 0, -5, -33,
            -44, -16, -20, -9, -1, 11, -6, -71,
            -19, -13, 1, 17, 16, 7, -37, -26
        )

        private val EG_ROOK = intArrayOf(
            13, 10, 18, 15, 12, 12, 8, 5,
            11, 13, 13, 11, -3, 3, 8, 3,
            7, 7, 7, 5, 4, -3, -5, -3,
            4, 3, 13, 1, 2, 1, -1, 2,
            3, 5, 8, 4, -5, -6, -8, -11,
            -4, 0, -5, -1, -7, -12, -8, -16,
            -6, -6, 0, 2, -9, -9, -11, -3,
            -9, 2, 3, -1, -5, -13, 4, -20
        )

        private val MG_QUEEN = intArrayOf(
            -28, 0, 29, 12, 59, 44, 43, 45,
            -24, -39, -5, 1, -16, 57, 28, 54,
            -13, -17, 7, 8, 29, 56, 47, 57,
            -27, -27, -16, -16, -1, 17, -2, 1,
            -9, -26, -9, -10, -2, -4, 3, -3,
            -14, 2, -11, -2, -5, 2, 14, 5,
            -35, -8, 11, 2, 8, 15, -3, 1,
            -1, -18, -9, 10, -15, -25, -31, -50
        )

        private val EG_QUEEN = intArrayOf(
            -9, 22, 22, 27, 27, 19, 10, 20,
            -17, 20, 32, 41, 58, 25, 30, 0,
            -20, 6, 9, 49, 47, 35, 19, 9,
            3, 22, 24, 45, 57, 40, 57, 36,
            -18, 28, 19, 47, 31, 34, 39, 23,
            -16, -27, 15, 6, 9, 17, 10, 5,
            -22, -23, -30, -16, -16, -23, -36, -32,
            -33, -28, -22, -43, -5, -32, -20, -41
        )

        private val MG_KING = intArrayOf(
            -65, 23, 16, -15, -56, -34, 2, 13,
            29, -1, -20, -7, -8, -4, -38, -29,
            -9, 24, 2, -16, -20, 6, 22, -22,
            -17, -20, -12, -27, -30, -25, -14, -36,
            -49, -1, -27, -39, -46, -44, -33, -51,
            -14, -14, -22, -46, -44, -30, -15, -27,
            1, 7, -8, -64, -43, -16, 9, 8,
            -15, 36, 12, -54, 8, -28, 24, 14
        )

        private val EG_KING = intArrayOf(
            -74, -35, -18, -18, -11, 15, 4, -17,
            -12, 17, 14, 17, 17, 38, 23, 11,
            10, 17, 23, 15, 20, 45, 44, 13,
            -8, 22, 24, 27, 26, 33, 26, 3,
            -18, -4, 21, 24, 27, 23, 9, -11,
            -19, -3, 11, 21, 23, 16, 7, -9,
            -27, -11, 4, 13, 14, 4, -5, -17,
            -53, -33, -21, -11, -28, -14, -24, -43
        )
    }

    private data class TTEntry(
        val key: String,
        val depth: Int,
        val flag: Int, // 0=EXACT, 1=LOWER, 2=UPPER
        val score: Int,
        val bestUci: String?
    )

    private val tt = arrayOfNulls<TTEntry>(TT_SIZE)
    private val killers = Array(MAX_PLY) { arrayOfNulls<String>(2) }
    private var nodesSearched = 0L
    private var deadlineEpochMs = Long.MAX_VALUE
    @Volatile
    private var stopRequested = false

    fun requestStop() {
        stopRequested = true
    }

    fun clearTables() {
        tt.fill(null)
        for (i in killers.indices) {
            killers[i][0] = null
            killers[i][1] = null
        }
    }

    suspend fun searchBestMove(
        position: ChessPosition,
        elo: Int,
        movetimeMs: Long = 1000L,
        maxDepth: Int = 6,
        fogMode: Boolean = false
    ): BestMoveResult? {
        val legal = position.legalMoves(fogMode = fogMode)
        if (legal.isEmpty()) return null
        if (legal.size == 1) {
            val only = legal[0]
            val evalScore = evaluateStaticWhiteCp(position)
            return BestMoveResult(
                move = only,
                eval = EngineEval(
                    cpWhite = evalScore,
                    mateIn = null,
                    bestUci = only.uci,
                    bestSan = position.moveToSan(only, fogMode),
                    pvUci = listOf(only.uci),
                    pvSan = listOf(position.moveToSan(only, fogMode)),
                    depth = 1,
                    nodes = 1L
                )
            )
        }

        // Map Elo 400..3200 to depth and noise
        val effectiveDepth = when {
            elo < 700 -> 1
            elo < 1100 -> 2
            elo < 1600 -> min(3, maxDepth)
            elo < 2100 -> min(4, maxDepth)
            else -> maxDepth
        }
        val effectiveTime = when {
            elo < 800 -> min(movetimeMs, 180L)
            elo < 1400 -> min(movetimeMs, 350L)
            else -> movetimeMs
        }

        val lines = analyseLines(
            position = position,
            multipv = if (elo < 2200) min(4, legal.size) else 1,
            maxDepth = effectiveDepth,
            movetimeMs = effectiveTime,
            fogMode = fogMode
        )

        if (lines.isEmpty()) {
            val fallback = legal.first()
            return BestMoveResult(
                move = fallback,
                eval = EngineEval(0, null, fallback.uci, position.moveToSan(fallback, fogMode), listOf(fallback.uci), listOf(position.moveToSan(fallback, fogMode)), 1, 1)
            )
        }

        // Strength-calibrated selection
        val chosenLine = if (elo >= 2300 || lines.size == 1) {
            lines.first()
        } else {
            pickMoveForElo(lines, position.turn, elo)
        }
        val moveUci = chosenLine.pvUci.firstOrNull() ?: legal.first().uci
        val move = legal.firstOrNull { it.uci == moveUci } ?: legal.first()
        val bestLine = lines.first()

        return BestMoveResult(
            move = move,
            eval = EngineEval(
                cpWhite = chosenLine.cpWhite,
                mateIn = chosenLine.mateIn,
                bestUci = bestLine.pvUci.firstOrNull() ?: move.uci,
                bestSan = bestLine.pvSan.firstOrNull() ?: position.moveToSan(move, fogMode),
                pvUci = chosenLine.pvUci,
                pvSan = chosenLine.pvSan,
                depth = chosenLine.depth,
                nodes = nodesSearched
            )
        )
    }

    private fun pickMoveForElo(lines: List<EngineLine>, side: PieceColor, elo: Int): EngineLine {
        val temperature = when {
            elo < 600 -> 220.0
            elo < 900 -> 140.0
            elo < 1300 -> 80.0
            elo < 1700 -> 40.0
            else -> 16.0
        }
        val bestSideScore = cpForSide(lines.first().cpWhite, side)
        val weights = lines.map { line ->
            val diff = (bestSideScore - cpForSide(line.cpWhite, side)).coerceAtLeast(0)
            exp(-diff / temperature)
        }
        val sum = weights.sum()
        if (sum <= 0.0) return lines.first()
        var r = Random.nextDouble() * sum
        for (i in lines.indices) {
            r -= weights[i]
            if (r <= 0.0) return lines[i]
        }
        return lines.first()
    }

    suspend fun analyseLines(
        position: ChessPosition,
        multipv: Int = 3,
        maxDepth: Int = 6,
        movetimeMs: Long = 1800L,
        fogMode: Boolean = false,
        onDepthComplete: ((List<EngineLine>) -> Unit)? = null
    ): List<EngineLine> {
        stopRequested = false
        nodesSearched = 0L
        deadlineEpochMs = System.currentTimeMillis() + movetimeMs

        val legal = position.legalMoves(fogMode = fogMode)
        if (legal.isEmpty()) return emptyList()
        val kPv = multipv.coerceIn(1, legal.size)

        var latestLines: List<EngineLine> = emptyList()

        for (depth in 1..maxDepth.coerceAtLeast(1)) {
            currentCoroutineContext().ensureActive()
            if (stopRequested || System.currentTimeMillis() >= deadlineEpochMs) break

            val scoredMoves = ArrayList<Pair<ChessMove, Int>>(legal.size)
            val orderedRoot = orderMoves(position, legal, ply = 0, ttBestUci = null)

            for (move in orderedRoot) {
                if (stopRequested || (depth > 1 && System.currentTimeMillis() >= deadlineEpochMs)) break
                val next = position.makeMove(move, fogMode = fogMode)
                val score = -negamax(next, depth - 1, -INF, INF, ply = 1, fogMode = fogMode)
                scoredMoves.add(move to score)
            }

            if (scoredMoves.isEmpty()) break
            val sorted = scoredMoves.sortedByDescending { it.second }
            val completedLines = sorted.take(kPv).mapIndexed { idx, (move, sideScore) ->
                val whiteCp = if (position.turn == PieceColor.WHITE) sideScore else -sideScore
                val mateIn = detectMatePlies(sideScore, position.turn)
                val pvUci = extractPv(position, move, depth, fogMode)
                val pvSan = uciListToSan(position, pvUci, fogMode)
                EngineLine(
                    multipvIndex = idx + 1,
                    depth = depth,
                    cpWhite = whiteCp,
                    mateIn = mateIn,
                    pvUci = pvUci,
                    pvSan = pvSan
                )
            }
            latestLines = completedLines
            onDepthComplete?.invoke(completedLines)

            if (sorted.first().second >= MATE_SCORE - 100) break
        }

        return latestLines
    }

    private fun detectMatePlies(sideScore: Int, sideToMove: PieceColor): Int? {
        if (abs(sideScore) < MATE_SCORE - 500) return null
        val pliesToMate = (MATE_SCORE - abs(sideScore)).coerceAtLeast(1)
        val movesToMate = (pliesToMate + 1) / 2
        val sideWinning = sideScore > 0
        return if ((sideWinning && sideToMove == PieceColor.WHITE) || (!sideWinning && sideToMove == PieceColor.BLACK)) {
            movesToMate
        } else {
            -movesToMate
        }
    }

    private suspend fun negamax(
        pos: ChessPosition,
        depth: Int,
        alphaInit: Int,
        beta: Int,
        ply: Int,
        fogMode: Boolean
    ): Int {
        if ((nodesSearched and 255L) == 0L) {
            currentCoroutineContext().ensureActive()
            if (stopRequested || System.currentTimeMillis() >= deadlineEpochMs) {
                return evaluateStaticSideCp(pos)
            }
        }
        nodesSearched++

        if (ply >= MAX_PLY - 1) return evaluateStaticSideCp(pos)

        // Draw detection
        if (!fogMode && ply > 0) {
            if (pos.halfmoveClock >= 100 || (pos.repetitionCounts[pos.repetitionKey()] ?: 0) >= 2 || pos.isInsufficientMaterial()) {
                return 0
            }
        }

        if (fogMode) {
            if (pos.findKing(pos.turn) == null) return -MATE_SCORE + ply
            if (pos.findKing(pos.turn.opposite()) == null) return MATE_SCORE - ply
        }

        val key = pos.repetitionKey()
        val ttIdx = (key.hashCode() and 0x7FFFFFFF) % TT_SIZE
        val ttEntry = tt[ttIdx]
        var alpha = alphaInit
        var betaVar = beta
        if (ttEntry != null && ttEntry.key == key && ttEntry.depth >= depth) {
            when (ttEntry.flag) {
                0 -> return ttEntry.score
                1 -> alpha = max(alpha, ttEntry.score)
                2 -> betaVar = min(betaVar, ttEntry.score)
            }
            if (alpha >= betaVar) return ttEntry.score
        }

        if (depth <= 0) {
            return quiescence(pos, alpha, betaVar, ply, fogMode)
        }

        val legal = pos.legalMoves(fogMode = fogMode)
        if (legal.isEmpty()) {
            return if (!fogMode && pos.isInCheck(pos.turn)) -MATE_SCORE + ply else 0
        }

        val ordered = orderMoves(pos, legal, ply, ttEntry?.bestUci)
        var bestScore = -INF
        var bestMoveUci: String? = null
        val origAlpha = alpha

        for ((idx, move) in ordered.withIndex()) {
            val next = pos.makeMove(move, fogMode = fogMode)
            var score: Int
            // Late move reduction for quiet non-tactical moves
            if (idx >= 4 && depth >= 3 && move.capturedPiece == null && move.promotion == null && (fogMode || !next.isInCheck(next.turn))) {
                score = -negamax(next, depth - 2, -alpha - 1, -alpha, ply + 1, fogMode)
                if (score > alpha) {
                    score = -negamax(next, depth - 1, -betaVar, -alpha, ply + 1, fogMode)
                }
            } else {
                score = -negamax(next, depth - 1, -betaVar, -alpha, ply + 1, fogMode)
            }

            if (score > bestScore) {
                bestScore = score
                bestMoveUci = move.uci
            }
            if (score > alpha) {
                alpha = score
            }
            if (alpha >= betaVar) {
                if (move.capturedPiece == null && ply < MAX_PLY) {
                    killers[ply][1] = killers[ply][0]
                    killers[ply][0] = move.uci
                }
                break
            }
        }

        val flag = when {
            bestScore <= origAlpha -> 2
            bestScore >= betaVar -> 1
            else -> 0
        }
        tt[ttIdx] = TTEntry(key, depth, flag, bestScore, bestMoveUci)
        return bestScore
    }

    private suspend fun quiescence(
        pos: ChessPosition,
        alphaInit: Int,
        beta: Int,
        ply: Int,
        fogMode: Boolean
    ): Int {
        if ((nodesSearched and 255L) == 0L) {
            currentCoroutineContext().ensureActive()
            if (stopRequested || System.currentTimeMillis() >= deadlineEpochMs) {
                return evaluateStaticSideCp(pos)
            }
        }
        nodesSearched++
        if (ply >= MAX_PLY - 1) return evaluateStaticSideCp(pos)

        var alpha = alphaInit
        val standPat = evaluateStaticSideCp(pos)
        if (standPat >= beta) return beta
        if (standPat > alpha) alpha = standPat

        val tacticalMoves = pos.legalMoves(fogMode = fogMode).filter {
            it.capturedPiece != null || it.promotion != null
        }
        val ordered = orderMoves(pos, tacticalMoves, ply, null)
        for (move in ordered) {
            val next = pos.makeMove(move, fogMode = fogMode)
            val score = -quiescence(next, -beta, -alpha, ply + 1, fogMode)
            if (score >= beta) return beta
            if (score > alpha) alpha = score
        }
        return alpha
    }

    private fun orderMoves(
        pos: ChessPosition,
        moves: List<ChessMove>,
        ply: Int,
        ttBestUci: String?
    ): List<ChessMove> {
        val k0 = if (ply < MAX_PLY) killers[ply][0] else null
        val k1 = if (ply < MAX_PLY) killers[ply][1] else null
        return moves.sortedByDescending { move ->
            var score = 0
            if (move.uci == ttBestUci) score += 10_000_000
            val cap = move.capturedPiece
            if (cap != null) {
                val attacker = pos.pieceAt(move.from)?.type ?: PieceType.PAWN
                score += 1_000_000 + cap.type.valueCp * 10 - attacker.valueCp
            }
            if (move.promotion != null) {
                score += 900_000 + move.promotion.valueCp
            }
            if (move.uci == k0) score += 80_000
            else if (move.uci == k1) score += 60_000
            score
        }
    }

    private fun extractPv(pos: ChessPosition, firstMove: ChessMove, maxLen: Int, fogMode: Boolean): List<String> {
        val pv = mutableListOf(firstMove.uci)
        var cur = pos.makeMove(firstMove, fogMode = fogMode)
        val seen = HashSet<String>()
        seen.add(cur.repetitionKey())

        for (step in 1 until min(maxLen, 8)) {
            val key = cur.repetitionKey()
            val ttIdx = (key.hashCode() and 0x7FFFFFFF) % TT_SIZE
            val bestUci = tt[ttIdx]?.takeIf { it.key == key }?.bestUci ?: break
            val played = cur.makeUciMove(bestUci, fogMode = fogMode) ?: break
            cur = played.first
            pv.add(played.second.uci)
            if (!seen.add(cur.repetitionKey())) break
        }
        return pv
    }

    private fun uciListToSan(startPos: ChessPosition, pvUci: List<String>, fogMode: Boolean): List<String> {
        val out = mutableListOf<String>()
        var cur = startPos
        for (uci in pvUci) {
            val legal = cur.legalMoves(fogMode = fogMode)
            val m = legal.firstOrNull { it.uci == uci } ?: break
            out.add(cur.moveToSan(m, fogMode = fogMode))
            cur = cur.makeMove(m, fogMode = fogMode)
        }
        return out
    }

    fun evaluateStaticSideCp(pos: ChessPosition): Int {
        val whiteCp = evaluateStaticWhiteCp(pos)
        return if (pos.turn == PieceColor.WHITE) whiteCp else -whiteCp
    }

    fun evaluateStaticWhiteCp(pos: ChessPosition): Int {
        var mgScore = 0
        var egScore = 0
        var phase = 0
        var whiteBishops = 0
        var blackBishops = 0

        for (i in 0 until 64) {
            val piece = pos.board[i] ?: continue
            val sq = Square(i)
            val isWhite = piece.color == PieceColor.WHITE
            val tableIdx = if (isWhite) {
                (7 - sq.rank) * 8 + sq.file
            } else {
                sq.rank * 8 + sq.file
            }
            val sign = if (isWhite) 1 else -1
            val typeIdx = piece.type.ordinal
            phase += PHASE_WEIGHT[typeIdx]

            val mgPst: Int
            val egPst: Int
            when (piece.type) {
                PieceType.PAWN -> {
                    mgPst = MG_PAWN[tableIdx]; egPst = EG_PAWN[tableIdx]
                }
                PieceType.KNIGHT -> {
                    mgPst = MG_KNIGHT[tableIdx]; egPst = EG_KNIGHT[tableIdx]
                }
                PieceType.BISHOP -> {
                    mgPst = MG_BISHOP[tableIdx]; egPst = EG_BISHOP[tableIdx]
                    if (isWhite) whiteBishops++ else blackBishops++
                }
                PieceType.ROOK -> {
                    mgPst = MG_ROOK[tableIdx]; egPst = EG_ROOK[tableIdx]
                }
                PieceType.QUEEN -> {
                    mgPst = MG_QUEEN[tableIdx]; egPst = EG_QUEEN[tableIdx]
                }
                PieceType.KING -> {
                    mgPst = MG_KING[tableIdx]; egPst = EG_KING[tableIdx]
                }
            }
            mgScore += sign * (MG_VALUE[typeIdx] + mgPst)
            egScore += sign * (EG_VALUE[typeIdx] + egPst)
        }

        // Bishop pair bonus
        if (whiteBishops >= 2) { mgScore += 30; egScore += 45 }
        if (blackBishops >= 2) { mgScore -= 30; egScore -= 45 }

        // Tempo bonus
        if (pos.turn == PieceColor.WHITE) mgScore += 12 else mgScore -= 12

        val clampedPhase = phase.coerceIn(0, 24)
        return (mgScore * clampedPhase + egScore * (24 - clampedPhase)) / 24
    }
}
