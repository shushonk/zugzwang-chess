package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ImportedOnlineGame(
    val id: String,
    val source: String,
    val whiteName: String,
    val blackName: String,
    val result: String,
    val dateLabel: String,
    val timeControl: String,
    val pgn: String
)

class NetworkGameImporter {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchLichessGames(username: String, max: Int = 20): Result<List<ImportedOnlineGame>> =
        withContext(Dispatchers.IO) {
            val cleanUser = username.trim()
            if (cleanUser.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Enter a Lichess username."))
            }
            val url = "https://lichess.org/api/games/user/$cleanUser?max=$max&pgnInJson=true"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/x-ndjson")
                .header("User-Agent", "ZugzwangAndroid/1.0")
                .build()
            runCatching {
                client.newCall(req).execute().use { resp ->
                    if (resp.code == 404) error("Lichess user '$cleanUser' not found.")
                    if (resp.code == 429) error("Lichess rate limit reached. Wait a moment or paste PGN manually.")
                    if (!resp.isSuccessful) error("Lichess returned HTTP ${resp.code}. You can paste PGN manually.")
                    val body = resp.body?.string().orEmpty()
                    val list = mutableListOf<ImportedOnlineGame>()
                    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    for (line in body.lines()) {
                        val trimmed = line.trim()
                        if (trimmed.isEmpty()) continue
                        val obj = JSONObject(trimmed)
                        val id = obj.optString("id", "lichess_${list.size}")
                        val pgn = obj.optString("pgn", "")
                        if (pgn.isBlank()) continue
                        val players = obj.optJSONObject("players")
                        val wObj = players?.optJSONObject("white")
                        val bObj = players?.optJSONObject("black")
                        val wName = wObj?.optJSONObject("user")?.optString("name")
                            ?: "White (${wObj?.optInt("rating", 0) ?: "?"})"
                        val bName = bObj?.optJSONObject("user")?.optString("name")
                            ?: "Black (${bObj?.optInt("rating", 0) ?: "?"})"
                        val winner = obj.optString("winner", "")
                        val result = when (winner) {
                            "white" -> "1-0"
                            "black" -> "0-1"
                            else -> if (obj.optString("status") == "draw" || obj.optString("status") == "stalemate") "1/2-1/2" else "*"
                        }
                        val createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        val speed = obj.optString("speed", "standard")
                        list.add(
                            ImportedOnlineGame(
                                id = "li_$id",
                                source = "Lichess",
                                whiteName = wName,
                                blackName = bName,
                                result = result,
                                dateLabel = fmt.format(Date(createdAt)),
                                timeControl = speed,
                                pgn = pgn
                            )
                        )
                    }
                    list
                }
            }
        }

    suspend fun fetchChessComGames(username: String, max: Int = 20): Result<List<ImportedOnlineGame>> =
        withContext(Dispatchers.IO) {
            val cleanUser = username.trim().lowercase()
            if (cleanUser.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Enter a Chess.com username."))
            }
            runCatching {
                val archivesReq = Request.Builder()
                    .url("https://api.chess.com/pub/player/$cleanUser/games/archives")
                    .header("User-Agent", "ZugzwangAndroid/1.0")
                    .build()
                val archiveUrls = client.newCall(archivesReq).execute().use { resp ->
                    if (resp.code == 404) error("Chess.com user '$cleanUser' not found.")
                    if (!resp.isSuccessful) error("Chess.com returned HTTP ${resp.code}. Paste PGN manually if unavailable.")
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val arr = json.optJSONArray("archives") ?: error("No game archives found for '$cleanUser'.")
                    (0 until arr.length()).map { arr.getString(it) }
                }
                if (archiveUrls.isEmpty()) return@runCatching emptyList()
                val latestUrl = archiveUrls.last()
                val gamesReq = Request.Builder()
                    .url(latestUrl)
                    .header("User-Agent", "ZugzwangAndroid/1.0")
                    .build()
                client.newCall(gamesReq).execute().use { resp ->
                    if (!resp.isSuccessful) error("Chess.com archive returned HTTP ${resp.code}.")
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val gamesArr = json.optJSONArray("games") ?: return@use emptyList()
                    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val out = mutableListOf<ImportedOnlineGame>()
                    val startIdx = (gamesArr.length() - max).coerceAtLeast(0)
                    for (i in (gamesArr.length() - 1) downTo startIdx) {
                        val g = gamesArr.getJSONObject(i)
                        val pgn = g.optString("pgn", "")
                        if (pgn.isBlank()) continue
                        val white = g.optJSONObject("white")
                        val black = g.optJSONObject("black")
                        val wName = white?.optString("username", "White") ?: "White"
                        val bName = black?.optString("username", "Black") ?: "Black"
                        val wRes = white?.optString("result", "") ?: ""
                        val bRes = black?.optString("result", "") ?: ""
                        val result = when {
                            wRes == "win" -> "1-0"
                            bRes == "win" -> "0-1"
                            else -> "1/2-1/2"
                        }
                        val endTime = g.optLong("end_time", System.currentTimeMillis() / 1000L) * 1000L
                        val tc = g.optString("time_control", "-")
                        out.add(
                            ImportedOnlineGame(
                                id = "cc_${g.optString("uuid", "$i")}",
                                source = "Chess.com",
                                whiteName = wName,
                                blackName = bName,
                                result = result,
                                dateLabel = fmt.format(Date(endTime)),
                                timeControl = tc,
                                pgn = pgn
                            )
                        )
                    }
                    out
                }
            }
        }
}
