package sk.typecek.jetbrains.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.util.xmlb.XmlSerializerUtil

@Service(Service.Level.PROJECT)
@State(
    name = "TypecekSettings",
    storages = [Storage("typecek.xml")]
)
class TypecekSettings : PersistentStateComponent<TypecekSettings.State> {
    data class State(
        var nodePath: String = "",
        var typecheckEnabled: Boolean = true,
        var typecheckDebounceMs: Int = 200,
        var completionsSnippets: Boolean = false,
        var completionsProperties: Boolean = true,
        var hoverTagHelp: Boolean = true,
        var hoverTypeInfo: Boolean = true
    )

    private var state = State()

    override fun getState(): State = state
    override fun loadState(state: State) {
        XmlSerializerUtil.copyBean(state, this.state)
    }

    var nodePath: String
        get() = state.nodePath
        set(value) { state.nodePath = value }

    var typecheckEnabled: Boolean
        get() = state.typecheckEnabled
        set(value) { state.typecheckEnabled = value }

    var typecheckDebounceMs: Int
        get() = state.typecheckDebounceMs
        set(value) { state.typecheckDebounceMs = value }

    var completionsSnippets: Boolean
        get() = state.completionsSnippets
        set(value) { state.completionsSnippets = value }

    var completionsProperties: Boolean
        get() = state.completionsProperties
        set(value) { state.completionsProperties = value }

    var hoverTagHelp: Boolean
        get() = state.hoverTagHelp
        set(value) { state.hoverTagHelp = value }

    var hoverTypeInfo: Boolean
        get() = state.hoverTypeInfo
        set(value) { state.hoverTypeInfo = value }

    companion object {
        fun getInstance(project: Project): TypecekSettings = project.service()
    }
}
