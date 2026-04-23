package com.example.testbnijetpack.ui.components


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.testbnijetpack.model.Field
import com.example.testbnijetpack.viewmodel.FormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicSelectField(
    field: Field,
    viewModel: FormViewModel,
    error: String?,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val expanded = viewModel.isExpanded(field.key)
    val currentValue = viewModel.getFieldValue(field.key)

    val selectedItem = field.items?.find { it.key == currentValue }?.name ?: ""

    Column(modifier = modifier) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { viewModel.setExpanded(field.key, !expanded) }
        ) {
            OutlinedTextField(
                value = selectedItem,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(
                        text = buildString {
                            append(field.name)
                            if (field.requiredField) append(" *")
                        }
                    )
                },
                placeholder = { field.example?.let { Text(it) } },
                modifier = Modifier
                    .menuAnchor()
                    .padding(vertical = 4.dp),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                isError = error != null
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { viewModel.setExpanded(field.key, false) }
            ) {
                field.items?.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.name) },
                        onClick = {
                            onValueChanged(item.key)
                            viewModel.setExpanded(field.key, false)
                        }
                    )
                }
            }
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
}