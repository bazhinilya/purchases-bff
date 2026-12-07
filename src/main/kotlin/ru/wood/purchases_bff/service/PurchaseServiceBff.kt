package ru.wood.purchases_bff.service

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.kotlin.circuitbreaker.executeSuspendFunction
import kotlinx.coroutines.reactive.awaitSingle
import mu.KotlinLogging
import org.springframework.security.core.context.ReactiveSecurityContextHolder
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import ru.wood.purchases.proto.DeletePurchaseRequest
import ru.wood.purchases.proto.GetPurchaseRequest
import ru.wood.purchases.proto.ListPurchasesRequest
import ru.wood.purchases.proto.PurchaseServiceGrpcKt.PurchaseServiceCoroutineStub
import ru.wood.purchases_bff.dto.CreatePurchaseRequest
import ru.wood.purchases_bff.dto.PurchaseResponse
import ru.wood.purchases_bff.dto.PurchasesListResponse
import ru.wood.purchases_bff.dto.UpdatePurchaseRequest
import ru.wood.purchases_bff.mapper.PurchaseMapper.toDto
import ru.wood.purchases_bff.mapper.PurchaseMapper.toGrpc

@Service
class PurchaseServiceBff(
    private val purchaseServiceStub: PurchaseServiceCoroutineStub,
    circuitBreakerRegistry: CircuitBreakerRegistry,
) {

    private val log = KotlinLogging.logger {}

    private val circuitBreaker = circuitBreakerRegistry.circuitBreaker("purchaseService")

    private suspend fun getCreatedBy(): String {
        return ReactiveSecurityContextHolder.getContext()
            .map { ctx ->
                ctx.authentication?.name
                    ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required")
            }
            .awaitSingle()
    }

    suspend fun createPurchase(request: CreatePurchaseRequest): PurchaseResponse {
        log.info { "Creating purchase" }
        val createdBy = getCreatedBy()
        return circuitBreaker.executeSuspendFunction {
            val grpcRequest = request.toGrpc(createdBy)
            val response = purchaseServiceStub.createPurchase(grpcRequest)
            val dto = response.toDto()
            log.info { "Purchase created: id=${dto.id}" }
            dto
        }
    }

    suspend fun getPurchase(id: String): PurchaseResponse {
        log.info { "Getting purchase: id=$id" }
        val request = GetPurchaseRequest.newBuilder().setId(id).build()
        return circuitBreaker.executeSuspendFunction {
            val response = purchaseServiceStub.getPurchase(request)
            response.toDto()
        }
    }

    suspend fun updatePurchase(id: String, request: UpdatePurchaseRequest): PurchaseResponse {
        log.info { "Updating purchase: id=$id" }
        val createdBy = getCreatedBy()
        return circuitBreaker.executeSuspendFunction {
            val grpcRequest = request.toGrpc(id)
            val response = purchaseServiceStub.updatePurchase(grpcRequest)
            response.toDto()
        }
    }

    suspend fun deletePurchase(id: String): Boolean {
        log.info { "Deleting purchase: id=$id" }
        val request = DeletePurchaseRequest.newBuilder().setId(id).build()
        return circuitBreaker.executeSuspendFunction {
            val response = purchaseServiceStub.deletePurchase(request)
            response.deleted
        }
    }

    suspend fun listPurchases(page: Int, size: Int, sort: String?): PurchasesListResponse {
        val sanitizedSize = minOf(size, 100)
        val sanitizedPage = maxOf(page, 0)

        log.info { "Listing purchases: page=$sanitizedPage, size=$sanitizedSize, sort=$sort" }
        val builder = ListPurchasesRequest.newBuilder()
            .setPage(sanitizedPage)
            .setSize(sanitizedSize)
        sort?.let { builder.setSort(it) }
        return circuitBreaker.executeSuspendFunction {
            val grpcResponse = purchaseServiceStub.listPurchases(builder.build())
            val items = grpcResponse.itemsList.map { it.toDto() }
            PurchasesListResponse(
                items = items,
                totalElements = grpcResponse.totalElements,
                totalPages = grpcResponse.totalPages,
                currentPage = grpcResponse.currentPage,
                pageSize = grpcResponse.pageSize,
            )
        }
    }
}
