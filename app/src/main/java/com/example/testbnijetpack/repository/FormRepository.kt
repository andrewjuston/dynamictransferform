package com.example.testbnijetpack.repository


import com.example.testbnijetpack.model.Field
import com.example.testbnijetpack.model.FormConfig
import kotlinx.serialization.json.Json

class FormRepository {

    private val json = Json { ignoreUnknownKeys = true }

    fun parseFormConfig(jsonString: String): Result<FormConfig> {
        return try {
            val config = json.decodeFromString<FormConfig>(jsonString)
            Result.success(config)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun validateField(field: Field, value: String): ValidationResult {
        val errors = mutableListOf<String>()

        // Required field validation
        if (field.requiredField && value.isBlank()) {
            errors.add("Field is required")
            return ValidationResult(false, errors)
        }

        if (value.isNotEmpty()) {
            // Min length validation
            field.minLength?.let { min ->
                if (value.length < min) {
                    errors.add("Minimum ${min} characters required")
                }
            }

            // Max length validation
            field.maxLength?.let { max ->
                if (value.length > max) {
                    errors.add("Maximum ${max} characters allowed")
                }
            }

            // Regex validation
            field.regexValidation?.let { regex ->
                try {
                    if (!Regex(regex).matches(value)) {
                        errors.add("Invalid format")
                    }
                } catch (e: Exception) {
                    // Invalid regex, skip validation
                }
            }
        }

        return ValidationResult(errors.isEmpty(), errors)
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String>
)