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

package com.helddertierwelt.mentalmath.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class Dimens(
    val isExpandedWidth: Boolean,
    val isCompactHeight: Boolean,
    val fonts: FontSizes,
    val icons: IconSizes,
    val components: ComponentSizes,
) {
    companion object {
        fun from(windowWidth: Dp, windowHeight: Dp, isExpandedWidth: Boolean, isCompactHeight: Boolean): Dimens {
            val base = if (isCompactHeight) {
                windowHeight * 1.75f
            } else if (windowWidth > windowHeight) {
                windowHeight * 1.2f
            } else {
                windowHeight
            }
            val contentBase = if (isCompactHeight) windowHeight * 1.8f else base
            fun componentDp(factor: Float) = (factor * base.value).dp
            fun contentDp(factor: Float) = (factor * contentBase.value).dp
            fun contentSp(factor: Float) = (factor * contentBase.value).sp

            return Dimens(
                isExpandedWidth = isExpandedWidth,
                isCompactHeight = isCompactHeight,
                fonts = FontSizes(
                    title = contentSp(0.031f),
                    actionButton = contentSp(0.038f),
                    popUpDescription = contentSp(0.018f),
                    caption = contentSp(0.015f),
                    settingsLabel = contentSp(0.024f),
                    sideSheetEntry = contentSp(0.020f),
                    gameProgress = contentSp(0.040f),
                    numPadKey = contentSp(0.040f),
                    problem = contentSp(0.057f),
                    summaryScore = contentSp(0.031f),
                    resultText = contentSp(0.024f),
                    historyEntry = contentSp(0.015f),
                ),
                icons = IconSizes(
                    topBarAction = contentDp(0.038f),
                    menuButton = contentDp(0.041f),
                    actionButton = contentDp(0.057f),
                    popUp = contentDp(0.1f),
                    modeProblems = contentDp(0.051f),
                    modeTimed = contentDp(0.043f),
                    modeSurvival = contentDp(0.049f),
                    modeMemory = contentDp(0.048f),
                    modeTraining = contentDp(0.048f),
                    operatorButton = contentDp(0.043f),
                    menuItem = contentDp(0.032f),
                    quitGame = contentDp(0.047f),
                    finishTraining = contentDp(0.058f),
                    survivalHeart = contentDp(0.042f),
                    trainingCorrect = contentDp(0.042f),
                    trainingIncorrect = contentDp(0.042f),
                    trainingTimer = contentDp(0.038f),
                    enterKey = contentDp(0.052f),
                    backspaceKey = contentDp(0.038f),
                    numPadSideKey = contentDp(0.045f),
                    summaryScore = contentDp(0.057f),
                    summaryStat = contentDp(0.046f),
                    problemStatus = contentDp(0.032f),
                    cardHeader = contentDp(0.038f),
                    scoreStar = contentDp(0.062f),
                    donationHint = contentDp(0.022f),
                ),
                components = ComponentSizes(
                    button = componentDp(0.09f),
                    topBarButton = componentDp(0.046f),
                    topBarHeight = if (isCompactHeight) componentDp(0.065f) else componentDp(0.08f),
                    sliderHeight = componentDp(0.05f),
                    menuLogo = componentDp(0.11f),
                    gameScreenPadding = componentDp(0.028f),
                    numPadKey = componentDp(0.10f),
                    answerLineWidth = componentDp(0.32f),
                    cornerRadius = 16.dp,
                    cardCornerRadius = 32.dp,
                    dividerThickness = 2.dp,
                    menuSheetWidth = if (isCompactHeight) componentDp(0.38f) else componentDp(0.27f),
                    scoreSheetWidth = if (isCompactHeight) componentDp(0.33f) else componentDp(0.225f),
                    historyMaxWidth = componentDp(0.75f),
                ),
            )
        }
    }
}

@Immutable
data class FontSizes(
    val title: TextUnit,
    val actionButton: TextUnit,
    val popUpDescription: TextUnit,
    val caption: TextUnit,
    val settingsLabel: TextUnit,
    val sideSheetEntry: TextUnit,
    val gameProgress: TextUnit,
    val numPadKey: TextUnit,
    val problem: TextUnit,
    val summaryScore: TextUnit,
    val resultText: TextUnit,
    val historyEntry: TextUnit,
)

@Immutable
data class IconSizes(
    val topBarAction: Dp,
    val menuButton: Dp,
    val actionButton: Dp,
    val popUp: Dp,
    val modeProblems: Dp,
    val modeTimed: Dp,
    val modeSurvival: Dp,
    val modeMemory: Dp,
    val modeTraining: Dp,
    val operatorButton: Dp,
    val menuItem: Dp,
    val quitGame: Dp,
    val finishTraining: Dp,
    val survivalHeart: Dp,
    val trainingCorrect: Dp,
    val trainingIncorrect: Dp,
    val trainingTimer: Dp,
    val enterKey: Dp,
    val backspaceKey: Dp,
    val numPadSideKey: Dp,
    val summaryScore: Dp,
    val summaryStat: Dp,
    val problemStatus: Dp,
    val cardHeader: Dp,
    val scoreStar: Dp,
    val donationHint: Dp,
)

@Immutable
data class ComponentSizes(
    val button: Dp,
    val topBarButton: Dp,
    val topBarHeight: Dp,
    val sliderHeight: Dp,
    val menuLogo: Dp,
    val gameScreenPadding: Dp,
    val numPadKey: Dp,
    val answerLineWidth: Dp,
    val cornerRadius: Dp,
    val cardCornerRadius: Dp,
    val dividerThickness: Dp,
    val menuSheetWidth: Dp,
    val scoreSheetWidth: Dp,
    val historyMaxWidth: Dp,
)

val LocalDimens = staticCompositionLocalOf<Dimens> { error("No Dimens provided") }
