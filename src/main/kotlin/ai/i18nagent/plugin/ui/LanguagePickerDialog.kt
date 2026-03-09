package ai.i18nagent.plugin.ui

import ai.i18nagent.plugin.I18nAgentBundle
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.Dimension
import java.util.Locale
import javax.swing.*

class LanguagePickerDialog(
    private val allLocales: List<String>,
    private val preselected: List<String>
) : DialogWrapper(true) {

    private val checkBoxes = mutableListOf<Pair<String, JBCheckBox>>()

    companion object {
        /** Pure function: given all locales and the preselected set, returns a list of
         *  (locale, isSelected) pairs sorted by locale code. Extracted for unit-testability
         *  without requiring a running IntelliJ platform. */
        fun buildSelectionState(
            allLocales: List<String>,
            preselected: List<String>
        ): List<Pair<String, Boolean>> =
            allLocales.sorted().map { locale -> locale to preselected.contains(locale) }

        fun localeDisplayName(code: String): String {
            val locale = Locale.forLanguageTag(code)
            val name = locale.getDisplayName(Locale.getDefault())
            return if (name.isBlank()) code else "$name ($code)"
        }
    }

    init {
        title = I18nAgentBundle.message("dialog.languagePicker.title")
        setOKButtonText(I18nAgentBundle.message("dialog.languagePicker.translate"))
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout(8, 8))

        val listPanel = JPanel().apply { layout = BoxLayout(this, BoxLayout.Y_AXIS) }
        for (locale in allLocales.sorted()) {
            val isChecked = preselected.contains(locale)
            val cb = JBCheckBox(displayName(locale), isChecked)
            checkBoxes.add(locale to cb)
            listPanel.add(cb)
        }

        val scroll = JBScrollPane(listPanel).apply {
            preferredSize = Dimension(300, 220)
        }

        val btnPanel = JPanel().apply {
            add(JButton(I18nAgentBundle.message("dialog.languagePicker.selectAll")).apply {
                addActionListener { checkBoxes.forEach { (_, cb) -> cb.isSelected = true } }
            })
            add(JButton(I18nAgentBundle.message("dialog.languagePicker.deselectAll")).apply {
                addActionListener { checkBoxes.forEach { (_, cb) -> cb.isSelected = false } }
            })
        }

        panel.add(scroll, BorderLayout.CENTER)
        panel.add(btnPanel, BorderLayout.SOUTH)
        return panel
    }

    fun getSelectedLocales(): List<String> =
        checkBoxes.filter { (_, cb) -> cb.isSelected }.map { (locale, _) -> locale }

    private fun displayName(code: String): String = localeDisplayName(code)
}
