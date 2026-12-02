package com.example.engine

import com.example.chess.ChessPosition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Promise/suspend-based EngineClient exposing init(), setStrength(), bestMove(),
 * analyse(), evaluate(), stop(), and usingFallback status.
 *
 * Because Stockfish WASM/native binaries are not bundled in the container APK,
 * EngineClient automatically activates the built-in ZugzwangSearchEngine fallback
 * and surfaces EngineStatus.LightweightFallback so all modes remain playable.
 */
class EngineClient {
    private val searchEngine = ZugzwangSearchEngine()
    private val mutex = Mutex()

    private val _status = MutableStateFlow<EngineStatus>(EngineStatus.Initializing)
    val status: StateFlow<EngineStatus> = _status.asStateFlow()

    var usingFallback: Boolean = true
        private set

    var currentElo: Int = 2000
        private set

    private var activeSearchJob: Job? = null

    suspend fun init() = withContext(Dispatchers.Default) {
        if (_status.value is EngineStatus.LightweightFallback) return@withContext
        // Attempted native UCI Stockfish lookup -> not bundled in APK; switch to built-in fallback
        usingFallback = true
        _status.value = EngineStatus.LightweightFallback(
            reason = "Lightweight engine active: certification and review are approximate"
        )
    }

    fun setStrength(elo: Int) {
        currentElo = elo.coerceIn(400, 3200)
    }

    fun stop() {
        searchEngine.requestStop()
        activeSearchJob?.cancel()
        activeSearchJob = null
    }

    suspend fun bestMove(
        fen: String,
        movetimeMs: Long = 900L,
        depth: Int = 5,
        chess960: Boolean = false,
        fogMode: Boolean = false
    ): BestMoveResult? = withContext(Dispatchers.Default) {
        init()
        stop()
        mutex.withLock {
            try {
                val pos = ChessPosition.fromFen(fen, chess960 = chess960)
                searchEngine.searchBestMove(
                    position = pos,
                    elo = currentElo,
                    movetimeMs = movetimeMs,
                    maxDepth = depth,
                    fogMode = fogMode
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    suspend fun analyse(
        fen: String,
        multipv: Int = 3,
        depth: Int = 6,
        movetimeMs: Long = 2200L,
        chess960: Boolean = false,
        onInfo: (List<EngineLine>) -> Unit = {}
    ): List<EngineLine> = withContext(Dispatchers.Default) {
        init()
        stop()
        mutex.withLock {
            val pos = ChessPosition.fromFen(fen, chess960 = chess960)
            searchEngine.analyseLines(
                position = pos,
                multipv = multipv,
                maxDepth = depth,
                movetimeMs = movetimeMs,
                fogMode = false,
                onDepthComplete = onInfo
            )
        }
    }

    suspend fun evaluate(
        fen: String,
        depth: Int = 5,
        movetimeMs: Long = 650L,
        chess960: Boolean = false
    ): EngineEval? = withContext(Dispatchers.Default) {
        init()
        mutex.withLock {
            val pos = ChessPosition.fromFen(fen, chess960 = chess960)
            val lines = searchEngine.analyseLines(
                position = pos,
                multipv = 1,
                maxDepth = depth,
                movetimeMs = movetimeMs,
                fogMode = false
            )
            val top = lines.firstOrNull() ?: return@withLock null
            EngineEval(
                cpWhite = top.cpWhite,
                mateIn = top.mateIn,
                bestUci = top.pvUci.firstOrNull() ?: "",
                bestSan = top.pvSan.firstOrNull() ?: "",
                pvUci = top.pvUci,
                pvSan = top.pvSan,
                depth = top.depth,
                nodes = 0L
            )
        }
    }
}
