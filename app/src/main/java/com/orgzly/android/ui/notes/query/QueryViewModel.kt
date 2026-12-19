package com.orgzly.android.ui.notes.query

import androidx.compose.runtime.Immutable
import androidx.lifecycle.asLiveData
import com.orgzly.android.data.DataRepository
import com.orgzly.android.db.entity.NoteView
import com.orgzly.android.query.user.InternalQueryParser
import com.orgzly.android.ui.AppBar
import com.orgzly.android.ui.notes.NotesViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest

@Immutable
data class QueryState(
    val query: String,
    val notes: List<NoteView>,
    val loading: QueryViewModel.ViewState,
    val agendaDays: Int,
) {

    companion object {
        val default = QueryState(
            "",
            emptyList(),
            QueryViewModel.ViewState.LOADING,
            agendaDays = 0,
        )
    }

}

class QueryViewModel @AssistedInject constructor(
    dataRepository: DataRepository,
    queryParser: InternalQueryParser,
    @Assisted query: String,
) : NotesViewModel() {

    enum class ViewState {
        LOADING,
        LOADED,
        EMPTY
    }

    val appBar: AppBar = AppBar(mapOf(
        APP_BAR_DEFAULT_MODE to null,
        APP_BAR_SELECTION_MODE to APP_BAR_DEFAULT_MODE))

    private val agendaDays = queryParser.parse(query).options.agendaDays

    val state = dataRepository.selectNotesFromQueryFlow(query).map { notes ->
        QueryState(
            query,
            notes,
            if (notes.isEmpty()) ViewState.EMPTY else ViewState.LOADED,
            agendaDays
        )
    }.state(QueryState.default)

    @Deprecated("Use state")
    val viewState = state.mapLatest {
        it.loading
    }.asLiveData()

    @Deprecated("Use state")
    val data = state.mapLatest {
        it.notes
    }.asLiveData()

    companion object {
        const val APP_BAR_DEFAULT_MODE = 0
        const val APP_BAR_SELECTION_MODE = 1
    }
}
