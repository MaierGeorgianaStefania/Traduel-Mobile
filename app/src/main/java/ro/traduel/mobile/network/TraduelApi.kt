package ro.traduel.mobile.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import ro.traduel.mobile.model.Language
import ro.traduel.mobile.model.TranslateRequest
import ro.traduel.mobile.model.TranslateResponse

interface TraduelApi {
    @GET("api/languages")
    suspend fun getLanguages(): List<Language>

    @POST("api/translations")
    suspend fun translate(@Body request: TranslateRequest): TranslateResponse
}
