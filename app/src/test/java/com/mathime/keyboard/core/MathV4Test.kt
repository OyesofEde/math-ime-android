package com.mathime.keyboard.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** V4: word suggestion (words only), favorites, privacy, aliases, spacing. */
class MathV4Test {

    private val controller = KeyboardController()

    private fun type(state: KeyboardState, word: String): KeyboardState {
        var s = state
        for (ch in word) s = controller.handle(s, "letters.$ch").state
        return s
    }

    @Test
    fun `dictionary is embedded frequency ordered and sized`() {
        assertTrue(WordDictionary.size in 6000..8000)
        assertEquals("the", WordDictionary.words.first())
        assertTrue("integral" in WordDictionary.words)
        assertTrue("jollof" in WordDictionary.words)
        assertTrue("don't" in WordDictionary.words)
    }

    @Test
    fun `prefix suggestions rank common words first`() {
        val s = WordEngine.suggest("th")
        assertEquals("the", s.first())
        assertTrue(WordEngine.suggest("integ").contains("integral"))
        assertTrue(WordEngine.suggest("").isEmpty())
        assertTrue(WordEngine.suggest("x1").isEmpty())
    }

    @Test
    fun `typo correction teh and dont`() {
        assertEquals("the", WordEngine.suggest("teh").first())
        assertEquals("don't", WordEngine.suggest("dont").first())
        assertTrue(WordEngine.suggest("recieve").contains("receive"))
    }

    @Test
    fun `capitalization follows typed word`() {
        assertEquals("The", WordEngine.suggest("Th").first())
        assertEquals("THE", WordEngine.suggest("TH").first())
    }

    @Test
    fun `personal boost raises learned word`() {
        val plain = WordEngine.suggest("mang")
        val boosted = WordEngine.suggest("mang", mapOf("mango" to 20))
        assertTrue(boosted.indexOf("mango") <= plain.indexOf("mango").let { if (it < 0) 3 else it })
        assertEquals("mango", boosted.first())
    }

    @Test
    fun `private mode gives no suggestions and learns nothing`() {
        assertTrue(WordEngine.suggest("th", privateMode = true).isEmpty())
        val learned = WordEngine.learn(emptyMap(), "hello", privateMode = true)
        assertTrue(learned.isEmpty())
        val state = KeyboardState(privateMode = true, recents = listOf("∫"))
        val t = controller.handle(state.copy(mode = KeyboardMode.MATH), "cat.basics")
        val sign = controller.handle(t.state, "math.basics.0.0")
        assertEquals(listOf("∫"), sign.state.recents)
    }

    @Test
    fun `typing tracks current word and suggestion replaces it`() {
        var state = type(KeyboardState(), "teh")
        assertEquals("teh", state.currentWord)
        val suggestions = controller.suggestions(state)
        assertEquals("the", suggestions.first())
        val t = controller.handle(state, "suggest.0")
        val cmd = t.commands.single() as EditCommand.ReplaceWord
        assertEquals("the ", cmd.text)
        assertEquals(3, cmd.deleteCount)
        assertEquals("", t.state.currentWord)
        assertTrue((t.state.personalWords["the"] ?: 0) >= 1)
        state = type(t.state, "cat")
        val spaced = controller.handle(state, "letters.space")
        assertEquals("", spaced.state.currentWord)
        assertTrue((spaced.state.personalWords["cat"] ?: 0) >= 1)
    }

    @Test
    fun `backspace shrinks current word`() {
        var state = type(KeyboardState(), "hello")
        state = controller.handle(state, "letters.backspace").state
        assertEquals("hell", state.currentWord)
    }

    @Test
    fun `favorites pin unpin cap and insert`() {
        var state = KeyboardState()
        for (sign in listOf("∫", "α", "π", "λ", "∑", "∞", "√", "θ", "Ω")) {
            state = controller.handleToggleFavorite(state, sign).state
        }
        assertEquals(8, state.favorites.size)
        state = controller.handleToggleFavorite(state, "Ω").state
        assertFalse("Ω" in state.favorites)
        val t = controller.handle(state, "fav.0")
        assertTrue(t.commands.single() is EditCommand.InsertText)
        val page = MathCatalog.symbolRows(
            state.copy(mode = KeyboardMode.MATH, category = MathCategory.FAVORITES)
        )
        assertEquals(3, page.size)
    }

    @Test
    fun `search ascii and latex aliases`() {
        assertEquals("→", MathCatalog.search("->").first().text)
        assertEquals("≠", MathCatalog.search("!=").first().text)
        assertEquals("≤", MathCatalog.search("<=").first().text)
        assertEquals("α", MathCatalog.search("\\alpha").first().text)
        assertEquals("√", MathCatalog.search("sqrt").first().text)
    }

    @Test
    fun `adaptive spacing by width`() {
        assertEquals(2, KeyboardHeight.gapDp(320))
        assertEquals(3, KeyboardHeight.gapDp(411))
        assertEquals(4, KeyboardHeight.gapDp(432))
        assertEquals(40, KeyboardHeight.stripDp(false))
        assertEquals(32, KeyboardHeight.stripDp(true))
    }

    @Test
    fun `catalog codepoints are valid and names spoken`() {
        for (sign in MathCatalog.allSigns) {
            assertTrue(sign.text.isNotEmpty())
            assertTrue(sign.name.isNotBlank())
            sign.text.codePoints().forEach { cp ->
                assertFalse("surrogate in ${sign.text}", cp in 0xD800..0xDFFF)
            }
        }
        assertEquals("sum", MathCatalog.nameOf("∑"))
        assertEquals("not in", MathCatalog.nameOf("∉"))
    }

    @Test
    fun `enter label from editor context`() {
        val state = controller.initialState(editor = EditorContext(enterLabel = "Search"))
        val labels = TextKeymaps.rows(state).flatten().map { it.label }
        assertTrue("Search" in labels)
    }
}
