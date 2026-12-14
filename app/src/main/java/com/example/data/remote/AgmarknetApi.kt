package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AgmarknetResponse(
    val status: String? = null,
    val message: String? = null,
    val total: Int? = null,
    val count: Int? = null,
    val records: List<AgmarknetRecordDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AgmarknetRecordDto(
    val state: String? = null,
    val district: String? = null,
    val market: String? = null,
    val commodity: String? = null,
    val variety: String? = null,
    val grade: String? = null,
    @Json(name = "arrival_date") val arrivalDate: String? = null,
    @Json(name = "min_price") val minPrice: String? = null,
    @Json(name = "max_price") val maxPrice: String? = null,
    @Json(name = "modal_price") val modalPrice: String? = null
)

interface AgmarknetApi {
    @GET("resource/9ef84268-d588-465a-a308-a864a43d0070")
    suspend fun getDailyMandiPrices(
        @Query("api-key") apiKey: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 100,
        @Query("filters[state]") state: String = "Karnataka",
        @Query("filters[commodity]") commodity: String? = null,
        @Query("filters[district]") district: String? = null
    ): AgmarknetResponse
}
