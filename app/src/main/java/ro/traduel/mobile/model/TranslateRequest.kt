package ro.traduel.mobile.model

data class TranslateRequest(
    val text: String,
    val sourceLanguage: String,
    val targetLanguage: String
)
