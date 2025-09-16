package com.example.bloom.ui.home

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth // Icon untuk Kalender
import androidx.compose.material.icons.filled.Chat // Ikon untuk AI Chat
import androidx.compose.material.icons.filled.DateRange // Icon untuk Riwayat/Learn Cycle
import androidx.compose.material.icons.filled.EditNote // Contoh ikon untuk insight/Log Symptoms
import androidx.compose.material.icons.filled.MedicalServices // Contoh ikon untuk Health Assistance
import androidx.compose.material.icons.filled.Spa // Contoh ikon untuk Wellness tips
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.bloom.ui.navigation.AppDestinations // Kita perlu ini
import com.example.bloom.ui.theme.BloomTheme

// --- Definisi yang disalin dari PeriodHistoryScreen ---
enum class InsightType { LOG_SYMPTOMS, LEARN_CYCLE, WELLNESS_TIPS }
data class InsightData(val title: String, val icon: ImageVector, val type: InsightType)
fun getSampleInsights(): List<InsightData> {
    return listOf(
        InsightData("Log your symptoms", Icons.Filled.EditNote, InsightType.LOG_SYMPTOMS),
        InsightData("Learn your cycle", Icons.Filled.DateRange, InsightType.LEARN_CYCLE),
        InsightData("Wellness tips", Icons.Filled.Spa, InsightType.WELLNESS_TIPS)
    )
}

enum class AssistanceType { AI_CHAT, SYMPTOM_CHECKER } // FIND_SPECIALIST dihapus sementara
data class AssistanceData(val title: String, val icon: ImageVector, val type: AssistanceType)
fun getSampleAssistanceItems(): List<AssistanceData> {
    return listOf(
        AssistanceData("AI Health Chat", Icons.Filled.Chat, AssistanceType.AI_CHAT),
        AssistanceData("Symptom Checker", Icons.Filled.MedicalServices, AssistanceType.SYMPTOM_CHECKER)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightCardItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(150.dp)
            .height(180.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun DailyInsightsSection(navController: NavHostController) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            "My daily insights",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant, // Sesuaikan dengan tema HomeScreen jika perlu
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            items(getSampleInsights()) { insight ->
                InsightCardItem(
                    title = insight.title,
                    icon = insight.icon,
                    onClick = {
                        Log.d("HomeScreen", "Insight card clicked: ${insight.type}")
                        when (insight.type) {
                            InsightType.LOG_SYMPTOMS -> navController.navigate(AppDestinations.addPeriodEntryRoute()) // Arahkan ke pencatatan
                            InsightType.LEARN_CYCLE -> navController.navigate(AppDestinations.MAIN_CALENDAR_ROUTE) // Arahkan ke kalender
                            InsightType.WELLNESS_TIPS -> navController.navigate(AppDestinations.WELLNESS_TIPS_ROUTE) // Arahkan ke wellness tips
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun HealthAssistanceSection(navController: NavHostController) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            "Health Assistance",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant, // Sesuaikan dengan tema HomeScreen jika perlu
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            items(getSampleAssistanceItems()) { item ->
                 InsightCardItem(
                    title = item.title,
                    icon = item.icon,
                    onClick = {
                        Log.d("HomeScreen", "Assistance card clicked: ${item.type}")
                        when (item.type) {
                            AssistanceType.AI_CHAT -> navController.navigate(AppDestinations.HEALTH_CHAT_ROUTE)
                            AssistanceType.SYMPTOM_CHECKER -> { /* TODO: Navigasi ke Symptom Checker jika ada */ }
                        }
                    }
                )
            }
        }
    }
}
// --- Akhir definisi yang disalin ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Bloom") }, // Atau "Beranda"
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp) // Jarak antar section
        ) {
            item {
                DailyInsightsSection(navController = navController)
            }

            item {
                HealthAssistanceSection(navController = navController)
            }

            item {
                FeatureNavigationSection(navController = navController)
            }
        }
    }
}

@Composable
fun FeatureNavigationSection(navController: NavHostController, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Fitur Utama",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        FeatureCard(
            title = "Kalender Siklus",
            icon = Icons.Filled.CalendarMonth,
            onClick = { navController.navigate(AppDestinations.MAIN_CALENDAR_ROUTE) }
        )
        FeatureCard(
            title = "Riwayat Periode",
            icon = Icons.Filled.DateRange,
            onClick = { navController.navigate(AppDestinations.PERIOD_HISTORY_ROUTE) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    BloomTheme {
        HomeScreen(navController = rememberNavController())
    }
}
