package ru.wood.purchases_bff.dto

data class UpdatePurchaseRequest(
    val category: String? = null,
    val name: String? = null,
    val amount: Double? = null,
    val currency: String? = null,
    val description: String? = null,
    val receiptUrl: String? = null,
    val merchant: String? = null,
    val tags: List<String>? = null,
    val clearTags: Boolean = false,
)
