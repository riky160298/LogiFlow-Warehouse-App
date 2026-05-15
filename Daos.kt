package com.logiflow.data.local.dao

import androidx.room.*
import com.logiflow.data.local.entity.*
import com.logiflow.domain.model.DOStatus
import com.logiflow.domain.model.InvoiceStatus
import kotlinx.coroutines.flow.Flow

// ─── Invoice DAO ──────────────────────────────────────────────────────────────

@Dao
interface InvoiceDao {

    @Transaction
    @Query("SELECT * FROM invoices ORDER BY receivedDate DESC")
    fun getAllInvoicesWithItems(): Flow<List<InvoiceWithItems>>

    @Transaction
    @Query("SELECT * FROM invoices WHERE id = :id")
    fun getInvoiceWithItemsById(id: String): Flow<InvoiceWithItems?>

    @Transaction
    @Query("SELECT * FROM invoices WHERE overallStatus = :status ORDER BY receivedDate DESC")
    fun getInvoicesByStatus(status: InvoiceStatus): Flow<List<InvoiceWithItems>>

    @Transaction
    @Query("""
        SELECT * FROM invoices
        WHERE receivedDate BETWEEN :from AND :to
        ORDER BY receivedDate DESC
    """)
    fun getInvoicesByDateRange(from: Long, to: Long): Flow<List<InvoiceWithItems>>

    @Transaction
    @Query("""
        SELECT * FROM invoices
        WHERE invoiceNumber LIKE '%' || :query || '%'
           OR supplierName LIKE '%' || :query || '%'
           OR doNumber LIKE '%' || :query || '%'
        ORDER BY receivedDate DESC
    """)
    fun searchInvoices(query: String): Flow<List<InvoiceWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItems(items: List<InvoiceItemEntity>)

    @Transaction
    suspend fun insertInvoiceWithItems(invoice: InvoiceEntity, items: List<InvoiceItemEntity>) {
        insertInvoice(invoice)
        insertInvoiceItems(items)
    }

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoice(id: String)

    // Dashboard queries
    @Query("SELECT COUNT(*) FROM invoices WHERE receivedDate >= :startOfDay")
    fun countTodayInbound(startOfDay: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM invoices WHERE overallStatus = 'PENDING'")
    fun countPendingVerification(): Flow<Int>

    @Query("""
        SELECT AVG(CAST(matchedItems AS FLOAT) / CAST(totalItems AS FLOAT))
        FROM invoices WHERE receivedDate >= :startOfDay
    """)
    fun getMatchRateToday(startOfDay: Long): Flow<Float?>
}

// ─── Delivery Order DAO ───────────────────────────────────────────────────────

@Dao
interface DeliveryOrderDao {

    @Query("SELECT * FROM delivery_orders ORDER BY estimatedArrival DESC")
    fun getAllDOs(): Flow<List<DeliveryOrderEntity>>

    @Query("SELECT * FROM delivery_orders WHERE id = :id")
    fun getDOById(id: String): Flow<DeliveryOrderEntity?>

    @Query("SELECT * FROM delivery_orders WHERE status = :status ORDER BY estimatedArrival ASC")
    fun getDOsByStatus(status: DOStatus): Flow<List<DeliveryOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDO(deliveryOrder: DeliveryOrderEntity)

    @Update
    suspend fun updateDO(deliveryOrder: DeliveryOrderEntity)

    @Query("UPDATE delivery_orders SET status = :status WHERE id = :id")
    suspend fun updateDOStatus(id: String, status: DOStatus)

    @Query("DELETE FROM delivery_orders WHERE id = :id")
    suspend fun deleteDO(id: String)
}

// ─── Stock DAO ────────────────────────────────────────────────────────────────

@Dao
interface StockDao {

    @Query("SELECT * FROM stock_items ORDER BY itemName ASC")
    fun getAllStockItems(): Flow<List<StockItemEntity>>

    @Query("SELECT * FROM stock_items WHERE id = :id")
    fun getStockItemById(id: String): Flow<StockItemEntity?>

    @Query("""
        SELECT * FROM stock_items
        WHERE currentStock < (reorderPoint * 0.2)
        ORDER BY currentStock ASC
    """)
    fun getCriticalItems(): Flow<List<StockItemEntity>>

    @Query("""
        SELECT * FROM stock_items
        WHERE currentStock <= reorderPoint
        ORDER BY currentStock ASC
    """)
    fun getLowStockItems(): Flow<List<StockItemEntity>>

    @Query("UPDATE stock_items SET currentStock = :qty, lastUpdated = :timestamp WHERE itemCode = :code")
    suspend fun updateStockQuantity(code: String, qty: Int, timestamp: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockItem(item: StockItemEntity)

    @Query("""
        SELECT * FROM stock_items
        WHERE itemName LIKE '%' || :query || '%'
           OR itemCode LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
    """)
    fun searchStock(query: String): Flow<List<StockItemEntity>>

    @Query("SELECT COUNT(*) FROM stock_items WHERE currentStock < (reorderPoint * 0.2)")
    fun countCriticalItems(): Flow<Int>

    @Query("SELECT SUM(currentStock * unitCost) FROM stock_items")
    fun getTotalStockValue(): Flow<Double?>
}
