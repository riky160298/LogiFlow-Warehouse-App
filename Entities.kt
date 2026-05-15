package com.logiflow.data.local.entity

import androidx.room.*
import com.logiflow.domain.model.DOStatus
import com.logiflow.domain.model.InvoiceStatus
import java.util.Date

// ─── Type Converters ──────────────────────────────────────────────────────────

class Converters {
    @TypeConverter fun fromDate(date: Date?): Long? = date?.time
    @TypeConverter fun toDate(timestamp: Long?): Date? = timestamp?.let { Date(it) }
    @TypeConverter fun fromInvoiceStatus(s: InvoiceStatus): String = s.name
    @TypeConverter fun toInvoiceStatus(s: String): InvoiceStatus = InvoiceStatus.valueOf(s)
    @TypeConverter fun fromDOStatus(s: DOStatus): String = s.name
    @TypeConverter fun toDOStatus(s: String): DOStatus = DOStatus.valueOf(s)
}

// ─── Invoice Entity ───────────────────────────────────────────────────────────

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String,
    val invoiceNumber: String,
    val supplierName: String,
    val supplierCode: String,
    val receivedDate: Date,
    val dueDate: Date,
    val notes: String,
    val receivedBy: String,
    val doNumber: String,
    val overallStatus: InvoiceStatus,
    val totalInvoiceValue: Double,
    val totalItems: Int,
    val matchedItems: Int,
    val completionPercentage: Float,
)

// ─── Invoice Item Entity ──────────────────────────────────────────────────────

@Entity(
    tableName = "invoice_items",
    foreignKeys = [ForeignKey(
        entity = InvoiceEntity::class,
        parentColumns = ["id"],
        childColumns = ["invoiceId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("invoiceId")]
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: String,
    val itemCode: String,
    val itemName: String,
    val unit: String,
    val qtyInvoice: Int,
    val qtyPhysical: Int,
    val unitPrice: Double,
    val status: InvoiceStatus,
)

// ─── Invoice with Items (Room Relation) ───────────────────────────────────────

data class InvoiceWithItems(
    @Embedded val invoice: InvoiceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "invoiceId"
    )
    val items: List<InvoiceItemEntity>
)

// ─── Delivery Order Entity ────────────────────────────────────────────────────

@Entity(tableName = "delivery_orders")
data class DeliveryOrderEntity(
    @PrimaryKey val id: String,
    val doNumber: String,
    val invoiceRef: String,
    val supplierName: String,
    val carrierName: String,
    val vehicleNumber: String,
    val driverName: String,
    val estimatedArrival: Date,
    val actualArrival: Date?,
    val status: DOStatus,
    val warehouseZone: String,
    val totalWeight: Double,
    val totalVolume: Double,
    val specialHandling: String,
    val notes: String,
)

// ─── Stock Item Entity ────────────────────────────────────────────────────────

@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey val id: String,
    val itemCode: String,
    val itemName: String,
    val category: String,
    val unit: String,
    val currentStock: Int,
    val reorderPoint: Int,
    val maxStock: Int,
    val location: String,
    val lastUpdated: Date,
    val unitCost: Double,
)
