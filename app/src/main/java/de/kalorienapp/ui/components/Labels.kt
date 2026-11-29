package de.kalorienapp.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import de.kalorienapp.R
import de.kalorienapp.domain.model.AmountUnit
import de.kalorienapp.domain.model.Goal
import de.kalorienapp.domain.model.MealType
import de.kalorienapp.domain.model.Lifestyle
import de.kalorienapp.domain.model.Sex

@get:StringRes
val Lifestyle.labelRes: Int
    get() = when (this) {
        Lifestyle.SEDENTARY -> R.string.lifestyle_sedentary
        Lifestyle.MIXED -> R.string.lifestyle_mixed
        Lifestyle.STANDING -> R.string.lifestyle_standing
        Lifestyle.HEAVY -> R.string.lifestyle_heavy
    }

val Lifestyle.exampleRes: Int
    get() = when (this) {
        Lifestyle.SEDENTARY -> R.string.lifestyle_sedentary_example
        Lifestyle.MIXED -> R.string.lifestyle_mixed_example
        Lifestyle.STANDING -> R.string.lifestyle_standing_example
        Lifestyle.HEAVY -> R.string.lifestyle_heavy_example
    }

val Sex.labelRes: Int
    get() = when (this) {
        Sex.MALE -> R.string.sex_male
        Sex.FEMALE -> R.string.sex_female
    }

@get:StringRes
val Goal.labelRes: Int
    get() = when (this) {
        Goal.LOSE -> R.string.goal_lose
        Goal.MAINTAIN -> R.string.goal_maintain
        Goal.GAIN -> R.string.goal_gain
    }

@get:StringRes
val AmountUnit.labelRes: Int
    get() = when (this) {
        AmountUnit.GRAM -> R.string.unit_g
        AmountUnit.MILLILITER -> R.string.unit_ml
        AmountUnit.PORTION -> R.string.unit_portion
    }

/** Menge mit Einheit für die Anzeige, z. B. „150 g“ oder „1 Port.“ (Portionen intern ×100). */
@Composable
fun amountText(amount: Double, unit: AmountUnit): String =
    "${unit.shown(amount).format(1).removeSuffix(",0")} ${stringResource(unit.labelRes)}"

@get:StringRes
val MealType.labelRes: Int
    get() = when (this) {
        MealType.BREAKFAST -> R.string.meal_breakfast
        MealType.LUNCH -> R.string.meal_lunch
        MealType.DINNER -> R.string.meal_dinner
        MealType.SNACK -> R.string.meal_snack
    }
