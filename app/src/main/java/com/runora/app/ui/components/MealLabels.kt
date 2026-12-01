package com.runora.app.ui.components

import androidx.annotation.StringRes
import com.runora.app.R
import com.runora.app.model.MealType

@StringRes
internal fun MealType.labelResource(): Int = when (this) {
    MealType.BREAKFAST -> R.string.meal_breakfast
    MealType.LUNCH -> R.string.meal_lunch
    MealType.DINNER -> R.string.meal_dinner
    MealType.SNACK -> R.string.meal_snack
}
