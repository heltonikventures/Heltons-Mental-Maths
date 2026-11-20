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

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.helddertierwelt.mentalmath.R

val roboto = FontFamily(
    Font(R.font.roboto_regular, FontWeight.Normal),
    Font(R.font.roboto_medium, FontWeight.Medium)
)

private val defaultTypography = Typography()

val Typography = Typography(
    displayLarge = defaultTypography.displayLarge.copy(fontFamily = roboto),
    displayMedium = defaultTypography.displayMedium.copy(fontFamily = roboto),
    displaySmall = defaultTypography.displaySmall.copy(fontFamily = roboto),
    headlineLarge = defaultTypography.headlineLarge.copy(fontFamily = roboto),
    headlineMedium = defaultTypography.headlineMedium.copy(fontFamily = roboto),
    headlineSmall = defaultTypography.headlineSmall.copy(fontFamily = roboto),
    titleLarge = defaultTypography.titleLarge.copy(fontFamily = roboto),
    titleMedium = defaultTypography.titleMedium.copy(fontFamily = roboto),
    titleSmall = defaultTypography.titleSmall.copy(fontFamily = roboto),
    bodyLarge = defaultTypography.bodyLarge.copy(fontFamily = roboto),
    bodyMedium = defaultTypography.bodyMedium.copy(fontFamily = roboto),
    bodySmall = defaultTypography.bodySmall.copy(fontFamily = roboto),
    labelLarge = defaultTypography.labelLarge.copy(fontFamily = roboto),
    labelMedium = defaultTypography.labelMedium.copy(fontFamily = roboto),
    labelSmall = defaultTypography.labelSmall.copy(fontFamily = roboto)
)