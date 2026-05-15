package com.logiflow.ui.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.logiflow.ui.components.*
import com.logiflow.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// ─── Dashboard Screen ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToInvoices: () -> Unit,
    onNavigateToInvoiceDetail: (String) -> Unit,
    onNavigateToScan: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val today = remember {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(Date())
    }

    Scaffold(
        topBar = {
            LogiFlowTopBar(
                title = "LogiFlow",
                subtitle = today,
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = Navy900,
    ) { paddingValues ->

        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator(color = Blue500, strokeWidth = 3.dp)
                    Text("Memuat data...", style = MaterialTheme.typography.bodyMedium,
                        color = Gray400)
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {

            // ── Hero Match Rate Banner ─────────────────────────────────────────
            item {
                MatchRateBanner(
                    matchRate   = uiState.summary?.matchRate ?: 0f,
                    pendingCount = uiState.summary?.pendingVerification ?: 0,
                    onScanClick = onNavigateToScan,
                    modifier    = Modifier.padding(horizontal = 16.dp).padding(top = 8.dp),
                )
            }

            // ── Stat Cards ────────────────────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader("Ringkasan Hari Ini")
                    Spacer(Modifier.height(0.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GradientStatCard(
                            title          = "Barang Masuk",
                            value          = "${uiState.summary?.todayInbound ?: 0}",
                            subtitle       = "DO diterima hari ini",
                            icon           = Icons.Rounded.MoveToInbox,
                            gradientColors = listOf(GradientBlueStart, GradientBlueEnd),
                            modifier       = Modifier.weight(1f),
                        )
                        GradientStatCard(
                            title          = "Barang Keluar",
                            value          = "${uiState.summary?.todayOutbound ?: 0}",
                            subtitle       = "Pengiriman keluar",
                            icon           = Icons.Rounded.LocalShipping,
                            gradientColors = listOf(GradientGreenStart, GradientGreenEnd),
                            modifier       = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GradientStatCard(
                            title          = "Pending Verifikasi",
                            value          = "${uiState.summary?.pendingVerification ?: 0}",
                            subtitle       = "Belum diperiksa",
                            icon           = Icons.Rounded.PendingActions,
                            gradientColors = listOf(GradientAmberStart, GradientAmberEnd),
                            modifier       = Modifier.weight(1f),
                        )
                        GradientStatCard(
                            title          = "Stok Kritis",
                            value          = "${uiState.summary?.criticalStockItems ?: 0}",
                            subtitle       = "Perlu reorder segera",
                            icon           = Icons.Rounded.Warning,
                            gradientColors = listOf(GradientRoseStart, GradientRoseEnd),
                            modifier       = Modifier.weight(1f),
                        )
                    }
                }
            }

            // ── Stock Value Card ──────────────────────────────────────────────
            item {
                StockValueCard(
                    totalValue = uiState.summary?.totalStockValue ?: 0.0,
                    modifier   = Modifier.padding(horizontal = 16.dp),
                )
            }

            // ── Recent Invoices ───────────────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader("Faktur Terbaru", onAction = onNavigateToInvoices)
                }
            }

            items(uiState.recentInvoices, key = { it.id }) { invoice ->
                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("id"))
                    .format(invoice.receivedDate)
                val valueStr = NumberFormat.getCurrencyInstance(Locale("id","ID"))
                    .format(invoice.totalInvoiceValue)
                InvoiceCard(
                    invoiceNumber = invoice.invoiceNumber,
                    supplierName  = invoice.supplierName,
                    itemCount     = invoice.totalItems,
                    matchedCount  = invoice.matchedItems,
                    status        = invoice.overallStatus,
                    totalValue    = valueStr,
                    date          = dateStr,
                    onClick       = { onNavigateToInvoiceDetail(invoice.id) },
                    modifier      = Modifier
                        .padding(horizontal = 16.dp)
                        .animateItem(),
                )
            }

            // ── Critical Stock ────────────────────────────────────────────────
            if (uiState.criticalStock.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader("Stok Kritis", actionLabel = "Semua Stok")
                        uiState.criticalStock.forEach { item ->
                            CriticalStockRow(
                                itemCode     = item.itemCode,
                                itemName     = item.itemName,
                                currentStock = item.currentStock,
                                reorderPoint = item.reorderPoint,
                                unit         = item.unit,
                                location     = item.location,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─── Match Rate Hero Banner ───────────────────────────────────────────────────

@Composable
fun MatchRateBanner(
    matchRate: Float,
    pendingCount: Int,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val percentage = (matchRate * 100).toInt()
    val (statusColor, statusLabel) = when {
        percentage >= 90 -> Emerald500 to "Sangat Baik"
        percentage >= 75 -> Blue500    to "Baik"
        percentage >= 60 -> Amber500   to "Perlu Perhatian"
        else             -> Rose500    to "Kritis"
    }

    Card(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(24.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Navy700, Color(0xFF162035)),
                        start  = Offset(0f, 0f),
                        end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    )
                )
                .border(1.dp, Navy600, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Row(
                modifier               = Modifier.fillMaxWidth(),
                horizontalArrangement  = Arrangement.SpaceBetween,
                verticalAlignment      = Alignment.CenterVertically,
            ) {
                // Left: Match Rate gauge
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(statusColor, CircleShape)
                        )
                        Text("Match Rate Hari Ini",
                            style = MaterialTheme.typography.labelMedium, color = Gray400)
                    }
                    Row(verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text  = "$percentage",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor,
                        )
                        Text(
                            text  = "%",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = statusColor.copy(.7f),
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    Text(statusLabel, style = MaterialTheme.typography.titleSmall,
                        color = statusColor.copy(.8f))
                    Spacer(Modifier.height(4.dp))
                    // Mini progress
                    Box(
                        modifier = Modifier
                            .width(140.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Navy600)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(matchRate)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(
                                    listOf(statusColor, statusColor.copy(.5f))
                                ))
                        )
                    }
                }

                // Right: Quick action + pending count
                Column(
                    horizontalAlignment   = Alignment.CenterHorizontally,
                    verticalArrangement   = Arrangement.spacedBy(12.dp),
                ) {
                    // Quick Scan FAB-style button
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Brush.linearGradient(listOf(Blue500, Cyan500)),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable(onClick = onScanClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scan",
                                tint = Color.White, modifier = Modifier.size(28.dp))
                            Text("SCAN", style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold, color = Color.White,
                                letterSpacing = 1.sp)
                        }
                    }
                    // Pending badge
                    if (pendingCount > 0) {
                        Surface(
                            color  = Amber500.copy(.15f),
                            shape  = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PulsingDot(color = Amber500)
                                Text("$pendingCount Pending",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Amber400, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─── Stock Value Card ─────────────────────────────────────────────────────────

@Composable
fun StockValueCard(totalValue: Double, modifier: Modifier = Modifier) {
    val formatted = NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(totalValue)

    Card(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Navy700),
        border    = BorderStroke(1.dp, Navy600),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            modifier               = Modifier.padding(18.dp).fillMaxWidth(),
            horizontalArrangement  = Arrangement.SpaceBetween,
            verticalAlignment      = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Blue500.copy(.15f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Inventory2, contentDescription = null,
                        tint = Blue400, modifier = Modifier.size(22.dp))
                }
                Column {
                    Text("Total Nilai Stok",
                        style = MaterialTheme.typography.labelMedium, color = Gray400)
                    Text(formatted,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold, color = Gray100)
                }
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Gray500)
        }
    }
}
