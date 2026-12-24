/*
Mental Math - Android app for practicing mental arithmetic
Copyright (C) 2025-2026 HeldDerTierwelt

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see https://www.gnu.org/licenses/gpl-3.0.md.
*/

package com.helddertierwelt.mentalmath

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.helddertierwelt.mentalmath.domain.game.GameConfig
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.game.calculateScore
import com.helddertierwelt.mentalmath.domain.result.GameResultInfoGenerator.getGameResultType
import com.helddertierwelt.mentalmath.domain.result.GameResultType
import com.helddertierwelt.mentalmath.domain.settings.LinkGame
import com.helddertierwelt.mentalmath.domain.settings.SettingsLinkUtil.createLink
import com.helddertierwelt.mentalmath.domain.settings.SettingsLinkUtil.deserialize
import com.helddertierwelt.mentalmath.domain.settings.SettingsLinkUtil.isValidQueryParameter
import com.helddertierwelt.mentalmath.domain.settings.SettingsLinkUtil.serialize
import com.helddertierwelt.mentalmath.domain.settings.SettingsState
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsLinkUtilTest {

    private val sharedGame = LinkGame(
        config = GameConfig(
            gameMode = GameMode.SURVIVAL,
            modeLimit = 3,
            operatorRanges = mapOf(
                Operation.ADDITION to 2..7,
                Operation.SUBTRACTION to 1..8,
                Operation.MULTIPLICATION to 3..6,
                Operation.DIVISION to 4..9
            ),
            seed = 1234567890123456789L
        ),
        challengerScore = 12.34f
    )

    private fun LinkGame.withConfig(change: GameConfig.() -> GameConfig) = copy(config = config.change())

    @Test
    fun sharedGameIsRestoredFromItsLink() {
        val link = serialize(sharedGame)

        assertTrue(isValidQueryParameter(link))
        assertEquals(sharedGame, deserialize(link))
    }

    @Test
    fun everyGameModeSurvivesTheLink() {
        GameMode.entries.forEach { gameMode ->
            val game = sharedGame.withConfig { copy(gameMode = gameMode) }

            assertEquals(game, deserialize(serialize(game)))
        }
    }

    @Test
    fun linksToATrainingAreAccepted() {
        val training = sharedGame.withConfig { copy(gameMode = GameMode.TRAINING) }.copy(challengerScore = null)
        val link = serialize(training)

        assertTrue(isValidQueryParameter(link))
        assertEquals(training, deserialize(link))
    }

    @Test
    fun linksToAMemoryGameAreAccepted() {
        val memory = sharedGame.withConfig { copy(gameMode = GameMode.MEMORY) }
        val link = serialize(memory)

        assertTrue(isValidQueryParameter(link))
        assertEquals(memory, deserialize(link))
    }

    @Test
    fun linksKeepTwoDecimalsOfTheScore() {
        GameMode.entries.forEach { gameMode ->
            val game = sharedGame.withConfig { copy(gameMode = gameMode) }.copy(challengerScore = 1009.8473f)
            val link = serialize(game)

            assertTrue(isValidQueryParameter(link))
            assertEquals(1009.8473f, requireNotNull(deserialize(link).challengerScore), 0.0001f)
        }
    }

    @Test
    fun equalTimedGamesAreADraw() {
        val score = calculateScore(GameMode.TIMED, correctAnswers = 80, totalAnswers = 90, activeTime = 180_000)
        val game = sharedGame.withConfig { copy(gameMode = GameMode.TIMED) }.copy(challengerScore = score)

        assertEquals(GameResultType.DRAW, getGameResultType(score, deserialize(serialize(game)).challengerScore))
    }

    @Test
    fun linksFromOlderAppVersionsStillWork() {
        assertEquals(sharedGame, deserialize("BHtj3zwNpd0UtN_H4rQS"))
    }

    @Test
    fun linkWithoutScoreIsReadAsNewGame() {
        val newGame = deserialize("I-4_l-blkgFwAAAq")

        assertEquals(GameMode.PROBLEMS, newGame.config.gameMode)
        assertEquals(1, newGame.config.modeLimit)
        assertEquals(mapOf(Operation.ADDITION to 1..2), newGame.config.operatorRanges)
        assertEquals(42L, newGame.config.seed)
        assertNull(newGame.challengerScore)
    }

    @Test
    fun newGameLinkIsWrittenWithoutScore() {
        val newGame = LinkGame(
            config = GameConfig(
                gameMode = GameMode.PROBLEMS,
                modeLimit = 1,
                operatorRanges = mapOf(Operation.ADDITION to 1..2),
                seed = 42L
            ),
            challengerScore = null
        )

        assertEquals("I-4_l-blkgFwAAAq", serialize(newGame))
    }

    @Test
    fun newGameLinkIsCreatedFromSettings() {
        val settings = SettingsState(
            gameMode = GameMode.PROBLEMS,
            limit = 1,
            isAdditionEnabled = true,
            additionRange = 1..2,
            isSubtractionEnabled = false,
            subtractionRange = 5..9
        )

        val config = requireNotNull(settings.toGameConfig(seed = 42L))
        val link = createLink(LinkGame(config, challengerScore = null))

        assertEquals("https://mental-math.codeberg.page/app?s=I-4_l-blkgFwAAAq", link)
    }

    @Test
    fun invalidLinksAreRejected() {
        val invalidLinks = listOf(
            "",
            "not-a-link",
            serialize(sharedGame.withConfig { copy(modeLimit = 7) }),
            serialize(sharedGame.withConfig { copy(operatorRanges = operatorRanges + (Operation.ADDITION to 8..2)) }),
            serialize(sharedGame.withConfig { copy(operatorRanges = emptyMap()) })
        )

        invalidLinks.forEach { link ->
            assertFalse("Link should be rejected: $link", isValidQueryParameter(link))
        }
    }
}
