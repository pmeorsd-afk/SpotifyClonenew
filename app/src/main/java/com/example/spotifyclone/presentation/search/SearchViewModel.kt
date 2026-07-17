package com.example.spotifyclone.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.CategoryItem
import com.example.spotifyclone.data.model.SearchResults
import com.example.spotifyclone.domain.usecase.SearchCatalogUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCatalog: SearchCatalogUseCase
) : ViewModel() {

    val categories: List<CategoryItem> = MockDataSource.categories

    val query = MutableStateFlow("")

    val selectedTab = MutableStateFlow("All")
    val tabs = listOf("All", "Songs", "Artists", "Albums", "Playlists", "Podcasts", "Profiles")

    /** Debounced 300ms results, recomputed on every keystroke. */
    @OptIn(FlowPreview::class)
    val results: StateFlow<SearchResults?> = query
        .debounce(300)
        .map { q -> if (q.isBlank()) null else searchCatalog(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun clear() {
        query.value = ""
        selectedTab.value = "All"
    }
}
