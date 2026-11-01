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

const val TRAINING_UNLIMITED_RETRIES_LIMIT = 5
const val TRAINING_MAX_PROBLEMS = 100

data class AttemptInfo(
    val attempt: Int,
    val isLastAttempt: Boolean
)

// a modeLimit of 1 to 4 allows 0 to 3 retries per problem, 5 allows unlimited retries
fun hasRetryLeft(attempt: Int, modeLimit: Int): Boolean {
    return modeLimit >= TRAINING_UNLIMITED_RETRIES_LIMIT || attempt < modeLimit
}

fun retriesText(modeLimit: Int): String {
    return if (modeLimit >= TRAINING_UNLIMITED_RETRIES_LIMIT) "∞" else "${modeLimit - 1}"
}

fun calculateAttempts(solvedProblems: List<SolvedProblem>, modeLimit: Int): List<AttemptInfo> {
    val attempts = mutableListOf<Int>()

    solvedProblems.forEachIndexed { index, problem ->
        val previous = solvedProblems.getOrNull(index - 1)
        val isRetry = previous != null &&
            previous.status == ProblemStatus.INCORRECT &&
            previous.operand1 == problem.operand1 &&
            previous.operator == problem.operator &&
            previous.operand2 == problem.operand2 &&
            hasRetryLeft(attempts.last(), modeLimit)

        attempts += if (isRetry) attempts.last() + 1 else 1
    }

    return attempts.mapIndexed { index, attempt ->
        AttemptInfo(
            attempt = attempt,
            isLastAttempt = index == attempts.lastIndex || attempts[index + 1] == 1
        )
    }
}

// a problem the training was ended on, with retries still left, is not completed
fun countProblems(solvedProblems: List<SolvedProblem>, modeLimit: Int): Int {
    val attempts = calculateAttempts(solvedProblems, modeLimit)
    val problems = attempts.count { it.isLastAttempt }
    val isLastProblemOpen = solvedProblems.lastOrNull()?.status == ProblemStatus.INCORRECT &&
        hasRetryLeft(attempts.last().attempt, modeLimit)

    return if (isLastProblemOpen) problems - 1 else problems
}
