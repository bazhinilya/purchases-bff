package ru.wood.purchases_bff.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.CancellationException
import mu.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import ru.wood.purchases_bff.dto.CreatePurchaseRequest
import ru.wood.purchases_bff.dto.PurchaseResponse
import ru.wood.purchases_bff.dto.PurchasesListResponse
import ru.wood.purchases_bff.dto.UpdatePurchaseRequest
import ru.wood.purchases_bff.service.PurchaseServiceBff

@RestController
@RequestMapping("/api/v1/purchases")
@Tag(name = "Purchases")
class PurchaseController(
    private val purchaseService: PurchaseServiceBff,
) {

    private val log = KotlinLogging.logger {}

    @PostMapping
    @Operation(summary = "Create a new purchase")
    @ApiResponse(responseCode = "201", description = "Purchase created")
    suspend fun create(
        @RequestBody request: CreatePurchaseRequest,
    ): ResponseEntity<PurchaseResponse> {
        log.info { "POST /api/v1/purchases" }
        return try {
            val response = purchaseService.createPurchase(request)
            ResponseEntity.status(HttpStatus.CREATED).body(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error(e) { "Error creating purchase" }
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get purchase by ID")
    @ApiResponse(responseCode = "200", description = "Purchase found")
    @ApiResponse(responseCode = "404", description = "Purchase not found")
    suspend fun getById(
        @Parameter(description = "Purchase ID") @PathVariable id: String,
    ): ResponseEntity<PurchaseResponse> {
        log.info { "GET /api/v1/purchases/$id" }
        return try {
            val response = purchaseService.getPurchase(id)
            ResponseEntity.ok(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).build()
        } catch (e: Exception) {
            log.error(e) { "Error getting purchase by id=$id" }
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }

    @GetMapping
    @Operation(summary = "List purchases with pagination")
    @ApiResponse(responseCode = "200", description = "Purchases list")
    suspend fun list(
        @Parameter(description = "Page number") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "Page size") @RequestParam(defaultValue = "20") size: Int,
        @Parameter(description = "Sort field, e.g. created_at,desc") @RequestParam(required = false) sort: String?,
    ): ResponseEntity<PurchasesListResponse> {
        log.info { "GET /api/v1/purchases page=$page size=$size sort=$sort" }
        return try {
            val response = purchaseService.listPurchases(page, size, sort)
            ResponseEntity.ok(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.error(e) { "Error listing purchases" }
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update a purchase")
    @ApiResponse(responseCode = "200", description = "Purchase updated")
    @ApiResponse(responseCode = "404", description = "Purchase not found")
    suspend fun update(
        @Parameter(description = "Purchase ID") @PathVariable id: String,
        @RequestBody request: UpdatePurchaseRequest,
    ): ResponseEntity<PurchaseResponse> {
        log.info { "PATCH /api/v1/purchases/$id" }
        return try {
            val response = purchaseService.updatePurchase(id, request)
            ResponseEntity.ok(response)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).build()
        } catch (e: Exception) {
            log.error(e) { "Error updating purchase id=$id" }
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a purchase")
    @ApiResponse(responseCode = "204", description = "Purchase deleted")
    @ApiResponse(responseCode = "404", description = "Purchase not found")
    suspend fun delete(
        @Parameter(description = "Purchase ID") @PathVariable id: String,
    ): ResponseEntity<Void> {
        log.info { "DELETE /api/v1/purchases/$id" }
        return try {
            purchaseService.deletePurchase(id)
            ResponseEntity.noContent().build()
        } catch (e: CancellationException) {
            throw e
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).build()
        } catch (e: Exception) {
            log.error(e) { "Error deleting purchase id=$id" }
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()
        }
    }
}
