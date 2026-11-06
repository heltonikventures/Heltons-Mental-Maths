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

import android.app.Application
import com.helddertierwelt.mentalmath.data.db.MathProblemDatabase
import com.helddertierwelt.mentalmath.data.module.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MentalMath : Application() {

    @Inject
    lateinit var mathProblemDatabase: MathProblemDatabase

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()

        // Room copies the problems from the assets on the first access. After the installation this takes
        // noticeable time, the first game would show the default problem and its timer would already run.
        // the database is a singleton and stays open for the games
        applicationScope.launch(Dispatchers.IO) {
            mathProblemDatabase.openHelper.writableDatabase
        }
    }
}
