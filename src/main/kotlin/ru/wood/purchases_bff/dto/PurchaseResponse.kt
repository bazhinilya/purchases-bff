package ru.wood.purchases_bff.dto

data class PurchaseResponse(
    val id: String,
    val category: String,
    val name: String,
    val amount: Double,
    val currency: String,
    val description: String?,
    val receiptUrl: String?,
    val merchant: String?,
    val tags: List<String>,
    val createdBy: String,
    val createdAt: String,
    val updatedAt: String,
)
