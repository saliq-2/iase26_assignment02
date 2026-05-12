package de.seuhd.worldcup

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertEquals

class BettingServiceTest {

    private fun match(id: Int, home: String, away: String, hs: Int?, aws: Int?) =
        Match(
            matchId = id,
            round = "Matchday 1",
            date = "2026-06-01",
            homeTeam = home,
            awayTeam = away,
            homeScore = hs,
            awayScore = aws,
            ground = "Test Stadium"
        )

    @BeforeTest
    fun resetBets() {
        BettingService.clear()
    }

    // ── evaluateBonus ──────────────────────────────────────────────────────────

    @Test
    fun `evaluateBonus awards 3 points for an exact score prediction`() {
//        TODO("implement test")
        val matches: List<Match> = listOf(
            match(0, "HD", "MA", 5, 1)
        )
        // Correct prediction and score
        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 5,
                predictedAwayScore = 1
            )
        )

        val points = BettingService.evaluateBonus(matches)
        assertEquals(points, 3)
    }

    @Test
    fun `evaluateBonus awards 1 point for correct outcome without exact score`() {
//        TODO("implement test")

        val matches: List<Match> = listOf(
            match(0, "HD", "MA", 5, 1),
            match(2,"M", "MA", 2, 3),
            match(3,"HD","B",4, 2)
        )

        // Correct prediction no score given
        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = null,
                predictedAwayScore = null
            )
        )
        BettingService.placeBet(
            Bet(
                matchId = 2,
                prediction = Prediction.AWAY_WIN,
                predictedHomeScore = 2,
                predictedAwayScore = 5
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 3,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 4,
                predictedAwayScore = 1
            )
        )

        val points = BettingService.evaluateBonus(matches)
        assertEquals(points, 3)

    }

    @Test
    fun `evaluateBonus awards 0 points for a wrong prediction`() {
//        TODO("implement test")

        val matches: List<Match> = listOf(
            match(0, "HD", "MA", 5, 1)
        )

        // Incorrect prediction
        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.DRAW,
                predictedHomeScore = 0,
                predictedAwayScore = 0
            )
        )

        val points = BettingService.evaluateBonus(matches)
        assertEquals(points, 0)
    }

    @Test
    fun `evaluateBonus ignores unplayed matches`() {
//        TODO("implement test")

        val matches: List<Match> = listOf(
            match(0, "HD", "MA", null, null),
            match(2,"M", "MA", 5, null),
            match(3,"HD","B",null, 2)
        )

        // Match not played
        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 5,
                predictedAwayScore = 1
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 2,
                prediction = Prediction.DRAW,
                predictedHomeScore = 3,
                predictedAwayScore = 3
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 3,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 3,
                predictedAwayScore = 2
            )
        )

        val points = BettingService.evaluateBonus(matches)
        assertEquals(points, 0)
    }

    // ── removeBet ─────────────────────────────────────────────────────────────

    @Test
    fun `removeBet removes an existing bet so it no longer affects evaluation`() {
//        TODO("implement test")

        val matches: List<Match> = listOf(
            match(0, "HD", "MA", 5, 1),
            match(1, "B", "M", 2, 3),
            match(2,"M", "MA", 5, null),
            match(3,"HD","B",null, 2)
        )

        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.AWAY_WIN,
                predictedHomeScore = 1,
                predictedAwayScore = 5
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 1,
                prediction = Prediction.AWAY_WIN,
                predictedHomeScore = 2,
                predictedAwayScore = 3
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 2,
                prediction = Prediction.DRAW,
                predictedHomeScore = 3,
                predictedAwayScore = 3
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 3,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 3,
                predictedAwayScore = 2
            )
        )

        BettingService.removeBet(1)

        var results = BettingService.evaluate(matches)
        results = BettingService.evaluate(matches)
        assertEquals(results.correct, 0)
        assertEquals(results.evaluated, 1)
    }

    @Test
    fun `removeBet does nothing when no bet exists for that matchId`() {
//        TODO("implement test")
        val matches: List<Match> = listOf(
            match(0, "HD", "MA", 5, 1),
            match(1, "B", "M", 2, 3)
        )

        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 5,
                predictedAwayScore = 1
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 1,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 3,
                predictedAwayScore = 1
            )
        )

        BettingService.removeBet(2)

        val results = BettingService.evaluate(matches)
        assertEquals(results.correct, 1)
        assertEquals(results.evaluated, 2)
    }

    // ── changeBet ─────────────────────────────────────────────────────────────

    @Test
    fun `changeBet updates the prediction for an existing bet`() {
//        TODO("implement test")

        val matches: List<Match> = listOf(
            match(0, "HD", "MA", 5, 1),
            match(1, "B", "M", 2, 3)
        )

        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 5,
                predictedAwayScore = 1
            )
        )

        BettingService.placeBet(
            Bet(
                matchId = 1,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 3,
                predictedAwayScore = 1
            )
        )
        BettingService.changeBet(
            Bet(
                matchId = 1,
                prediction = Prediction.AWAY_WIN,
                predictedHomeScore = 2,
                predictedAwayScore = 3
            )
        )

        val results = BettingService.evaluate(matches)
        assertEquals(results.correct, 2)
        assertEquals(results.evaluated, 2)
    }

    @Test
    fun `changeBet throws when no bet exists for that matchId`() {
//        TODO("implement test")

        BettingService.placeBet(
            Bet(
                matchId = 0,
                prediction = Prediction.HOME_WIN,
                predictedHomeScore = 5,
                predictedAwayScore = 1
            )
        )

        assertFailsWith<IllegalArgumentException> {
            BettingService.changeBet(
                Bet(
                    matchId = 1,
                    prediction = Prediction.AWAY_WIN,
                    predictedHomeScore = 2,
                    predictedAwayScore = 3
                )
            )
        }
    }
}