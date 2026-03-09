package ai.i18nagent.plugin.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@Service(Service.Level.APP)
@State(name = "I18nAgentSettings", storages = [Storage("i18nAgent.xml")])
class I18nAgentSettings : PersistentStateComponent<I18nAgentSettings.State> {

    data class State(var cliPath: String = "")

    private var myState = State()

    override fun getState(): State = myState
    override fun loadState(state: State) { myState = state }

    var cliPath: String
        get() = myState.cliPath
        set(value) { myState = myState.copy(cliPath = value) }

    companion object {
        fun getInstance(): I18nAgentSettings =
            ApplicationManager.getApplication().getService(I18nAgentSettings::class.java)
    }
}
