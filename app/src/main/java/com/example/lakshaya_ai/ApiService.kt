package com.example.lakshaya_ai

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

// Data models
data class TopStream(
    val stream: String,
    val prob: Double
)

data class PredictionResponse(
    val recommended_stream: String,
    val confidence: Double,
    val top3: List<TopStream>
)

// API Interface
interface ApiService {
    @POST("predict")
    fun predict(@Body payload: Map<String, Int>): Call<PredictionResponse>
}
