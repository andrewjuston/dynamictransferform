package com.example.testbnijetpack.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.testbnijetpack.model.Field
import com.example.testbnijetpack.model.FormConfig
import com.example.testbnijetpack.model.FormSubmitModel
import com.example.testbnijetpack.model.TransferInquiryModel
import com.example.testbnijetpack.repository.FormRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class FormViewModel(
    private val repository: FormRepository = FormRepository()
) : ViewModel() {

    // Form configuration
    private val _formConfig = MutableStateFlow<FormConfig?>(null)
    val formConfig: StateFlow<FormConfig?> = _formConfig.asStateFlow()

    // Form values - using mutableStateMap for automatic recomposition
    private val _formValues = mutableStateMapOf<String, String>()
    val formValues: SnapshotStateMap<String, String> = _formValues

    // Expanded states for dropdowns
    private val _expandedStates = mutableStateMapOf<String, Boolean>()

    // Validation errors
    private val _validationErrors = mutableStateMapOf<String, String?>()
    val validationErrors: SnapshotStateMap<String, String?> = _validationErrors

    // Loading state
    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    // Error message
    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    // Load form configuration from JSON
    fun loadFormConfig(jsonString: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            repository.parseFormConfig(jsonString)
                .onSuccess { config ->
                    _formConfig.value = config
                }
                .onFailure { error ->
                    _errorMessage.value = "Failed to load form: ${error.message}"
                }

            _isLoading.value = false
        }
    }

    // Update field value
    fun updateFieldValue(key: String, value: String) {
        _formValues[key] = value
        // Clear error when user starts typing
        if (_validationErrors[key] != null) {
            _validationErrors[key] = null
        }
    }

    // Get field value
    fun getFieldValue(key: String): String {
        return _formValues[key] ?: ""
    }

    // Get Display Name for Select Fields
    fun getFieldDisplayName(key: String): String {
        val value = _formValues[key] ?: return ""
        val config = _formConfig.value ?: return value
        
        val allFields = config.data.account + config.data.address + config.data.additional
        val field = allFields.find { it.key == key }
        
        return field?.items?.find { it.key == value }?.name ?: value
    }

    // Toggle dropdown expansion
    fun setExpanded(key: String, expanded: Boolean) {
        _expandedStates[key] = expanded
    }

    fun isExpanded(key: String): Boolean {
        return _expandedStates[key] ?: false
    }

    // Validate a single field
    fun validateField(field: Field): Boolean {
        val value = getFieldValue(field.key)
        val result = repository.validateField(field, value)

        _validationErrors[field.key] = if (result.errors.isEmpty()) {
            null
        } else {
            result.errors.first()
        }

        return result.isValid
    }

    // Validate all fields in a section
    fun validateSection(fields: List<Field>): Boolean {
        var allValid = true
        fields.forEach { field ->
            if (!validateField(field)) {
                allValid = false
            }
        }
        return allValid
    }

    // Validate entire form
    fun validateForm(): Boolean {
        val config = _formConfig.value ?: return false

        return validateSection(config.data.account) &&
                validateSection(config.data.address) &&
                validateSection(config.data.additional)
    }

    // Get form data for submission
    fun getFormData(): Map<String, String> {
        return _formValues.toMap()
    }

    // Reset form
    fun resetForm() {
        _formValues.clear()
        _validationErrors.clear()
        _expandedStates.clear()
        _errorMessage.value = null
    }

    fun getSubmissionData(): FormSubmitModel? {
        val config = formConfig.value ?: return null

        return FormSubmitModel(
            account = formValues.filter { config.data.account.any { f -> f.key == it.key } },
            address = formValues.filter { config.data.address.any { f -> f.key == it.key } },
            additional = formValues.filter { config.data.additional.any { f -> f.key == it.key } }
        )
    }

    fun getSubmissionJson(): String? {
        return try {
            val submission = getSubmissionData() ?: return null
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                prettyPrint = true  // Makes it readable in Toast
            }.encodeToString(submission)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private val _transferData = MutableStateFlow<TransferInquiryModel?>(null)
    val transferData: StateFlow<TransferInquiryModel?> = _transferData.asStateFlow()

    fun setTransferData(data: TransferInquiryModel) {
        _transferData.value = data
    }

    fun clearTransferData() {
        _transferData.value = null
    }

    // Optional: one-time consumption
    fun consumeTransferData(): TransferInquiryModel? {
        val data = _transferData.value
        _transferData.value = null
        return data
    }

}
