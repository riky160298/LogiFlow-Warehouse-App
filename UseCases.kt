package com.logiflow.domain.usecase

import com.logiflow.domain.model.*
import com.logiflow.domain.repository.InvoiceRepository
import com.logiflow.domain.repository.StockRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// ─── Validate Invoice Use Case ────────────────────────────────────────────────
// Core business logic: bandingkan qty fisik vs faktur

data class ValidationResult(
    val isValid: Boolean,
    val matchedItems: List<InvoiceItem>,
    val mismatchedItems: List<InvoiceItem>,
    val overDeliveredItems: List<InvoiceItem>,
    val pendingItems: List<InvoiceItem>,
    val overallStatus: InvoiceStatus,
    val discrepancyReport: String,
)

class ValidateInvoiceUseCase @Inject constructor() {

    fun execute(invoice: Invoice): ValidationResult {
        val matched   = invoice.items.filter { it.status == InvoiceStatus.MATCH }
        val mismatch  = invoice.items.filter { it.status == InvoiceStatus.MISMATCH }
        val over      = invoice.items.filter { it.status == InvoiceStatus.OVERDELIVERY }
        val pending   = invoice.items.filter { it.qtyPhysical == 0 }

        val report = buildDiscrepancyReport(invoice.invoiceNumber, mismatch, over, pending)

        return ValidationResult(
            isValid             = mismatch.isEmpty() && over.isEmpty() && pending.isEmpty(),
            matchedItems        = matched,
            mismatchedItems     = mismatch,
            overDeliveredItems  = over,
            pendingItems        = pending,
            overallStatus       = invoice.overallStatus,
            discrepancyReport   = report,
        )
    }

    /**
     * Quick validate: langsung bandingkan qty input dengan faktur.
     * Dipakai di layar Quick Scan.
     */
    fun validateSingleItem(
        invoiceItem: InvoiceItem,
        scannedQty: Int,
    ): Pair<InvoiceStatus, String> {
        val diff = scannedQty - invoiceItem.qtyInvoice
        return when {
            diff == 0  -> Pair(
                InvoiceStatus.MATCH,
                "✓ COCOK — ${invoiceItem.itemName}: $scannedQty ${invoiceItem.unit}"
            )
            diff > 0   -> Pair(
                InvoiceStatus.OVERDELIVERY,
                "⚠ LEBIH $diff ${invoiceItem.unit} — Diterima $scannedQty, Faktur ${invoiceItem.qtyInvoice}"
            )
            else       -> Pair(
                InvoiceStatus.MISMATCH,
                "✗ KURANG ${-diff} ${invoiceItem.unit} — Diterima $scannedQty, Faktur ${invoiceItem.qtyInvoice}"
            )
        }
    }

    private fun buildDiscrepancyReport(
        invoiceNo: String,
        mismatch: List<InvoiceItem>,
        over: List<InvoiceItem>,
        pending: List<InvoiceItem>,
    ): String {
        if (mismatch.isEmpty() && over.isEmpty() && pending.isEmpty()) {
            return "Faktur $invoiceNo: Semua item COCOK ✓"
        }
        val sb = StringBuilder("Laporan Selisih — Faktur $invoiceNo\n")
        sb.append("─".repeat(40) + "\n")
        if (mismatch.isNotEmpty()) {
            sb.append("❌ Item Kurang (${mismatch.size}):\n")
            mismatch.forEach {
                sb.append("  • ${it.itemName}: Faktur ${it.qtyInvoice}, Fisik ${it.qtyPhysical} [−${-it.discrepancy} ${it.unit}]\n")
            }
        }
        if (over.isNotEmpty()) {
            sb.append("⚠ Item Lebih (${over.size}):\n")
            over.forEach {
                sb.append("  • ${it.itemName}: Faktur ${it.qtyInvoice}, Fisik ${it.qtyPhysical} [+${it.discrepancy} ${it.unit}]\n")
            }
        }
        if (pending.isNotEmpty()) {
            sb.append("⏳ Belum Diperiksa (${pending.size}):\n")
            pending.forEach { sb.append("  • ${it.itemName}\n") }
        }
        return sb.toString()
    }
}

// ─── Get Dashboard Summary Use Case ──────────────────────────────────────────

class GetDashboardSummaryUseCase @Inject constructor(
    private val stockRepository: StockRepository,
) {
    fun execute(): Flow<DashboardSummary> = stockRepository.getDashboardSummary()
}

// ─── Search Invoices Use Case ─────────────────────────────────────────────────

class SearchInvoicesUseCase @Inject constructor(
    private val invoiceRepository: InvoiceRepository,
) {
    fun execute(query: String): Flow<List<Invoice>> =
        if (query.isBlank()) invoiceRepository.getAllInvoices()
        else invoiceRepository.searchInvoices(query)
}

// ─── Filter Invoices by Status Use Case ──────────────────────────────────────

class FilterInvoicesUseCase @Inject constructor(
    private val invoiceRepository: InvoiceRepository,
) {
    fun execute(status: InvoiceStatus?): Flow<List<Invoice>> =
        if (status == null) invoiceRepository.getAllInvoices()
        else invoiceRepository.getInvoicesByStatus(status)
}
