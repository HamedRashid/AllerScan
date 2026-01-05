package com.allerscan.app.models

data class Allergen(
    val id: Int,
    val name: String,
    val severity: String,
    val description: String?,
    val icon: String?
)