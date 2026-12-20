package com.example.agenticlender.data

import androidx.compose.ui.graphics.vector.ImageVector

data class NavItem(
    var label: String,
    val icon: ImageVector,
    val screen: Screen
)