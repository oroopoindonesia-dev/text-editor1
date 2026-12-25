package com.example.texteditornative

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TextEditorScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen() {
    val context = LocalContext.current

    var textContent by remember { mutableStateOf("") }
    var currentFileUri by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf("catatan_baru.txt") }

    fun readTextFromUri(uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
        } ?: ""
    }

    fun writeTextToUri(uri: Uri, text: String) {
        context.contentResolver.openOutputStream(uri, "wt")?.use { outputStream ->
            outputStream.write(text.toByteArray(Charsets.UTF_8))
        }
    }

    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                textContent = readTextFromUri(it)
                currentFileUri = it
                fileName = it.lastPathSegment?.substringAfterLast("/") ?: "dokumen.txt"
                Toast.makeText(context, "File dibuka", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal membuka: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val saveAsFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        uri?.let {
            try {
                writeTextToUri(it, textContent)
                currentFileUri = it
                fileName = it.lastPathSegment?.substringAfterLast("/") ?: "catatan.txt"
                Toast.makeText(context, "File tersimpan", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal menyimpan: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val charCount = textContent.length
    val wordCount = if (textContent.isBlank()) 0 else textContent.trim().split(Regex("\\s+")).size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                        Text(
                            text = "$wordCount kata · $charCount karakter",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(onClick = {
                        textContent = ""
                        currentFileUri = null
                        fileName = "catatan_baru.txt"
                    }) {
                        Text("Baru")
                    }
                    TextButton(onClick = {
                        openFileLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                    }) {
                        Text("Buka")
                    }
                    Button(
                        onClick = {
                            val uri = currentFileUri
                            if (uri != null) {
                                try {
                                    writeTextToUri(uri, textContent)
                                    Toast.makeText(context, "Perubahan disimpan", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    saveAsFileLauncher.launch(fileName)
                                }
                            } else {
                                saveAsFileLauncher.launch(fileName)
                            }
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Simpan")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (textContent.isEmpty()) {
                Text(
                    text = "Mulai mengetik di sini...",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                )
            }
            BasicTextField(
                value = textContent,
                onValueChange = { textContent = it },
                modifier = Modifier.fillMaxSize(),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary)
            )
        }
    }
}
