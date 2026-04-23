package com.example.testbnijetpack.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.testbnijetpack.ui.components.DynamicSection
import com.example.testbnijetpack.viewmodel.FormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicTransferScreen(
    jsonString: String,
    viewModel: FormViewModel = viewModel(),
    onFormValidated: (Map<String, String>) -> Unit = {}
) {
    val context = LocalContext.current
    val formConfig by viewModel.formConfig.collectAsState()
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage

    // Load form config on first composition
    LaunchedEffect(jsonString) {
        viewModel.loadFormConfig(jsonString)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = formConfig?.data?.title ?: "Transfer Form",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp)
            ) {
                Button(
                    onClick = {
                        if (viewModel.validateForm()) {
                            val jsonOutput = viewModel.getSubmissionJson()
                            if (jsonOutput != null) {
                                // ✅ Show Toast with JSON
                                onFormValidated(viewModel.formValues.toMap())
                            } else {
                                Toast.makeText(
                                    context,
                                    "Failed to generate JSON",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }}
                    },
                    modifier = Modifier.fillMaxSize(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6B4EE6),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(percent = 50),
                    enabled = !isLoading
                ) {
                    Text(
                        text = "Lanjut ke Konfirmasi",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorMessage ?: "Unknown error",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadFormConfig(jsonString) }) {
                            Text("Retry")
                        }
                    }
                }

                formConfig != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Account Section
                        formConfig?.data?.account?.let { accountFields ->
                            DynamicSection(
                                title = "Account",
                                fields = accountFields,
                                viewModel = viewModel
                            )
                        }

                        // Address Section
                        formConfig?.data?.address?.let { addressFields ->
                            DynamicSection(
                                title = "Address",
                                fields = addressFields,
                                viewModel = viewModel
                            )
                        }

                        // Additional Section
                        formConfig?.data?.additional?.let { additionalFields ->
                            DynamicSection(
                                title = "Additional",
                                fields = additionalFields,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}