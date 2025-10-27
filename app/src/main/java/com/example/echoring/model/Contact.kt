package com.example.echoring.model

@kotlinx.serialization.Serializable
data class Contact(
    val name: String,
    val phone: String,
    val photoUri: String? = null
)