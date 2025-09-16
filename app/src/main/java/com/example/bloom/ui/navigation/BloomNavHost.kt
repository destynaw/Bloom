package com.example.bloom.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.bloom.BloomApplication
import com.example.bloom.ui.addentry.AddPeriodEntryScreen
import com.example.bloom.ui.addentry.AddPeriodEntryViewModel
import com.example.bloom.ui.addentry.AddPeriodEntryViewModelFactory
import com.example.bloom.ui.calendar.MainCalendarScreen
import com.example.bloom.ui.calendar.MainCalendarViewModel
import com.example.bloom.ui.calendar.MainCalendarViewModelFactory
import com.example.bloom.ui.healthassistant.HealthChatScreen
import com.example.bloom.ui.home.HomeScreen // <-- IMPORT BARU
import com.example.bloom.ui.periodhistory.PeriodHistoryScreen
import com.example.bloom.ui.periodhistory.PeriodHistoryViewModel
import com.example.bloom.ui.periodhistory.PeriodHistoryViewModelFactory
import com.example.bloom.ui.settings.SettingsScreen
import com.example.bloom.ui.wellnesstips.WellnessTipsScreen
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun BloomNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val application = context.applicationContext as BloomApplication
    val periodEntryDao = application.database.periodEntryDao()
    val coroutineScope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = AppDestinations.HOME_ROUTE, // <-- START DESTINATION BARU
        modifier = modifier
    ) {
        // --- ENTRI BARU UNTUK HOME SCREEN ---
        composable(AppDestinations.HOME_ROUTE) {
            HomeScreen(navController = navController)
        }
        // ------------------------------------

        composable(
            route = AppDestinations.PERIOD_HISTORY_ROUTE,
            arguments = listOf(navArgument(AppDestinations.SHOW_SNACKBAR_ARG) {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { backStackEntry ->
            val showSnackbar = backStackEntry.arguments?.getBoolean(AppDestinations.SHOW_SNACKBAR_ARG) ?: false
            val periodHistoryViewModelFactory = PeriodHistoryViewModelFactory(periodEntryDao)
            val periodHistoryViewModel: PeriodHistoryViewModel = viewModel(factory = periodHistoryViewModelFactory)
            PeriodHistoryScreen(
                modifier = Modifier,
                viewModel = periodHistoryViewModel,
                showSnackbarAfterSave = showSnackbar,
                onSnackbarShown = {
                    // Optional: Logic to prevent re-showing snackbar
                },
                // Hapus navigasi yang tidak lagi relevan dari sini jika sudah ada di HomeScreen
                onNavigateToMainCalendar = { navController.navigate(AppDestinations.MAIN_CALENDAR_ROUTE) }
                // onNavigateToHealthChat sudah tidak relevan dari sini, dipindah ke HomeScreen
            )
        }

        composable(
            route = AppDestinations.ADD_PERIOD_ENTRY_ROUTE,
            arguments = listOf(
                navArgument(AppDestinations.ARG_START_DATE_MILLIS) {
                    type = NavType.LongType; defaultValue = -1L
                },
                navArgument(AppDestinations.ARG_END_DATE_MILLIS) {
                    type = NavType.LongType; defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val startDateEpochDay = backStackEntry.arguments?.getLong(AppDestinations.ARG_START_DATE_MILLIS) ?: -1L
            val endDateEpochDay = backStackEntry.arguments?.getLong(AppDestinations.ARG_END_DATE_MILLIS) ?: -1L

            val addPeriodEntryViewModelFactory = AddPeriodEntryViewModelFactory(periodEntryDao)
            val addPeriodEntryViewModel: AddPeriodEntryViewModel = viewModel(factory = addPeriodEntryViewModelFactory)
            AddPeriodEntryScreen(
                modifier = Modifier,
                initialStartDateEpochDay = startDateEpochDay,
                initialEndDateEpochDay = endDateEpochDay,
                onSaveClick = { startDate: LocalDate, endDate: LocalDate, symptoms: String, notes: String ->
                    coroutineScope.launch {
                        val success = addPeriodEntryViewModel.saveEntry(startDate, endDate, symptoms, notes)
                        if (success) {
                            // Navigasi kembali ke Home setelah menyimpan, atau ke History dengan snackbar
                            navController.navigate(AppDestinations.periodHistoryRouteWithSnackbar(true)) {
                                popUpTo(AppDestinations.HOME_ROUTE) // Pop up to Home
                                launchSingleTop = true
                            }
                        } else {
                            println("BloomNavHost: Failed to save entry")
                        }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppDestinations.SETTINGS_ROUTE) {
            SettingsScreen()
        }

        composable(AppDestinations.MAIN_CALENDAR_ROUTE) {
            val calendarViewModelFactory = MainCalendarViewModelFactory(periodEntryDao)
            val calendarViewModel: MainCalendarViewModel = viewModel(factory = calendarViewModelFactory)
            MainCalendarScreen(
                navController = navController,
                viewModel = calendarViewModel
            )
        }

        composable(AppDestinations.HEALTH_CHAT_ROUTE) {
            HealthChatScreen(navController = navController)
        }

        composable(AppDestinations.WELLNESS_TIPS_ROUTE) {
            WellnessTipsScreen()
        }
    }
}
