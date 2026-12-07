package ru.wood.purchases_bff.dto

data class CreatePurchaseRequest(
    val category: String,
    val name: String,
    val amount: Double,
    val currency: String = "RUB",
    val description: String? = null,
    val receiptUrl: String? = null,
    val merchant: String? = null,
    val tags: List<String> = emptyList(),
)
