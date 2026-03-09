package ai.i18nagent.plugin.settings

import ai.i18nagent.plugin.I18nAgentBundle
import ai.i18nagent.plugin.services.CLIRunner
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.options.Configurable
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import javax.swing.*

class SettingsConfigurable : Configurable {

    private var cliPathField: JTextField? = null
    private var statusLabel: JLabel? = null

    override fun getDisplayName(): String =
        I18nAgentBundle.message("settings.displayName")

    override fun createComponent(): JComponent {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints().apply { insets = Insets(4, 4, 4, 4); fill = GridBagConstraints.HORIZONTAL }

        // Row 0: CLI path label + field + auto-detect button
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0
        panel.add(JLabel(I18nAgentBundle.message("settings.cliPath.label")), gbc)

        val field = JTextField(I18nAgentSettings.getInstance().cliPath.ifBlank { "" }, 30)
        cliPathField = field
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0
        panel.add(field, gbc)

        val autoBtn = JButton(I18nAgentBundle.message("settings.autoDetect"))
        autoBtn.addActionListener {
            // findCLIPath() spawns a process — run off EDT
            ApplicationManager.getApplication().executeOnPooledThread {
                val path = CLIRunner().findCLIPath()
                ApplicationManager.getApplication().invokeLater {
                    path?.let { field.text = it }
                }
            }
        }
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.0
        panel.add(autoBtn, gbc)

        // Row 1: status label
        val status = JLabel()
        statusLabel = status
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3; gbc.weightx = 1.0
        panel.add(status, gbc)

        // Row 2: install hint
        val hint = JLabel(I18nAgentBundle.message("settings.installHint"))
        hint.font = hint.font.deriveFont(hint.font.size - 1f)
        gbc.gridy = 2
        panel.add(hint, gbc)

        refreshStatus()
        return panel
    }

    override fun isModified(): Boolean =
        cliPathField?.text != I18nAgentSettings.getInstance().cliPath

    override fun apply() {
        I18nAgentSettings.getInstance().cliPath = cliPathField?.text?.trim() ?: ""
        refreshStatus()
    }

    override fun reset() {
        cliPathField?.text = I18nAgentSettings.getInstance().cliPath
        refreshStatus()
    }

    private fun refreshStatus() {
        val loggedIn = CLIRunner().readApiKey() != null
        statusLabel?.text = if (loggedIn)
            I18nAgentBundle.message("settings.status.loggedIn")
        else
            I18nAgentBundle.message("settings.status.notLoggedIn")
    }
}
