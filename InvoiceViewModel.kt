package com.logiflow.ui.invoice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.logiflow.data.SampleData
import com.logiflow.domain.model.Invoice
import com.logiflow.domain.model.InvoiceItem
import com.logiflow.domain.model.InvoiceStatus
import com.logiflow.domain.usecase.ValidateInvoiceUseCase
import com.logiflow.domain.usecase.ValidationResult
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ─── UI State ─────────────────────────────────────────────────────────────────

data class InvoiceListUiState(
    val isLoading: Boolean = true,
    val allInvoices: List<Invoice> = emptyList(),
    val filteredInvoices: List<Invoice> = emptyList(),
    val selectedFilter: InvoiceStatus? = null,
    val searchQuery: String = "",
    val selectedInvoice: Invoice? = null,
    val validationResult: ValidationResult? = null,
    val error: String? = null,
)

// ─── ViewModel ────────────────────────────────────────────────────────────────

@OptIn(FlowPreview::class)
class InvoiceViewModel : ViewModel() {

    private val validateUseCase = ValidateInvoiceUseCase()

    private val _uiState = MutableStateFlow(InvoiceListUiState())
    val uiState: StateFlow<InvoiceListUiState> = _uiState.asStateFlow()

    // Separate flows for search + filter to debounce properly
    private val _searchQuery = MutableStateFlow("")
    private val _activeFilter = MutableStateFlow<InvoiceStatus?>(null)

    init {
        loadInvoices()
        observeSearchAndFilter()
    }

    private fun loadInvoices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(400)
            val invoices = SampleData.invoices
            _uiState.update {
                it.copy(
                    isLoading      = false,
                    allInvoices    = invoices,
                    filteredInvoices = invoices,
                )
            }
        }
    }

    private fun observeSearchAndFilter() {
        viewModelScope.launch {
            combine(
                _searchQuery.debounce(250),
                _activeFilter,
            ) { query, filter -> Pair(query, filter) }
                .collect { (query, filter) ->
                    val base = _uiState.value.allInvoices
                    val filtered = base
                        .filter { invoice ->
                            if (filter != null) invoice.overallStatus == filter else true
                        }
                        .filter { invoice ->
                            if (query.isBlank()) true
                            else invoice.invoiceNumber.contains(query, true)
                                || invoice.supplierName.contains(query, true)
                                || invoice.doNumber.contains(query, true)
                        }
                    _uiState.update {
                        it.copy(
                            filteredInvoices = filtered,
                            searchQuery      = query,
                            selectedFilter   = filter,
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelect(status: InvoiceStatus?) {
        _activeFilter.value = if (_activeFilter.value == status) null else status
    }

    fun onInvoiceSelect(invoice: Invoice) {
        val result = validateUseCase.execute(invoice)
        _uiState.update { it.copy(selectedInvoice = invoice, validationResult = result) }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedInvoice = null, validationResult = null) }
    }

    fun refresh() = loadInvoices()

    // Stats for filter chips
    fun countByStatus(status: InvoiceStatus): Int =
        _uiState.value.allInvoices.count { it.overallStatus == status }
}
