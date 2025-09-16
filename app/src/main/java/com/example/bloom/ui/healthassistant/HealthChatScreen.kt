package com.example.bloom.ui.healthassistant

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.bloom.ui.theme.BloomTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay // Hanya untuk placeholder simulasi
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

// --- Struktur Data Contoh untuk API AI --- 
// Anda PERLU MENYESUAIKAN ini dengan struktur data API AI yang Anda pilih (misalnya, Gemini API)

// Mewakili satu pesan dalam format yang mungkin dibutuhkan API (misalnya, untuk riwayat chat)
// Peran (role) bisa "user" untuk pesan pengguna, atau "model" (atau "assistant") untuk respons AI.
data class ApiChatMessage(val role: String, val content: String)

// Struktur data yang dikirim sebagai request ke API AI (contoh)
data class ChatApiRequest(val messages: List<ApiChatMessage>)

// Struktur data yang diterima sebagai response dari API AI (contoh)
// API biasanya mengembalikan beberapa pilihan (choices), dan Anda mengambil yang terbaik.
data class ChatApiResponse(val choices: List<ApiChoice>?, val error: String? = null)
data class ApiChoice(val message: ApiChatMessage?) // Pesan yang dihasilkan AI ada di sini

// --- Akhir Struktur Data Contoh --- 

enum class SenderType { USER, AI }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val sender: SenderType,
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HealthChatScreen(
    navController: NavHostController 
) {
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("id", "ID"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e("TTS", "Bahasa Indonesia tidak didukung, menggunakan default.")
                    tts?.setLanguage(Locale.getDefault())
                } else {
                    Log.i("TTS", "TTS Engine siap dengan Bahasa Indonesia.")
                }
                ttsInitialized = true
            } else {
                Log.e("TTS", "Inisialisasi TTS Gagal! Status: $status")
            }
        }
        if (messages.isEmpty()) {
            messages.add(ChatMessage(text = "Halo! Saya asisten kesehatan AI Anda. Ada yang bisa saya bantu hari ini?", sender = SenderType.AI))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            Log.d("TTS", "Shutting down TTS engine.")
            tts?.stop(); tts?.shutdown(); tts = null; ttsInitialized = false
        }
    }

    fun speakText(text: String) {
        if (ttsInitialized && tts != null) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tts_utterance_id")
        } else { Log.e("TTS", "TTS tidak siap atau null.") }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Asisten Kesehatan AI") }, colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer, titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer)) },
        bottomBar = {
            ChatInputBar(
                inputText = inputText,
                onInputChange = { inputText = it },
                onSendClick = {
                    if (inputText.isNotBlank()) {
                        val userMessageText = inputText
                        val userMessage = ChatMessage(text = userMessageText, sender = SenderType.USER)
                        messages.add(userMessage)
                        keyboardController?.hide()
                        inputText = ""

                        coroutineScope.launch {
                            listState.animateScrollToItem(messages.size - 1)
                            val aiResponseText = getAIResponse(userMessageText, messages.toList().dropLast(1)) // Kirim riwayat sebelum pesan pengguna terakhir
                            if (aiResponseText != null) {
                                messages.add(ChatMessage(text = aiResponseText, sender = SenderType.AI))
                            } else {
                                messages.add(ChatMessage(text = "Maaf, terjadi kesalahan saat menghubungi AI. Coba lagi nanti.", sender = SenderType.AI))
                            }
                            listState.animateScrollToItem(messages.size - 1)
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                ChatMessageItem(message = message, onSpeakClicked = { speakText(message.text) })
            }
        }
    }
}

// --- INI BAGIAN UTAMA UNTUK INTEGRASI AI ANDA --- 
suspend fun getAIResponse(userInput: String, chatHistory: List<ChatMessage>): String? {
    Log.i("AI_API_Real", "Mempersiapkan permintaan ke API AI untuk: '$userInput'")

    // 1. Ubah riwayat chat lokal (List<ChatMessage>) ke format yang dibutuhkan API (List<ApiChatMessage>)
    val apiChatHistory = chatHistory.map { msg ->
        ApiChatMessage(
            role = if (msg.sender == SenderType.USER) "user" else "model", // Sesuaikan "model" jika API Anda menggunakan "assistant"
            content = msg.text
        )
    }.toMutableList()
    // Tambahkan pesan pengguna saat ini ke riwayat untuk API
    apiChatHistory.add(ApiChatMessage(role = "user", content = userInput))

    // 2. Buat objek request untuk API
    val apiRequest = ChatApiRequest(messages = apiChatHistory.takeLast(10)) // Ambil beberapa pesan terakhir (sesuaikan dengan batasan API)
    Log.d("AI_API_Real", "Request payload (contoh): $apiRequest")

    // 3. Lakukan Panggilan Jaringan Asinkron (di thread IO)
    return withContext(Dispatchers.IO) {
        try {
            Log.i("AI_API_Real", "LANGKAH ANDA: Lakukan panggilan jaringan ke API AI di sini!")
            Log.i("AI_API_Real", "Contoh: val apiResponse = YourRetrofitService.instance.generateChatCompletion(YOUR_API_KEY, apiRequest)")

            // --- AWAL BAGIAN YANG PERLU ANDA IMPLEMENTASIKAN DENGAN API AI PILIHAN ANDA --- 
            // TODO: 
            // A. PILIH LAYANAN AI (misalnya, Google AI Studio untuk Gemini API, OpenAI API, dll.) & DAPATKAN API KEY.
            //
            // B. TAMBAHKAN LIBRARY NETWORKING (Retrofit + Gson/Moshi, atau Ktor) ke build.gradle.kts (Module :app).
            //    Contoh (Retrofit + Gson):
            //    implementation("com.squareup.retrofit2:retrofit:2.9.0")
            //    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
            //    implementation("com.google.code.gson:gson:2.10.1")
            //    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0") // Untuk debugging
            //
            // C. BUAT DATA CLASS KOTLIN (seperti ChatApiRequest & ChatApiResponse di atas) yang SESUAI DENGAN STRUKTUR JSON API PILIHAN ANDA.
            //
            // D. BUAT RETROFIT SERVICE INTERFACE (atau Ktor Client setup).
            //    Contoh Interface Retrofit:
            //    interface MyAiApiService {
            //        @POST("your_api_endpoint_here") // Ganti dengan endpoint API Anda
            //        suspend fun getChatResponse(
            //            @Header("Authorization") apiKey: String, // Atau cara otentikasi lain
            //            @Body requestBody: ChatApiRequest // Request body Anda
            //        ): Response<ChatApiResponse> // Response dari Retrofit
            //    }
            //
            // E. INISIALISASI RETROFIT (atau Ktor Client) di suatu tempat (misalnya, objek singleton).
            //
            // F. DAPATKAN API KEY ANDA DARI TEMPAT YANG AMAN (jangan hardcode di sini). 
            //    Untuk pengembangan: simpan di local.properties & akses via BuildConfig.
            //    Contoh akses: val apiKey = BuildConfig.YOUR_API_KEY_NAME 
            //
            // G. BUAT PANGGILAN API MENGGUNAKAN SERVICE YANG SUDAH DIBUAT.
            //    Contoh:
            //    val myApiKey = "Bearer YOUR_ACTUAL_API_KEY" // Ambil dari tempat aman!
            //    val response = YourRetrofitService.instance.getChatResponse(apiKey = myApiKey, requestBody = apiRequest)
            //
            // H. PROSES RESPONSE DARI API.
            //    if (response.isSuccessful && response.body() != null) {
            //        val chatApiResponse = response.body()!!
            //        val aiGeneratedText = chatApiResponse.choices?.firstOrNull()?.message?.content
            //        Log.i("AI_API_Real", "Respons sukses dari API: $aiGeneratedText")
            //        return@withContext aiGeneratedText // Kembalikan teks yang dihasilkan AI
            //    } else {
            //        Log.e("AI_API_Real", "Error dari API: ${response.code()} - ${response.message()}")
            //        Log.e("AI_API_Real", "Error body: ${response.errorBody()?.string()}")
            //        return@withContext null // Kembalikan null jika ada error dari API
            //    }
            // --- AKHIR BAGIAN YANG PERLU ANDA IMPLEMENTASIKAN --- 

            // Untuk sementara, sampai Anda implementasi di atas, kita gunakan placeholder:
            delay(1200) // Simulasi waktu tunggu jaringan
            val placeholderText = "Respons AI placeholder: '$userInput' diterima. Implementasi API call di getAIResponse() masih TODO."
            Log.i("AI_API_Real", "Mengembalikan placeholder karena API call belum diimplementasi: $placeholderText")
            placeholderText

        } catch (e: Exception) {
            Log.e("AI_API_Real", "Exception saat mencoba memanggil API AI (atau dalam placeholder): ${e.message}", e)
            // Berikan pesan error yang lebih umum ke pengguna jika terjadi exception tak terduga
            null 
        }
    }
}


@Composable
fun ChatInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    val context = LocalContext.current
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val results: ArrayList<String>? = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) { onInputChange(results[0]) }
        } else { Log.e("STT", "Speech recognition failed. Code: ${result.resultCode}") }
    }

    fun launchSttIntent() {
        val sttIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Silakan berbicara...")
        }
        try { speechRecognizerLauncher.launch(sttIntent) }
        catch (e: ActivityNotFoundException) { Toast.makeText(context, "Input suara tidak tersedia.", Toast.LENGTH_SHORT).show() }
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) { launchSttIntent() }
        else { Toast.makeText(context, "Izin merekam audio diperlukan.", Toast.LENGTH_SHORT).show() }
    }

    Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 4.dp) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                when (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)) {
                    PackageManager.PERMISSION_GRANTED -> launchSttIntent()
                    else -> requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }) { Icon(Icons.Filled.Mic, "Input Suara", tint = MaterialTheme.colorScheme.primary) }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = inputText, onValueChange = onInputChange, placeholder = { Text("Ketik pesan...") },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions.Default.copy(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSendClick() }),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onSendClick, enabled = inputText.isNotBlank()) {
                Icon(Icons.AutoMirrored.Filled.Send, "Kirim Pesan", tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f))
            }
        }
    }
}

@Composable
fun ChatMessageItem(message: ChatMessage, onSpeakClicked: () -> Unit) {
    val isUserMessage = message.sender == SenderType.USER
    val bubbleColor = if (isUserMessage) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val textColor = if (isUserMessage) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
    val horizontalArrangement = if (isUserMessage) Arrangement.End else Arrangement.Start

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = horizontalArrangement, verticalAlignment = Alignment.Bottom) {
        if (isUserMessage) { Spacer(modifier = Modifier.weight(0.2f)) }
        Box(
            modifier = Modifier
                .fillMaxWidth(if (isUserMessage) 0.8f else 0.7f)
                .clip(RoundedCornerShape(topStart = if (isUserMessage) 16.dp else 0.dp, topEnd = if (isUserMessage) 0.dp else 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(bubbleColor).padding(12.dp)
        ) { Text(message.text, color = textColor, fontSize = 16.sp) }
        if (message.sender == SenderType.AI && message.text.isNotBlank()) {
            IconButton(onClick = onSpeakClicked, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.VolumeUp, "Baca Pesan AI", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        } else if (!isUserMessage) { Spacer(modifier = Modifier.width(36.dp)) }
        if (!isUserMessage) { Spacer(modifier = Modifier.weight(0.2f)) }
    }
}

@Preview(showBackground = true)
@Composable
fun HealthChatScreenPreview() { BloomTheme { HealthChatScreen(navController = rememberNavController()) } }
