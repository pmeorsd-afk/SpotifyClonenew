package com.example.spotifyclone.domain.usecase

import com.example.spotifyclone.data.model.SearchResults
import com.example.spotifyclone.data.repository.MusicRepository
import javax.inject.Inject

/** Thin domain layer: business rules live here so ViewModels stay declarative. */
class SearchCatalogUseCase @Inject constructor(private val repository: MusicRepository) {
    operator fun invoke(query: String): SearchResults = repository.search(query)
}

class ToggleFavoriteUseCase @Inject constructor(private val repository: MusicRepository) {
    suspend operator fun invoke(songId: String) = repository.toggleLike(songId)
}

class GreetingUseCase @Inject constructor() {
    operator fun invoke(hourOfDay: Int): String = when (hourOfDay) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
}
