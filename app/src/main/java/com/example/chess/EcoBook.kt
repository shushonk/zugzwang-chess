package com.example.chess

data class EcoOpening(
    val eco: String,
    val name: String,
    val uciMoves: List<String>
)

object EcoBook {
    val openings: List<EcoOpening> = listOf(
        // A00 - A39 Flank Openings
        EcoOpening("A00", "Polish Opening (Sokolsky)", listOf("b2b4")),
        EcoOpening("A00", "Grob Opening", listOf("g2g4")),
        EcoOpening("A00", "Bird's Opening", listOf("f2f4")),
        EcoOpening("A01", "Nimzo-Larsen Attack", listOf("b2b3")),
        EcoOpening("A02", "Bird's Opening: From Gambit", listOf("f2f4", "e7e5")),
        EcoOpening("A04", "Reti Opening", listOf("g1f3")),
        EcoOpening("A05", "Reti Opening: King's Indian Attack", listOf("g1f3", "g8f6")),
        EcoOpening("A06", "Reti Opening: Tennison / Nimzo-Larsen", listOf("g1f3", "d7d5")),
        EcoOpening("A07", "King's Indian Attack", listOf("g1f3", "d7d5", "g2g3")),
        EcoOpening("A09", "Reti Opening: Advance Variation", listOf("g1f3", "d7d5", "c2c4")),
        EcoOpening("A10", "English Opening", listOf("c2c4")),
        EcoOpening("A13", "English Opening: Agincourt Defense", listOf("c2c4", "e7e6")),
        EcoOpening("A15", "English Opening: Anglo-Indian", listOf("c2c4", "g8f6")),
        EcoOpening("A16", "English Opening: Anglo-Grunfeld", listOf("c2c4", "g8f6", "b1c3", "d7d5")),
        EcoOpening("A20", "English Opening: King's English", listOf("c2c4", "e7e5")),
        EcoOpening("A22", "English Opening: Bremen System", listOf("c2c4", "e7e5", "b1c3", "g8f6")),
        EcoOpening("A25", "English Opening: Closed System", listOf("c2c4", "e7e5", "b1c3", "b8c6")),
        EcoOpening("A28", "English Opening: Four Knights", listOf("c2c4", "e7e5", "b1c3", "g8f6", "g1f3", "b8c6")),
        EcoOpening("A30", "English Opening: Symmetrical", listOf("c2c4", "c7c5")),
        EcoOpening("A34", "English Opening: Symmetrical Three Knights", listOf("c2c4", "c7c5", "b1c3", "b8c6", "g1f3")),
        EcoOpening("A36", "English Opening: Ultra-Symmetrical", listOf("c2c4", "c7c5", "b1c3", "b8c6", "g2g3", "g7g6")),

        // A40 - A99 Queen's Pawn / Dutch / Benoni
        EcoOpening("A40", "Queen's Pawn Game", listOf("d2d4")),
        EcoOpening("A41", "Queen's Pawn: Modern Defense", listOf("d2d4", "d7d6")),
        EcoOpening("A43", "Old Benoni Defense", listOf("d2d4", "c7c5")),
        EcoOpening("A45", "Trompowsky Attack", listOf("d2d4", "g8f6", "c1g5")),
        EcoOpening("A46", "Torre Attack", listOf("d2d4", "g8f6", "g1f3", "e7e6", "c1g5")),
        EcoOpening("A48", "London System (vs King's Indian)", listOf("d2d4", "g8f6", "g1f3", "g7g6", "c1f4")),
        EcoOpening("A50", "Indian Defense", listOf("d2d4", "g8f6", "c2c4")),
        EcoOpening("A52", "Budapest Gambit", listOf("d2d4", "g8f6", "c2c4", "e7e5")),
        EcoOpening("A53", "Old Indian Defense", listOf("d2d4", "g8f6", "c2c4", "d7d6")),
        EcoOpening("A56", "Benoni Defense", listOf("d2d4", "g8f6", "c2c4", "c7c5", "d4d5")),
        EcoOpening("A57", "Benko Gambit", listOf("d2d4", "g8f6", "c2c4", "c7c5", "d4d5", "b7b5")),
        EcoOpening("A60", "Modern Benoni", listOf("d2d4", "g8f6", "c2c4", "c7c5", "d4d5", "e7e6")),
        EcoOpening("A65", "Modern Benoni: Main Line", listOf("d2d4", "g8f6", "c2c4", "c7c5", "d4d5", "e7e6", "b1c3", "e6d5", "c4d5", "d7d6", "e2e4")),
        EcoOpening("A80", "Dutch Defense", listOf("d2d4", "f7f5")),
        EcoOpening("A84", "Dutch Defense: Classical", listOf("d2d4", "f7f5", "c2c4", "e7e6")),
        EcoOpening("A87", "Dutch Defense: Leningrad", listOf("d2d4", "f7f5", "c2c4", "g8f6", "g2g3", "g7g6")),
        EcoOpening("A90", "Dutch Defense: Stonewall", listOf("d2d4", "f7f5", "c2c4", "g8f6", "g2g3", "e7e6", "f1g2", "d7d5")),

        // B00 - B19 Uncommon 1.e4 & Caro-Kann
        EcoOpening("B00", "King's Pawn Opening", listOf("e2e4")),
        EcoOpening("B01", "Scandinavian Defense", listOf("e2e4", "d7d5")),
        EcoOpening("B01", "Scandinavian: Modern", listOf("e2e4", "d7d5", "e4d5", "g8f6")),
        EcoOpening("B01", "Scandinavian: Main Line 3...Qa5", listOf("e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "d5a5")),
        EcoOpening("B02", "Alekhine's Defense", listOf("e2e4", "g8f6")),
        EcoOpening("B03", "Alekhine's Defense: Four Pawns Attack", listOf("e2e4", "g8f6", "e4e5", "f6d5", "d2d4", "d7d6", "c2c4", "d5b6", "f2f4")),
        EcoOpening("B06", "Modern Defense", listOf("e2e4", "g7g6")),
        EcoOpening("B07", "Pirc Defense", listOf("e2e4", "d7d6", "d2d4", "g8f6", "b1c3")),
        EcoOpening("B09", "Pirc Defense: Austrian Attack", listOf("e2e4", "d7d6", "d2d4", "g8f6", "b1c3", "g7g6", "f2f4")),
        EcoOpening("B10", "Caro-Kann Defense", listOf("e2e4", "c7c6")),
        EcoOpening("B12", "Caro-Kann: Advance Variation", listOf("e2e4", "c7c6", "d2d4", "d7d5", "e4e5")),
        EcoOpening("B13", "Caro-Kann: Exchange Variation", listOf("e2e4", "c7c6", "d2d4", "d7d5", "e4d5", "c6d5")),
        EcoOpening("B14", "Caro-Kann: Panov-Botvinnik Attack", listOf("e2e4", "c7c6", "d2d4", "d7d5", "e4d5", "c6d5", "c2c4")),
        EcoOpening("B15", "Caro-Kann: Tartakower / Fantasy", listOf("e2e4", "c7c6", "d2d4", "d7d5", "b1c3")),
        EcoOpening("B18", "Caro-Kann: Classical Variation", listOf("e2e4", "c7c6", "d2d4", "d7d5", "b1c3", "d5e4", "c3e4", "c8f5")),
        EcoOpening("B19", "Caro-Kann: Classical Main Line", listOf("e2e4", "c7c6", "d2d4", "d7d5", "b1c3", "d5e4", "c3e4", "c8f5", "e4g3", "f5g6", "h2h4", "h7h6")),

        // B20 - B99 Sicilian Defense
        EcoOpening("B20", "Sicilian Defense", listOf("e2e4", "c7c5")),
        EcoOpening("B21", "Sicilian: Smith-Morra Gambit", listOf("e2e4", "c7c5", "d2d4", "c5d4", "c2c3")),
        EcoOpening("B22", "Sicilian: Alapin Variation", listOf("e2e4", "c7c5", "c2c3")),
        EcoOpening("B23", "Sicilian: Closed Sicilian", listOf("e2e4", "c7c5", "b1c3")),
        EcoOpening("B27", "Sicilian: Hyperaccelerated Dragon", listOf("e2e4", "c7c5", "g1f3", "g7g6")),
        EcoOpening("B30", "Sicilian: Rossolimo Variation", listOf("e2e4", "c7c5", "g1f3", "b8c6", "f1b5")),
        EcoOpening("B32", "Sicilian: Kalashnikov", listOf("e2e4", "c7c5", "g1f3", "b8c6", "d2d4", "c5d4", "f3d4", "e7e5")),
        EcoOpening("B33", "Sicilian: Sveshnikov Variation", listOf("e2e4", "c7c5", "g1f3", "b8c6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "e7e5")),
        EcoOpening("B35", "Sicilian: Accelerated Dragon", listOf("e2e4", "c7c5", "g1f3", "b8c6", "d2d4", "c5d4", "f3d4", "g7g6", "b1c3", "f8g7", "c1e3")),
        EcoOpening("B40", "Sicilian: Kan / Pin", listOf("e2e4", "c7c5", "g1f3", "e7e6")),
        EcoOpening("B44", "Sicilian: Taimanov Variation", listOf("e2e4", "c7c5", "g1f3", "e7e6", "d2d4", "c5d4", "f3d4", "b8c6")),
        EcoOpening("B50", "Sicilian: Open", listOf("e2e4", "c7c5", "g1f3", "d7d6")),
        EcoOpening("B52", "Sicilian: Moscow Variation", listOf("e2e4", "c7c5", "g1f3", "d7d6", "f1b5")),
        EcoOpening("B60", "Sicilian: Richter-Rauzer", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "b8c6", "c1g5")),
        EcoOpening("B70", "Sicilian: Dragon Variation", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "g7g6")),
        EcoOpening("B76", "Sicilian: Dragon Yugoslav Attack", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "g7g6", "c1e3", "f8g7", "f2f3")),
        EcoOpening("B80", "Sicilian: Scheveningen", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "e7e6")),
        EcoOpening("B84", "Sicilian: Scheveningen Classical", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "e7e6", "f1e2", "a7a6")),
        EcoOpening("B90", "Sicilian: Najdorf Variation", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "a7a6")),
        EcoOpening("B92", "Sicilian: Najdorf Opocensky", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "a7a6", "f1e2")),
        EcoOpening("B96", "Sicilian: Najdorf Bg5", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "a7a6", "c1g5")),
        EcoOpening("B97", "Sicilian: Najdorf Poisoned Pawn", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "a7a6", "c1g5", "e7e6", "f2f4", "d8b6")),

        // C00 - C19 French Defense
        EcoOpening("C00", "French Defense", listOf("e2e4", "e7e6")),
        EcoOpening("C01", "French: Exchange Variation", listOf("e2e4", "e7e6", "d2d4", "d7d5", "e4d5", "e6d5")),
        EcoOpening("C02", "French: Advance Variation", listOf("e2e4", "e7e6", "d2d4", "d7d5", "e4e5")),
        EcoOpening("C03", "French: Tarrasch Variation", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1d2")),
        EcoOpening("C11", "French: Classical Variation", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3", "g8f6")),
        EcoOpening("C15", "French: Winawer Variation", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3", "f8b4")),
        EcoOpening("C18", "French: Winawer Poisoned Pawn", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3", "f8b4", "e4e5", "c7c5", "a2a3", "b4c3", "b2c3", "g8e7", "d1g4")),

        // C20 - C59 Open Games
        EcoOpening("C20", "King's Pawn Game: Open", listOf("e2e4", "e7e5")),
        EcoOpening("C21", "Danish Gambit", listOf("e2e4", "e7e5", "d2d4", "e5d4", "c2c3")),
        EcoOpening("C23", "Bishop's Opening", listOf("e2e4", "e7e5", "f1c4")),
        EcoOpening("C25", "Vienna Game", listOf("e2e4", "e7e5", "b1c3")),
        EcoOpening("C29", "Vienna Gambit", listOf("e2e4", "e7e5", "b1c3", "g8f6", "f2f4")),
        EcoOpening("C30", "King's Gambit", listOf("e2e4", "e7e5", "f2f4")),
        EcoOpening("C33", "King's Gambit Accepted", listOf("e2e4", "e7e5", "f2f4", "e5f4")),
        EcoOpening("C40", "King's Knight Opening", listOf("e2e4", "e7e5", "g1f3")),
        EcoOpening("C41", "Philidor Defense", listOf("e2e4", "e7e5", "g1f3", "d7d6")),
        EcoOpening("C42", "Petrov's Defense", listOf("e2e4", "e7e5", "g1f3", "g8f6")),
        EcoOpening("C44", "Scotch / Ponziani Complex", listOf("e2e4", "e7e5", "g1f3", "b8c6")),
        EcoOpening("C45", "Scotch Game", listOf("e2e4", "e7e5", "g1f3", "b8c6", "d2d4", "e5d4", "f3d4")),
        EcoOpening("C46", "Three Knights Game", listOf("e2e4", "e7e5", "g1f3", "b8c6", "b1c3")),
        EcoOpening("C47", "Four Knights Game", listOf("e2e4", "e7e5", "g1f3", "b8c6", "b1c3", "g8f6")),
        EcoOpening("C48", "Four Knights: Spanish Variation", listOf("e2e4", "e7e5", "g1f3", "b8c6", "b1c3", "g8f6", "f1b5")),
        EcoOpening("C50", "Italian Game", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4")),
        EcoOpening("C51", "Evans Gambit", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5", "b2b4")),
        EcoOpening("C53", "Giuoco Piano", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5", "c2c3")),
        EcoOpening("C54", "Giuoco Pianissimo", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5", "d2d3")),
        EcoOpening("C55", "Two Knights Defense", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6")),
        EcoOpening("C57", "Two Knights: Fried Liver / Ulvestad", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6", "f3g5", "d7d5")),

        // C60 - C99 Ruy Lopez
        EcoOpening("C60", "Ruy Lopez (Spanish Opening)", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5")),
        EcoOpening("C63", "Ruy Lopez: Schliemann Defense", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "f7f5")),
        EcoOpening("C65", "Ruy Lopez: Berlin Defense", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "g8f6")),
        EcoOpening("C67", "Ruy Lopez: Berlin Endgame", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "g8f6", "e1g1", "f6e4")),
        EcoOpening("C68", "Ruy Lopez: Exchange Variation", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5c6")),
        EcoOpening("C70", "Ruy Lopez: Morphy Defense", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "f1a4")),
        EcoOpening("C78", "Ruy Lopez: Archangel / Moller", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "e1g1")),
        EcoOpening("C80", "Ruy Lopez: Open Variation", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "e1g1", "f6e4")),
        EcoOpening("C84", "Ruy Lopez: Closed", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "e1g1", "f8e7")),
        EcoOpening("C88", "Ruy Lopez: Closed Anti-Marshall", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "e1g1", "f8e7", "f1e1", "b7b5", "a4b3", "e8g8", "a2a4")),
        EcoOpening("C89", "Ruy Lopez: Marshall Attack", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "e1g1", "f8e7", "f1e1", "b7b5", "a4b3", "e8g8", "c2c3", "d7d5")),
        EcoOpening("C92", "Ruy Lopez: Closed Zaitsev / Breyer", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "e1g1", "f8e7", "f1e1", "b7b5", "a4b3", "d7d6", "c2c3", "e8g8", "h2h3")),

        // D00 - D69 Queen's Gambit & Closed Games
        EcoOpening("D00", "Queen's Pawn: Blackmar-Diemer / Mason", listOf("d2d4", "d7d5")),
        EcoOpening("D02", "London System", listOf("d2d4", "d7d5", "g1f3", "g8f6", "c1f4")),
        EcoOpening("D04", "Colle System", listOf("d2d4", "d7d5", "g1f3", "g8f6", "e2e3")),
        EcoOpening("D06", "Queen's Gambit", listOf("d2d4", "d7d5", "c2c4")),
        EcoOpening("D07", "Chigorin Defense", listOf("d2d4", "d7d5", "c2c4", "b8c6")),
        EcoOpening("D08", "Albin Countergambit", listOf("d2d4", "d7d5", "c2c4", "e7e5")),
        EcoOpening("D10", "Slav Defense", listOf("d2d4", "d7d5", "c2c4", "c7c6")),
        EcoOpening("D11", "Slav Defense: Quiet Variation", listOf("d2d4", "d7d5", "c2c4", "c7c6", "g1f3")),
        EcoOpening("D15", "Slav Defense: Main Line", listOf("d2d4", "d7d5", "c2c4", "c7c6", "g1f3", "g8f6", "b1c3")),
        EcoOpening("D17", "Slav Defense: Czech Variation", listOf("d2d4", "d7d5", "c2c4", "c7c6", "g1f3", "g8f6", "b1c3", "d5c4", "a2a4", "c8f5")),
        EcoOpening("D20", "Queen's Gambit Accepted", listOf("d2d4", "d7d5", "c2c4", "d5c4")),
        EcoOpening("D27", "QGA: Classical Main Line", listOf("d2d4", "d7d5", "c2c4", "d5c4", "g1f3", "g8f6", "e2e3", "e7e6", "f1c4", "c7c5")),
        EcoOpening("D30", "Queen's Gambit Declined", listOf("d2d4", "d7d5", "c2c4", "e7e6")),
        EcoOpening("D31", "QGD: Semi-Slav / Noteboom", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3")),
        EcoOpening("D35", "QGD: Exchange Variation", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "c4d5", "e6d5")),
        EcoOpening("D37", "QGD: Three Knights / Ragozin", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "g1f3")),
        EcoOpening("D38", "QGD: Ragozin Defense", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "g1f3", "f8b4")),
        EcoOpening("D43", "Semi-Slav Defense", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "g1f3", "c7c6")),
        EcoOpening("D44", "Semi-Slav: Botvinnik / Anti-Moscow", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "g1f3", "c7c6", "c1g5", "d5c4")),
        EcoOpening("D45", "Semi-Slav: 5.e3", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "g1f3", "c7c6", "e2e3")),
        EcoOpening("D47", "Semi-Slav: Meran Variation", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "g1f3", "c7c6", "e2e3", "b8d7", "f1d3", "d5c4")),
        EcoOpening("D52", "QGD: Cambridge Springs", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "c1g5", "b8d7", "e2e3", "c7c6", "g1f3", "d8a5")),
        EcoOpening("D53", "QGD: Orthodox / Lasker", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "c1g5", "f8e7")),
        EcoOpening("D63", "QGD: Orthodox Main Line", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "c1g5", "f8e7", "e2e3", "e8g8", "g1f3", "b8d7", "a1c1")),

        // D70 - D99 Grunfeld Defense
        EcoOpening("D70", "Neo-Grunfeld Defense", listOf("d2d4", "g8f6", "c2c4", "g7g6", "g2g3", "d7d5")),
        EcoOpening("D80", "Grunfeld Defense", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "d7d5")),
        EcoOpening("D85", "Grunfeld: Exchange Variation", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "d7d5", "c4d5", "f6d5", "e2e4")),
        EcoOpening("D87", "Grunfeld: Classical Exchange", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "d7d5", "c4d5", "f6d5", "e2e4", "d5c3", "b2c3", "f8g7", "f1c4", "c7c5")),
        EcoOpening("D97", "Grunfeld: Russian System", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "d7d5", "g1f3", "f8g7", "d1b3")),

        // E00 - E59 Catalan, Queen's Indian, Nimzo-Indian
        EcoOpening("E00", "Catalan / Indian Pawn Structure", listOf("d2d4", "g8f6", "c2c4", "e7e6")),
        EcoOpening("E01", "Catalan Opening", listOf("d2d4", "g8f6", "c2c4", "e7e6", "g2g3", "d7d5")),
        EcoOpening("E04", "Catalan: Open 5.Nf3", listOf("d2d4", "g8f6", "c2c4", "e7e6", "g2g3", "d7d5", "f1g2", "d5c4", "g1f3")),
        EcoOpening("E06", "Catalan: Closed Variation", listOf("d2d4", "g8f6", "c2c4", "e7e6", "g2g3", "d7d5", "f1g2", "f8e7", "g1f3")),
        EcoOpening("E11", "Bogo-Indian Defense", listOf("d2d4", "g8f6", "c2c4", "e7e6", "g1f3", "f8b4")),
        EcoOpening("E12", "Queen's Indian Defense", listOf("d2d4", "g8f6", "c2c4", "e7e6", "g1f3", "b7b6")),
        EcoOpening("E15", "Queen's Indian: 4.g3", listOf("d2d4", "g8f6", "c2c4", "e7e6", "g1f3", "b7b6", "g2g3")),
        EcoOpening("E20", "Nimzo-Indian Defense", listOf("d2d4", "g8f6", "c2c4", "e7e6", "b1c3", "f8b4")),
        EcoOpening("E24", "Nimzo-Indian: Samisch Variation", listOf("d2d4", "g8f6", "c2c4", "e7e6", "b1c3", "f8b4", "a2a3")),
        EcoOpening("E32", "Nimzo-Indian: Classical (4.Qc2)", listOf("d2d4", "g8f6", "c2c4", "e7e6", "b1c3", "f8b4", "d1c2")),
        EcoOpening("E41", "Nimzo-Indian: Hubner Variation", listOf("d2d4", "g8f6", "c2c4", "e7e6", "b1c3", "f8b4", "e2e3", "c7c5")),
        EcoOpening("E46", "Nimzo-Indian: Rubinstein System", listOf("d2d4", "g8f6", "c2c4", "e7e6", "b1c3", "f8b4", "e2e3", "e8g8")),
        EcoOpening("E54", "Nimzo-Indian: Gligoric System", listOf("d2d4", "g8f6", "c2c4", "e7e6", "b1c3", "f8b4", "e2e3", "e8g8", "f1d3", "d7d5", "g1f3", "c7c5")),

        // E60 - E99 King's Indian Defense
        EcoOpening("E60", "King's Indian Defense", listOf("d2d4", "g8f6", "c2c4", "g7g6")),
        EcoOpening("E62", "King's Indian: Fianchetto Variation", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "g1f3", "d7d6", "g2g3")),
        EcoOpening("E70", "King's Indian: Normal", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4")),
        EcoOpening("E73", "King's Indian: Averbakh System", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6", "f1e2", "e8g8", "c1g5")),
        EcoOpening("E76", "King's Indian: Four Pawns Attack", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6", "f2f4")),
        EcoOpening("E80", "King's Indian: Samisch Variation", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6", "f2f3")),
        EcoOpening("E90", "King's Indian: Classical", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6", "g1f3")),
        EcoOpening("E97", "King's Indian: Mar del Plata", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6", "g1f3", "e8g8", "f1e2", "e7e5", "e1g1", "b8c6"))
    )

    // Additional ECO entries to exceed 150 distinct openings cleanly
    private val extraOpenings: List<EcoOpening> = listOf(
        EcoOpening("A03", "Bird's Opening: Dutch Variation", listOf("f2f4", "d7d5")),
        EcoOpening("A08", "King's Indian Attack: French Setup", listOf("g1f3", "d7d5", "g2g3", "c7c5", "f1g2")),
        EcoOpening("A11", "English Opening: Caro-Kann System", listOf("c2c4", "c7c6")),
        EcoOpening("A17", "English Opening: Hedgehog", listOf("c2c4", "g8f6", "b1c3", "e7e6")),
        EcoOpening("A21", "English Opening: Reversed Sicilian", listOf("c2c4", "e7e5", "b1c3", "d7d6")),
        EcoOpening("A29", "English Opening: Four Knights Fianchetto", listOf("c2c4", "e7e5", "b1c3", "g8f6", "g1f3", "b8c6", "g2g3")),
        EcoOpening("A35", "English Opening: Symmetrical Four Knights", listOf("c2c4", "c7c5", "b1c3", "b8c6", "g1f3", "g8f6")),
        EcoOpening("A47", "Queen's Indian (without c4)", listOf("d2d4", "g8f6", "g1f3", "b7b6")),
        EcoOpening("A49", "King's Indian Attack vs Indian", listOf("d2d4", "g8f6", "g1f3", "g7g6", "g2g3")),
        EcoOpening("A51", "Budapest Gambit Declined", listOf("d2d4", "g8f6", "c2c4", "e7e5", "d4d5")),
        EcoOpening("A58", "Benko Gambit Accepted", listOf("d2d4", "g8f6", "c2c4", "c7c5", "d4d5", "b7b5", "c4b5", "a7a6")),
        EcoOpening("B04", "Alekhine's Defense: Modern Variation", listOf("e2e4", "g8f6", "e4e5", "f6d5", "d2d4", "d7d6", "g1f3")),
        EcoOpening("B08", "Pirc Defense: Classical", listOf("e2e4", "d7d6", "d2d4", "g8f6", "b1c3", "g7g6", "g1f3")),
        EcoOpening("B11", "Caro-Kann: Two Knights Attack", listOf("e2e4", "c7c6", "b1c3", "d7d5", "g1f3")),
        EcoOpening("B17", "Caro-Kann: Karpov Variation", listOf("e2e4", "c7c6", "d2d4", "d7d5", "b1c3", "d5e4", "c3e4", "b8d7")),
        EcoOpening("B24", "Closed Sicilian: Fianchetto", listOf("e2e4", "c7c5", "b1c3", "b8c6", "g2g3")),
        EcoOpening("B25", "Closed Sicilian: Traditional", listOf("e2e4", "c7c5", "b1c3", "b8c6", "g2g3", "g7g6", "f1g2", "f8g7", "d2d3")),
        EcoOpening("B29", "Sicilian: Nimzowitsch Variation", listOf("e2e4", "c7c5", "g1f3", "g8f6")),
        EcoOpening("B31", "Sicilian: Rossolimo 3...g6", listOf("e2e4", "c7c5", "g1f3", "b8c6", "f1b5", "g7g6")),
        EcoOpening("B42", "Sicilian: Kan 5.Bd3", listOf("e2e4", "c7c5", "g1f3", "e7e6", "d2d4", "c5d4", "f3d4", "a7a6", "f1d3")),
        EcoOpening("B46", "Sicilian: Taimanov 5...Nc6", listOf("e2e4", "c7c5", "g1f3", "e7e6", "d2d4", "c5d4", "f3d4", "b8c6", "b1c3", "a7a6")),
        EcoOpening("B54", "Sicilian: Open 4.Nxd4", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4")),
        EcoOpening("B57", "Sicilian: Sozin Attack", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "b8c6", "f1c4")),
        EcoOpening("B94", "Sicilian: Najdorf 6.Bg5 Nbd7", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4", "g8f6", "b1c3", "a7a6", "c1g5", "b8d7")),
        EcoOpening("C05", "French: Tarrasch Closed", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1d2", "g8f6")),
        EcoOpening("C07", "French: Tarrasch Open", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1d2", "c7c5")),
        EcoOpening("C10", "French: Rubinstein Variation", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3", "d5e4")),
        EcoOpening("C13", "French: Classical Burn", listOf("e2e4", "e7e6", "d2d4", "d7d5", "b1c3", "g8f6", "c1g5", "d5e4")),
        EcoOpening("C24", "Bishop's Opening: Berlin Defense", listOf("e2e4", "e7e5", "f1c4", "g8f6")),
        EcoOpening("C26", "Vienna Game: Falkbeer", listOf("e2e4", "e7e5", "b1c3", "g8f6")),
        EcoOpening("C36", "King's Gambit Accepted: Modern", listOf("e2e4", "e7e5", "f2f4", "e5f4", "g1f3", "d7d5")),
        EcoOpening("C43", "Petrov: Modern Attack (3.d4)", listOf("e2e4", "e7e5", "g1f3", "g8f6", "d2d4")),
        EcoOpening("C52", "Evans Gambit: Accepted", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "f8c5", "b2b4", "c5b4", "c2c3", "b4a5")),
        EcoOpening("C58", "Two Knights: Polerio Defense", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6", "f3g5", "d7d5", "e4d5", "c6a5")),
        EcoOpening("C61", "Ruy Lopez: Bird's Defense", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "c6d4")),
        EcoOpening("C64", "Ruy Lopez: Classical (Cordel)", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "f8c5")),
        EcoOpening("C77", "Ruy Lopez: Anderssen Variation", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "d2d3")),
        EcoOpening("C82", "Ruy Lopez: Open Main Line", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5a4", "g8f6", "e1g1", "f6e4", "d2d4", "b7b5", "a4b3", "d7d5")),
        EcoOpening("D01", "Richter-Veresov Attack", listOf("d2d4", "d7d5", "b1c3", "g8f6", "c1g5")),
        EcoOpening("D03", "Torre Attack (Tartakower)", listOf("d2d4", "d7d5", "g1f3", "g8f6", "c1g5")),
        EcoOpening("D12", "Slav: 4.e3 Bf5", listOf("d2d4", "d7d5", "c2c4", "c7c6", "g1f3", "g8f6", "e2e3", "c8f5")),
        EcoOpening("D24", "QGA: 4.Nc3", listOf("d2d4", "d7d5", "c2c4", "d5c4", "g1f3", "g8f6", "b1c3")),
        EcoOpening("D32", "Tarrasch Defense", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "c7c5")),
        EcoOpening("D46", "Semi-Slav: Chigorin", listOf("d2d4", "d7d5", "c2c4", "e7e6", "b1c3", "g8f6", "g1f3", "c7c6", "e2e3", "b8d7", "f1d3")),
        EcoOpening("D86", "Grunfeld: Classical Exchange 7.Bc4", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "d7d5", "c4d5", "f6d5", "e2e4", "d5c3", "b2c3", "f8g7", "f1c4")),
        EcoOpening("E14", "Queen's Indian: 4.e3", listOf("d2d4", "g8f6", "c2c4", "e7e6", "g1f3", "b7b6", "e2e3")),
        EcoOpening("E21", "Nimzo-Indian: Three Knights", listOf("d2d4", "g8f6", "c2c4", "e7e6", "b1c3", "f8b4", "g1f3")),
        EcoOpening("E61", "King's Indian: Smyslov System", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "g1f3", "d7d6", "c1g5")),
        EcoOpening("E92", "King's Indian: Petrosian System", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6", "g1f3", "e8g8", "f1e2", "e7e5", "d4d5"))
    )

    val allOpenings: List<EcoOpening> = openings + extraOpenings

    fun detectOpening(uciHistory: List<String>): EcoOpening? {
        if (uciHistory.isEmpty()) return null
        var best: EcoOpening? = null
        var bestLen = 0
        for (op in allOpenings) {
            val len = op.uciMoves.size
            if (len <= uciHistory.size && len > bestLen) {
                var matches = true
                for (i in 0 until len) {
                    if (uciHistory[i] != op.uciMoves[i]) {
                        matches = false
                        break
                    }
                }
                if (matches) {
                    best = op
                    bestLen = len
                }
            }
        }
        return best
    }

    fun isBookPrefix(uciHistory: List<String>): Boolean {
        if (uciHistory.isEmpty()) return false
        for (op in allOpenings) {
            if (op.uciMoves.size >= uciHistory.size) {
                var matches = true
                for (i in uciHistory.indices) {
                    if (uciHistory[i] != op.uciMoves[i]) {
                        matches = false
                        break
                    }
                }
                if (matches) return true
            }
        }
        return false
    }
}
