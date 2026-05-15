package com.logiflow.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.logiflow.data.SampleData
import com.logiflow.domain.model.Invoice
import com.logiflow.domain.model.InvoiceItem
import com.logiflow.domain.model.InvoiceStatus
import com.logiflow.domain.usecase.ValidateInvoiceUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ─── UI State ─────────────────────────────────────────────────────────────────

enum class ScanStep { SELECT_INVOICE, SCAN_ITEM, RESULT }

data class ScannedEntry(
    val item: InvoiceItem,
    val scannedQty: Int,
    val status: InvoiceStatus,
    val message: String,
)

data class QuickScanUiState(
    val step: ScanStep = ScanStep.SELECT_INVOICE,
    val availableInvoices: List<Invoice> = emptyList(),
    val selectedInvoice: Invoice? = null,
    val currentItemIndex: Int = 0,
    val scannedQty: String = "",
    val scannedEntries: List<ScannedEntry> = emptyList(),
    val lastScanMessage: String = "",
    val lastScanStatus: InvoiceStatus? = null,
    val isLoading: Boolean = false,
    val isSimulatingCamera: Boolean = false,
    val barcodeInput: String = "",
    val sessionComplete: Boolean = false,
)

// ─── ViewModel ────────────────────────────────────────────────────────────────

class ScanViewModel : ViewModel() {

    private val validator = ValidateInvoiceUseCase()

    private val _uiState = MutableStateFlow(QuickScanUiState())
    val uiState: StateFlow<QuickScanUiState> = _uiState.asStateFlow()

    init {
        loadInvoices()
    }

    private fun loadInvoices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(300)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    availableInvoices = SampleData.invoices.filter { inv ->
                        inv.overallStatus != InvoiceStatus.MATCH
                    }
                )
            }
        }
    }

    fun onInvoiceSelect(invoice: Invoice) {
        _uiState.update {
            it.copy(
                selectedInvoice  = invoice,
                step             = ScanStep.SCAN_ITEM,
                currentItemIndex = 0,
                scannedEntries   = emptyList(),
                scannedQty       = "",
                sessionComplete  = false,
            )
        }
    }

    fun onQtyChange(qty: String) {
        if (qty.all { it.isDigit() }) {
            _uiState.update { it.copy(scannedQty = qty) }
        }
    }

    fun onBarcodeInput(code: String) {
        _uiState.update { it.copy(barcodeInput = code) }
    }

    // Simulate camera scan — auto-fill item code
    fun onSimulateScan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSimulatingCamera = true) }
            delay(1200) // mimic camera latency
            val invoice = _uiState.value.selectedInvoice ?: return@launch
            val idx     = _uiState.value.currentItemIndex
            val item    = invoice.items.getOrNull(idx)
            _uiState.update {
                it.copy(
                    isSimulatingCamera = false,
                    barcodeInput       = item?.itemCode ?: "",
                )
            }
        }
    }

    // Validate the current item qty against invoice
    fun onConfirmScan() {
        val state   = _uiState.value
        val invoice = state.selectedInvoice ?: return
        val idx     = state.currentItemIndex
        val item    = invoice.items.getOrNull(idx) ?: return
        val qty     = state.scannedQty.toIntOrNull() ?: return

        val (status, message) = validator.validateSingleItem(item, qty)
        val entry = ScannedEntry(item, qty, status, message)

        val entries    = state.scannedEntries + entry
        val nextIdx    = idx + 1
        val isLastItem = nextIdx >= invoice.items.size

        _uiState.update {
            it.copy(
                scannedEntries   = entries,
                lastScanMessage  = message,
                lastScanStatus   = status,
                scannedQty       = "",
                barcodeInput     = "",
                currentItemIndex = if (isLastItem) idx else nextIdx,
                sessionComplete  = isLastItem,
                step             = if (isLastItem) ScanStep.RESULT else ScanStep.SCAN_ITEM,
            )
        }
    }

    fun onSkipItem() {
        val state   = _uiState.value
        val invoice = state.selectedInvoice ?: return
        val nextIdx = state.currentItemIndex + 1
        val isLast  = nextIdx >= invoice.items.size
        _uiState.update {
            it.copy(
                currentItemIndex = if (isLast) state.currentItemIndex else nextIdx,
                sessionComplete  = isLast,
                step             = if (isLast) ScanStep.RESULT else ScanStep.SCAN_ITEM,
                scannedQty       = "",
                barcodeInput     = "",
            )
        }
    }

    fun onReset() {
        _uiState.update {
            QuickScanUiState(
                availableInvoices = it.availableInvoices
            )
        }
    }

    // Computed: current item being scanned
    val currentItem: InvoiceItem?
        get() {
            val state = _uiState.value
            return state.selectedInvoice?.items?.getOrNull(state.currentItemIndex)
        }
}
