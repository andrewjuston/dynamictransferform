package com.example.testbnijetpack.model

data class TransferInquiryModel(
    // Detail Penerima
    val accountName: String?,
    val accountNumber: String?,
    val bankName: String?,
    val recipientType: String?,

    // Informasi Kontak
    val address: String?,
    val country: String?,
    val email: String?,

    // Lainnya
    val notes: String?
)

