package com.example.agenticlender.data

sealed class Screen(val route: String) {
    object HomeScreen: Screen("main")
    object PropertyScreen: Screen("property")
    object MortgageScreen: Screen("mortgage")
    object ReviewScreen: Screen("review")
    object SettingsScreen: Screen("settings")
}