package com.ziadsyahrul.mahadapps.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ziadsyahrul.mahadapps.data.ContentCollection
import com.ziadsyahrul.mahadapps.data.ContentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Isi satu koleksi untuk ditampilkan. Bernilai null selama masih dimuat. */
class ContentViewModel<T>(
    repository: ContentRepository,
    collection: ContentCollection<T>
) : ViewModel() {
    val items: StateFlow<List<T>?> = repository.observe(collection)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
