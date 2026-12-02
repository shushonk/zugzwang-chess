package com.example.data

enum class ChampionRank(
    val title: String,
    val minScore: Int,
    val minDistinctTrialsPassed: Int,
    val description: String
) {
    CLUB_PLAYER("Club Player", 0, 0, "Entry title. Prove accuracy and discipline across the Seven Trials."),
    CANDIDATE_MASTER("Candidate Master", 250, 2, "Pass at least 2 distinct trials with disciplined accuracy."),
    FIDE_MASTER("FIDE Master", 600, 3, "Pass at least 3 trials and sustain >78% ranked accuracy."),
    INTERNATIONAL_MASTER("International Master", 1050, 4, "Pass 4 trials with low blunder rate and Only-Move composure."),
    GRANDMASTER("Grandmaster", 1600, 5, "Master 5 trials including endgame & calculation gauntlets."),
    SUPER_GRANDMASTER("Super Grandmaster", 2300, 6, "Conquer 6 trials with elite accuracy (>86%) and streaks."),
    WORLD_CHAMPION("World Champion", 3200, 7, "Conquer all 7 trials without assistance, maintaining >90% accuracy.")
}

data class LadderProfileSummary(
    val rank: ChampionRank,
    val nextRank: ChampionRank?,
    val totalScore: Int,
    val progressToNext: Float,
    val distinctTrialsPassed: Int,
    val avgAccuracy: Double,
    val bestOnlyMoveStreak: Int,
    val dailyStreak: Int,
    val longestDailyStreak: Int,
    val peekCount: Int,
    val blunderCount: Int,
    val rankedAttemptsCount: Int,
    val perTrialBest: Map<Int, TrialBestSummary>
)

data class TrialBestSummary(
    val trialNumber: Int,
    val passed: Boolean,
    val distinction: Boolean,
    val bestAccuracy: Double,
    val attemptsCount: Int
)

object LadderRankCalculator {
    /**
     * Pure rank computation strictly from ranked (non-practice) trial results,
     * accuracy averages, and streaks. Zero score is awarded for mere playtime.
     */
    fun compute(
        attempts: List<LocalTrialAttemptEntity>,
        dailyResults: List<LocalDailyResultEntity>
    ): LadderProfileSummary {
        val ranked = attempts.filter { !it.practiceMode }
        val perTrialBest = (1..7).associateWith { num ->
            val list = ranked.filter { it.trialNumber == num }
            TrialBestSummary(
                trialNumber = num,
                passed = list.any { it.passed && !it.tabLeft && !it.peeked },
                distinction = list.any { it.distinction && !it.tabLeft && !it.peeked },
                bestAccuracy = list.filter { it.passed }.maxOfOrNull { it.accuracy }
                    ?: list.maxOfOrNull { it.accuracy } ?: 0.0,
                attemptsCount = list.size
            )
        }

        val distinctPassed = perTrialBest.values.count { it.passed }
        val distinctions = perTrialBest.values.count { it.distinction }

        val accuracySamples = ranked.filter { it.movesCount > 0 }.map { it.accuracy }
        val avgAccuracy = if (accuracySamples.isEmpty()) 0.0 else accuracySamples.average()

        val bestOnlyMoveStreak = ranked
            .filter { it.trialNumber == 3 && !it.tabLeft }
            .maxOfOrNull { it.movesCount } ?: 0

        val sortedDaily = dailyResults.sortedBy { it.dateKey }
        var curDaily = 0
        var longestDaily = 0
        for (d in sortedDaily) {
            if (d.passed && !d.tabLeft) {
                curDaily++
                if (curDaily > longestDaily) longestDaily = curDaily
            } else {
                curDaily = 0
            }
        }

        val peekCount = ranked.count { it.peeked }
        val blunderCount = ranked.sumOf { it.blunders }

        // Strict merit-only score formula
        val trialPoints = distinctPassed * 320 + distinctions * 180
        val accuracyBonus = if (avgAccuracy >= 75.0) ((avgAccuracy - 75.0) * 16.0).toInt() else 0
        val streakBonus = bestOnlyMoveStreak * 30 + longestDaily * 45
        val penalty = peekCount * 60 + blunderCount * 15
        val totalScore = (trialPoints + accuracyBonus + streakBonus - penalty).coerceAtLeast(0)

        val achievedRank = ChampionRank.entries.lastOrNull { rank ->
            totalScore >= rank.minScore &&
                distinctPassed >= rank.minDistinctTrialsPassed &&
                when (rank) {
                    ChampionRank.FIDE_MASTER -> avgAccuracy >= 78.0 || ranked.isEmpty()
                    ChampionRank.SUPER_GRANDMASTER -> avgAccuracy >= 86.0
                    ChampionRank.WORLD_CHAMPION -> avgAccuracy >= 90.0 && distinctions >= 2
                    else -> true
                }
        } ?: ChampionRank.CLUB_PLAYER

        val nextIdx = ChampionRank.entries.indexOf(achievedRank) + 1
        val nextRank = ChampionRank.entries.getOrNull(nextIdx)
        val progress = if (nextRank == null) {
            1f
        } else {
            val span = (nextRank.minScore - achievedRank.minScore).coerceAtLeast(1)
            ((totalScore - achievedRank.minScore).toFloat() / span).coerceIn(0f, 1f)
        }

        return LadderProfileSummary(
            rank = achievedRank,
            nextRank = nextRank,
            totalScore = totalScore,
            progressToNext = progress,
            distinctTrialsPassed = distinctPassed,
            avgAccuracy = avgAccuracy,
            bestOnlyMoveStreak = bestOnlyMoveStreak,
            dailyStreak = curDaily,
            longestDailyStreak = longestDaily,
            peekCount = peekCount,
            blunderCount = blunderCount,
            rankedAttemptsCount = ranked.size,
            perTrialBest = perTrialBest
        )
    }
}
