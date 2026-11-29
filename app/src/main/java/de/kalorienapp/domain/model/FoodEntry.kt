package de.kalorienapp.domain.model

import java.time.LocalDate

enum class MealType {
    BREAKFAST, LUNCH, DINNER, SNACK;

    companion object {
        /** Sinnvolle Vorauswahl anhand der Uhrzeit. */
        fun forHour(hour: Int): MealType = when (hour) {
            in 4..10 -> BREAKFAST
            in 11..14 -> LUNCH
            in 17..21 -> DINNER
            else -> SNACK
        }

        fun fromRouteArg(name: String?): MealType? = name?.let { n -> entries.find { it.name == n } }
    }
}

/** Herkunft eines Eintrags (wird als Text gespeichert – neue Werte brauchen keine Migration). */
enum class EntrySource {
    MANUAL, BARCODE, AI_PHOTO, AI_TEXT, RECIPE, LABEL, PLAN;

    /**
     * Von der KI geschätzt (Foto vom Essen oder Beschreibung) → „≈“ vor den kcal (Nov. 2026).
     * Etikett und Barcode gelten als genau; Manuell, Rezept und Plan bleiben neutral.
     * Ändert man die Nährwerte selbst, wird der Eintrag zu [MANUAL] (siehe [afterNutrientEdit]).
     */
    val isEstimate: Boolean get() = this == AI_PHOTO || this == AI_TEXT

    /** Nährwerte von Hand geändert → nicht mehr „geschätzt“. */
    fun afterNutrientEdit(): EntrySource = if (isEstimate) MANUAL else this
}

/**
 * Einheit der Menge. [PORTION] (Etikett nur „pro Tagesdosis/Portion“, Nov. 2026): Nährwerte gelten pro 1 Portion.
 * Damit alle Rechnungen „pro 100“ gleich bleiben, zählt eine Portion intern wie 100 ([perShown]); angezeigt
 * und eingegeben wird die Anzahl Portionen ([shown] / [stored]).
 */
enum class AmountUnit {
    GRAM, MILLILITER, PORTION;

    /** Interne Menge je angezeigter Einheit. */
    val perShown: Double get() = if (this == PORTION) 100.0 else 1.0

    fun shown(stored: Double): Double = stored / perShown

    fun stored(shown: Double): Double = shown * perShown
}

/**
 * Ein gegessener Eintrag. Nährwerte sind Absolutwerte für die angegebene Menge
 * (der Editor rechnet von/zu „pro 100 g/ml“ um). Alt-Einträge können ohne Menge sein.
 */
data class FoodEntry(
    val id: Long = 0,
    val date: LocalDate,
    val mealType: MealType,
    val name: String,
    val amount: Double?,
    val unit: AmountUnit = AmountUnit.GRAM,
    val nutrients: Nutrients,
    val source: EntrySource = EntrySource.MANUAL,
    val createdAt: Long = System.currentTimeMillis(),
    /** Eigene Reihenfolge innerhalb der Mahlzeit (nach Verschieben); null = nach Erfassungszeit. */
    val sortKey: Long? = null,
    /** Zutaten, wenn der Eintrag ein Gericht ist (z. B. Spaghetti Bolognese); leer = einzelnes Lebensmittel. */
    val components: List<DishComponent> = emptyList(),
    /** Zuletzt per Zusammenfassen ergänzt (z. B. dritter Salami-Stick); null = nie. */
    val lastAddedAt: Long? = null,
) {
    val isDish: Boolean get() = components.isNotEmpty()

    /** KI-Schätzung (siehe [EntrySource.isEstimate]). */
    val isEstimate: Boolean get() = source.isEstimate

    /** Sortierschlüssel in der Tagesansicht. */
    val orderKey: Long get() = sortKey ?: createdAt
}
