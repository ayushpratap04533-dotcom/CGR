package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OrderRepository(private val orderDao: OrderDao) {
    val orders: Flow<List<OrderDraft>> = orderDao.observeAll().map { entities ->
        entities.map(OrderEntity::toDomain)
    }

    suspend fun seedIfEmpty() {
        if (orderDao.count() == 0) {
            orderDao.insertAll(defaultSeedOrders())
        }
    }

    suspend fun resetDemoOrders() {
        orderDao.deleteAll()
        orderDao.insertAll(defaultSeedOrders())
    }

    suspend fun createOrder(
        customer: String,
        product: Product,
        quantity: Int,
        enteredUnit: String
    ): OrderDraft {
        val check = SmartUnitValidator.validate(product, enteredUnit)
        val status = if (check.isValid) OrderStatus.PENDING else OrderStatus.NEEDS_CLARIFICATION
        val entity = OrderEntity(
            customer = customer.trim(),
            sku = product.sku,
            quantity = quantity,
            enteredUnit = enteredUnit.trim(),
            status = status.code,
            issue = check.message,
            createdAt = System.currentTimeMillis()
        )
        val generatedId = orderDao.insert(entity).toInt()
        return entity.copy(id = generatedId).toDomain()
    }

    suspend fun updateStatus(id: Int, targetStatus: OrderStatus): OrderDraft? {
        val existing = orderDao.getById(id) ?: return null
        if (targetStatus == OrderStatus.APPROVED && existing.issue != null) {
            return existing.toDomain()
        }
        val updated = existing.copy(status = targetStatus.code)
        orderDao.update(updated)
        return updated.toDomain()
    }

    suspend fun restoreOrder(order: OrderDraft) {
        orderDao.update(
            OrderEntity(
                id = order.id,
                customer = order.customer,
                sku = order.product.sku,
                quantity = order.quantity,
                enteredUnit = order.enteredUnit,
                status = order.status.code,
                issue = order.issue,
                createdAt = order.createdAt
            )
        )
    }

    suspend fun updateEnteredUnit(id: Int, newUnit: String): OrderDraft? {
        val existing = orderDao.getById(id) ?: return null
        val product = AppCatalogue.findBySku(existing.sku)
        val check = SmartUnitValidator.validate(product, newUnit)
        val nextStatus = if (check.isValid) OrderStatus.PENDING else OrderStatus.NEEDS_CLARIFICATION
        val updated = existing.copy(
            enteredUnit = newUnit.trim(),
            status = nextStatus.code,
            issue = check.message
        )
        orderDao.update(updated)
        return updated.toDomain()
    }

    private fun defaultSeedOrders(): List<OrderEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            OrderEntity(
                id = 1,
                customer = "Rahul Traders",
                sku = "R001",
                quantity = 10,
                enteredUnit = "Bag",
                status = OrderStatus.PENDING.code,
                issue = null,
                createdAt = now - 3_600_000L
            ),
            OrderEntity(
                id = 2,
                customer = "City Stores",
                sku = "W002",
                quantity = 5,
                enteredUnit = "Packet",
                status = OrderStatus.NEEDS_CLARIFICATION.code,
                issue = "Catalogue unit is Bag; entered unit is Packet.",
                createdAt = now - 1_800_000L
            )
        )
    }
}
