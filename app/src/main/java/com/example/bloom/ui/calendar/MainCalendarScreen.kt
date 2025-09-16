package com.example.bloom.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color // Tetap dibutuhkan untuk kasus lain jika ada
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.bloom.data.PeriodEntry
import com.example.bloom.data.PeriodEntryDao
import com.example.bloom.ui.navigation.AppDestinations
import com.example.bloom.ui.theme.BloomTheme
// Import warna baru dari tema Bloom
import com.example.bloom.ui.theme.BloomPinkContainer
import com.example.bloom.ui.theme.BloomPinkDark
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCalendarScreen(
    navController: NavHostController,
    viewModel: MainCalendarViewModel
) {
    var currentYearMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedStartDate by remember { mutableStateOf<LocalDate?>(null) }
    val loggedPeriods by viewModel.loggedPeriods.collectAsState()
    val today = LocalDate.now()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pilih Tanggal Mulai Periode") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    selectedStartDate?.let { startDate ->
                        val startDateEpochDay = startDate.toEpochDay()
                        navController.navigate(
                            AppDestinations.addPeriodEntryRouteWithSingleDate(startDateEpochDay)
                        )
                    }
                },
                enabled = selectedStartDate != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Lanjut & Tambah Detail")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 8.dp)
        ) {
            CalendarHeader(
                yearMonth = currentYearMonth,
                onPreviousMonthClicked = { currentYearMonth = currentYearMonth.minusMonths(1) },
                onNextMonthClicked = { currentYearMonth = currentYearMonth.plusMonths(1) },
                modifier = Modifier.padding(vertical = 8.dp)
            )
            DaysOfWeekHeader(modifier = Modifier.padding(vertical = 4.dp))
            MonthDaysGrid(
                yearMonth = currentYearMonth,
                selectedDate = selectedStartDate,
                loggedPeriods = loggedPeriods,
                today = today,
                onDateClicked = { date ->
                    selectedStartDate = if (selectedStartDate == date) {
                        null
                    } else {
                        date
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CalendarHeader(
    yearMonth: YearMonth,
    onPreviousMonthClicked: () -> Unit,
    onNextMonthClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPreviousMonthClicked) {
            Icon(Icons.Filled.ArrowBackIosNew, contentDescription = "Bulan Sebelumnya")
        }
        Text(
            text = "${yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${yearMonth.year}",
            style = MaterialTheme.typography.headlineSmall
        )
        IconButton(onClick = onNextMonthClicked) {
            Icon(Icons.Filled.ArrowForwardIos, contentDescription = "Bulan Berikutnya")
        }
    }
}

@Composable
fun DaysOfWeekHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        val days = listOf(DayOfWeek.SUNDAY) + DayOfWeek.values().filter { it != DayOfWeek.SUNDAY }
        days.forEach { dayOfWeek ->
            Text(
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MonthDaysGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate?,
    loggedPeriods: List<PeriodEntry>,
    today: LocalDate,
    onDateClicked: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstOfMonth = yearMonth.atDay(1)
    val firstDayOfWeekValue = firstOfMonth.dayOfWeek.let { if (it == DayOfWeek.SUNDAY) 7 else it.value }
    val dayOffset = (firstDayOfWeekValue % 7)

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(dayOffset) {
            Box(modifier = Modifier.aspectRatio(1f))
        }
        items(daysInMonth) { dayOfMonth ->
            val date = yearMonth.atDay(dayOfMonth + 1)
            val isPeriodDay = loggedPeriods.any { entry ->
                val dbStartDate = LocalDate.ofInstant(java.time.Instant.ofEpochMilli(entry.startDate), ZoneOffset.UTC)
                val dbEndDate = entry.endDate?.let { LocalDate.ofInstant(java.time.Instant.ofEpochMilli(it), ZoneOffset.UTC) } ?: dbStartDate
                !date.isBefore(dbStartDate) && !date.isAfter(dbEndDate)
            }
            DayCell(
                date = date,
                isSelected = date == selectedDate,
                isPeriodDay = isPeriodDay,
                isToday = date == today,
                onClick = { onDateClicked(date) }
            )
        }
    }
}

@Composable
fun DayCell(
    date: LocalDate,
    isSelected: Boolean,
    isPeriodDay: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Menggunakan warna dari tema Bloom yang baru
    val periodBackgroundColor = BloomPinkContainer
    val onPeriodBackgroundColor = BloomPinkDark // Warna teks di atas latar periode

    val todayMarkerColor = MaterialTheme.colorScheme.tertiary

    var cellModifier = modifier
        .aspectRatio(1f)
        .clip(CircleShape)

    val dayNumberTextColor: Color

    when {
        isSelected -> {
            cellModifier = cellModifier.background(MaterialTheme.colorScheme.primary)
            dayNumberTextColor = MaterialTheme.colorScheme.onPrimary
        }
        isPeriodDay -> {
            cellModifier = cellModifier.background(periodBackgroundColor)
            dayNumberTextColor = onPeriodBackgroundColor
        }
        else -> {
            dayNumberTextColor = MaterialTheme.colorScheme.onBackground
            if (isToday) {
                cellModifier = cellModifier.border(1.5.dp, todayMarkerColor, CircleShape)
            }
        }
    }

    cellModifier = cellModifier.clickable(onClick = onClick)

    Box(
        modifier = cellModifier.padding(if (isToday) 2.dp else 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyLarge,
                color = dayNumberTextColor,
                textAlign = TextAlign.Center
            )
            if (isToday) {
                Text(
                    text = "TODAY",
                    fontSize = 8.sp,
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        isPeriodDay -> onPeriodBackgroundColor
                        else -> todayMarkerColor
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 1.dp)
                )
            }
        }
    }
}

// Concrete Dummy DAO implementation for Preview
class DummyPeriodEntryDao : PeriodEntryDao {
    override fun getAllEntries(): Flow<List<PeriodEntry>> = flowOf(emptyList())
    override suspend fun insert(periodEntry: PeriodEntry) { /* No-op for preview */ }
    override suspend fun getEntryById(id: Long): PeriodEntry? = null
    override suspend fun delete(periodEntry: PeriodEntry) { /* No-op for preview */ }
}

@Preview(showBackground = true, name = "Main Calendar Screen Preview")
@Composable
fun MainCalendarScreenPreview() {
    BloomTheme {
        val dummyDao = DummyPeriodEntryDao()
        val dummyViewModel: MainCalendarViewModel = viewModel(
            factory = MainCalendarViewModelFactory(dummyDao)
        )
        MainCalendarScreen(navController = rememberNavController(), viewModel = dummyViewModel)
    }
}

@Preview(showBackground = true, name = "Day Cell - Period Day")
@Composable
fun DayCellPreviewPeriod() {
    BloomTheme {
        DayCell(date = LocalDate.now().minusDays(1), isSelected = false, isPeriodDay = true, isToday = false, onClick = {})
    }
}

@Preview(showBackground = true, name = "Day Cell - Selected")
@Composable
fun DayCellPreviewSelected() {
    BloomTheme {
        DayCell(date = LocalDate.now(), isSelected = true, isPeriodDay = false, isToday = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "Day Cell - Today (not period/selected)")
@Composable
fun DayCellPreviewToday() {
    BloomTheme {
        DayCell(date = LocalDate.now(), isSelected = false, isPeriodDay = false, isToday = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "Day Cell - Normal")
@Composable
fun DayCellPreviewNormal() {
    BloomTheme {
        DayCell(date = LocalDate.now().plusDays(1), isSelected = false, isPeriodDay = false, isToday = false, onClick = {})
    }
}

@Preview(showBackground = true, name = "Day Cell - Today & Period")
@Composable
fun DayCellPreviewTodayAndPeriod() {
    BloomTheme {
        DayCell(date = LocalDate.now(), isSelected = false, isPeriodDay = true, isToday = true, onClick = {})
    }
}

@Preview(showBackground = true, name = "Day Cell - Today & Selected & Period")
@Composable
fun DayCellPreviewTodaySelectedPeriod() {
    BloomTheme {
        DayCell(date = LocalDate.now(), isSelected = true, isPeriodDay = true, isToday = true, onClick = {})
    }
}
