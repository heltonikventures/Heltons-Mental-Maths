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

package com.helddertierwelt.mentalmath.domain.settings

import android.util.Base64
import android.util.Log
import com.helddertierwelt.mentalmath.domain.game.GameConfig
import com.helddertierwelt.mentalmath.domain.game.GameLimits
import com.helddertierwelt.mentalmath.domain.game.Operation
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import java.math.BigInteger
import java.util.Locale
import kotlin.math.roundToInt

object SettingsLinkUtil {

    private const val LINK_PREFIX = "https://mental-math.codeberg.page/app?s="

    private val LINK_OPERATION_ORDER = listOf(
        Operation.ADDITION,
        Operation.SUBTRACTION,
        Operation.MULTIPLICATION,
        Operation.DIVISION
    )

    fun createLink(linkGame: LinkGame): String {
        return LINK_PREFIX + serialize(linkGame)
    }

    fun serialize(linkGame: LinkGame): String {
        val config = linkGame.config
        val settingsStringByteArray = buildList {
            add(
                when (config.gameMode) {
                    GameMode.TIMED -> "0"
                    GameMode.PROBLEMS -> "1"
                    GameMode.SURVIVAL -> "2"
                    GameMode.MEMORY -> "3"
                    GameMode.TRAINING -> "4"
                }
            )
            add(config.modeLimit.toString())
            // a disabled operation is written as 0 to 0
            LINK_OPERATION_ORDER.forEach { operation ->
                val range = config.operatorRanges[operation]
                add((range?.first ?: 0).toString())
                add((range?.last ?: 0).toString())
            }
            add("%019d".format(Locale.ENGLISH, config.seed))
            if (linkGame.challengerScore != null) {
                add("%08d".format(Locale.ENGLISH, (linkGame.challengerScore * 10_000).roundToInt()))
            }
        }.joinToString("").toBigInteger().toByteArray()

        val encoded = Base64.encodeToString(settingsStringByteArray, Base64.URL_SAFE or Base64.NO_WRAP)
        return encoded
    }

    fun deserialize(encoded: String): LinkGame {
        val byteArray = Base64.decode(encoded, Base64.URL_SAFE or Base64.NO_WRAP)
        val rawString = BigInteger(byteArray).toString()
        val bigIntString = when (rawString.length) {
            in 28..29 -> rawString.padStart(29, '0') // without score
            in 34..35 -> rawString.padStart(35, '0') // with score from version 31 or older
            in 36..37 -> rawString.padStart(37, '0') // with score and two decimals
            else -> rawString
        }

        val challengerScore = when (bigIntString.length) {
            35 -> bigIntString.substring(29, 35).toInt() / 100f
            37 -> bigIntString.substring(29, 37).toInt() / 10_000f
            else -> null
        }

        // the ranges start at index 2, two digits per operation, a disabled operation is 0 to 0
        val operatorRanges = buildMap {
            LINK_OPERATION_ORDER.forEachIndexed { index, operation ->
                val start = bigIntString[2 + index * 2].digitToInt()
                val end = bigIntString[3 + index * 2].digitToInt()
                if (start != 0 && end != 0) {
                    put(operation, start..end)
                }
            }
        }

        val config = GameConfig(
            gameMode = when (bigIntString[0]) {
                '0' -> GameMode.TIMED
                '1' -> GameMode.PROBLEMS
                '2' -> GameMode.SURVIVAL
                '3' -> GameMode.MEMORY
                '4' -> GameMode.TRAINING
                else -> GameMode.PROBLEMS
            },
            modeLimit = bigIntString[1].digitToInt(),
            operatorRanges = operatorRanges,
            seed = bigIntString.substring(10, 29).toLong()
        )

        return LinkGame(
            config = config,
            challengerScore = challengerScore
        )
    }

    fun isValidQueryParameter(settingsString: String): Boolean {
        try {
            Log.d("SettingsLinkUtil", "Input: $settingsString")
            val byteArray = Base64.decode(settingsString, Base64.URL_SAFE or Base64.NO_WRAP)
            val rawString = BigInteger(byteArray).toString()
            val bigIntString = when (rawString.length) {
                in 28..29 -> rawString.padStart(29, '0')
                in 34..35 -> rawString.padStart(35, '0')
                in 36..37 -> rawString.padStart(37, '0')
                else -> return false
            }
            Log.d("SettingsLinkUtil", "bigIntString: $bigIntString")

            val gameMode = bigIntString.take(1)
            Log.d("SettingsLinkUtil", "gameMode: $gameMode")
            if (gameMode !in setOf("0", "1", "2", "3", "4")) return false

            val modeLimit = bigIntString[1].digitToInt()
            Log.d("SettingsLinkUtil", "modeLimit: $modeLimit")
            if (modeLimit !in GameLimits.MODE_LIMIT_RANGE) return false

            val addStart = bigIntString[2].digitToInt()
            val addEnd = bigIntString[3].digitToInt()
            Log.d("SettingsLinkUtil", "addStart: $addStart, addEnd: $addEnd")
            if (addStart !in 0..9 || addEnd !in 0..9 || addStart > addEnd) return false

            val subStart = bigIntString[4].digitToInt()
            val subEnd = bigIntString[5].digitToInt()
            Log.d("SettingsLinkUtil", "subStart: $subStart, subEnd: $subEnd")
            if (subStart !in 0..9 || subEnd !in 0..9 || subStart > subEnd) return false

            val mulStart = bigIntString[6].digitToInt()
            val mulEnd = bigIntString[7].digitToInt()
            Log.d("SettingsLinkUtil", "mulStart: $mulStart, mulEnd: $mulEnd")
            if (mulStart !in 0..9 || mulEnd !in 0..9 || mulStart > mulEnd) return false

            val divStart = bigIntString[8].digitToInt()
            val divEnd = bigIntString[9].digitToInt()
            Log.d("SettingsLinkUtil", "divStart: $divStart, divEnd: $divEnd")
            if (divStart !in 0..9 || divEnd !in 0..9 || divStart > divEnd) return false

            if (addStart == 0 && subStart == 0 && mulStart == 0 && divStart == 0) return false

            val seed = bigIntString.substring(10, 29)
            Log.d("SettingsLinkUtil", "seed: $seed")
            if (seed.toLongOrNull() == null) return false

            if (bigIntString.length == 35) {
                val scoreRaw = bigIntString.substring(29, 35).toInt()
                val score = scoreRaw / 100f
                Log.d("SettingsLinkUtil", "scoreRaw: $scoreRaw, score: $score")
                if (score !in 0f..9999.99f) return false
            }

            return true
        } catch (e: Exception) {
            Log.e("SettingsLinkUtil", "Exception: ${e.message}", e)
            return false
        }
    }
}