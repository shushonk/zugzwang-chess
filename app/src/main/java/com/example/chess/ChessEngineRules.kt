package com.example.chess

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class ChessPosition(
    val board: Array<ChessPiece?>,
    val turn: PieceColor,
    val whiteCastleKingside: Boolean,
    val whiteCastleQueenside: Boolean,
    val blackCastleKingside: Boolean,
    val blackCastleQueenside: Boolean,
    val enPassantSquare: Square?,
    val halfmoveClock: Int,
    val fullmoveNumber: Int,
    val chess960: Boolean = false,
    val whiteKingStartFile: Int = 4,
    val whiteKingsideRookFile: Int = 7,
    val whiteQueensideRookFile: Int = 0,
    val blackKingStartFile: Int = 4,
    val blackKingsideRookFile: Int = 7,
    val blackQueensideRookFile: Int = 0,
    val repetitionCounts: Map<String, Int> = emptyMap()
) {
    fun pieceAt(square: Square): ChessPiece? = board[square.index]
    fun pieceAt(file: Int, rank: Int): ChessPiece? =
        if (file in 0..7 && rank in 0..7) board[(rank shl 3) or file] else null

    fun findKing(color: PieceColor): Square? {
        for (i in 0 until 64) {
            val p = board[i]
            if (p != null && p.color == color && p.type == PieceType.KING) {
                return Square(i)
            }
        }
        return null
    }

    fun isSquareAttackedBy(sq: Square, attacker: PieceColor): Boolean {
        val f = sq.file
        val r = sq.rank

        // Pawns
        val pawnRank = if (attacker == PieceColor.WHITE) r - 1 else r + 1
        if (pawnRank in 0..7) {
            if (f - 1 >= 0 && pieceAt(f - 1, pawnRank) == ChessPiece(attacker, PieceType.PAWN)) return true
            if (f + 1 <= 7 && pieceAt(f + 1, pawnRank) == ChessPiece(attacker, PieceType.PAWN)) return true
        }

        // Knights
        for (d in KNIGHT_DELTAS) {
            val nf = f + d[0]
            val nr = r + d[1]
            if (nf in 0..7 && nr in 0..7 && pieceAt(nf, nr) == ChessPiece(attacker, PieceType.KNIGHT)) return true
        }

        // King
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val kf = f + df
                val kr = r + dr
                if (kf in 0..7 && kr in 0..7 && pieceAt(kf, kr) == ChessPiece(attacker, PieceType.KING)) return true
            }
        }

        // Orthogonal rays (Rook / Queen)
        for (d in ORTHO_DIRS) {
            var cf = f + d[0]
            var cr = r + d[1]
            while (cf in 0..7 && cr in 0..7) {
                val p = pieceAt(cf, cr)
                if (p != null) {
                    if (p.color == attacker && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    break
                }
                cf += d[0]
                cr += d[1]
            }
        }

        // Diagonal rays (Bishop / Queen)
        for (d in DIAG_DIRS) {
            var cf = f + d[0]
            var cr = r + d[1]
            while (cf in 0..7 && cr in 0..7) {
                val p = pieceAt(cf, cr)
                if (p != null) {
                    if (p.color == attacker && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                    break
                }
                cf += d[0]
                cr += d[1]
            }
        }

        return false
    }

    fun isInCheck(color: PieceColor = turn): Boolean {
        val kingSq = findKing(color) ?: return false
        return isSquareAttackedBy(kingSq, color.opposite())
    }

    fun pseudoLegalMoves(forColor: PieceColor = turn): List<ChessMove> {
        val moves = ArrayList<ChessMove>(48)
        for (i in 0 until 64) {
            val piece = board[i] ?: continue
            if (piece.color != forColor) continue
            val sq = Square(i)
            when (piece.type) {
                PieceType.PAWN -> addPawnMoves(sq, forColor, moves)
                PieceType.KNIGHT -> addStepMoves(sq, forColor, KNIGHT_DELTAS, moves)
                PieceType.BISHOP -> addSlideMoves(sq, forColor, DIAG_DIRS, moves)
                PieceType.ROOK -> addSlideMoves(sq, forColor, ORTHO_DIRS, moves)
                PieceType.QUEEN -> {
                    addSlideMoves(sq, forColor, ORTHO_DIRS, moves)
                    addSlideMoves(sq, forColor, DIAG_DIRS, moves)
                }
                PieceType.KING -> addKingMoves(sq, forColor, moves)
            }
        }
        return moves
    }

    fun legalMoves(fogMode: Boolean = false): List<ChessMove> {
        val pseudo = pseudoLegalMoves(turn)
        if (fogMode) return pseudo
        val legal = ArrayList<ChessMove>(pseudo.size)
        for (move in pseudo) {
            val next = applyMoveInternal(move, trackRepetition = false)
            if (!next.isInCheck(turn)) {
                legal.add(move)
            }
        }
        return legal
    }

    private fun addPawnMoves(from: Square, color: PieceColor, out: MutableList<ChessMove>) {
        val dir = if (color == PieceColor.WHITE) 1 else -1
        val startRank = if (color == PieceColor.WHITE) 1 else 6
        val promoRank = if (color == PieceColor.WHITE) 7 else 0
        val f = from.file
        val r = from.rank
        val nr = r + dir
        if (nr !in 0..7) return

        // Single push
        if (pieceAt(f, nr) == null) {
            val to = Square.of(f, nr)
            if (nr == promoRank) {
                for (pt in PROMOTION_TYPES) {
                    out.add(ChessMove(from, to, promotion = pt))
                }
            } else {
                out.add(ChessMove(from, to))
                // Double push
                if (r == startRank) {
                    val dr2 = r + 2 * dir
                    if (pieceAt(f, dr2) == null) {
                        out.add(ChessMove(from, Square.of(f, dr2)))
                    }
                }
            }
        }

        // Captures & en passant
        for (df in intArrayOf(-1, 1)) {
            val nf = f + df
            if (nf !in 0..7) continue
            val targetSq = Square.of(nf, nr)
            val targetPiece = pieceAt(nf, nr)
            if (targetPiece != null && targetPiece.color != color) {
                if (nr == promoRank) {
                    for (pt in PROMOTION_TYPES) {
                        out.add(ChessMove(from, targetSq, promotion = pt, capturedPiece = targetPiece))
                    }
                } else {
                    out.add(ChessMove(from, targetSq, capturedPiece = targetPiece))
                }
            } else if (enPassantSquare != null && enPassantSquare == targetSq) {
                val epCaptured = pieceAt(nf, r)
                if (epCaptured != null && epCaptured.color != color && epCaptured.type == PieceType.PAWN) {
                    out.add(ChessMove(from, targetSq, isEnPassant = true, capturedPiece = epCaptured))
                }
            }
        }
    }

    private fun addStepMoves(
        from: Square,
        color: PieceColor,
        deltas: Array<IntArray>,
        out: MutableList<ChessMove>
    ) {
        val f = from.file
        val r = from.rank
        for (d in deltas) {
            val nf = f + d[0]
            val nr = r + d[1]
            if (nf !in 0..7 || nr !in 0..7) continue
            val target = pieceAt(nf, nr)
            if (target == null || target.color != color) {
                out.add(ChessMove(from, Square.of(nf, nr), capturedPiece = target))
            }
        }
    }

    private fun addSlideMoves(
        from: Square,
        color: PieceColor,
        dirs: Array<IntArray>,
        out: MutableList<ChessMove>
    ) {
        val f = from.file
        val r = from.rank
        for (d in dirs) {
            var nf = f + d[0]
            var nr = r + d[1]
            while (nf in 0..7 && nr in 0..7) {
                val target = pieceAt(nf, nr)
                if (target == null) {
                    out.add(ChessMove(from, Square.of(nf, nr)))
                } else {
                    if (target.color != color) {
                        out.add(ChessMove(from, Square.of(nf, nr), capturedPiece = target))
                    }
                    break
                }
                nf += d[0]
                nr += d[1]
            }
        }
    }

    private fun addKingMoves(from: Square, color: PieceColor, out: MutableList<ChessMove>) {
        val f = from.file
        val r = from.rank
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val nf = f + df
                val nr = r + dr
                if (nf !in 0..7 || nr !in 0..7) continue
                val target = pieceAt(nf, nr)
                if (target == null || target.color != color) {
                    out.add(ChessMove(from, Square.of(nf, nr), capturedPiece = target))
                }
            }
        }

        // Castling (Standard & Chess960)
        val homeRank = if (color == PieceColor.WHITE) 0 else 7
        if (r != homeRank) return
        val kingStartFile = if (color == PieceColor.WHITE) whiteKingStartFile else blackKingStartFile
        if (f != kingStartFile) return

        val canK = if (color == PieceColor.WHITE) whiteCastleKingside else blackCastleKingside
        val canQ = if (color == PieceColor.WHITE) whiteCastleQueenside else blackCastleQueenside
        val kRookFile = if (color == PieceColor.WHITE) whiteKingsideRookFile else blackKingsideRookFile
        val qRookFile = if (color == PieceColor.WHITE) whiteQueensideRookFile else blackQueensideRookFile

        if (canK) {
            tryAddCastle(from, homeRank, kRookFile, kingDestFile = 6, rookDestFile = 5, color = color, out = out)
        }
        if (canQ) {
            tryAddCastle(from, homeRank, qRookFile, kingDestFile = 2, rookDestFile = 3, color = color, out = out)
        }
    }

    private fun tryAddCastle(
        kingFrom: Square,
        rank: Int,
        rookStartFile: Int,
        kingDestFile: Int,
        rookDestFile: Int,
        color: PieceColor,
        out: MutableList<ChessMove>
    ) {
        val rookSq = Square.of(rookStartFile, rank)
        val rookPiece = pieceAt(rookSq)
        if (rookPiece != ChessPiece(color, PieceType.ROOK)) return

        val minF = minOf(kingFrom.file, rookStartFile, kingDestFile, rookDestFile)
        val maxF = maxOf(kingFrom.file, rookStartFile, kingDestFile, rookDestFile)
        for (cf in minF..maxF) {
            if (cf == kingFrom.file || cf == rookStartFile) continue
            if (pieceAt(cf, rank) != null) return
        }

        // King cannot castle out of, through, or into check
        val enemy = color.opposite()
        val kMin = min(kingFrom.file, kingDestFile)
        val kMax = max(kingFrom.file, kingDestFile)
        for (cf in kMin..kMax) {
            if (isSquareAttackedBy(Square.of(cf, rank), enemy)) return
        }

        out.add(
            ChessMove(
                from = kingFrom,
                to = Square.of(kingDestFile, rank),
                isCastle = true,
                castleRookFrom = rookSq,
                castleRookTo = Square.of(rookDestFile, rank)
            )
        )
    }

    fun makeMove(move: ChessMove, fogMode: Boolean = false): ChessPosition {
        return applyMoveInternal(move, trackRepetition = !fogMode)
    }

    private fun applyMoveInternal(move: ChessMove, trackRepetition: Boolean): ChessPosition {
        val nextBoard = board.copyOf()
        val movingPiece = requireNotNull(board[move.from.index]) {
            "No piece at ${move.from.algebraic}"
        }

        nextBoard[move.from.index] = null

        if (move.isCastle && move.castleRookFrom != null && move.castleRookTo != null) {
            val rook = nextBoard[move.castleRookFrom.index]
            nextBoard[move.castleRookFrom.index] = null
            nextBoard[move.to.index] = movingPiece
            nextBoard[move.castleRookTo.index] = rook
        } else {
            if (move.isEnPassant) {
                val capturedPawnSq = Square.of(move.to.file, move.from.rank)
                nextBoard[capturedPawnSq.index] = null
            }
            nextBoard[move.to.index] = if (move.promotion != null) {
                ChessPiece(movingPiece.color, move.promotion)
            } else {
                movingPiece
            }
        }

        // Update castling rights
        var wK = whiteCastleKingside
        var wQ = whiteCastleQueenside
        var bK = blackCastleKingside
        var bQ = blackCastleQueenside

        if (movingPiece.type == PieceType.KING) {
            if (movingPiece.color == PieceColor.WHITE) {
                wK = false; wQ = false
            } else {
                bK = false; bQ = false
            }
        }
        if (movingPiece.type == PieceType.ROOK) {
            if (movingPiece.color == PieceColor.WHITE) {
                if (move.from == Square.of(whiteKingsideRookFile, 0)) wK = false
                if (move.from == Square.of(whiteQueensideRookFile, 0)) wQ = false
            } else {
                if (move.from == Square.of(blackKingsideRookFile, 7)) bK = false
                if (move.from == Square.of(blackQueensideRookFile, 7)) bQ = false
            }
        }
        // Rook captured on its starting square
        if (move.to == Square.of(whiteKingsideRookFile, 0)) wK = false
        if (move.to == Square.of(whiteQueensideRookFile, 0)) wQ = false
        if (move.to == Square.of(blackKingsideRookFile, 7)) bK = false
        if (move.to == Square.of(blackQueensideRookFile, 7)) bQ = false

        // En passant target square
        val nextEp = if (movingPiece.type == PieceType.PAWN && abs(move.to.rank - move.from.rank) == 2) {
            Square.of(move.from.file, (move.from.rank + move.to.rank) / 2)
        } else {
            null
        }

        val isCapture = move.capturedPiece != null || move.isEnPassant
        val nextHalfmove = if (movingPiece.type == PieceType.PAWN || isCapture) 0 else halfmoveClock + 1
        val nextFullmove = if (turn == PieceColor.BLACK) fullmoveNumber + 1 else fullmoveNumber

        val tempPos = ChessPosition(
            board = nextBoard,
            turn = turn.opposite(),
            whiteCastleKingside = wK,
            whiteCastleQueenside = wQ,
            blackCastleKingside = bK,
            blackCastleQueenside = bQ,
            enPassantSquare = nextEp,
            halfmoveClock = nextHalfmove,
            fullmoveNumber = nextFullmove,
            chess960 = chess960,
            whiteKingStartFile = whiteKingStartFile,
            whiteKingsideRookFile = whiteKingsideRookFile,
            whiteQueensideRookFile = whiteQueensideRookFile,
            blackKingStartFile = blackKingStartFile,
            blackKingsideRookFile = blackKingsideRookFile,
            blackQueensideRookFile = blackQueensideRookFile,
            repetitionCounts = repetitionCounts
        )

        if (!trackRepetition) return tempPos
        val key = tempPos.repetitionKey()
        val updatedReps = repetitionCounts.toMutableMap()
        updatedReps[key] = (updatedReps[key] ?: 0) + 1
        return tempPos.copy(repetitionCounts = updatedReps)
    }

    fun makeUciMove(uci: String, fogMode: Boolean = false): Pair<ChessPosition, ChessMove>? {
        val clean = uci.trim().lowercase()
        if (clean.length < 4) return null
        val from = Square.fromAlgebraic(clean.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(clean.substring(2, 4)) ?: return null
        val promo = if (clean.length >= 5) PieceType.fromChar(clean[4]) else null
        val legal = legalMoves(fogMode = fogMode)
        val match = legal.firstOrNull { m ->
            (m.from == from && m.to == to && m.promotion == promo) ||
                (m.isCastle && m.from == from && m.castleRookFrom == to)
        } ?: return null
        return makeMove(match, fogMode = fogMode) to match
    }

    fun moveToSan(move: ChessMove, fogMode: Boolean = false): String {
        if (move.isCastle) {
            val base = if (move.to.file == 6) "O-O" else "O-O-O"
            val next = makeMove(move, fogMode)
            return base + checkSuffix(next, fogMode)
        }
        val piece = pieceAt(move.from) ?: return move.uci
        val isCapture = move.capturedPiece != null || move.isEnPassant
        val sb = StringBuilder()

        if (piece.type == PieceType.PAWN) {
            if (isCapture) {
                sb.append(('a' + move.from.file))
                sb.append('x')
            }
            sb.append(move.to.algebraic)
            if (move.promotion != null) {
                sb.append('=')
                sb.append(move.promotion.sanLetter)
            }
        } else {
            sb.append(piece.type.sanLetter)
            val others = legalMoves(fogMode).filter { other ->
                other.from != move.from &&
                    other.to == move.to &&
                    pieceAt(other.from) == piece
            }
            if (others.isNotEmpty()) {
                val sameFile = others.any { it.from.file == move.from.file }
                val sameRank = others.any { it.from.rank == move.from.rank }
                if (!sameFile) {
                    sb.append(('a' + move.from.file))
                } else if (!sameRank) {
                    sb.append((move.from.rank + 1))
                } else {
                    sb.append(move.from.algebraic)
                }
            }
            if (isCapture) sb.append('x')
            sb.append(move.to.algebraic)
        }

        val next = makeMove(move, fogMode)
        sb.append(checkSuffix(next, fogMode))
        return sb.toString()
    }

    private fun checkSuffix(next: ChessPosition, fogMode: Boolean): String {
        if (fogMode) return ""
        if (!next.isInCheck(next.turn)) return ""
        return if (next.legalMoves(fogMode = false).isEmpty()) "#" else "+"
    }

    fun makeSanMove(san: String): Pair<ChessPosition, ChessMove>? {
        val normalized = san.trim().replace("+", "").replace("#", "").replace("!", "").replace("?", "")
        val legal = legalMoves(fogMode = false)
        for (move in legal) {
            val candidate = moveToSan(move).replace("+", "").replace("#", "")
            if (candidate == normalized) {
                return makeMove(move) to move
            }
            // Also tolerate 0-0 / 0-0-0
            if ((normalized == "0-0" && candidate == "O-O") || (normalized == "0-0-0" && candidate == "O-O-O")) {
                return makeMove(move) to move
            }
        }
        return null
    }

    fun isInsufficientMaterial(): Boolean {
        val minorWhite = mutableListOf<Pair<PieceType, Square>>()
        val minorBlack = mutableListOf<Pair<PieceType, Square>>()
        for (i in 0 until 64) {
            val p = board[i] ?: continue
            when (p.type) {
                PieceType.PAWN, PieceType.ROOK, PieceType.QUEEN -> return false
                PieceType.KNIGHT, PieceType.BISHOP -> {
                    if (p.color == PieceColor.WHITE) minorWhite.add(p.type to Square(i))
                    else minorBlack.add(p.type to Square(i))
                }
                PieceType.KING -> Unit
            }
        }
        val total = minorWhite.size + minorBlack.size
        if (total <= 1) return true
        if (minorWhite.size == 1 && minorBlack.size == 1 &&
            minorWhite[0].first == PieceType.BISHOP && minorBlack[0].first == PieceType.BISHOP
        ) {
            val wSqColor = (minorWhite[0].second.file + minorWhite[0].second.rank) and 1
            val bSqColor = (minorBlack[0].second.file + minorBlack[0].second.rank) and 1
            return wSqColor == bSqColor
        }
        return false
    }

    fun hasInsufficientMatingMaterialFor(color: PieceColor): Boolean {
        var knights = 0
        var bishops = 0
        for (i in 0 until 64) {
            val p = board[i] ?: continue
            if (p.color != color) continue
            when (p.type) {
                PieceType.PAWN, PieceType.ROOK, PieceType.QUEEN -> return false
                PieceType.KNIGHT -> knights++
                PieceType.BISHOP -> bishops++
                PieceType.KING -> Unit
            }
        }
        return (knights + bishops) <= 1
    }

    fun gameStatus(fogMode: Boolean = false): GameStatus {
        if (fogMode) {
            if (findKing(PieceColor.WHITE) == null || findKing(PieceColor.BLACK) == null) {
                return GameStatus.KING_CAPTURED
            }
            if (halfmoveClock >= 100) return GameStatus.FIFTY_MOVE_RULE
            return GameStatus.ONGOING
        }
        val legal = legalMoves(fogMode = false)
        if (legal.isEmpty()) {
            return if (isInCheck(turn)) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (isInsufficientMaterial()) return GameStatus.INSUFFICIENT_MATERIAL
        if (halfmoveClock >= 100) return GameStatus.FIFTY_MOVE_RULE
        if ((repetitionCounts[repetitionKey()] ?: 0) >= 3) return GameStatus.THREEFOLD_REPETITION
        return GameStatus.ONGOING
    }

    fun repetitionKey(): String {
        val sb = StringBuilder(80)
        for (r in 7 downTo 0) {
            var empty = 0
            for (f in 0..7) {
                val p = pieceAt(f, r)
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty); empty = 0
                    }
                    sb.append(p.toFenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (r > 0) sb.append('/')
        }
        sb.append(' ').append(turn.fenChar()).append(' ')
        sb.append(castlingFenPart()).append(' ')
        sb.append(enPassantSquare?.algebraic ?: "-")
        return sb.toString()
    }

    private fun castlingFenPart(): String {
        val sb = StringBuilder()
        if (chess960) {
            if (whiteCastleKingside) sb.append(('A' + whiteKingsideRookFile))
            if (whiteCastleQueenside) sb.append(('A' + whiteQueensideRookFile))
            if (blackCastleKingside) sb.append(('a' + blackKingsideRookFile))
            if (blackCastleQueenside) sb.append(('a' + blackQueensideRookFile))
        } else {
            if (whiteCastleKingside) sb.append('K')
            if (whiteCastleQueenside) sb.append('Q')
            if (blackCastleKingside) sb.append('k')
            if (blackCastleQueenside) sb.append('q')
        }
        return if (sb.isEmpty()) "-" else sb.toString()
    }

    fun toFen(): String {
        return "${repetitionKey()} $halfmoveClock $fullmoveNumber"
    }

    fun perft(depth: Int): Long {
        if (depth <= 0) return 1L
        val moves = legalMoves(fogMode = false)
        if (depth == 1) return moves.size.toLong()
        var nodes = 0L
        for (m in moves) {
            nodes += applyMoveInternal(m, trackRepetition = false).perft(depth - 1)
        }
        return nodes
    }

    fun capturedAndMaterial(): MaterialSummary {
        val startCounts = mapOf(
            PieceType.QUEEN to 1,
            PieceType.ROOK to 2,
            PieceType.BISHOP to 2,
            PieceType.KNIGHT to 2,
            PieceType.PAWN to 8
        )
        val whiteOnBoard = mutableMapOf<PieceType, Int>()
        val blackOnBoard = mutableMapOf<PieceType, Int>()
        var whiteScore = 0
        var blackScore = 0
        for (i in 0 until 64) {
            val p = board[i] ?: continue
            if (p.type == PieceType.KING) continue
            val valP = when (p.type) {
                PieceType.PAWN -> 1
                PieceType.KNIGHT, PieceType.BISHOP -> 3
                PieceType.ROOK -> 5
                PieceType.QUEEN -> 9
                PieceType.KING -> 0
            }
            if (p.color == PieceColor.WHITE) {
                whiteOnBoard[p.type] = (whiteOnBoard[p.type] ?: 0) + 1
                whiteScore += valP
            } else {
                blackOnBoard[p.type] = (blackOnBoard[p.type] ?: 0) + 1
                blackScore += valP
            }
        }
        val capturedByWhite = mutableListOf<PieceType>()
        val capturedByBlack = mutableListOf<PieceType>()
        for ((type, initial) in startCounts) {
            val missingBlack = (initial - (blackOnBoard[type] ?: 0)).coerceAtLeast(0)
            repeat(missingBlack) { capturedByWhite.add(type) }
            val missingWhite = (initial - (whiteOnBoard[type] ?: 0)).coerceAtLeast(0)
            repeat(missingWhite) { capturedByBlack.add(type) }
        }
        return MaterialSummary(
            capturedByWhite = capturedByWhite,
            capturedByBlack = capturedByBlack,
            whiteAdvantage = whiteScore - blackScore
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ChessPosition) return false
        return board.contentEquals(other.board) &&
            turn == other.turn &&
            whiteCastleKingside == other.whiteCastleKingside &&
            whiteCastleQueenside == other.whiteCastleQueenside &&
            blackCastleKingside == other.blackCastleKingside &&
            blackCastleQueenside == other.blackCastleQueenside &&
            enPassantSquare == other.enPassantSquare &&
            halfmoveClock == other.halfmoveClock &&
            fullmoveNumber == other.fullmoveNumber &&
            chess960 == other.chess960
    }

    override fun hashCode(): Int = toFen().hashCode()

    companion object {
        const val START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

        private val PROMOTION_TYPES = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
        private val KNIGHT_DELTAS = arrayOf(
            intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
            intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
        )
        private val ORTHO_DIRS = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1)
        )
        private val DIAG_DIRS = arrayOf(
            intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1)
        )

        fun startingPosition(): ChessPosition = fromFen(START_FEN)

        fun fromFen(fen: String, chess960: Boolean = false): ChessPosition {
            val parts = fen.trim().split(Regex("\\s+"))
            require(parts.size >= 4) { "Invalid FEN: $fen" }

            val board = arrayOfNulls<ChessPiece>(64)
            val ranks = parts[0].split('/')
            require(ranks.size == 8) { "Invalid FEN ranks: $fen" }

            for (rIdx in 0 until 8) {
                val rank = 7 - rIdx
                var file = 0
                for (ch in ranks[rIdx]) {
                    if (ch.isDigit()) {
                        file += (ch - '0')
                    } else {
                        val piece = ChessPiece.fromFenChar(ch)
                            ?: throw IllegalArgumentException("Invalid piece char '$ch' in FEN: $fen")
                        require(file in 0..7) { "File overflow in FEN: $fen" }
                        board[(rank shl 3) or file] = piece
                        file++
                    }
                }
                require(file == 8) { "Rank $rank length != 8 in FEN: $fen" }
            }

            val turn = when (parts[1]) {
                "w" -> PieceColor.WHITE
                "b" -> PieceColor.BLACK
                else -> throw IllegalArgumentException("Invalid turn in FEN: $fen")
            }

            var wKFile = 4
            var bKFile = 4
            for (f in 0..7) {
                if (board[f] == ChessPiece(PieceColor.WHITE, PieceType.KING)) wKFile = f
                if (board[(7 shl 3) or f] == ChessPiece(PieceColor.BLACK, PieceType.KING)) bKFile = f
            }

            var wKRook = 7
            var wQRook = 0
            var bKRook = 7
            var bQRook = 0
            var wK = false
            var wQ = false
            var bK = false
            var bQ = false
            var detected960 = chess960

            val castling = parts[2]
            if (castling != "-") {
                for (c in castling) {
                    when (c) {
                        'K' -> {
                            wK = true
                            wKRook = findRookFile(board, 0, PieceColor.WHITE, wKFile, kingside = true)
                        }
                        'Q' -> {
                            wQ = true
                            wQRook = findRookFile(board, 0, PieceColor.WHITE, wKFile, kingside = false)
                        }
                        'k' -> {
                            bK = true
                            bKRook = findRookFile(board, 7, PieceColor.BLACK, bKFile, kingside = true)
                        }
                        'q' -> {
                            bQ = true
                            bQRook = findRookFile(board, 7, PieceColor.BLACK, bKFile, kingside = false)
                        }
                        in 'A'..'H' -> {
                            detected960 = true
                            val rf = c - 'A'
                            if (rf > wKFile) { wK = true; wKRook = rf } else { wQ = true; wQRook = rf }
                        }
                        in 'a'..'h' -> {
                            detected960 = true
                            val rf = c - 'a'
                            if (rf > bKFile) { bK = true; bKRook = rf } else { bQ = true; bQRook = rf }
                        }
                    }
                }
            }

            val ep = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
            val halfmove = parts.getOrNull(4)?.toIntOrNull() ?: 0
            val fullmove = parts.getOrNull(5)?.toIntOrNull() ?: 1

            val pos = ChessPosition(
                board = board,
                turn = turn,
                whiteCastleKingside = wK,
                whiteCastleQueenside = wQ,
                blackCastleKingside = bK,
                blackCastleQueenside = bQ,
                enPassantSquare = ep,
                halfmoveClock = halfmove,
                fullmoveNumber = fullmove,
                chess960 = detected960,
                whiteKingStartFile = wKFile,
                whiteKingsideRookFile = wKRook,
                whiteQueensideRookFile = wQRook,
                blackKingStartFile = bKFile,
                blackKingsideRookFile = bKRook,
                blackQueensideRookFile = bQRook
            )
            return pos.copy(repetitionCounts = mapOf(pos.repetitionKey() to 1))
        }

        private fun findRookFile(
            board: Array<ChessPiece?>,
            rank: Int,
            color: PieceColor,
            kingFile: Int,
            kingside: Boolean
        ): Int {
            val range = if (kingside) (7 downTo kingFile + 1) else (0 until kingFile)
            for (f in range) {
                if (board[(rank shl 3) or f] == ChessPiece(color, PieceType.ROOK)) return f
            }
            return if (kingside) 7 else 0
        }

        /** Generates a valid Chess960 starting position from Scharnagl number 0..959. */
        fun chess960Position(scharnaglIndex: Int): ChessPosition {
            val idx = ((scharnaglIndex % 960) + 960) % 960
            val row = CharArray(8) { ' ' }

            val n2 = idx / 4
            val b1 = idx % 4
            row[b1 * 2 + 1] = 'B'

            val n3 = n2 / 4
            val b2 = n2 % 4
            row[b2 * 2] = 'B'

            val n4 = n3 / 6
            val q = n3 % 6
            var emptyCount = 0
            for (f in 0..7) {
                if (row[f] == ' ') {
                    if (emptyCount == q) {
                        row[f] = 'Q'
                        break
                    }
                    emptyCount++
                }
            }

            val knightTable = arrayOf(
                intArrayOf(0, 1), intArrayOf(0, 2), intArrayOf(0, 3), intArrayOf(0, 4),
                intArrayOf(1, 2), intArrayOf(1, 3), intArrayOf(1, 4),
                intArrayOf(2, 3), intArrayOf(2, 4), intArrayOf(3, 4)
            )
            val kn = knightTable[n4 % 10]
            val emptyFiles = (0..7).filter { row[it] == ' ' }
            row[emptyFiles[kn[0]]] = 'N'
            row[emptyFiles[kn[1]]] = 'N'

            val rem = (0..7).filter { row[it] == ' ' }
            row[rem[0]] = 'R'
            row[rem[1]] = 'K'
            row[rem[2]] = 'R'

            val blackRank = row.joinToString("") { it.lowercaseChar().toString() }
            val whiteRank = row.joinToString("")
            val castling = "${('A' + rem[2])}${('A' + rem[0])}${('a' + rem[2])}${('a' + rem[0])}"
            val fen = "$blackRank/pppppppp/8/8/8/8/PPPPPPPP/$whiteRank w $castling - 0 1"
            return fromFen(fen, chess960 = true)
        }
    }
}

data class MaterialSummary(
    val capturedByWhite: List<PieceType>,
    val capturedByBlack: List<PieceType>,
    val whiteAdvantage: Int
)
