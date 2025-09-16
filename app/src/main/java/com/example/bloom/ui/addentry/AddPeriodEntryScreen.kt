package com.example.bloom.ui.addentry

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bloom.ui.theme.BloomTheme
import java.time.LocalDate // Ditambahkan import LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPeriodEntryScreen(
    modifier: Modifier = Modifier,
    initialStartDateEpochDay: Long,
    // initialEndDateEpochDay tidak lagi secara eksplisit digunakan untuk logika utama,
    // karena endDate dihitung dari startDate
    @Suppress("UNUSED_PARAMETER") initialEndDateEpochDay: Long, // Tetap ada untuk struktur NavHost
    onSaveClick: (startDate: LocalDate, endDate: LocalDate, symptoms: String, notes: String) -> Unit,
    onNavigateBack: () -> Unit
) {
    var symptoms by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Konversi epoch day ke LocalDate untuk tanggal mulai
    val startDate = if (initialStartDateEpochDay != -1L) {
        LocalDate.ofEpochDay(initialStartDateEpochDay)
    } else {
        // Fallback jika tidak ada tanggal yang dikirim, seharusnya tidak terjadi dalam alur normal
        LocalDate.now()
    }

    // Hitung tanggal selesai: startDate + 4 hari (total 5 hari periode)
    val endDate = startDate.plusDays(4)

    val displayDateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, MMM dd, yyyy", Locale.getDefault())
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Log Periode & Detail") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start, // Ubah ke Start untuk teks
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Periode Tercatat:",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Mulai:", style = MaterialTheme.typography.titleMedium)
                    Text(startDate.format(displayDateFormatter), style = MaterialTheme.typography.bodyLarge)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Selesai (Prediksi):", style = MaterialTheme.typography.titleMedium)
                    Text(endDate.format(displayDateFormatter), style = MaterialTheme.typography.bodyLarge)
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("Gejala (misal: kram, pusing)") },
                placeholder = { Text("Contoh: Kram perut, lemas") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (opsional)") },
                placeholder = { Text("Hal lain yang ingin dicatat...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    onSaveClick(startDate, endDate, symptoms, notes)
                },
                modifier = Modifier.fillMaxWidth(),
                // Tombol selalu aktif karena tanggal sudah ditentukan
            ) {
                Text("Simpan Periode")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddPeriodEntryScreenPreview_WithDate() {
    BloomTheme {
        AddPeriodEntryScreen(
            initialStartDateEpochDay = LocalDate.now().toEpochDay(),
            initialEndDateEpochDay = LocalDate.now().toEpochDay(), // Nilai ini akan diabaikan oleh logika endDate
            onSaveClick = { _, _, _, _ -> /* Preview action */ },
            onNavigateBack = { /* Preview action */ }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddPeriodEntryScreenPreview_NoDateFallback() {
    BloomTheme {
        // Skenario fallback jika -1L dikirim (seharusnya tidak terjadi)
        AddPeriodEntryScreen(
            initialStartDateEpochDay = -1L,
            initialEndDateEpochDay = -1L,
            onSaveClick = { _, _, _, _ -> /* Preview action */ },
            onNavigateBack = { /* Preview action */ }
        )
    }
}
