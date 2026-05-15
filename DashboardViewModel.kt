package com.logiflow.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.logiflow.data.SampleData
import com.logiflow.domain.model.DashboardSummary
import com.logiflow.domain.model.Invoice
import com.logiflow.domain.model.StockItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// ─── UI State ─────────────────────────────────────────────────────────────────

data class DashboardUiState(
    val isLoading: Boolean = true,
    val summary: DashboardSummary? = null,
    val recentInvoices: List<Invoice> = emptyList(),
    val criticalStock: List<StockItem> = emptyList(),
    val error: String? = null,
    val lastRefreshed: String = "",
)

// ─── ViewModel ────────────────────────────────────────────────────────────────

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    // Formatted helpers
    val formattedStockValue: String
        get() {
            val value = _uiState.value.summary?.totalStockValue ?: 0.0
            return formatRupiah(value)
        }

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // Simulate network/db delay
            delay(600)
            try {
                val summary = SampleData.dashboardSummary
                _uiState.update {
                    it.copy(
                        isLoading       = false,
                        summary         = summary,
                        recentInvoices  = summary.recentTransactions,
                        criticalStock   = summary.criticalItems,
                        lastRefreshed   = getCurrentTimeString(),
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Gagal memuat data: ${e.message}")
                }
            }
        }
    }

    fun refresh() = loadDashboard()

    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return formatter.format(amount)
    }

    private fun getCurrentTimeString(): String {
        val cal = java.util.Calendar.getInstance()
        return String.format(
            "%02d:%02d WIB",
            cal.get(java.util.Calendar.HOUR_OF_DAY),
            cal.get(java.util.Calendar.MINUTE)
        )
    }
}
