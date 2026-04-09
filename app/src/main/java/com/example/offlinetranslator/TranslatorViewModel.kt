package com.example.offlinetranslator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.mlkit.nl.translate.TranslateLanguage

class TranslatorViewModel : ViewModel() {

    var inputText by mutableStateOf("")
        private set

    var outputText by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var sourceLang by mutableStateOf(TranslateLanguage.ENGLISH)
        private set

    var targetLang by mutableStateOf(TranslateLanguage.HINDI)
        private set

    private val repository = TranslationRepository()

    fun updateInput(text: String) {
        inputText = text
    }

    fun updateSourceLang(lang: String) {
        sourceLang = lang
    }

    fun updateTargetLang(lang: String) {
        targetLang = lang
    }

    fun swapLanguages() {
        val temp = sourceLang
        sourceLang = targetLang
        targetLang = temp
        // Reset output when languages are swapped
        outputText = ""
    }

    fun translate() {
        if (inputText.isBlank()) return

        isLoading = true
        outputText = "Processing..."

        repository.translate(
            text = inputText,
            source = sourceLang,
            target = targetLang,
            onSuccess = { translatedText ->
                outputText = translatedText
                isLoading = false
            },
            onError = { error ->
                outputText = error
                isLoading = false
            }
        )
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}
