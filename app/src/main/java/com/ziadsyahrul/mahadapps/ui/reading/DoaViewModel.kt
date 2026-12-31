package com.ziadsyahrul.mahadapps.ui.reading

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ziadsyahrul.mahadapps.data.ContentCollection
import com.ziadsyahrul.mahadapps.data.ContentRepository
import com.ziadsyahrul.mahadapps.data.Doa
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class DoaViewModel(repository: ContentRepository) : ViewModel() {
    var query by mutableStateOf("")
        private set

    /** Doa yang judulnya cocok dengan [query]. Bernilai null selama masih dimuat. */
    val items: StateFlow<List<Doa>?> =
        combine(repository.observe(ContentCollection.Doa), snapshotFlow { query }) { items, query ->
            items.filter { it.title.contains(query.trim(), ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun search(text: String) {
        query = text
    }
}
