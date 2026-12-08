package com.example.data.search

import com.example.data.model.GeoPoint

data class SearchResultItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val coordinates: GeoPoint,
    val elevationMeters: Int?,
    val categoryLabel: String,
    val isOfflineVerified: Boolean = true
)

interface SearchProvider {
    val name: String
    val isOfflineCapable: Boolean
    suspend fun search(query: String, proximity: GeoPoint? = null): Result<List<SearchResultItem>>
}
