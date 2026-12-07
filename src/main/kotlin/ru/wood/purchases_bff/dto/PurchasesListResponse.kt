package ru.wood.purchases_bff.dto

data class PurchasesListResponse(
    val items: List<PurchaseResponse>,
    val totalElements: Int,
    val totalPages: Int,
    val currentPage: Int,
    val pageSize: Int,
)
