package com.example.data

import kotlinx.coroutines.flow.Flow

class AssetRepository(private val dao: AssetDao) {
    val shopsFlow: Flow<List<ShopEntity>> = dao.observeAllShops()
    val landsFlow: Flow<List<LandEntity>> = dao.observeAllLands()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.observeAllTransactions()

    suspend fun saveShop(shop: ShopEntity): Long {
        val now = System.currentTimeMillis()
        return if (shop.id == 0L) {
            dao.insertShop(shop.copy(createdAt = now, updatedAt = now))
        } else {
            dao.updateShop(shop.copy(updatedAt = now))
            shop.id
        }
    }

    suspend fun deleteShop(shop: ShopEntity) {
        dao.deleteShop(shop)
    }

    suspend fun addMonthlyRentToDue(shop: ShopEntity) {
        val updatedDue = (shop.dueAmount + shop.monthlyRent).coerceAtLeast(0.0)
        dao.updateShop(shop.copy(dueAmount = updatedDue, updatedAt = System.currentTimeMillis()))
    }

    suspend fun recordPayment(shop: ShopEntity, paidAmount: Double) {
        if (paidAmount <= 0.0) return
        val now = System.currentTimeMillis()
        val newDue = (shop.dueAmount - paidAmount).coerceAtLeast(0.0)
        dao.updateShop(shop.copy(dueAmount = newDue, updatedAt = now))
        dao.insertTransaction(
            TransactionEntity(
                type = TransactionType.INCOME.name,
                title = "${shop.tenantName} - ভাড়া আদায়",
                category = "দোকান ভাড়া",
                amount = paidAmount,
                notes = if (shop.shopName.isNotBlank()) shop.shopName else "",
                timestamp = now
            )
        )
    }

    suspend fun saveLand(land: LandEntity): Long {
        val now = System.currentTimeMillis()
        return if (land.id == 0L) {
            dao.insertLand(land.copy(createdAt = now, updatedAt = now))
        } else {
            dao.updateLand(land.copy(updatedAt = now))
            land.id
        }
    }

    suspend fun deleteLand(land: LandEntity) {
        dao.deleteLand(land)
    }

    suspend fun saveTransaction(transaction: TransactionEntity): Long {
        return if (transaction.id == 0L) {
            dao.insertTransaction(transaction)
        } else {
            dao.updateTransaction(transaction)
            transaction.id
        }
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        dao.deleteTransaction(transaction)
    }
}
