package com.example.testbnijetpack.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.testbnijetpack.viewmodel.FormViewModel
import com.example.testbnijetpack.model.Field

@Composable
fun DynamicFieldRenderer(
    field: Field,
    viewModel: FormViewModel,
    modifier: Modifier = Modifier
) {
    val value = viewModel.getFieldValue(field.key)
    val error = viewModel.validationErrors[field.key]

    when (field.type.lowercase()) {
        "text" -> DynamicTextField(
            field = field,
            value = value,
            error = error,
            onValueChanged = { viewModel.updateFieldValue(field.key, it) },
            modifier = modifier
        )
        "select" -> DynamicSelectField(
            field = field,
            viewModel = viewModel,
            error = error,
            onValueChanged = { viewModel.updateFieldValue(field.key, it) },
            modifier = modifier
        )
        else -> {
            // Fallback for unknown field types
            DynamicTextField(
                field = field,
                value = value,
                error = error,
                onValueChanged = { viewModel.updateFieldValue(field.key, it) },
                modifier = modifier
            )
        }
    }
}