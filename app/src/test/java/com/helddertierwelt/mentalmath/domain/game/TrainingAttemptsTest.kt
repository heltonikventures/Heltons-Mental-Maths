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

import org.junit.Assert.assertEquals
import org.junit.Test

class TrainingAttemptsTest {

    private fun answer(status: ProblemStatus, operand1: Int = 2) = SolvedProblem(
        operand1 = operand1,
        operator = Operation.ADDITION,
        operand2 = 1,
        userInput = "",
        status = status
    )

    private val correct = answer(ProblemStatus.CORRECT)
    private val wrong = answer(ProblemStatus.INCORRECT)
    private val skipped = answer(ProblemStatus.SKIPPED)

    private fun attemptNumbers(answers: List<SolvedProblem>, modeLimit: Int) =
        calculateAttempts(answers, modeLimit).map { it.attempt }

    private fun lastAttempts(answers: List<SolvedProblem>, modeLimit: Int) =
        calculateAttempts(answers, modeLimit).map { it.isLastAttempt }

    @Test
    fun `without retries every answer is its own problem`() {
        val answers = listOf(wrong, wrong, correct)

        assertEquals(listOf(1, 1, 1), attemptNumbers(answers, modeLimit = 1))
        assertEquals(listOf(true, true, true), lastAttempts(answers, modeLimit = 1))
        assertEquals(3, countProblems(answers, modeLimit = 1))
    }

    @Test
    fun `wrong answers before the correct one belong to the same problem`() {
        val answers = listOf(wrong, wrong, correct)

        assertEquals(listOf(1, 2, 3), attemptNumbers(answers, modeLimit = 3))
        assertEquals(listOf(false, false, true), lastAttempts(answers, modeLimit = 3))
        assertEquals(1, countProblems(answers, modeLimit = 3))
    }

    @Test
    fun `the same problem counts as new after the retries are used up`() {
        val answers = listOf(wrong, wrong, wrong, wrong)

        assertEquals(listOf(1, 2, 3, 1), attemptNumbers(answers, modeLimit = 3))
        assertEquals(listOf(false, false, true, true), lastAttempts(answers, modeLimit = 3))
    }

    @Test
    fun `unlimited retries stay one problem`() {
        val answers = List(150) { wrong } + correct

        assertEquals((1..151).toList(), attemptNumbers(answers, modeLimit = 5))
        assertEquals(1, countProblems(answers, modeLimit = 5))
    }

    @Test
    fun `a skip ends the problem`() {
        val answers = listOf(wrong, skipped, skipped)

        assertEquals(listOf(1, 2, 1), attemptNumbers(answers, modeLimit = 5))
        assertEquals(listOf(false, true, true), lastAttempts(answers, modeLimit = 5))
        assertEquals(2, countProblems(answers, modeLimit = 5))
    }

    @Test
    fun `a correct answer ends the problem even if the next one is the same`() {
        assertEquals(listOf(1, 1), attemptNumbers(listOf(correct, correct), modeLimit = 5))
    }

    @Test
    fun `another problem starts a new attempt`() {
        val answers = listOf(wrong, answer(ProblemStatus.INCORRECT, operand1 = 3))

        assertEquals(listOf(1, 1), attemptNumbers(answers, modeLimit = 5))
    }

    @Test
    fun `a problem the training was ended on is shown as last attempt but not completed`() {
        val answers = listOf(correct, wrong)

        assertEquals(listOf(true, true), lastAttempts(answers, modeLimit = 3))
        assertEquals(1, countProblems(answers, modeLimit = 3))
    }

    @Test
    fun `no completed problem after only one wrong answer`() {
        assertEquals(0, countProblems(listOf(wrong), modeLimit = 3))
    }

    @Test
    fun `a wrong answer without retries left completes the problem`() {
        assertEquals(1, countProblems(listOf(wrong, wrong), modeLimit = 2))
    }

    @Test
    fun `no answers give no problems`() {
        assertEquals(emptyList<AttemptInfo>(), calculateAttempts(emptyList(), modeLimit = 3))
        assertEquals(0, countProblems(emptyList(), modeLimit = 3))
    }

    @Test
    fun `limit is shown as number of retries`() {
        assertEquals(listOf("0", "1", "2", "3", "∞"), (1..5).map { retriesText(it) })
    }
}
