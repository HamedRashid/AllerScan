package com.allerscan.app.models

data class Prediction(
    val id: Int,
    val foodImageId: Int,
    val foodItemId: Int,
    val allergenId: Int,
    val confidence: Float,
    val predictedAt: String
)