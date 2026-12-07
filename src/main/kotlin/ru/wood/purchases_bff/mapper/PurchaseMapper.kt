package ru.wood.purchases_bff.mapper

import ru.wood.purchases_bff.dto.CreatePurchaseRequest
import ru.wood.purchases_bff.dto.PurchaseResponse
import ru.wood.purchases_bff.dto.UpdatePurchaseRequest
import ru.wood.purchases.proto.PurchaseResponse as PurchaseGrpcResponse
import ru.wood.purchases.proto.CreatePurchaseRequest as CreatePurchaseGrpcRequest
import ru.wood.purchases.proto.UpdatePurchaseRequest as UpdatePurchaseGrpcRequest

object PurchaseMapper {

    fun CreatePurchaseRequest.toGrpc(createdBy: String): CreatePurchaseGrpcRequest {
        return CreatePurchaseGrpcRequest.newBuilder()
            .setCategory(category)
            .setName(name)
            .setAmount(amount)
            .setCurrency(currency)
            .setDescription(description ?: "")
            .setReceiptUrl(receiptUrl ?: "")
            .setMerchant(merchant ?: "")
            .addAllTags(tags)
            .setCreatedBy(createdBy)
            .build()
    }

    fun UpdatePurchaseRequest.toGrpc(id: String): UpdatePurchaseGrpcRequest {
        return UpdatePurchaseGrpcRequest.newBuilder()
            .setId(id)
            .also { builder ->
                category?.let { builder.setCategory(it) }
                name?.let { builder.setName(it) }
                amount?.let { builder.setAmount(it) }
                currency?.let { builder.setCurrency(it) }
                description?.let { builder.setDescription(it) }
                receiptUrl?.let { builder.setReceiptUrl(it) }
                merchant?.let { builder.setMerchant(it) }
                if (clearTags) {
                    builder.setClearTags(true)
                } else {
                    tags?.let { builder.addAllTags(it) }
                }
            }
            .build()
    }

    fun PurchaseGrpcResponse.toDto(): PurchaseResponse {
        return PurchaseResponse(
            id = id,
            category = category,
            name = name,
            amount = amount,
            currency = currency,
            description = description.ifEmpty { null },
            receiptUrl = receiptUrl.ifEmpty { null },
            merchant = merchant.ifEmpty { null },
            tags = tagsList,
            createdBy = createdBy,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
    }
}
