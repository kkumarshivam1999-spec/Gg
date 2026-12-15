package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WikiQueryResponse(
    @Json(name = "batchcomplete") val batchComplete: Boolean? = null,
    @Json(name = "continue") val continueData: WikiContinue? = null,
    @Json(name = "query") val query: WikiQueryBody? = null
)

@JsonClass(generateAdapter = true)
data class WikiContinue(
    @Json(name = "gcmcontinue") val gcmContinue: String? = null,
    @Json(name = "gsroffset") val gsrOffset: Int? = null,
    @Json(name = "gimcontinue") val gimContinue: String? = null,
    @Json(name = "continue") val continueStr: String? = null
)

@JsonClass(generateAdapter = true)
data class WikiQueryBody(
    @Json(name = "pages") val pages: List<WikiPageDto>? = null,
    @Json(name = "searchinfo") val searchInfo: WikiSearchInfo? = null,
    @Json(name = "statistics") val statistics: WikiStatistics? = null
)

@JsonClass(generateAdapter = true)
data class WikiSearchInfo(
    @Json(name = "totalhits") val totalHits: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiStatistics(
    @Json(name = "pages") val pages: Int? = null,
    @Json(name = "articles") val articles: Int? = null,
    @Json(name = "images") val images: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiPageDto(
    @Json(name = "pageid") val pageId: Long? = null,
    @Json(name = "ns") val ns: Int? = null,
    @Json(name = "title") val title: String = "",
    @Json(name = "index") val index: Int? = null,
    @Json(name = "extract") val extract: String? = null,
    @Json(name = "thumbnail") val thumbnail: WikiThumbnailDto? = null,
    @Json(name = "categories") val categories: List<WikiCategoryDto>? = null,
    @Json(name = "categoryinfo") val categoryInfo: WikiCategoryInfoDto? = null,
    @Json(name = "revisions") val revisions: List<WikiRevisionDto>? = null,
    @Json(name = "imageinfo") val imageInfo: List<WikiImageInfoDto>? = null
)

@JsonClass(generateAdapter = true)
data class WikiThumbnailDto(
    @Json(name = "source") val source: String = "",
    @Json(name = "width") val width: Int? = null,
    @Json(name = "height") val height: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiCategoryDto(
    @Json(name = "ns") val ns: Int? = null,
    @Json(name = "title") val title: String = ""
)

@JsonClass(generateAdapter = true)
data class WikiCategoryInfoDto(
    @Json(name = "size") val size: Int? = null,
    @Json(name = "pages") val pages: Int? = null,
    @Json(name = "files") val files: Int? = null,
    @Json(name = "subcats") val subcats: Int? = null
)

@JsonClass(generateAdapter = true)
data class WikiRevisionDto(
    @Json(name = "slots") val slots: WikiSlotsDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiSlotsDto(
    @Json(name = "main") val main: WikiSlotContentDto? = null
)

@JsonClass(generateAdapter = true)
data class WikiSlotContentDto(
    @Json(name = "content") val content: String? = null
)

@JsonClass(generateAdapter = true)
data class WikiImageInfoDto(
    @Json(name = "url") val url: String? = null,
    @Json(name = "descriptionurl") val descriptionUrl: String? = null,
    @Json(name = "mime") val mime: String? = null,
    @Json(name = "width") val width: Int? = null,
    @Json(name = "height") val height: Int? = null
)
