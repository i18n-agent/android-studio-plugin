package ai.i18nagent.plugin

import ai.i18nagent.plugin.settings.I18nAgentSettings
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class I18nAgentSettingsTest {

    @Test
    fun `state round-trips through getState and loadState`() {
        val settings = I18nAgentSettings()
        settings.cliPath = "/usr/local/bin/i18nagent"

        val state = settings.state
        assertEquals("/usr/local/bin/i18nagent", state.cliPath)

        val settings2 = I18nAgentSettings()
        settings2.loadState(state)
        assertEquals("/usr/local/bin/i18nagent", settings2.cliPath)
    }

    @Test
    fun `default cliPath is empty string`() {
        val settings = I18nAgentSettings()
        assertEquals("", settings.cliPath)
    }
}
