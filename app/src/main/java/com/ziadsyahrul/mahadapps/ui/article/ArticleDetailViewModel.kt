package com.ziadsyahrul.mahadapps.ui.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ziadsyahrul.mahadapps.data.Article
import com.ziadsyahrul.mahadapps.data.ContentCollection
import com.ziadsyahrul.mahadapps.data.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface ArticleDetailState {
    data object Loading : ArticleDetailState
    data object NotFound : ArticleDetailState
    data class Loaded(val article: Article) : ArticleDetailState
}

class ArticleDetailViewModel(repository: ContentRepository, key: String) : ViewModel() {
    private val _state = MutableStateFlow<ArticleDetailState>(ArticleDetailState.Loading)
    val state: StateFlow<ArticleDetailState> = _state.asStateFlow()

    init {
        // Dibaca sekali saja, supaya artikel tidak berganti saat sedang dibaca.
        viewModelScope.launch {
            val article = repository.observe(ContentCollection.Articles).first().find { it.key == key }
            _state.value = article?.let(ArticleDetailState::Loaded) ?: ArticleDetailState.NotFound
        }
    }
}
