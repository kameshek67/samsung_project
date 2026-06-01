package com.example.proff.data.repository

import com.example.proff.data.remote.ProffApi
import com.example.proff.domain.model.FeedItem
import com.example.proff.domain.model.FeedItemType
import com.example.proff.domain.repository.FeedRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class FeedRepositoryImpl(
    private val api: ProffApi
) : FeedRepository {
    override suspend fun getFeedItems(): Result<List<FeedItem>> = coroutineScope {
        try {
            val newsDeferred = async { api.getNews() }
            val professionsDeferred = async { api.getProfessions() }
            val institutionsDeferred = async { api.getInstitutions() }

            val newsResponse = newsDeferred.await()
            val professionsResponse = professionsDeferred.await()
            val institutionsResponse = institutionsDeferred.await()

            val items = mutableListOf<FeedItem>()

            if (newsResponse.isSuccessful) {
                newsResponse.body()?.forEach { dto ->
                    items.add(
                        FeedItem(
                            id = "news_${dto.id}",
                            type = FeedItemType.NEWS,
                            name = dto.title,
                            description = dto.content,
                            imageSrc = dto.imageUrl?.let { 
                                if (it.startsWith("http")) it else "https://api.proff.ssrit.xyz$it" 
                            }
                        )
                    )
                }
            }

            if (professionsResponse.isSuccessful) {
                professionsResponse.body()?.forEach { dto ->
                    items.add(
                        FeedItem(
                            id = "prof_${dto.id}",
                            type = FeedItemType.PROFESSION,
                            name = dto.name,
                            description = dto.description,
                            imageSrc = "https://cdn.pixabay.com/photo/2025/03/19/19/40/square-9481441_1280.jpg",
                            amount = dto.averageSalary,
                            skills = dto.skills?.map { it.skill },
                            directions = dto.directions?.map { it.name },
                            characteristics = dto.characteristics?.let {
                                mapOf(
                                    "R" to it.R,
                                    "I" to it.I,
                                    "A" to it.A,
                                    "S" to it.S,
                                    "E" to it.E,
                                    "C" to it.C
                                )
                            }
                        )
                    )
                }
            }

            if (institutionsResponse.isSuccessful) {
                institutionsResponse.body()?.forEach { dto ->
                    items.add(
                        FeedItem(
                            id = "inst_${dto.id}",
                            type = FeedItemType.STUDY,
                            name = dto.name,
                            description = dto.address ?: dto.description,
                            imageSrc = null,
                            website = dto.website,
                            email = dto.email,
                            phone = dto.phone,
                            address = dto.address,
                            directions = dto.directions?.map { it.name }
                        )
                    )
                }
            }

            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
