package com.example.bloom.ui.periodhistory

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add // Impor ikon Add untuk FAB
import androidx.compose.material.icons.filled.DateRange // Untuk Empty State
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloom.data.PeriodEntry
import com.example.bloom.data.PeriodEntryDao // Diperlukan untuk Preview
import com.example.bloom.ui.theme.BloomTheme
import kotlinx.coroutines.flow.Flow // Diperlukan untuk Preview
import kotlinx.coroutines.flow.flowOf // Diperlukan untuk Preview
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit // Untuk Preview jika masih pakai System.currentTimeMillis


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodHistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: PeriodHistoryViewModel,
    showSnackbarAfterSave: Boolean,
    onSnackbarShown: () -> Unit,
    onNavigateToMainCalendar: () -> Unit
) {
    val entries by viewModel.allEntries.collectAsState()
    // Mengubah dateFormatter ke format yang lebih ringkas
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(showSnackbarAfterSave) {
        if (showSnackbarAfterSave) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = "Entri berhasil disimpan!",
                    duration = SnackbarDuration.Short
                )
                onSnackbarShown()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Periode") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToMainCalendar,
                icon = { Icon(Icons.Filled.Add, contentDescription = "Catat Periode Baru") },
                text = { Text("Catat Periode") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp) // Mengurangi jarak antar item
        ) {
            if (entries.isEmpty()) {
                item {
                    EmptyPeriodHistoryState(onNavigateToMainCalendar = onNavigateToMainCalendar)
                }
            } else {
                item {
                    Text(
                        "Data Tersimpan",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                items(entries, key = { it.id }) { entry ->
                    PeriodEntryItem( // Menggunakan PeriodEntryItem yang baru
                        entry = entry,
                        dateFormatter = dateFormatter,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyPeriodHistoryState(onNavigateToMainCalendar: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 64.dp) // Lebih banyak padding vertikal
    ) {
        Icon(
            imageVector = Icons.Filled.DateRange,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Belum Ada Riwayat",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Catat periode menstruasi Anda untuk melihat riwayatnya di sini.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onNavigateToMainCalendar,
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Catat Periode Sekarang", fontSize = 16.sp)
        }
    }
}

@Composable
fun PeriodEntryItem(
    entry: PeriodEntry,
    dateFormatter: SimpleDateFormat,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) { // Padding disesuaikan
            val startDateFormatted = dateFormatter.format(Date(entry.startDate))
            val endDateFormatted = entry.endDate?.let { dateFormatter.format(Date(it)) }

            // Tampilkan tanggal dalam satu baris
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = startDateFormatted,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (endDateFormatted != null) {
                    Text(
                        text = " - $endDateFormatted",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = " (Berlangsung)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary // Warna untuk menandakan berlangsung
                    )
                }
            }

            // Tampilkan durasi jika ada tanggal selesai
            entry.endDate?.let { endDateMillis ->
                val startLocalDate = Instant.ofEpochMilli(entry.startDate).atZone(ZoneId.systemDefault()).toLocalDate()
                val endLocalDate = Instant.ofEpochMilli(endDateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
                val duration = ChronoUnit.DAYS.between(startLocalDate, endLocalDate) + 1 // +1 karena inklusif
                if (duration > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Durasi: $duration hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (entry.symptoms?.isNotBlank() == true || entry.notes?.isNotBlank() == true) {
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }

            entry.symptoms?.takeIf { it.isNotBlank() }?.let {
                Text(
                    "Gejala: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2 // Batasi jumlah baris jika terlalu panjang
                )
            }

            entry.notes?.takeIf { it.isNotBlank() }?.let {
                Spacer(modifier = Modifier.height(if (entry.symptoms?.isNotBlank() == true) 4.dp else 0.dp))
                Text(
                    "Catatan: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2 // Batasi jumlah baris
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Period History Screen - Empty")
@Composable
fun PeriodHistoryScreenPreview_Empty() {
    BloomTheme {
        val mockDao = object : PeriodEntryDao {
            override suspend fun insert(periodEntry: PeriodEntry) {}
            override fun getAllEntries(): Flow<List<PeriodEntry>> = flowOf(emptyList())
            override suspend fun getEntryById(id: Long): PeriodEntry? = null
            override suspend fun delete(periodEntry: PeriodEntry) {}
        }
        PeriodHistoryScreen(
            viewModel = PeriodHistoryViewModel(mockDao),
            showSnackbarAfterSave = false,
            onSnackbarShown = {},
            onNavigateToMainCalendar = {}
        )
    }
}


@Preview(showBackground = true, name = "Period History Screen - With Data")
@Composable
fun PeriodHistoryScreenPreview_WithData() {
    BloomTheme {
        val currentTime = System.currentTimeMillis()
        val dayInMillis = TimeUnit.DAYS.toMillis(1)

        val previewEntries = listOf(
            PeriodEntry(
                id = 1,
                startDate = currentTime - dayInMillis * 30, // 30 hari lalu
                endDate = currentTime - dayInMillis * 25,   // selesai 25 hari lalu (durasi 6 hari)
                symptoms = "Cramps, Bloating, Sensitive skin around the chin area causing minor breakouts",
                notes = "Light flow overall, but surprisingly energetic on day 2. Tried some light yoga."
            ),
            PeriodEntry(
                id = 2,
                startDate = currentTime - dayInMillis * 5, // 5 hari lalu
                endDate = null, // Masih berlangsung
                symptoms = "Headache, Fatigue, Lower back pain starting to become noticeable",
                notes = "Feeling tired, took a nap in the afternoon. Craving chocolate."
            ),
            PeriodEntry(
                id = 3,
                startDate = currentTime - dayInMillis * 60,
                endDate = currentTime - dayInMillis * 55,
                symptoms = "No specific symptoms",
                notes = ""
            )
        )
        val mockDao = object : PeriodEntryDao {
            override suspend fun insert(periodEntry: PeriodEntry) {}
            override fun getAllEntries(): Flow<List<PeriodEntry>> = flowOf(previewEntries)
            override suspend fun getEntryById(id: Long): PeriodEntry? = null
            override suspend fun delete(periodEntry: PeriodEntry) {}
        }
        PeriodHistoryScreen(
            viewModel = PeriodHistoryViewModel(mockDao),
            showSnackbarAfterSave = false,
            onSnackbarShown = {},
            onNavigateToMainCalendar = {}
        )
    }
}
