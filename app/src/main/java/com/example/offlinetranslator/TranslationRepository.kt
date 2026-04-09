package com.example.offlinetranslator

import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions

class TranslationRepository {

    fun translate(
        text: String,
        source: String,
        target: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(source)
            .setTargetLanguage(target)
            .build()

        val translator = Translation.getClient(options)

        translator.downloadModelIfNeeded()
            .addOnSuccessListener {
                translator.translate(text)
                    .addOnSuccessListener { translatedText ->
                        onSuccess(translatedText)
                        translator.close()
                    }
                    .addOnFailureListener {
                        onError("Translation failed")
                        translator.close()
                    }
            }
            .addOnFailureListener {
                onError("Model download failed")
                translator.close()
            }
    }

    fun close() {
        // No longer holding a single translator instance
    }
}
