package com.example.testbnijetpack

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.testbnijetpack.model.TransferInquiryModel
import com.example.testbnijetpack.ui.screens.DynamicTransferScreen
import com.example.testbnijetpack.ui.screens.TransferInquiryScreen
import com.example.testbnijetpack.viewmodel.FormViewModel

class MainActivity : ComponentActivity() {
    private val sharedViewModel: FormViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val jsonString =
            "{\r\n\"data\": {\r\n\"title\": \"Transfer Luar Negri\",\r\n\"account\": [\r\n{\r\n\"key\": \"recipientType\",\r\n\"name\": \"Tipe Penerima\",\r\n\"type\": \"select\",\r\n\"requiredField\": true,\r\n\"example\": \"\",\r\n\"items\": [\r\n{\r\n\"key\": \"private\",\r\n\"name\": \"Private/Personal\"\r\n}\r\n]\r\n},\r\n{\r\n\"key\": \"accountName\",\r\n\"name\": \"Nama Lengkap Pemilik Akun\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"John Doe\",\r\n\"minLength\": 5,\r\n\"maxLength\": 140,\r\n\"regexValidation\": \"^[a-zA-Z ]+$\"\r\n},\r\n{\r\n\"key\": \"bankCode\",\r\n\"name\": \"Nama Bank\",\r\n\"type\": \"select\",\r\n\"requiredField\": true,\r\n\"example\": \"Please choose recipient's bank\",\r\n\"items\": [\r\n{\r\n\"key\": \"BUSAN_BANK_001\",\r\n\"name\": \"Busan Bank\"\r\n},\r\n{\r\n\"key\": \"CITYBANK_KOREA_002\",\r\n\"name\": \"Citibank Korea\"\r\n},\r\n{\r\n\"key\": \"HSBC_045\",\r\n\"name\": \"HSBC\"\r\n}\r\n]\r\n},\r\n{\r\n\"key\": \"accountNumber\",\r\n\"name\": \"Nomor Rekening\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"1254693521232\",\r\n\"minLength\": 10,\r\n\"maxLength\": 16,\r\n\"regexValidation\": \"^[0-9]+$\"\r\n}\r\n],\r\n\"address\": [\r\n{\r\n\"key\": \"address-name\",\r\n\"name\": \"Alamat Lengkap\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"\",\r\n\"minLength\": 3,\r\n\"maxLength\": 255,\r\n\"regexValidation\": \"^[a-zA-Z0-9 ]+$\"\r\n},\r\n{\r\n\"key\": \"address-country\",\r\n\"name\": \"Negara\",\r\n\"type\": \"select\",\r\n\"requiredField\": true,\r\n\"example\": \"Choose a country\",\r\n\"items\": [\r\n{\r\n\"key\": \"AR\",\r\n\"name\": \"Argentina\"\r\n},\r\n{\r\n\"key\": \"BR\",\r\n\"name\": \"Brazil\"\r\n},\r\n{\r\n\"key\": \"ID\",\r\n\"name\": \"Indonesia\"\r\n}\r\n]\r\n}\r\n],\r\n\"additional\": [\r\n{\r\n\"key\": \"email\",\r\n\"name\": \"Email\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"example@example.ex\",\r\n\"maxLength\": 255,\r\n\"regexValidation\": \"^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\\\.[A-Za-z]{2,}$\"\r\n},\r\n{\r\n\"key\": \"notes\",\r\n\"name\": \"Catatan\",\r\n\"type\": \"text\",\r\n\"requiredField\": false,\r\n\"example\": \"note\",\r\n\"maxLength\": 255,\r\n\"regexValidation\": \"^[a-zA-Z0-9 ]+$\"\r\n}\r\n]\r\n}\r\n}"

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "dynamic_form") {
                    composable("dynamic_form") {
                        DynamicTransferScreen(
                            jsonString = jsonString,
                            viewModel = sharedViewModel,
                            onFormValidated = { formData ->
                                val transferData = TransferInquiryModel(
                                    accountName = formData["accountName"],
                                    accountNumber = formData["accountNumber"],
                                    bankName = sharedViewModel.getFieldDisplayName("bankCode"),
                                    recipientType = sharedViewModel.getFieldDisplayName("recipientType"),
                                    address = formData["address-name"],
                                    country = sharedViewModel.getFieldDisplayName("address-country"),
                                    email = formData["email"],
                                    notes = formData["notes"]
                                )
                                // ✅ Navigate with arguments
                                navController.navigate("transfer_inquiry") {
                                    launchSingleTop = true
                                }
                                // Optionally pass data via ViewModel or SavedStateHandle
                                sharedViewModel.setTransferData(transferData)
                            }
                        )
                    }
                    composable("transfer_inquiry") {
                        // Get data from ViewModel or arguments
                        val transferData by sharedViewModel.transferData.collectAsState()
                        if (transferData != null) {
                            TransferInquiryScreen(transferData!!)
                        } else {
                            // Handle case where data is missing (e.g., direct navigation)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
//                                verticalArrangement = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "No form data available",
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = { navController.popBackStack() }) {
                                    Text("Go Back")
                                }
                            }
                        }

                    }
                }
            }
        }
    }


    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        val jsonString =
            "{\r\n\"data\": {\r\n\"title\": \"Transfer Luar Negri\",\r\n\"account\": [\r\n{\r\n\"key\": \"recipientType\",\r\n\"name\": \"Tipe Penerima\",\r\n\"type\": \"select\",\r\n\"requiredField\": true,\r\n\"example\": \"\",\r\n\"items\": [\r\n{\r\n\"key\": \"private\",\r\n\"name\": \"Private/Personal\"\r\n}\r\n]\r\n},\r\n{\r\n\"key\": \"accountName\",\r\n\"name\": \"Nama Lengkap Pemilik Akun\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"John Doe\",\r\n\"minLength\": 5,\r\n\"maxLength\": 140,\r\n\"regexValidation\": \"^[a-zA-Z ]+$\"\r\n},\r\n{\r\n\"key\": \"bankCode\",\r\n\"name\": \"Nama Bank\",\r\n\"type\": \"select\",\r\n\"requiredField\": true,\r\n\"example\": \"Please choose recipient's bank\",\r\n\"items\": [\r\n{\r\n\"key\": \"BUSAN_BANK_001\",\r\n\"name\": \"Busan Bank\"\r\n},\r\n{\r\n\"key\": \"CITYBANK_KOREA_002\",\r\n\"name\": \"Citibank Korea\"\r\n},\r\n{\r\n\"key\": \"HSBC_045\",\r\n\"name\": \"HSBC\"\r\n}\r\n]\r\n},\r\n{\r\n\"key\": \"accountNumber\",\r\n\"name\": \"Nomor Rekening\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"1254693521232\",\r\n\"minLength\": 10,\r\n\"maxLength\": 16,\r\n\"regexValidation\": \"^[0-9]+$\"\r\n}\r\n],\r\n\"address\": [\r\n{\r\n\"key\": \"address-name\",\r\n\"name\": \"Alamat Lengkap\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"\",\r\n\"minLength\": 3,\r\n\"maxLength\": 255,\r\n\"regexValidation\": \"^[a-zA-Z0-9 ]+$\"\r\n},\r\n{\r\n\"key\": \"address-country\",\r\n\"name\": \"Negara\",\r\n\"type\": \"select\",\r\n\"requiredField\": true,\r\n\"example\": \"Choose a country\",\r\n\"items\": [\r\n{\r\n\"key\": \"AR\",\r\n\"name\": \"Argentina\"\r\n},\r\n{\r\n\"key\": \"BR\",\r\n\"name\": \"Brazil\"\r\n},\r\n{\r\n\"key\": \"ID\",\r\n\"name\": \"Indonesia\"\r\n}\r\n]\r\n}\r\n],\r\n\"additional\": [\r\n{\r\n\"key\": \"email\",\r\n\"name\": \"Email\",\r\n\"type\": \"text\",\r\n\"requiredField\": true,\r\n\"example\": \"example@example.ex\",\r\n\"maxLength\": 255,\r\n\"regexValidation\": \"^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\\\.[A-Za-z]{2,}$\"\r\n},\r\n{\r\n\"key\": \"notes\",\r\n\"name\": \"Catatan\",\r\n\"type\": \"text\",\r\n\"requiredField\": false,\r\n\"example\": \"note\",\r\n\"maxLength\": 255,\r\n\"regexValidation\": \"^[a-zA-Z0-9 ]+$\"\r\n}\r\n]\r\n}\r\n}"

        MaterialTheme() {
            DynamicTransferScreen(
                jsonString = jsonString,
                onFormValidated = { formData ->
                    // Handle validated form data
                    Log.d("FormData", formData.toString())
                }
            )
        }
    }
}
