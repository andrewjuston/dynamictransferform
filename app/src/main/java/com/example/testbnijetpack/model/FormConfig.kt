package com.example.testbnijetpack.model

import kotlinx.serialization.Serializable

@Serializable
data class FormConfig(
    val data: FormData
)

@Serializable
data class FormData(
    val title: String,
    val account: List<Field>,
    val address: List<Field>,
    val additional: List<Field>
)

@Serializable
data class Field(
    val key: String,
    val name: String,
    val type: String,
    val requiredField: Boolean,
    val example: String? = null,
    val minLength: Int? = null,
    val maxLength: Int? = null,
    val regexValidation: String? = null,
    val items: List<Item>? = null
)

@Serializable
data class Item(
    val key: String,
    val name: String
)
