package com.allerscan.app.models

data class ScanResult(
    val foodName: String,
    val confidence: Float,
    val allergens: List<Allergen>,
    val imagePath: String
)