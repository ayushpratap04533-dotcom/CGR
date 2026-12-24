package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class Product(
    val sku: String,
    val name: String,
    val unit: String,
    val category: String
)

enum class OrderStatus(val code: String, val label: String) {
    PENDING("PENDING", "Pending"),
    NEEDS_CLARIFICATION("NEEDS CLARIFICATION", "Needs Clarification"),
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromCode(code: String): OrderStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING
    }
}

@Immutable
data class OrderDraft(
    val id: Int,
    val customer: String,
    val product: Product,
    val quantity: Int,
    val enteredUnit: String,
    val status: OrderStatus,
    val issue: String?,
    val createdAt: Long = System.currentTimeMillis()
) {
    val referenceCode: String
        get() = "WF-DEMO-${id.toString().padStart(3, '0')}"

    val canApprove: Boolean
        get() = status == OrderStatus.PENDING && issue == null
}

@Immutable
data class SmartCheckResult(
    val isValid: Boolean,
    val message: String?
)

object AppCatalogue {
    val products: List<Product> = listOf(
        Product(sku = "R001", name = "Premium Rice", unit = "Bag", category = "Grains"),
        Product(sku = "W002", name = "Wheat Flour", unit = "Bag", category = "Grains"),
        Product(sku = "S003", name = "Sugar", unit = "Kg", category = "Essentials"),
        Product(sku = "O004", name = "Cooking Oil", unit = "Tin", category = "Oils")
    )

    val unitOptions: List<String> = listOf("Bag", "Packet", "Bora", "Kg", "Tin", "Box")

    val frequentBuyers: List<String> = listOf(
        "Rahul Traders",
        "City Stores",
        "Balaji Mart",
        "Gupta Kirana"
    )

    fun findBySku(sku: String): Product =
        products.firstOrNull { it.sku.equals(sku, ignoreCase = true) } ?: products.first()
}

object SmartUnitValidator {
    fun validate(product: Product, enteredUnit: String): SmartCheckResult {
        val cleanUnit = enteredUnit.trim()
        return if (cleanUnit.equals(product.unit, ignoreCase = true)) {
            SmartCheckResult(isValid = true, message = null)
        } else {
            SmartCheckResult(
                isValid = false,
                message = "Unit mismatch: catalogue requires ${product.unit}, but you entered $cleanUnit."
            )
        }
    }
}
