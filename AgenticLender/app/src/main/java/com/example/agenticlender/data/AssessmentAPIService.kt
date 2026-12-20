package com.example.agenticlender.data

import retrofit2.http.Body
import retrofit2.http.POST

interface AssessmentAPIService {
    @POST("/api/mortgage-assessment")
    suspend fun postAssessment(@Body spec: PropertySpec)
}