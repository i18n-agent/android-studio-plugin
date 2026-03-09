package ai.i18nagent.plugin

import ai.i18nagent.plugin.ui.LanguagePickerDialog
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * Tests for LanguagePickerDialog selection logic.
 *
 * DialogWrapper requires a running IntelliJ platform (IdeEventQueue) to instantiate,
 * so we test via the companion object's pure helper functions instead.
 */
class LanguagePickerDialogTest {

    @Test
    fun `getSelectedLocales returns preselected by default`() {
        val state = LanguagePickerDialog.buildSelectionState(
            allLocales = listOf("de", "fr", "ja"),
            preselected = listOf("fr", "ja")
        )
        val selected = state.filter { (_, isSelected) -> isSelected }.map { (locale, _) -> locale }
        assertTrue(selected.containsAll(listOf("fr", "ja")))
        assertFalse(selected.contains("de"))
    }

    @Test
    fun `getSelectedLocales returns empty when nothing preselected`() {
        val state = LanguagePickerDialog.buildSelectionState(
            allLocales = listOf("de", "fr"),
            preselected = emptyList()
        )
        val selected = state.filter { (_, isSelected) -> isSelected }
        assertTrue(selected.isEmpty())
    }
}
