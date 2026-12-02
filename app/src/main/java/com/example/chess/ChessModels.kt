package com.example.chess

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
    fun fenChar(): Char = if (this == WHITE) 'w' else 'b'
}

enum class PieceType(val fenCharLower: Char, val sanLetter: String, val valueCp: Int) {
    PAWN('p', "", 100),
    KNIGHT('n', "N", 320),
    BISHOP('b', "B", 330),
    ROOK('r', "R", 500),
    QUEEN('q', "Q", 900),
    KING('k', "K", 20000);

    companion object {
        fun fromChar(c: Char): PieceType? = when (c.lowercaseChar()) {
            'p' -> PAWN
            'n' -> KNIGHT
            'b' -> BISHOP
            'r' -> ROOK
            'q' -> QUEEN
            'k' -> KING
            else -> null
        }
    }
}

data class ChessPiece(
    val color: PieceColor,
    val type: PieceType
) {
    fun toFenChar(): Char = if (color == PieceColor.WHITE) {
        type.fenCharLower.uppercaseChar()
    } else {
        type.fenCharLower
    }

    companion object {
        fun fromFenChar(c: Char): ChessPiece? {
            val type = PieceType.fromChar(c) ?: return null
            val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            return ChessPiece(color, type)
        }
    }
}

@JvmInline
value class Square(val index: Int) {
    val file: Int get() = index and 7
    val rank: Int get() = index ushr 3

    val algebraic: String
        get() = "${('a' + file)}${rank + 1}"

    companion object {
        fun of(file: Int, rank: Int): Square = Square((rank shl 3) or file)

        fun fromAlgebraic(str: String): Square? {
            if (str.length != 2) return null
            val f = str[0] - 'a'
            val r = str[1] - '1'
            if (f !in 0..7 || r !in 0..7) return null
            return of(f, r)
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCastle: Boolean = false,
    val castleRookFrom: Square? = null,
    val castleRookTo: Square? = null,
    val isEnPassant: Boolean = false,
    val capturedPiece: ChessPiece? = null
) {
    val uci: String
        get() = buildString {
            append(from.algebraic)
            append(to.algebraic)
            if (promotion != null) append(promotion.fenCharLower)
        }
}

enum class GameStatus {
    ONGOING,
    CHECKMATE,
    STALEMATE,
    INSUFFICIENT_MATERIAL,
    THREEFOLD_REPETITION,
    FIFTY_MOVE_RULE,
    TIMEOUT,
    TIMEOUT_INSUFFICIENT_MATERIAL,
    RESIGNATION,
    DRAW_AGREEMENT,
    KING_CAPTURED;

    val isOver: Boolean get() = this != ONGOING
}

data class MoveNode(
    val id: Int,
    val san: String,
    val uci: String,
    val fen: String,
    val move: ChessMove,
    val ply: Int,
    val parentId: Int?,
    val children: List<Int> = emptyList(),
    val comment: String = ""
)

data class BoardArrow(
    val from: Square,
    val to: Square,
    val colorArgb: Long,
    val strokeFraction: Float = 1.0f
)
