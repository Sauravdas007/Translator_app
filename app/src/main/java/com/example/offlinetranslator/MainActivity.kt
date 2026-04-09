package com.example.offlinetranslator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.offlinetranslator.ui.theme.OfflineTranslatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OfflineTranslatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TranslatorScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun TranslatorScreen(
    modifier: Modifier = Modifier,
    viewModel: TranslatorViewModel = viewModel()
) {
    val languages = listOf(
        "en" to "English",
        "hi" to "Hindi",
        "fr" to "French",
        "de" to "German",
        "es" to "Spanish",
        "bn" to "Bengali",
        "te" to "Telugu",
        "ta" to "Tamil",
        "ur" to "Urdu"
    )

    var sourceExpanded by remember { mutableStateOf(false) }
    var targetExpanded by remember { mutableStateOf(false) }

    fun getLanguageName(code: String): String {
        return languages.find { it.first == code }?.second ?: code
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dynamic Language Row with Dropdowns and Swap
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            // Source Language Dropdown
            Column {
                Text(
                    text = getLanguageName(viewModel.sourceLang).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { sourceExpanded = true }
                        .padding(8.dp)
                )
                DropdownMenu(
                    expanded = sourceExpanded,
                    onDismissRequest = { sourceExpanded = false }
                ) {
                    languages.forEach { (code, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                viewModel.updateSourceLang(code)
                                sourceExpanded = false
                            }
                        )
                    }
                }
            }

            Text(
                text = "⇄",
                fontSize = 24.sp,
                modifier = Modifier
                    .clickable { viewModel.swapLanguages() }
                    .padding(8.dp)
            )

            // Target Language Dropdown
            Column {
                Text(
                    text = getLanguageName(viewModel.targetLang).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { targetExpanded = true }
                        .padding(8.dp)
                )
                DropdownMenu(
                    expanded = targetExpanded,
                    onDismissRequest = { targetExpanded = false }
                ) {
                    languages.forEach { (code, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                viewModel.updateTargetLang(code)
                                targetExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Input TextField
        TextField(
            value = viewModel.inputText,
            onValueChange = { viewModel.updateInput(it) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter text to translate") },
            minLines = 3,
            maxLines = 6
        )

        // Translate Button
        Button(
            onClick = { viewModel.translate() },
            enabled = viewModel.inputText.isNotBlank() && !viewModel.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Translate")
        }

        // Loading Indicator
        if (viewModel.isLoading) {
            CircularProgressIndicator()
        }

        // Output Text
        if (viewModel.outputText.isNotEmpty()) {
            Text(
                text = viewModel.outputText,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TranslatorScreenPreview() {
    OfflineTranslatorTheme {
        TranslatorScreen()
    }
}
