package com.example.proff.domain.repository

import com.example.proff.domain.model.FeedItem

interface FeedRepository {
    suspend fun getFeedItems(): Result<List<FeedItem>>
}
