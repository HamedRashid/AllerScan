package com.allerscan.app.models

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val createdAt: String? = null
)