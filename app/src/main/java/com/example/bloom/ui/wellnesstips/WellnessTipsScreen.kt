package com.example.bloom.ui.wellnesstips

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bloom.ui.theme.BloomTheme

data class WellnessArticle(
    val id: Int,
    val title: String,
    val summary: String,
    // val fullContent: String, // Nantinya bisa untuk artikel lengkap
    // val imageUrl: String? = null // Jika ada gambar
)

// Contoh daftar artikel (placeholder)
val sampleWellnessArticles = listOf(
    WellnessArticle(
        1,
        "Nutrisi Penting Selama Siklus Menstruasi",
        "Ketahui makanan apa saja yang dapat membantu meredakan gejala PMS dan menjaga energi Anda tetap stabil sepanjang siklus."
    ),
    WellnessArticle(
        2,
        "Olahraga Ringan yang Aman Saat Menstruasi",
        "Tetap aktif dengan olahraga ringan yang terbukti aman dan bermanfaat untuk mengurangi kram dan meningkatkan mood."
    ),
    WellnessArticle(
        3,
        "Manajemen Stres untuk Keseimbangan Hormon",
        "Pelajari teknik relaksasi dan mindfulness untuk membantu menjaga keseimbangan hormon dan kesehatan mental Anda."
    ),
    WellnessArticle(
        4,
        "Pentingnya Tidur Berkualitas untuk Kesehatan Wanita",
        "Tidur yang cukup dan berkualitas sangat penting. Temukan tips untuk meningkatkan kualitas tidur Anda setiap malam."
    ),
    WellnessArticle(
        5,
        "Mitos dan Fakta Seputar Menstruasi",
        "Banyak mitos beredar tentang menstruasi. Mari kita bedah fakta-fakta penting yang perlu Anda ketahui."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WellnessTipsScreen(
    // navController: NavHostController // Jika perlu navigasi dari sini
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wellness Tips") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(sampleWellnessArticles) { article ->
                WellnessArticleCard(article = article)
            }
        }
    }
}

@Composable
fun WellnessArticleCard(article: WellnessArticle) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Anda bisa menambahkan tombol "Baca Selengkapnya" di sini nanti
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WellnessTipsScreenPreview() {
    BloomTheme {
        WellnessTipsScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun WellnessArticleCardPreview() {
    BloomTheme {
        WellnessArticleCard(sampleWellnessArticles.first())
    }
}
