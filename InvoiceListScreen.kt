package com.logiflow.ui.invoice

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.logiflow.domain.model.*
import com.logiflow.ui.components.*
import com.logiflow.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// ─── Invoice List Screen ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceListScreen(
    viewModel: InvoiceViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToScan: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDetailSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.selectedInvoice) {
        if (uiState.selectedInvoice != null) showDetailSheet = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Daftar Faktur", style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold, color = Gray100)
                        Text("${uiState.filteredInvoices.size} dari ${uiState.allInvoices.size} transaksi",
                            style = MaterialTheme.typography.bodySmall, color = Gray400)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Rounded.ArrowBackIosNew, contentDescription = "Kembali",
                            tint = Gray300)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Gray300)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900),
            )
        },
        containerColor = Navy900,
    ) { padding ->

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // ── Search Bar ────────────────────────────────────────────────────
            SearchBar(
                query        = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier     = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            // ── Filter Chips ──────────────────────────────────────────────────
            FilterChipRow(
                selectedFilter = uiState.selectedFilter,
                onFilterSelect = viewModel::onFilterSelect,
                countByStatus  = viewModel::countByStatus,
                modifier       = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )

            Spacer(Modifier.height(8.dp))

            // ── Invoice List ──────────────────────────────────────────────────
            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Blue500, strokeWidth = 3.dp)
                }
            } else if (uiState.filteredInvoices.isEmpty()) {
                EmptyState(
                    message = if (uiState.searchQuery.isNotBlank())
                        "Tidak ada faktur untuk \"${uiState.searchQuery}\""
                    else "Belum ada faktur masuk",
                )
            } else {
                LazyColumn(
                    contentPadding            = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement       = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.filteredInvoices, key = { it.id }) { invoice ->
                        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("id"))
                            .format(invoice.receivedDate)
                        val valueStr = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
                            .format(invoice.totalInvoiceValue)
                        InvoiceCard(
                            invoiceNumber = invoice.invoiceNumber,
                            supplierName  = invoice.supplierName,
                            itemCount     = invoice.totalItems,
                            matchedCount  = invoice.matchedItems,
                            status        = invoice.overallStatus,
                            totalValue    = valueStr,
                            date          = dateStr,
                            onClick       = { viewModel.onInvoiceSelect(invoice) },
                            modifier      = Modifier.animateItem(),
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }

        // ── Invoice Detail Bottom Sheet ────────────────────────────────────────
        if (showDetailSheet && uiState.selectedInvoice != null) {
            ModalBottomSheet(
                onDismissRequest = {
                    showDetailSheet = false
                    viewModel.clearSelection()
                },
                sheetState     = sheetState,
                containerColor = Navy800,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .size(width = 36.dp, height = 4.dp)
                            .background(Gray600, RoundedCornerShape(50))
                    )
                },
            ) {
                InvoiceDetailSheet(
                    invoice          = uiState.selectedInvoice!!,
                    validationResult = uiState.validationResult,
                    onScanClick      = {
                        showDetailSheet = false
                        onNavigateToScan(uiState.selectedInvoice!!.id)
                    },
                )
            }
        }
    }
}

// ─── Invoice Detail Bottom Sheet ─────────────────────────────────────────────

@Composable
fun InvoiceDetailSheet(
    invoice: Invoice,
    validationResult: com.logiflow.domain.usecase.ValidationResult?,
    onScanClick: () -> Unit,
) {
    val dateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    LazyColumn(
        modifier        = Modifier.fillMaxWidth(),
        contentPadding  = PaddingValues(horizontal = 20.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header
        item {
            Row(
                modifier               = Modifier.fillMaxWidth(),
                horizontalArrangement  = Arrangement.SpaceBetween,
                verticalAlignment      = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(invoice.invoiceNumber,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = Gray100)
                    Spacer(Modifier.height(4.dp))
                    Text(invoice.supplierName,
                        style = MaterialTheme.typography.bodyMedium, color = Gray400)
                    Text("DO: ${invoice.doNumber}",
                        style = MaterialTheme.typography.bodySmall, color = Gray500)
                }
                StatusBadge(invoice.overallStatus)
            }
        }

        // Summary metrics row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricChip("Tanggal", dateFormatter.format(invoice.receivedDate),
                    Icons.Rounded.CalendarToday, modifier = Modifier.weight(1f))
                MetricChip("Penerima", invoice.receivedBy,
                    Icons.Rounded.Person, modifier = Modifier.weight(1f))
            }
        }

        // Validation summary
        if (validationResult != null) {
            item { ValidationSummaryCard(validationResult) }
        }

        // Item list header
        item {
            Text("Detail Item (${invoice.totalItems})",
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = Gray100)
        }

        // Each item row
        items(invoice.items) { item ->
            InvoiceItemRow(item = item)
        }

        // Total value
        item {
            HorizontalDivider(color = Navy700)
            Row(
                modifier               = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement  = Arrangement.SpaceBetween,
                verticalAlignment      = Alignment.CenterVertically,
            ) {
                Text("Total Nilai Faktur",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = Gray300)
                Text(currencyFormatter.format(invoice.totalInvoiceValue),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = Blue400)
            }
        }

        // Scan CTA
        item {
            Button(
                onClick = onScanClick,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(Blue600, Cyan500)),
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Mulai Verifikasi Scan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// ─── Validation Summary Card ──────────────────────────────────────────────────

@Composable
fun ValidationSummaryCard(result: com.logiflow.domain.usecase.ValidationResult) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (result.isValid) Emerald500.copy(.08f) else Amber500.copy(.08f)
        ),
        border    = BorderStroke(1.dp,
            if (result.isValid) Emerald500.copy(.3f) else Amber500.copy(.3f)),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    if (result.isValid) Icons.Rounded.VerifiedUser else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint   = if (result.isValid) Emerald400 else Amber400,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    if (result.isValid) "Faktur Terverifikasi ✓" else "Ditemukan Selisih",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (result.isValid) Emerald400 else Amber400,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ValidationChip("Cocok", result.matchedItems.size, Emerald500)
                if (result.mismatchedItems.isNotEmpty())
                    ValidationChip("Kurang", result.mismatchedItems.size, Rose500)
                if (result.overDeliveredItems.isNotEmpty())
                    ValidationChip("Lebih", result.overDeliveredItems.size, Violet500)
                if (result.pendingItems.isNotEmpty())
                    ValidationChip("Pending", result.pendingItems.size, Amber500)
            }
        }
    }
}

@Composable
fun ValidationChip(label: String, count: Int, color: Color) {
    Surface(color = color.copy(.15f), shape = RoundedCornerShape(8.dp)) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("$count", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = color.copy(.8f))
        }
    }
}

// ─── Invoice Item Row ─────────────────────────────────────────────────────────

@Composable
fun InvoiceItemRow(item: InvoiceItem) {
    val statusColor = when (item.status) {
        InvoiceStatus.MATCH        -> Emerald500
        InvoiceStatus.MISMATCH     -> Rose500
        InvoiceStatus.OVERDELIVERY -> Violet500
        InvoiceStatus.PARTIAL      -> Blue500
        InvoiceStatus.PENDING      -> Amber500
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Navy700, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(statusColor, CircleShape)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(item.itemName, style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold, color = Gray100, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Text(item.itemCode, style = MaterialTheme.typography.labelSmall, color = Gray500)
        }
        Column(horizontalAlignment = Alignment.End) {
            val label = if (item.isMatch)
                "${item.qtyInvoice} ${item.unit} ✓"
            else
                "Fisik ${item.qtyPhysical} / Faktur ${item.qtyInvoice} ${item.unit}"
            Text(label, style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold, color = statusColor)
            if (!item.isMatch) {
                val diff = item.discrepancy
                val diffStr = if (diff > 0) "+$diff" else "$diff"
                Text("Selisih $diffStr ${item.unit}",
                    style = MaterialTheme.typography.labelSmall, color = statusColor.copy(.7f))
            }
        }
    }
}

// ─── Metric Chip ─────────────────────────────────────────────────────────────

@Composable
fun MetricChip(
    label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(Navy700, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = Blue400, modifier = Modifier.size(14.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Gray500)
            Text(value, style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold, color = Gray200, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

// ─── Search Bar ───────────────────────────────────────────────────────────────

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value         = query,
        onValueChange = onQueryChange,
        modifier      = modifier.fillMaxWidth(),
        placeholder   = { Text("Cari nomor faktur, supplier, DO...", color = Gray500) },
        leadingIcon   = {
            Icon(Icons.Rounded.Search, contentDescription = null,
                tint = Gray500, modifier = Modifier.size(20.dp))
        },
        trailingIcon  = if (query.isNotBlank()) ({
            IconButton(onClick = { onQueryChange("") }) {
                Icon(Icons.Rounded.Clear, contentDescription = "Hapus",
                    tint = Gray500, modifier = Modifier.size(18.dp))
            }
        }) else null,
        singleLine    = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        shape         = RoundedCornerShape(14.dp),
        colors        = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = Blue500,
            unfocusedBorderColor = Navy600,
            focusedContainerColor   = Navy700,
            unfocusedContainerColor = Navy700,
            focusedTextColor    = Gray100,
            unfocusedTextColor  = Gray100,
        ),
    )
}

// ─── Filter Chip Row ──────────────────────────────────────────────────────────

@Composable
fun FilterChipRow(
    selectedFilter: InvoiceStatus?,
    onFilterSelect: (InvoiceStatus?) -> Unit,
    countByStatus: (InvoiceStatus) -> Int,
    modifier: Modifier = Modifier,
) {
    val filters = listOf(
        InvoiceStatus.MATCH    to "Cocok",
        InvoiceStatus.MISMATCH to "Mismatch",
        InvoiceStatus.PENDING  to "Pending",
        InvoiceStatus.PARTIAL  to "Sebagian",
    )
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // "Semua" chip
        FilterChipItem(
            label    = "Semua",
            selected = selectedFilter == null,
            onClick  = { onFilterSelect(null) },
        )
        filters.forEach { (status, label) ->
            val count = countByStatus(status)
            FilterChipItem(
                label    = "$label ($count)",
                selected = selectedFilter == status,
                onClick  = { onFilterSelect(status) },
            )
        }
    }
}

@Composable
fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val bg     = if (selected) Blue500 else Navy700
    val border = if (selected) Blue500 else Navy600
    val text   = if (selected) Color.White else Gray400

    Surface(
        onClick = onClick,
        color   = bg,
        shape   = RoundedCornerShape(50),
        border  = BorderStroke(1.dp, border),
    ) {
        Text(
            text     = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style    = MaterialTheme.typography.labelMedium,
            color    = text,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

// ─── Empty State ──────────────────────────────────────────────────────────────

@Composable
fun EmptyState(message: String) {
    Column(
        modifier               = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment    = Alignment.CenterHorizontally,
        verticalArrangement    = Arrangement.Center,
    ) {
        Icon(Icons.Rounded.SearchOff, contentDescription = null,
            tint = Gray600, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge, color = Gray500,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}
