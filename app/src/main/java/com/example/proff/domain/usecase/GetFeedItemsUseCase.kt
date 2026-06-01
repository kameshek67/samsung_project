package com.example.proff.domain.usecase

import com.example.proff.domain.model.FeedItem
import com.example.proff.domain.repository.FeedRepository

import com.example.proff.domain.model.FeedItemType

class GetFeedItemsUseCase(
    private val repository: FeedRepository
) {
    suspend operator fun invoke(type: FeedItemType?, query: String?): Result<List<FeedItem>> {
        return repository.getFeedItems().map { items ->
            items.filter { item ->
                (type == null || item.type == type) &&
                (query.isNullOrBlank() || item.name.contains(query, ignoreCase = true))
            }
        }
    }
}
