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

package com.helddertierwelt.mentalmath.presentation.screen


import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavController
import com.helddertierwelt.mentalmath.R
import com.helddertierwelt.mentalmath.domain.feedback.FeedbackType
import com.helddertierwelt.mentalmath.presentation.component.history.HistoryDoneButton
import com.helddertierwelt.mentalmath.presentation.component.history.HistoryEntriesCard
import com.helddertierwelt.mentalmath.presentation.component.history.HistoryHeadCard
import com.helddertierwelt.mentalmath.presentation.component.history.HistoryTopBar
import com.helddertierwelt.mentalmath.presentation.component.history.RangeFilterPopUp
import com.helddertierwelt.mentalmath.presentation.keyboard.HistoryPosition
import com.helddertierwelt.mentalmath.presentation.keyboard.historyKeyboardInput
import com.helddertierwelt.mentalmath.presentation.keyboard.keyboardCursor
import com.helddertierwelt.mentalmath.presentation.keyboard.rememberHistoryKeyboard
import com.helddertierwelt.mentalmath.presentation.theme.MentalMathTheme
import com.helddertierwelt.mentalmath.presentation.viewmodel.HistoryViewModel
import com.helddertierwelt.mentalmath.presentation.viewmodel.ResultViewModel

@Composable
fun HistoryScreen(
    navController: NavController,
) {
    val dimens = MentalMathTheme.dimens

    // viewModels
    val viewModelStoreOwner = LocalActivity.current as ViewModelStoreOwner
    val historyViewModel: HistoryViewModel = hiltViewModel(viewModelStoreOwner)
    val resultViewModel: ResultViewModel = hiltViewModel(viewModelStoreOwner)

    // variables
    val scrollState = rememberScrollState()
    val allGames = historyViewModel.allGames.collectAsState().value
    val currentSortMode = historyViewModel.sortMode.collectAsState().value
    val isEntryClicked = historyViewModel.isEntryClicked.collectAsState().value
    val modeFilter = historyViewModel.modeFilter.collectAsState().value
    val operationFilter = historyViewModel.operationFilter.collectAsState().value
    val rangeFilterOperation = historyViewModel.rangeFilterOperation.collectAsState().value
    val filteredAndSortedGames = historyViewModel.filteredAndSortedGames()

    fun navigateBack() {
        navController.navigate("settings") {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun openEntry(gameRecordId: Int) {
        historyViewModel.playFeedback(FeedbackType.TAP)
        historyViewModel.setIsEntryClicked(true)
        resultViewModel.setNavigatedFromHistory(true)
        resultViewModel.setLoadedGameRecord(gameRecordId)
        resultViewModel.setShowLoadedGameRecord(true)
        resultViewModel.closeAllPopUps()
        navController.navigate("result")
    }

    fun finishHistory() {
        historyViewModel.playFeedback(FeedbackType.TAP)
        navigateBack()
    }

    val keyboard = rememberHistoryKeyboard()

    LaunchedEffect(Unit) {
        historyViewModel.setIsEntryClicked(false)
    }

    Scaffold(
        modifier = Modifier.historyKeyboardInput(
            keyboard = keyboard,
            historyViewModel = historyViewModel,
            onOpenEntry = { openEntry(it) },
            onDone = { finishHistory() },
        ),
        topBar = {
            HistoryTopBar(
                R.string.history,
                onClick = { historyViewModel.selectNextSortMode() },
                currentSortMode = currentSortMode,
                keyboard = keyboard,
            )
        },
        contentWindowInsets = if (dimens.isCompactHeight) {
            ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
        content = { padding ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = if (dimens.isCompactHeight) 16.dp else 24.dp)
                        .wrapContentWidth()
                        .widthIn(max = dimens.components.historyMaxWidth),
                ) {
                    HistoryHeadCard(
                        modeFilter = modeFilter,
                        operationFilter = operationFilter,
                        onModeClick = { historyViewModel.selectNextModeFilter() },
                        onOperationClick = { historyViewModel.toggleOperationFilter(it) },
                        onOperationLongClick = { historyViewModel.openRangeFilter(it) },
                        keyboard = keyboard,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Column(
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier
                            .verticalScroll(scrollState)
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        HistoryEntriesCard(
                            gameRecords = filteredAndSortedGames,
                            hasGames = allGames.isNotEmpty(),
                            isEnabled = !isEntryClicked,
                            onClick = { openEntry(it) },
                            keyboard = keyboard,
                        )
                    }
                    Spacer(modifier = Modifier.height(if (dimens.isCompactHeight) 16.dp else 24.dp))
                    HistoryDoneButton(
                        buttonTextId = R.string.done,
                        modifier = Modifier.keyboardCursor(keyboard.position == HistoryPosition.DoneButton),
                        onClick = { finishHistory() }
                    )
                }
            }
        }
    )

    if (rangeFilterOperation != null) {
        RangeFilterPopUp(
            operation = rangeFilterOperation,
            startRange = operationFilter[rangeFilterOperation] ?: 1..9,
            isOpenedByKeyboard = keyboard.position != null,
            onRangeChangeSound = { historyViewModel.playFeedback(FeedbackType.SLIDER) },
            onConfirm = { historyViewModel.confirmRangeFilter(rangeFilterOperation, it) },
            onCancel = { historyViewModel.cancelRangeFilter() },
            onDismissRequest = { historyViewModel.setRangeFilterOperation(null) },
        )
    }

    val backPressedDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    DisposableEffect(Unit) {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { navigateBack() }
        }
        backPressedDispatcher?.addCallback(callback)
        onDispose { callback.remove() }
    }
}