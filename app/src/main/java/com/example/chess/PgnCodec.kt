package com.example.chess

data class ParsedPgnGame(
    val headers: Map<String, String>,
    val initialFen: String,
    val chess960: Boolean,
    val moves: List<MoveNode>,
    val rootChildren: List<Int>,
    val result: String
) {
    val whiteName: String get() = headers["White"] ?: "White"
    val blackName: String get() = headers["Black"] ?: "Black"
    val eventName: String get() = headers["Event"] ?: "Casual Game"
    val dateStr: String get() = headers["Date"] ?: "????.??.??"

    fun mainLineNodes(): List<MoveNode> {
        val resultList = mutableListOf<MoveNode>()
        var currentChildren = rootChildren
        while (currentChildren.isNotEmpty()) {
            val node = moves.getOrNull(currentChildren.first()) ?: break
            resultList.add(node)
            currentChildren = node.children
        }
        return resultList
    }
}

object PgnCodec {
    fun splitMultiPgn(rawPgn: String): List<String> {
        val normalized = rawPgn.replace("\r\n", "\n").trim()
        if (normalized.isEmpty()) return emptyList()
        val games = mutableListOf<String>()
        val current = StringBuilder()
        var sawMovesInCurrent = false

        for (line in normalized.lines()) {
            val trimmed = line.trim()
            if (trimmed.startsWith("[") && sawMovesInCurrent && current.isNotBlank()) {
                games.add(current.toString().trim())
                current.clear()
                sawMovesInCurrent = false
            }
            if (trimmed.isNotEmpty() && !trimmed.startsWith("[")) {
                sawMovesInCurrent = true
            }
            current.appendLine(line)
        }
        if (current.isNotBlank()) {
            games.add(current.toString().trim())
        }
        return games
    }

    fun parseGame(pgnText: String): ParsedPgnGame {
        val headers = LinkedHashMap<String, String>()
        val movetextSb = StringBuilder()
        val headerRegex = Regex("""^\[(\w+)\s+"(.*)"\]$""")

        for (rawLine in pgnText.replace("\r\n", "\n").lines()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            val match = headerRegex.matchEntire(line)
            if (match != null) {
                headers[match.groupValues[1]] = match.groupValues[2].replace("\\\"", "\"")
            } else {
                movetextSb.append(line).append(' ')
            }
        }

        val initialFen = headers["FEN"] ?: ChessPosition.START_FEN
        val is960 = headers["Variant"]?.contains("960", ignoreCase = true) == true ||
            headers["SetUp"] == "1" && initialFen != ChessPosition.START_FEN &&
            headers["FEN"]?.split(" ")?.getOrNull(2)?.any { it in 'A'..'H' || it in 'a'..'h' } == true

        val startPos = ChessPosition.fromFen(initialFen, chess960 = is960)
        val tokens = tokenizeMovetext(movetextSb.toString())

        val nodes = mutableListOf<MoveNode>()
        val rootChildren = mutableListOf<Int>()
        var result = headers["Result"] ?: "*"

        data class BranchFrame(
            val parentId: Int?,
            val positionBeforeBranch: ChessPosition,
            val lastNodeId: Int?
        )

        var currentPos = startPos
        var currentParentId: Int? = null
        var lastPlayedNodeId: Int? = null
        val stack = ArrayDeque<BranchFrame>()
        var pendingComment = ""

        for (tok in tokens) {
            when {
                tok.startsWith("{") && tok.endsWith("}") -> {
                    val commentText = tok.substring(1, tok.length - 1).trim()
                    if (lastPlayedNodeId != null) {
                        val existing = nodes[lastPlayedNodeId]
                        val merged = if (existing.comment.isBlank()) commentText else "${existing.comment} $commentText"
                        nodes[lastPlayedNodeId] = existing.copy(comment = merged)
                    } else {
                        pendingComment = commentText
                    }
                }
                tok == "(" -> {
                    val anchorNode = lastPlayedNodeId?.let { nodes[it] }
                    val branchParentId = anchorNode?.parentId
                    val branchPos = if (branchParentId != null) {
                        ChessPosition.fromFen(nodes[branchParentId].fen, chess960 = is960)
                    } else {
                        startPos
                    }
                    stack.addLast(BranchFrame(currentParentId, currentPos, lastPlayedNodeId))
                    currentParentId = branchParentId
                    currentPos = branchPos
                    lastPlayedNodeId = branchParentId
                }
                tok == ")" -> {
                    if (stack.isNotEmpty()) {
                        val restored = stack.removeLast()
                        currentParentId = restored.parentId
                        currentPos = restored.positionBeforeBranch
                        lastPlayedNodeId = restored.lastNodeId
                    }
                }
                tok in setOf("1-0", "0-1", "1/2-1/2", "*") -> {
                    if (stack.isEmpty()) result = tok
                }
                tok.startsWith("$") -> Unit // NAG
                tok.matches(Regex("""^\d+\.+$""")) -> Unit // Move number
                else -> {
                    val cleaned = tok.trim()
                    if (cleaned.isNotEmpty()) {
                        val played = currentPos.makeSanMove(cleaned)
                        if (played != null) {
                            val (nextPos, move) = played
                            val nodeId = nodes.size
                            val san = currentPos.moveToSan(move)
                            val ply = if (currentParentId == null) 1 else nodes[currentParentId!!].ply + 1
                            val node = MoveNode(
                                id = nodeId,
                                san = san,
                                uci = move.uci,
                                fen = nextPos.toFen(),
                                move = move,
                                ply = ply,
                                parentId = currentParentId,
                                comment = pendingComment
                            )
                            pendingComment = ""
                            nodes.add(node)
                            if (currentParentId == null) {
                                rootChildren.add(nodeId)
                            } else {
                                val parent = nodes[currentParentId!!]
                                nodes[currentParentId!!] = parent.copy(children = parent.children + nodeId)
                            }
                            currentPos = nextPos
                            currentParentId = nodeId
                            lastPlayedNodeId = nodeId
                        }
                    }
                }
            }
        }

        return ParsedPgnGame(
            headers = headers,
            initialFen = initialFen,
            chess960 = is960,
            moves = nodes,
            rootChildren = rootChildren,
            result = result
        )
    }

    private fun tokenizeMovetext(text: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val n = text.length
        while (i < n) {
            val ch = text[i]
            when {
                ch.isWhitespace() -> i++
                ch == '{' -> {
                    val end = text.indexOf('}', i + 1)
                    if (end == -1) {
                        tokens.add(text.substring(i) + "}")
                        i = n
                    } else {
                        tokens.add(text.substring(i, end + 1))
                        i = end + 1
                    }
                }
                ch == ';' -> {
                    val end = text.indexOf('\n', i + 1)
                    i = if (end == -1) n else end + 1
                }
                ch == '(' || ch == ')' -> {
                    tokens.add(ch.toString())
                    i++
                }
                else -> {
                    val start = i
                    while (i < n && !text[i].isWhitespace() && text[i] != '(' && text[i] != ')' && text[i] != '{') {
                        i++
                    }
                    val raw = text.substring(start, i)
                    // Separate embedded move number like "1.e4" or "12...Nf6"
                    val numPrefix = Regex("""^(\d+\.+)(.+)$""").matchEntire(raw)
                    if (numPrefix != null) {
                        tokens.add(numPrefix.groupValues[1])
                        tokens.add(numPrefix.groupValues[2])
                    } else {
                        tokens.add(raw)
                    }
                }
            }
        }
        return tokens
    }

    fun exportPgn(
        headers: Map<String, String>,
        initialFen: String,
        nodes: List<MoveNode>,
        rootChildren: List<Int>,
        result: String
    ): String {
        val sb = StringBuilder()
        val orderedHeaders = LinkedHashMap<String, String>()
        orderedHeaders["Event"] = headers["Event"] ?: "Zugzwang Match"
        orderedHeaders["Site"] = headers["Site"] ?: "Zugzwang: The Champions' Trial"
        orderedHeaders["Date"] = headers["Date"] ?: "2026.12.02"
        orderedHeaders["White"] = headers["White"] ?: "Player"
        orderedHeaders["Black"] = headers["Black"] ?: "Engine"
        orderedHeaders["Result"] = result
        for ((k, v) in headers) {
            if (!orderedHeaders.containsKey(k)) orderedHeaders[k] = v
        }
        if (initialFen != ChessPosition.START_FEN) {
            orderedHeaders["SetUp"] = "1"
            orderedHeaders["FEN"] = initialFen
        }

        for ((k, v) in orderedHeaders) {
            sb.append('[').append(k).append(" \"").append(v.replace("\"", "\\\"")).append("\"]\n")
        }
        sb.append('\n')

        val startPos = ChessPosition.fromFen(initialFen)
        val movetext = StringBuilder()
        writeLine(
            nodes = nodes,
            children = rootChildren,
            isBlackStart = startPos.turn == PieceColor.BLACK,
            startFullmove = startPos.fullmoveNumber,
            out = movetext
        )
        movetext.append(result)
        sb.append(movetext.toString().trim())
        return sb.toString()
    }

    private fun writeLine(
        nodes: List<MoveNode>,
        children: List<Int>,
        isBlackStart: Boolean,
        startFullmove: Int,
        out: StringBuilder
    ) {
        var curChildren = children
        var needMoveNumber = true
        var isBlack = isBlackStart
        var fullmove = startFullmove

        while (curChildren.isNotEmpty()) {
            val mainId = curChildren.first()
            val node = nodes[mainId]
            if (!isBlack) {
                out.append(fullmove).append(". ")
            } else if (needMoveNumber) {
                out.append(fullmove).append("... ")
            }
            out.append(node.san).append(' ')
            if (node.comment.isNotBlank()) {
                out.append('{').append(node.comment).append("} ")
                needMoveNumber = true
            } else {
                needMoveNumber = false
            }

            // Write variations branched at this ply
            for (vIdx in 1 until curChildren.size) {
                val varId = curChildren[vIdx]
                val varNode = nodes[varId]
                out.append("( ")
                val varIsBlack = isBlack
                if (!varIsBlack) {
                    out.append(fullmove).append(". ")
                } else {
                    out.append(fullmove).append("... ")
                }
                out.append(varNode.san).append(' ')
                if (varNode.comment.isNotBlank()) {
                    out.append('{').append(varNode.comment).append("} ")
                }
                val nextVarBlack = !varIsBlack
                val nextVarFull = if (varIsBlack) fullmove + 1 else fullmove
                writeLine(nodes, varNode.children, nextVarBlack, nextVarFull, out)
                out.append(") ")
                needMoveNumber = true
            }

            if (isBlack) fullmove++
            isBlack = !isBlack
            curChildren = node.children
        }
    }
}
