package com.example.testbnijetpack.ui.components


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.testbnijetpack.model.Field

@Composable
fun DynamicTextField(
    field: Field,
    value: String,
    error: String?,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardType = when {
        field.key.contains("email", ignoreCase = true) -> KeyboardType.Email
        field.regexValidation?.contains("^[0-9]") == true -> KeyboardType.Number
        field.key.contains("phone", ignoreCase = true) -> KeyboardType.Phone
        else -> KeyboardType.Text
    }

    Column(modifier = modifier) {
            OutlinedTextField(
                value = value,
                onValueChange = { newValue: String ->
                    if (field.maxLength == null || newValue.length <= field.maxLength!!) {
                        onValueChanged(newValue)
                    }
                },
                label = {
                    Text(
                        text = buildString {
                            append(field.name)
                            if (field.requiredField) append(" *")
                        }
                    )
                },
                placeholder = { field.example?.let { Text(it) } },
                modifier = Modifier.padding(vertical = 4.dp),
                isError = error != null,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = field.type == "text"
            )
        }

        error?.let {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
