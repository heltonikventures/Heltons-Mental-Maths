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

import android.os.Parcel
import android.os.Parcelable
import com.helddertierwelt.mentalmath.domain.settings.enums.FormMode
import com.helddertierwelt.mentalmath.domain.settings.enums.GameMode
import com.helddertierwelt.mentalmath.domain.settings.enums.InputDirectionMode
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.TypeParceler
import java.time.OffsetDateTime

// IntRange is not Parcelable, so it is written as its first and last value
object IntRangeParceler : Parceler<IntRange> {
    override fun create(parcel: Parcel): IntRange {
        val first = parcel.readInt()
        val last = parcel.readInt()
        return first..last
    }

    override fun IntRange.write(parcel: Parcel, flags: Int) {
        parcel.writeInt(first)
        parcel.writeInt(last)
    }
}

object OffsetDateTimeParceler : Parceler<OffsetDateTime?> {
    override fun create(parcel: Parcel): OffsetDateTime? {
        val value = parcel.readString()
        return if (value == null) null else OffsetDateTime.parse(value)
    }

    override fun OffsetDateTime?.write(parcel: Parcel, flags: Int) {
        parcel.writeString(this?.toString())
    }
}

@Parcelize
@TypeParceler<IntRange, IntRangeParceler>()
@TypeParceler<OffsetDateTime?, OffsetDateTimeParceler>()
data class GameState(

    val gameRecordId: Int = 0,
    val gameMode: GameMode = GameMode.PROBLEMS,
    val modeLimit: Int = 1,
    val operand1: Int = 1,
    val operand2: Int = 1,
    val operator: Operation = Operation.ADDITION,
    val input: String = "",
    val solvedProblems: List<SolvedProblem> = emptyList(),
    val enabledOperators: Map<Operation, IntRange> = emptyMap(),
    val problemStatus: ProblemStatus = ProblemStatus.SKIPPED,

    val correctAnswers: Int = 0,
    val wrongAnswers: Int = 0,
    val skippedAnswers: Int = 0,
    val timeoutAnswers: Int = 0,
    val totalAnswers: Int = 0,

    val attemptsOnCurrentProblem: Int = 0,
    val completedProblems: Int = 0,
    val isShowingSolution: Boolean = false,

    val isGameStarted: Boolean = false,
    val isTimerRunning: Boolean = false,
    val activeTime: Long = 0,
    val startTimeStamp: Long = 0,
    val pausedAt: Long = Long.MAX_VALUE,
    val totalPauseDuration: Long = 0L,
    val lives: Int = GameLimits.LIVES,
    val survivalProblemStartActiveTime: Long = 0L,
    val survivalTimeLeft: Long = 0L,
    val memoryPhase: MemoryPhase = MemoryPhase.HIDDEN,
    val memoryPhaseStartActiveTime: Long = 0L,
    val memoryTimeLeft: Long = 0L,
    val seed: Long = 0L,
    val startedAt: OffsetDateTime? = null,
    val isLinkGame: Boolean = false,
    val inputDirectionMode: InputDirectionMode = InputDirectionMode.LEFT_TO_RIGHT,
    val formMode: FormMode = FormMode.HORIZONTAL

) : Parcelable
