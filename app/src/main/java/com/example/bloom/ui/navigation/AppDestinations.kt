package com.example.bloom.ui.navigation

object AppDestinations {
    const val HOME_ROUTE = "home" // <-- RUTE BARU UNTUK HOME
    const val SHOW_SNACKBAR_ARG = "showSnackbarAfterSave"
    const val PERIOD_HISTORY_ROUTE = "period_history?${SHOW_SNACKBAR_ARG}={${SHOW_SNACKBAR_ARG}}"

    const val ARG_START_DATE_MILLIS = "startDateMillis"
    const val ARG_END_DATE_MILLIS = "endDateMillis"
    // Rute untuk AddPeriodEntryScreen, menerima startDate dan endDate opsional
    const val ADD_PERIOD_ENTRY_ROUTE = "add_period_entry?${ARG_START_DATE_MILLIS}={${ARG_START_DATE_MILLIS}}&${ARG_END_DATE_MILLIS}={${ARG_END_DATE_MILLIS}}"

    const val SETTINGS_ROUTE = "settings"
    const val MAIN_CALENDAR_ROUTE = "main_calendar"
    const val HEALTH_CHAT_ROUTE = "health_chat"
    const val WELLNESS_TIPS_ROUTE = "wellness_tips"

    fun periodHistoryRouteWithSnackbar(showSnackbar: Boolean) = "period_history?${SHOW_SNACKBAR_ARG}=${showSnackbar}"

    fun addPeriodEntryRouteWithDates(startDateMillis: Long, endDateMillis: Long) =
        "add_period_entry?${ARG_START_DATE_MILLIS}=${startDateMillis}&${ARG_END_DATE_MILLIS}=${endDateMillis}"

    // Overload untuk kasus jika hanya ada startDate (endDate akan sama dengan startDate atau ditangani khusus)
    fun addPeriodEntryRouteWithSingleDate(dateMillis: Long) =
        "add_period_entry?${ARG_START_DATE_MILLIS}=${dateMillis}&${ARG_END_DATE_MILLIS}=${dateMillis}"
    
    // Fungsi untuk membuat rute dasar tanpa tanggal (menggunakan default -1L), berguna dari HomeScreen
    fun addPeriodEntryRoute() = "add_period_entry?${ARG_START_DATE_MILLIS}=-1&${ARG_END_DATE_MILLIS}=-1"
}
