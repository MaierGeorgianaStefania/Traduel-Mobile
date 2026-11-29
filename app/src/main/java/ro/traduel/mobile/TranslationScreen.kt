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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.CancellationException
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
                LanguageSelector("Limba sursă", languages, sourceLanguage, targetLanguage) {
                    sourceLanguage = it
                }
                LanguageSelector("Limba țintă", languages, targetLanguage, sourceLanguage) {
                    targetLanguage = it
                }
            }
        }
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Text de tradus") },
            placeholder = { Text("Introdu textul aici…") },
            minLines = 5,
            supportingText = { Text("${text.length} caractere") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TranslationScreenPreview() {
    MaterialTheme {
        TranslationScreen()
    }
}
