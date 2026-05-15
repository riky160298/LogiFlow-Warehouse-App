package com.logiflow.domain.model

import java.util.Date
import java.util.UUID

// ─── Invoice ──────────────────────────────────────────────────────────────────

enum class InvoiceStatus {
    MATCH,           // Jumlah fisik = Faktur
    MISMATCH,        // Jumlah tidak cocok
    PENDING,         // Belum diverifikasi
    PARTIAL,         // Sebagian cocok
    OVERDELIVERY     // Jumlah fisik > Faktur
}

data class InvoiceItem(
    val itemCode: String,
    val itemName: String,
    val unit: String,             // e.g. "PCS", "KG", "BOX"
    val qtyInvoice: Int,          // Jumlah di faktur
    val qtyPhysical: Int,         // Jumlah fisik diterima
    val unitPrice: Double,
) {
    val discrepancy: Int get() = qtyPhysical - qtyInvoice
    val isMatch: Boolean get() = qtyPhysical == qtyInvoice
    val totalPrice: Double get() = qtyInvoice * unitPrice
    val status: InvoiceStatus get() = when {
        qtyPhysical == qtyInvoice          -> InvoiceStatus.MATCH
        qtyPhysical == 0                   -> InvoiceStatus.PENDING
        qtyPhysical > qtyInvoice           -> InvoiceStatus.OVERDELIVERY
        qtyPhysical > 0                    -> InvoiceStatus.PARTIAL
        else                               -> InvoiceStatus.MISMATCH
    }
}

data class Invoice(
    val id: String = UUID.randomUUID().toString(),
    val invoiceNumber: String,
    val supplierName: String,
    val supplierCode: String,
    val items: List<InvoiceItem>,
    val receivedDate: Date,
    val dueDate: Date,
    val notes: String = "",
    val receivedBy: String,
    val doNumber: String,         // Referensi ke Delivery Order
) {
    val totalInvoiceValue: Double get() = items.sumOf { it.totalPrice }
    val totalItems: Int get() = items.size
    val matchedItems: Int get() = items.count { it.isMatch }
    val overallStatus: InvoiceStatus get() = when {
        items.all { it.isMatch }                 -> InvoiceStatus.MATCH
        items.any { it.status == InvoiceStatus.MISMATCH } -> InvoiceStatus.MISMATCH
        items.any { it.qtyPhysical == 0 }        -> InvoiceStatus.PENDING
        matchedItems > 0                         -> InvoiceStatus.PARTIAL
        else                                     -> InvoiceStatus.MISMATCH
    }
    val completionPercentage: Float get() =
        if (totalItems == 0) 0f else matchedItems.toFloat() / totalItems.toFloat()
}

// ─── Delivery Order (DO) ──────────────────────────────────────────────────────

enum class DOStatus {
    IN_TRANSIT,   // Dalam perjalanan
    ARRIVED,      // Sudah tiba, belum di-check
    VERIFIED,     // Sudah diverifikasi
    COMPLETED,    // Selesai, masuk stok
    REJECTED      // Ditolak / ada masalah
}

data class DeliveryOrder(
    val id: String = UUID.randomUUID().toString(),
    val doNumber: String,
    val invoiceRef: String,
    val supplierName: String,
    val carrierName: String,
    val vehicleNumber: String,
    val driverName: String,
    val estimatedArrival: Date,
    val actualArrival: Date?,
    val status: DOStatus,
    val warehouseZone: String,    // e.g. "Zone A - Rack 3"
    val totalWeight: Double,      // kg
    val totalVolume: Double,      // m³
    val specialHandling: String = "",
    val notes: String = "",
)

// ─── Stock Item ───────────────────────────────────────────────────────────────

enum class StockStatus {
    ADEQUATE,   // > reorder point
    LOW,        // <= reorder point, > 0
    CRITICAL,   // sangat sedikit (< 20% reorder)
    OUT_OF_STOCK
}

data class StockItem(
    val id: String = UUID.randomUUID().toString(),
    val itemCode: String,
    val itemName: String,
    val category: String,
    val unit: String,
    val currentStock: Int,
    val reorderPoint: Int,       // titik pemesanan ulang
    val maxStock: Int,
    val location: String,        // e.g. "Rak A-12"
    val lastUpdated: Date,
    val unitCost: Double,
) {
    val stockValue: Double get() = currentStock * unitCost
    val fillRate: Float get() = currentStock.toFloat() / maxStock.toFloat()
    val status: StockStatus get() = when {
        currentStock == 0                           -> StockStatus.OUT_OF_STOCK
        currentStock < (reorderPoint * 0.2).toInt() -> StockStatus.CRITICAL
        currentStock <= reorderPoint                -> StockStatus.LOW
        else                                        -> StockStatus.ADEQUATE
    }
}

// ─── Dashboard Summary ────────────────────────────────────────────────────────

data class DashboardSummary(
    val todayInbound: Int,
    val todayOutbound: Int,
    val pendingVerification: Int,
    val criticalStockItems: Int,
    val matchRate: Float,            // 0..1, rata-rata kecocokan faktur hari ini
    val totalStockValue: Double,
    val recentTransactions: List<Invoice>,
    val criticalItems: List<StockItem>,
)
