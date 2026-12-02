package ro.traduel.mobile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ro.traduel.mobile.model.TranslateRequest
import ro.traduel.mobile.model.TranslationResult
import ro.traduel.mobile.model.Language
import ro.traduel.mobile.network.ApiClient
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun TranslationScreen() {
    var text by rememberSaveable { mutableStateOf("") }
    var sourceLanguage by rememberSaveable { mutableStateOf("ROMANIAN") }
    var targetLanguage by rememberSaveable { mutableStateOf("ENGLISH") }

    var languages by remember { mutableStateOf<List<Language>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableStateOf(0) }
    val isPreview = LocalInspectionMode.current
    val scope = rememberCoroutineScope()
    var translating by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<TranslationResult>>(emptyList()) }
    var failedProviders by remember { mutableStateOf<List<String>>(emptyList()) }
    var translationError by remember { mutableStateOf<String?>(null) }

    fun clearResults() {
        results = emptyList()
        failedProviders = emptyList()
        translationError = null
    }

    LaunchedEffect(retryCount) {
        if (isPreview) return@LaunchedEffect
        loading = true
        error = null
        try {
            val response = ApiClient.api.getLanguages()
            require(response.size >= 2 && response.map { it.value }.distinct().size == response.size)
            languages = response
            if (response.none { it.value == sourceLanguage }) {
                sourceLanguage = response.first().value
            }
            if (response.none { it.value == targetLanguage } || sourceLanguage == targetLanguage) {
                targetLanguage = response.first { it.value != sourceLanguage }.value
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "Nu am putut încărca limbile. Verifică dacă backendul este pornit."
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Traduel", style = MaterialTheme.typography.headlineLarge)
        Text("Compară traduceri și alege varianta potrivită pentru tine.")

        when {
            loading -> CircularProgressIndicator()
            error != null -> {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                Button(onClick = { retryCount++ }) {
                    Text("Încearcă din nou")
                }
            }
            else -> {
                LanguageSelector("Limba sursă", languages, sourceLanguage, targetLanguage, enabled = !translating) {
                    sourceLanguage = it
                    clearResults()
                }
                LanguageSelector("Limba țintă", languages, targetLanguage, sourceLanguage, enabled = !translating) {
                    targetLanguage = it
                    clearResults()
                }
            }
        }
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; clearResults() },
            enabled = !translating,
            label = { Text("Text de tradus") },
            placeholder = { Text("Introdu textul aici…") },
            minLines = 5,
            supportingText = { Text("${text.length} caractere") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            enabled = !loading && error == null && !translating && text.isNotBlank()
                    && sourceLanguage != targetLanguage,
            onClick = {
                clearResults()
                translating = true
                scope.launch {
                    try {
                        val response = ApiClient.api.translate(
                            TranslateRequest(text, sourceLanguage, targetLanguage)
                        )
                        results = response.results
                        failedProviders = response.failedProviders
                        if (results.isEmpty()) {
                            translationError = "Niciun serviciu nu a returnat o traducere. Încearcă din nou."
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: HttpException) {
                        translationError = if (e.code() == 502) {
                            "Serviciile de traducere nu sunt disponibile. Încearcă din nou."
                        } else {
                            "Cererea de traducere a eșuat. Încearcă din nou."
                        }
                    } catch (e: Exception) {
                        translationError = "Nu am putut obține traducerile. Verifică legătura cu backendul."
                    } finally {
                        translating = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (translating) "Se traduce…" else "Tradu")
        }
        if (translating) {
            CircularProgressIndicator()
            Text("Se așteaptă răspunsurile serviciilor de traducere…")
        }
        translationError?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
        if (failedProviders.isNotEmpty()) {
            Text("Servicii indisponibile: ${failedProviders.joinToString(", ")}.")
        }
        results.forEach { result ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(result.provider, style = MaterialTheme.typography.titleMedium)
                    Text(result.translatedText)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TranslationScreenPreview() {
    MaterialTheme {
        TranslationScreen()
    }
}
