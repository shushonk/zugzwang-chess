package com.example.data

enum class LostCategory(val label: String) {
    DEFEND("Defend"),
    SWINDLE("Swindle"),
    SURVIVE("Survive 20 Moves")
}

data class LostPositionChallenge(
    val id: String,
    val title: String,
    val category: LostCategory,
    val fen: String,
    val targetMoves: Int,
    val bestDefenseLineUci: List<String>,
    val hintNote: String
)

data class FortressChallenge(
    val id: String,
    val title: String,
    val fen: String,
    val moveLimit: Int,
    val keyIdea: String,
    val bestLineUci: List<String>
)

object EndgameTrialDatasets {
    val lostPositions: List<LostPositionChallenge> = listOf(
        LostPositionChallenge(
            id = "lp_01",
            title = "Philidor Third-Rank Defence",
            category = LostCategory.DEFEND,
            fen = "4k3/8/4P3/4K3/8/8/5r2/3R4 b - - 0 1",
            targetMoves = 25,
            bestDefenseLineUci = listOf("f2f6", "d1d8"),
            hintNote = "Keep the rook on the 6th rank until the pawn advances, then switch to back-rank checks."
        ),
        LostPositionChallenge(
            id = "lp_02",
            title = "Passive Rook vs Connected Pawns",
            category = LostCategory.DEFEND,
            fen = "6k1/8/6K1/5PP1/8/8/8/r5R1 b - - 0 1",
            targetMoves = 25,
            bestDefenseLineUci = listOf("a1a6", "f5f6"),
            hintNote = "Harass the king from the side and rear to prevent coordinated pawn pushes."
        ),
        LostPositionChallenge(
            id = "lp_03",
            title = "Bishop Pawn Stalemate Trap",
            category = LostCategory.SWINDLE,
            fen = "8/8/8/8/8/2k5/2p1K3/1Q6 w - - 0 1",
            targetMoves = 15,
            bestDefenseLineUci = listOf("b1b2", "c3b2"),
            hintNote = "Against a bishop pawn on the 7th rank, aim for corner stalemate."
        ),
        LostPositionChallenge(
            id = "lp_04",
            title = "Rook Pawn Corner Sanctuary",
            category = LostCategory.SWINDLE,
            fen = "8/8/8/8/8/1k6/p7/1K2Q3 b - - 0 1",
            targetMoves = 15,
            bestDefenseLineUci = listOf("b3a3", "e1a1"),
            hintNote = "Tuck the king into a1/b1 so the queen cannot force a tempo without stalemate."
        ),
        LostPositionChallenge(
            id = "lp_05",
            title = "Wrong Rook Pawn Fortress",
            category = LostCategory.DEFEND,
            fen = "7k/8/5K1P/8/8/8/5B2/8 b - - 0 1",
            targetMoves = 15,
            bestDefenseLineUci = listOf("h8g8", "f6g6"),
            hintNote = "A light-squared bishop cannot control h8. Hold the corner."
        ),
        LostPositionChallenge(
            id = "lp_06",
            title = "Vancura Side-Check Defence",
            category = LostCategory.DEFEND,
            fen = "R7/P4k2/8/8/8/8/r7/6K1 b - - 0 1",
            targetMoves = 25,
            bestDefenseLineUci = listOf("a2a6", "g1f1"),
            hintNote = "Attack the a-pawn laterally from the 6th rank and keep your king on f7/g7."
        ),
        LostPositionChallenge(
            id = "lp_07",
            title = "Opposite-Colored Bishop Blockade",
            category = LostCategory.DEFEND,
            fen = "8/4k3/3p4/3P1b2/2P1K3/4B3/8/8 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("e4d4", "f5d7"),
            hintNote = "Anchor your pieces on the color opposite the opponent's bishop."
        ),
        LostPositionChallenge(
            id = "lp_08",
            title = "Knight Sacrifice Stalemate Swindle",
            category = LostCategory.SWINDLE,
            fen = "7k/6p1/5p1p/5P1K/6P1/8/6q1/4N3 w - - 0 1",
            targetMoves = 12,
            bestDefenseLineUci = listOf("e1g2", "h8g8"),
            hintNote = "Seek tactical counter-checks or eliminate key mating pieces."
        ),
        LostPositionChallenge(
            id = "lp_09",
            title = "Short-Side King Defence",
            category = LostCategory.DEFEND,
            fen = "4k3/8/3PK3/8/8/8/4R3/6r1 b - - 0 1",
            targetMoves = 25,
            bestDefenseLineUci = listOf("g1g6", "e6d5"),
            hintNote = "Keep the defending king on the short side of the pawn and check from the long side."
        ),
        LostPositionChallenge(
            id = "lp_10",
            title = "Queen vs Rook Fortress",
            category = LostCategory.SURVIVE,
            fen = "6k1/5p2/6p1/7p/8/5R2/6PK/4q3 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("f3f4", "e1e5"),
            hintNote = "Build a third-rank rook barrier protecting f2 and g2."
        ),
        LostPositionChallenge(
            id = "lp_11",
            title = "Perpetual Check Escape",
            category = LostCategory.SWINDLE,
            fen = "6k1/5ppp/8/8/8/1q6/5PPP/3Q2K1 w - - 0 1",
            targetMoves = 15,
            bestDefenseLineUci = listOf("d1d8", "g8h7"),
            hintNote = "Trade off or exploit back-rank vulnerabilities for perpetual check."
        ),
        LostPositionChallenge(
            id = "lp_12",
            title = "Knight & Pawn vs Rook Survival",
            category = LostCategory.SURVIVE,
            fen = "8/8/4k3/4p3/4N3/4K3/8/6r1 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("e4c3", "e6f5"),
            hintNote = "Keep the knight close to the king to guard against zugzwang."
        ),
        LostPositionChallenge(
            id = "lp_13",
            title = "Bishop & Rook Pawn Fortress",
            category = LostCategory.DEFEND,
            fen = "8/8/8/7p/6k1/7P/6K1/4b3 w - - 0 1",
            targetMoves = 18,
            bestDefenseLineUci = listOf("h3g4", "h5g4"),
            hintNote = "Simplify into a single rook-pawn race or wrong-bishop ending."
        ),
        LostPositionChallenge(
            id = "lp_14",
            title = "Troitzky Line Defence",
            category = LostCategory.DEFEND,
            fen = "8/8/3k4/3p4/8/2NN4/8/3K4 b - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("d6c6", "d1c2"),
            hintNote = "Blockade the pawn on d5 and keep your king active in the center."
        ),
        LostPositionChallenge(
            id = "lp_15",
            title = "Seventh-Rank Queen Defence",
            category = LostCategory.DEFEND,
            fen = "8/8/8/8/8/4k3/4p3/2Q1K3 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("c1c3", "e3e4"),
            hintNote = "Force the enemy king in front of its own pawn to gain a tempo."
        ),
        LostPositionChallenge(
            id = "lp_16",
            title = "Minor Piece Swindle vs Pawns",
            category = LostCategory.SWINDLE,
            fen = "8/8/1p6/p1p5/P1P5/1P6/2B1k3/4K3 b - - 0 1",
            targetMoves = 18,
            bestDefenseLineUci = listOf("e2d3", "e1d1"),
            hintNote = "Infiltrate with the king to lock down the queenside pawns."
        ),
        LostPositionChallenge(
            id = "lp_17",
            title = "Rook + f/h Pawns Defence",
            category = LostCategory.DEFEND,
            fen = "8/8/6k1/5p1p/6K1/7P/R7/4r3 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("a2a6", "g6g7"),
            hintNote = "Activate your rook immediately behind the enemy king."
        ),
        LostPositionChallenge(
            id = "lp_18",
            title = "Kling & Horwitz Perpetual",
            category = LostCategory.SWINDLE,
            fen = "6k1/6p1/6P1/7K/8/8/1r6/R7 w - - 0 1",
            targetMoves = 15,
            bestDefenseLineUci = listOf("a1a8", "b2b8"),
            hintNote = "Counterattack on the 8th rank rather than passively defending."
        ),
        LostPositionChallenge(
            id = "lp_19",
            title = "Double Rook Pawn Fortress",
            category = LostCategory.SURVIVE,
            fen = "8/p7/P7/1k6/8/1P6/K7/8 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("a2a3", "b5a5"),
            hintNote = "Keep opposition on the a/b files to prevent outflanking."
        ),
        LostPositionChallenge(
            id = "lp_20",
            title = "Queen Check Perpetual Escape",
            category = LostCategory.SWINDLE,
            fen = "5rk1/5ppp/8/8/8/2q5/5PPP/2Q2RK1 w - - 0 1",
            targetMoves = 18,
            bestDefenseLineUci = listOf("c1c3", "f8c8"),
            hintNote = "Liquidating queens removes all mating threats."
        ),
        LostPositionChallenge(
            id = "lp_21",
            title = "Bishop Sacrifice Fortress",
            category = LostCategory.DEFEND,
            fen = "8/8/4k3/4p3/3pP3/3K1P2/5B2/8 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("f2h4", "e6d6"),
            hintNote = "Keep the bishop flexible on the long diagonal to watch both wings."
        ),
        LostPositionChallenge(
            id = "lp_22",
            title = "Endgame Stalemate Refuge",
            category = LostCategory.SWINDLE,
            fen = "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1",
            targetMoves = 10,
            bestDefenseLineUci = listOf("h8h7"),
            hintNote = "Wait—no legal moves without stalemate traps if White slips!"
        ),
        LostPositionChallenge(
            id = "lp_23",
            title = "Active Rook Behind Passed Pawn",
            category = LostCategory.SURVIVE,
            fen = "8/8/2k5/2P5/8/2K5/3r4/3R4 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("d1d2", "c6c5"),
            hintNote = "Calculate whether the pawn endgame holds opposition."
        ),
        LostPositionChallenge(
            id = "lp_24",
            title = "Rook vs Bishop + Two Pawns Hold",
            category = LostCategory.SURVIVE,
            fen = "8/8/3k4/2p1p3/3B4/3K4/8/5r2 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("d4c3", "f1f3"),
            hintNote = "Keep the bishop on the a1-h8 diagonal and block with the king."
        ),
        LostPositionChallenge(
            id = "lp_25",
            title = "Centurini Holding Pattern",
            category = LostCategory.DEFEND,
            fen = "8/1K6/1P6/8/8/8/2b5/1k6 b - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("c2e4", "b7a7"),
            hintNote = "Use the bishop to control the promotion square from a safe diagonal."
        ),
        LostPositionChallenge(
            id = "lp_26",
            title = "Back-Rank Survival Study",
            category = LostCategory.SURVIVE,
            fen = "6k1/5p2/5Pp1/6P1/8/8/6q1/4R1K1 w - - 0 1",
            targetMoves = 20,
            bestDefenseLineUci = listOf("g1g2", "g8f8"),
            hintNote = "Capture the hanging queen if possible or force perpetual checks."
        )
    )

    val fortressPositions: List<FortressChallenge> = listOf(
        FortressChallenge(
            id = "fb_01",
            title = "Lucena Bridge Construction",
            fen = "1K1k4/1P6/8/8/8/8/r7/3R4 w - - 0 1",
            moveLimit = 25,
            keyIdea = "Check the Black king away, then build the 4th-rank rook bridge.",
            bestLineUci = listOf("d1d4", "a2a1", "b8c7")
        ),
        FortressChallenge(
            id = "fb_02",
            title = "Queen vs Rook & Pawn Barrier",
            fen = "8/8/8/6k1/5p2/5r2/4K3/3Q4 w - - 0 1",
            moveLimit = 35,
            keyIdea = "Zugzwang the rook and king apart with quiet queen checks.",
            bestLineUci = listOf("d1d5", "g5g4")
        ),
        FortressChallenge(
            id = "fb_03",
            title = "Two Bishops Mating Net",
            fen = "7k/8/5K2/8/8/8/3BB3/8 w - - 0 1",
            moveLimit = 30,
            keyIdea = "Drive the king toward the edge using diagonal barriers and king opposition.",
            bestLineUci = listOf("e2d3", "h8g8", "d2f4")
        ),
        FortressChallenge(
            id = "fb_04",
            title = "Bishop & Knight Corner Drive",
            fen = "8/8/8/3k4/8/3K4/3BN3/8 w - - 0 1",
            moveLimit = 38,
            keyIdea = "Force the defending king into the corner matching the bishop's square color.",
            bestLineUci = listOf("e2c3", "d5c5")
        ),
        FortressChallenge(
            id = "fb_05",
            title = "Pawn Breakthrough Trio",
            fen = "8/5ppp/8/5PPP/8/8/6K1/6k1 w - - 0 1",
            moveLimit = 20,
            keyIdea = "Break the symmetric blockade with g6!.",
            bestLineUci = listOf("g5g6", "f7g6", "h5g6")
        ),
        FortressChallenge(
            id = "fb_06",
            title = "Opposite Bishops + Two Pawns",
            fen = "8/4k3/8/3PK3/3P4/3B4/6b1/8 w - - 0 1",
            moveLimit = 35,
            keyIdea = "Sacrifice one pawn at the right moment to free the king's invasion route.",
            bestLineUci = listOf("d5d6", "e7d7", "d3f5")
        ),
        FortressChallenge(
            id = "fb_07",
            title = "Rook + Knight vs Rook",
            fen = "6k1/8/6K1/5N2/8/8/8/4R2r w - - 0 1",
            moveLimit = 40,
            keyIdea = "Coordinate knight forks with back-rank rook mating threats.",
            bestLineUci = listOf("e1h1", "g8f8")
        ),
        FortressChallenge(
            id = "fb_08",
            title = "Queen vs Two Knights Fortress",
            fen = "8/8/4k3/3nn3/8/4K3/4Q3/8 w - - 0 1",
            moveLimit = 40,
            keyIdea = "Avoid knight forks while squeezing the knights onto the rim.",
            bestLineUci = listOf("e2a6", "e6f5")
        ),
        FortressChallenge(
            id = "fb_09",
            title = "Rook & f+h Pawns Conversion",
            fen = "8/8/8/5k2/5P2/5K1P/8/2R4r w - - 0 1",
            moveLimit = 35,
            keyIdea = "Trade rooks if winning or escort the f-pawn with king shelter.",
            bestLineUci = listOf("c1h1", "f5g6")
        ),
        FortressChallenge(
            id = "fb_10",
            title = "Connected Passed Pawns vs Rook",
            fen = "8/8/8/4PP2/4K3/8/r7/6k1 w - - 0 1",
            moveLimit = 30,
            keyIdea = "Keep the pawns side by side on the 6th rank to overwhelm the rook.",
            bestLineUci = listOf("e5e6", "a2e2", "e4f4")
        ),
        FortressChallenge(
            id = "fb_11",
            title = "Queen vs Bishop + Pawn Blockade",
            fen = "8/8/3k4/3p4/3b4/8/3K4/3Q4 w - - 0 1",
            moveLimit = 30,
            keyIdea = "Pin the bishop or infiltrate behind the pawn chain.",
            bestLineUci = listOf("d1h5", "d4e5")
        ),
        FortressChallenge(
            id = "fb_12",
            title = "Two Rooks vs Queen Grind",
            fen = "6k1/5p2/6p1/8/8/4q3/5PPP/R3R1K1 w - - 0 1",
            moveLimit = 40,
            keyIdea = "Doubled rooks on the 7th rank or file coordination break the perpetual.",
            bestLineUci = listOf("e1e3", "g8g7")
        ),
        FortressChallenge(
            id = "fb_13",
            title = "King Triangulation Zugzwang",
            fen = "8/8/1p6/1P1k4/8/3K4/8/8 w - - 0 1",
            moveLimit = 25,
            keyIdea = "Use triangulation on c3-d3-d2 to seize distant opposition.",
            bestLineUci = listOf("d3c3", "d5c5")
        ),
        FortressChallenge(
            id = "fb_14",
            title = "Reti Outflanking Technique",
            fen = "8/8/4k3/4p3/4P3/2K5/8/5B2 w - - 0 1",
            moveLimit = 35,
            keyIdea = "Use tempo bishop moves to force Black's king off d6/e6.",
            bestLineUci = listOf("f1h3", "e6d6", "c3c4")
        ),
        FortressChallenge(
            id = "fb_15",
            title = "Rook Cut-Off Conversion",
            fen = "8/3k4/8/3PK3/8/8/2r5/4R3 w - - 0 1",
            moveLimit = 35,
            keyIdea = "Cut the enemy king off along the e-file or 6th rank.",
            bestLineUci = listOf("e5f6", "c2f2", "f6g6")
        ),
        FortressChallenge(
            id = "fb_16",
            title = "Knight Outpost Invasion",
            fen = "8/2p2k2/2P5/4N3/4K3/8/8/8 w - - 0 1",
            moveLimit = 25,
            keyIdea = "Maneuver the knight to undermine c7 while the king marches to d6.",
            bestLineUci = listOf("e4d5", "f7e7", "e5c4")
        ),
        FortressChallenge(
            id = "fb_17",
            title = "Queen vs Rook & Knight Fortress",
            fen = "6k1/5n2/6r1/8/8/5K2/6Q1/8 w - - 0 1",
            moveLimit = 40,
            keyIdea = "Fork the rook and knight with diagonal queen checks.",
            bestLineUci = listOf("g2a8", "g8g7")
        ),
        FortressChallenge(
            id = "fb_18",
            title = "Minor Piece Superiority",
            fen = "8/1p4k1/1P4p1/6P1/8/4B3/4K3/8 w - - 0 1",
            moveLimit = 30,
            keyIdea = "Fix the pawns and invade with the king toward f6 or c7.",
            bestLineUci = listOf("e2d3", "g7f7", "d3c4")
        ),
        FortressChallenge(
            id = "fb_19",
            title = "Rook + Two Pawns vs Rook",
            fen = "8/5k2/8/4PP2/4K3/8/8/3R2r1 w - - 0 1",
            moveLimit = 30,
            keyIdea = "Advance the pawns together and shield checks with the rook.",
            bestLineUci = listOf("d1g1", "f7e7")
        ),
        FortressChallenge(
            id = "fb_20",
            title = "Queen + Pawn vs Queen Conversion",
            fen = "8/8/3k4/3P4/3K4/3Q4/8/5q2 w - - 0 1",
            moveLimit = 35,
            keyIdea = "Offer queen trades whenever Black's checks run dry.",
            bestLineUci = listOf("d3f1", "d6d7")
        )
    )
}
