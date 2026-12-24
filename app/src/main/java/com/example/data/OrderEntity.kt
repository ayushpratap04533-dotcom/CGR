package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "order_drafts")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customer: String,
    val sku: String,
    val quantity: Int,
    val enteredUnit: String,
    val status: String,
    val issue: String?,
    val createdAt: Long
) {
    fun toDomain(): OrderDraft = OrderDraft(
        id = id,
        customer = customer,
        product = AppCatalogue.findBySku(sku),
        quantity = quantity,
        enteredUnit = enteredUnit,
        status = OrderStatus.fromCode(status),
        issue = issue,
        createdAt = createdAt
    )
}
