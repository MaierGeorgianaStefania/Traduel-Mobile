package ro.traduel.mobile.model

data class TranslateResponse(
    val results: List<TranslationResult>,
    val failedProviders: List<String>
)
