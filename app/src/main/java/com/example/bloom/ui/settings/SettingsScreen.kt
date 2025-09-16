package com.example.bloom.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bloom.data.CycleSettingsRepository
import com.example.bloom.ui.theme.BloomTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    // navController: NavController // Akan ditambahkan jika perlu navigasi kembali otomatis
) {
    val context = LocalContext.current
    val cycleSettingsRepository = remember { CycleSettingsRepository(context) }

    var averageCycleLengthInput by remember { mutableStateOf("") }
    var averagePeriodLengthInput by remember { mutableStateOf("") }
    var cycleLengthError by remember { mutableStateOf<String?>(null) }
    var periodLengthError by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        averageCycleLengthInput = cycleSettingsRepository.getAverageCycleLength().toString()
        averagePeriodLengthInput = cycleSettingsRepository.getAveragePeriodLength().toString()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Terapkan padding dari Scaffold
                .padding(16.dp), // Padding tambahan untuk konten
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Pengaturan Siklus",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = averageCycleLengthInput,
                onValueChange = {
                    averageCycleLengthInput = it.filter { char -> char.isDigit() }
                    cycleLengthError = null // Clear error on change
                },
                label = { Text("Rata-rata Lama Siklus (hari)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = cycleLengthError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (cycleLengthError != null) {
                Text(
                    text = cycleLengthError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.Start)
                )
            }

            OutlinedTextField(
                value = averagePeriodLengthInput,
                onValueChange = {
                    averagePeriodLengthInput = it.filter { char -> char.isDigit() }
                    periodLengthError = null // Clear error on change
                },
                label = { Text("Rata-rata Lama Menstruasi (hari)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = periodLengthError != null,
                modifier = Modifier.fillMaxWidth()
            )
            if (periodLengthError != null) {
                Text(
                    text = periodLengthError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val cycleLength = averageCycleLengthInput.toIntOrNull()
                    val periodLength = averagePeriodLengthInput.toIntOrNull()
                    var isValid = true

                    if (cycleLength == null || cycleLength <= 0) {
                        cycleLengthError = "Masukkan angka yang valid (>0)"
                        isValid = false
                    }
                    if (periodLength == null || periodLength <= 0) {
                        periodLengthError = "Masukkan angka yang valid (>0)"
                        isValid = false
                    }
                    if (cycleLength != null && periodLength != null && periodLength > cycleLength) {
                        periodLengthError = "Lama menstruasi tidak boleh lebih dari lama siklus"
                        isValid = false
                    }

                    if (isValid && cycleLength != null && periodLength != null) {
                        cycleSettingsRepository.saveSettings(cycleLength, periodLength)
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Pengaturan berhasil disimpan!")
                        }
                        // Contoh menggunakan Toast jika Snackbar dirasa terlalu kompleks untuk saat ini
                        // Toast.makeText(context, "Pengaturan berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Pengaturan")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    BloomTheme {
        SettingsScreen()
    }
}
