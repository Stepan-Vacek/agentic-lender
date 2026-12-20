package com.example.agenticlender.data

import kotlinx.serialization.Serializable

@Serializable
data class PropertySpec(
    val propertyName: String,
    val askingPrice: Int,
    val bedroomCount: Int,
    val bathroomCount: Int,
    val squareFootage: Int,
    val propertyType: String,
    val berRating: String,
    val county: String
)