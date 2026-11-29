package de.kalorienapp.data.remote.gemini

import de.kalorienapp.domain.model.AmountUnit
import de.kalorienapp.domain.model.EntrySource
import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiPortionTest {

    @Test
    fun `Etikett nur pro Tagesdosis wird als Portion gelesen`() {
        val text = """{"items":[{"name":"Omega-3 Forte (2 Kapseln)","amount":1,"unit":"portion",
            "kcal":18,"fat":2,"carbs":0,"protein":0}]}"""
        val draft = GeminiResponseParser.parseItems(text, EntrySource.LABEL)!!.single()
        assertEquals(AmountUnit.PORTION, draft.unit)
        // 1 Portion = intern 100 → Nährwerte pro 100 = Werte für eine Portion
        assertEquals(100.0, draft.amount!!, 0.0)
        assertEquals(18.0, draft.per100.kcal, 0.0)
        assertEquals(18.0, draft.per100.per100ToAmount(draft.amount!!).kcal, 0.0)
    }

    @Test
    fun `zwei Portionen ohne Menge und Gramm bleiben wie bisher`() {
        val two = """{"items":[{"name":"Riegel","amount":2,"unit":"portion","kcal":200,"fat":8,"carbs":20,"protein":10}]}"""
        assertEquals(200.0, GeminiResponseParser.parseItems(two, EntrySource.LABEL)!!.single().amount!!, 0.0)
        val gram = """{"items":[{"name":"Käse","amount":30,"unit":"g","kcal":350,"fat":28,"carbs":0,"protein":25}]}"""
        val draft = GeminiResponseParser.parseItems(gram, EntrySource.LABEL)!!.single()
        assertEquals(AmountUnit.GRAM, draft.unit)
        assertEquals(30.0, draft.amount!!, 0.0)
    }

    @Test
    fun `Portion zeigt Anzahl, rechnet intern mal 100`() {
        assertEquals(1.5, AmountUnit.PORTION.shown(150.0), 0.0)
        assertEquals(200.0, AmountUnit.PORTION.stored(2.0), 0.0)
        assertEquals(150.0, AmountUnit.GRAM.shown(150.0), 0.0)
    }
}
