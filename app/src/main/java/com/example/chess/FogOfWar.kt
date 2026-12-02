package com.example.chess

object FogOfWar {
    /**
     * Returns all square indices (0..63) visible to [viewerColor]:
     * - Every square occupied by [viewerColor]'s pieces
     * - Every square any of [viewerColor]'s pieces can pseudo-legally move to or capture on
     */
    fun computeVisibleSquares(position: ChessPosition, viewerColor: PieceColor): Set<Int> {
        val visible = HashSet<Int>(32)
        for (i in 0 until 64) {
            val p = position.board[i]
            if (p != null && p.color == viewerColor) {
                visible.add(i)
            }
        }
        val moves = position.pseudoLegalMoves(forColor = viewerColor)
        for (m in moves) {
            visible.add(m.to.index)
        }
        return visible
    }
}
