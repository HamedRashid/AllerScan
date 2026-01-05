package com.allerscan.app.models

data class FoodImage(
    val id: Int,
    val userId: Int,
    val imagePath: String,
    val capturedAt: String
)