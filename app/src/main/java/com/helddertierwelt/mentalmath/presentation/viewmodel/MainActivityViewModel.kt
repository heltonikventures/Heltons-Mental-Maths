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

package com.helddertierwelt.mentalmath.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackPlayer
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.domain.settings.LinkGame
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val feedbackPlayer: FeedbackPlayer,
    ) : ViewModel() {
    sealed interface PopUp {
        data class DeepLink(val linkGame: LinkGame, val isDailyChallenge: Boolean) : PopUp
        data object AlreadyPlayed : PopUp
        data object DailyNotAvailable : PopUp
        data class DailyReminder(val expiredDate: LocalDate?) : PopUp
    }

    private val _popUp = MutableStateFlow<PopUp?>(null)
    val popUp: StateFlow<PopUp?> = _popUp

    fun showPopUp(popUp: PopUp) {
        _popUp.value = popUp
    }

    fun closePopUp() {
        _popUp.value = null
    }

    fun resetMainActivity() {
        closePopUp()
    }

    fun playFeedback(feedbackType: FeedbackType) {
        feedbackPlayer.play(feedbackType)
    }
}