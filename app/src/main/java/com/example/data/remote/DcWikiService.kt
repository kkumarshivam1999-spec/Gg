package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface DcWikiService {

    @GET("api.php")
    suspend fun getCategoryMembers(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("generator") generator: String = "categorymembers",
        @Query("gcmtitle") categoryTitle: String,
        @Query("gcmnamespace") namespace: Int = 0,
        @Query("gcmtype") type: String = "page",
        @Query("gcmlimit") limit: Int = 25,
        @Query("gcmcontinue") continueToken: String? = null,
        @Query("prop") prop: String = "pageimages|extracts|categories",
        @Query("piprop") piProp: String = "thumbnail",
        @Query("pithumbsize") thumbSize: Int = 420,
        @Query("exintro") exIntro: Int = 1,
        @Query("explaintext") exPlainText: Int = 1,
        @Query("exsentences") exSentences: Int = 3,
        @Query("cllimit") clLimit: Int = 6
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun searchCharacters(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("generator") generator: String = "search",
        @Query("gsrsearch") searchQuery: String,
        @Query("gsrnamespace") namespace: Int = 0,
        @Query("gsrlimit") limit: Int = 25,
        @Query("gsroffset") offset: Int? = null,
        @Query("prop") prop: String = "pageimages|extracts|categories",
        @Query("piprop") piProp: String = "thumbnail",
        @Query("pithumbsize") thumbSize: Int = 420,
        @Query("exintro") exIntro: Int = 1,
        @Query("explaintext") exPlainText: Int = 1,
        @Query("exsentences") exSentences: Int = 3,
        @Query("cllimit") clLimit: Int = 6
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getCharacterDetails(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("titles") titles: String,
        @Query("prop") prop: String = "pageimages|extracts|categories|revisions",
        @Query("piprop") piProp: String = "thumbnail",
        @Query("pithumbsize") thumbSize: Int = 720,
        @Query("exintro") exIntro: Int = 1,
        @Query("explaintext") exPlainText: Int = 1,
        @Query("rvprop") rvProp: String = "content",
        @Query("rvslots") rvSlots: String = "main",
        @Query("cllimit") clLimit: Int = 15,
        @Query("redirects") redirects: Int = 1
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getPageImages(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("titles") titles: String,
        @Query("generator") generator: String = "images",
        @Query("gimlimit") limit: Int = 40,
        @Query("prop") prop: String = "imageinfo",
        @Query("iiprop") iiProp: String = "url|mime|size",
        @Query("redirects") redirects: Int = 1
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getCategoryStats(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("titles") titles: String = "Category:Characters",
        @Query("prop") prop: String = "categoryinfo",
        @Query("meta") meta: String = "siteinfo",
        @Query("siprop") siProp: String = "statistics"
    ): WikiQueryResponse

    @GET("api.php")
    suspend fun getBatchThumbnails(
        @Query("action") action: String = "query",
        @Query("format") format: String = "json",
        @Query("formatversion") formatVersion: Int = 2,
        @Query("titles") titles: String,
        @Query("prop") prop: String = "pageimages",
        @Query("piprop") piProp: String = "thumbnail",
        @Query("pithumbsize") thumbSize: Int = 420,
        @Query("redirects") redirects: Int = 1
    ): WikiQueryResponse

    companion object {
        private const val BASE_URL = "https://dc.fandom.com/"

        fun create(): DcWikiService {
            val userAgentInterceptor = Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "DCVaultAndroid/1.0 (Multiverse Encyclopedia)")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(userAgentInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(DcWikiService::class.java)
        }
    }
}
