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

package com.helddertierwelt.mentalmath.domain.game

object GameLimits {

    val MODE_LIMIT_RANGE = 1..5
    const val PROBLEMS_PER_LIMIT = 10
    const val TIMED_MINUTES_PER_LIMIT = 1
    const val SURVIVAL_SECONDS_PER_LIMIT = 20
    const val SURVIVAL_MAX_PROBLEMS = 100
    const val MEMORY_MILLIS_PER_DIGIT_PER_LIMIT = 500L
    const val MEMORY_MAX_PROBLEMS = 100
    const val TRAINING_UNLIMITED_RETRIES_LIMIT = 5
    const val TRAINING_MAX_PROBLEMS = 100
    const val LIVES = 3
    const val SCORE_NO_BONUS_SECONDS = 100
}
