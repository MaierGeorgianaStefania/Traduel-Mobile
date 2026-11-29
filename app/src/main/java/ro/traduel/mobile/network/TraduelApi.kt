package ro.traduel.mobile.network

import retrofit2.http.GET
import ro.traduel.mobile.model.Language

interface TraduelApi {
    @GET("api/languages")
    suspend fun getLanguages(): List<Language>
}
