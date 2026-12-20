package com.example.agenticlender.data

import kotlinx.serialization.Serializable

@Serializable
data class MortgageRecord(
    val income: Int,
    val debt: Int,
    val loan: Int,
    val propertyValue: Int,
    val status: String
)