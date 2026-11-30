package com.example.legalmind

data class PredictionResponse(
    val predicted_strength: String?,
    val probabilities_percent: Map<String, Double>?,
    val model_test_score: Double?
)