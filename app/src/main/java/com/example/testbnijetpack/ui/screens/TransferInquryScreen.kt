package com.example.testbnijetpack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.testbnijetpack.model.TransferInquiryModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferInquiryScreen(
    transferData: TransferInquiryModel
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konfirmasi Transaksi", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Mohon periksa kembali detail transaksi Anda sebelum melanjutkan.")

            SectionCard(title = "Detail Penerima") {
                InfoRow("Nama Akun", transferData.accountName)
                InfoRow("Nomor Rekening", transferData.accountNumber)
                InfoRow("Bank", transferData.bankName)
                InfoRow("Tipe Penerima", transferData.recipientType)
            }

            SectionCard(title = "Informasi Kontak") {
                InfoRow("Alamat", transferData.address)
                InfoRow("Negara", transferData.country)
                InfoRow("Email", transferData.email)
            }

            SectionCard(title = "Lainnya") {
                InfoRow("Catatan", transferData.notes ?: "-")
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value ?: "-", fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
    Divider(color = Color(0xFFEEEEEE))
}