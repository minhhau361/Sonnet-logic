package com.sonnetlogic.app.logic

import kotlin.math.roundToInt
import kotlin.random.Random

enum class Side(val label: String) {
    TAI("Tai"),
    XIU("Xiu")
}

data class ScoreBreakdown(
    val tai: Double,
    val xiu: Double
)

data class HistoryRates(
    val tai: Double,
    val xiu: Double
)

data class Prediction(
    val firstPercent: Int,
    val secondPercent: Int,
    val pick: Side = Side.TAI,
    val taiPct: Double = 50.0,
    val xiuPct: Double = 50.0,
    val score: ScoreBreakdown = ScoreBreakdown(1.0, 1.0),
    val historyPct: HistoryRates = HistoryRates(50.0, 50.0),
    val windowSize: Int = 0,
    val patternSignal: String = "none",
    val reversionSide: String = "none",
    val tieBrokenRandom: Boolean = false
) {
    val firstText: String get() = "%.1f%%".format(xiuPct)
    val secondText: String get() = "%.1f%%".format(taiPct)
}

object PredictionEngine {
    const val MIN_SESSIONS = 10

    fun label(total: Int): Side = if (total >= 11) Side.TAI else Side.XIU

    fun tokensToLabels(history: List<String>): List<Side> {
        val out = ArrayList<Side>(history.size)
        for (item in history) {
            when (item.trim().uppercase()) {
                "H", "TAI", "TÀI", "1" -> out.add(Side.TAI)
                "L", "XIU", "XỈU", "0" -> out.add(Side.XIU)
            }
        }
        return out
    }

    fun historyStats(totals: List<Int>): HistoryRates {
        if (totals.isEmpty()) return HistoryRates(0.0, 0.0)
        val tai = totals.count { label(it) == Side.TAI }
        val n = totals.size.toDouble()
        return HistoryRates(
            tai = (tai / n) * 100.0,
            xiu = ((totals.size - tai) / n) * 100.0
        )
    }

    private fun historyStatsFromLabels(labels: List<Side>): HistoryRates {
        if (labels.isEmpty()) return HistoryRates(0.0, 0.0)
        val tai = labels.count { it == Side.TAI }
        val n = labels.size.toDouble()
        return HistoryRates(
            tai = (tai / n) * 100.0,
            xiu = ((labels.size - tai) / n) * 100.0
        )
    }

    private fun predictCore(
        allLabels: List<Side>,
        nextBoolean: () -> Boolean = { Random.nextBoolean() }
    ): Prediction? {
        if (allLabels.size < MIN_SESSIONS) return null

        val labels = if (allLabels.size > 100) allLabels.takeLast(100) else allLabels
        var taiScore = 1.0
        var xiuScore = 1.0

        // 1. Xu hướng gần đây (ván mới trọng số cao hơn)
        val recent = if (labels.size > 10) labels.takeLast(10) else labels
        for (i in recent.indices) {
            val weight = (i + 1) * 0.1
            if (recent[i] == Side.TAI) taiScore += weight else xiuScore += weight
        }

        // 2. Cầu bệt / cầu đảo ở 4 ván cuối
        var patternSignal = "none"
        val tail = if (labels.size > 4) labels.takeLast(4) else labels
        if (tail.size >= 3) {
            val allSame = tail.all { it == tail[0] }
            val allAlt = (0 until tail.size - 1).all { tail[it] != tail[it + 1] }
            if (allSame) {
                if (tail.last() == Side.TAI) taiScore += 1.0 else xiuScore += 1.0
                patternSignal = "streak"
            } else if (allAlt) {
                val other = if (tail.last() == Side.TAI) Side.XIU else Side.TAI
                if (other == Side.TAI) taiScore += 1.0 else xiuScore += 1.0
                patternSignal = "alternate"
            }
        }

        // 3. Hồi quy về trung bình
        val taiCount = labels.count { it == Side.TAI }
        val xiuCount = labels.size - taiCount
        var reversionSide = "none"
        if (labels.size >= 20) {
            val taiLow = taiCount.toDouble() / labels.size.toDouble() < 0.45
            val xiuLow = xiuCount.toDouble() / labels.size.toDouble() < 0.45
            if (taiLow) taiScore += 0.5
            if (xiuLow) xiuScore += 0.5
            reversionSide = when {
                taiLow && xiuLow -> "both"
                taiLow -> "Tai"
                xiuLow -> "Xiu"
                else -> "none"
            }
        }

        val totalScore = taiScore + xiuScore
        val taiPct = (taiScore / totalScore) * 100.0
        val xiuPct = (xiuScore / totalScore) * 100.0

        val tieBrokenRandom: Boolean
        val pick: Side
        if (taiPct == xiuPct) {
            pick = if (nextBoolean()) Side.TAI else Side.XIU
            tieBrokenRandom = true
        } else {
            pick = if (taiPct > xiuPct) Side.TAI else Side.XIU
            tieBrokenRandom = false
        }

        val firstPercent = xiuPct.roundToInt().coerceIn(0, 100)
        val secondPercent = 100 - firstPercent

        return Prediction(
            firstPercent = firstPercent,
            secondPercent = secondPercent,
            pick = pick,
            taiPct = taiPct,
            xiuPct = xiuPct,
            score = ScoreBreakdown(taiScore, xiuScore),
            historyPct = historyStatsFromLabels(allLabels),
            windowSize = labels.size,
            patternSignal = patternSignal,
            reversionSide = reversionSide,
            tieBrokenRandom = tieBrokenRandom
        )
    }

    fun predictFromTotals(
        totals: List<Int>,
        nextBoolean: () -> Boolean = { Random.nextBoolean() }
    ): Prediction? = predictCore(totals.map { label(it) }, nextBoolean)

    @JvmStatic
    fun predict(
        history: List<String>,
        nextBoolean: () -> Boolean = { Random.nextBoolean() }
    ): Prediction? = predictCore(tokensToLabels(history), nextBoolean)
}
