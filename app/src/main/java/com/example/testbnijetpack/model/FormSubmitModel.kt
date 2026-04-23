package com.example.testbnijetpack.model

import kotlinx.serialization.Serializable

@Serializable
data class FormSubmitModel(
    val account: Map<String, String>,
    val address: Map<String, String>,
    val additional: Map<String, String>,
    val timestamp: Long = System.currentTimeMillis()
)
