package com.logiflow.ui.scan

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
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.logiflow.domain.model.Invoice
import com.logiflow.domain.model.InvoiceStatus
import com.logiflow.ui.components.*
import com.logiflow.ui.theme.*
import java.text.NumberFormat
import java.util.*

// ─── Quick Scan Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickScanScreen(
    viewModel: ScanViewModel,
    onNavigateBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Quick Scan", style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold, color = Gray100)
                        Text(
                            when (uiState.step) {
                                ScanStep.SELECT_INVOICE -> "Pilih faktur yang akan diverifikasi"
                                ScanStep.SCAN_ITEM -> "Item ${uiState.currentItemIndex + 1} / ${uiState.selectedInvoice?.items?.size ?: 0}"
                                ScanStep.RESULT -> "Sesi Selesai"
                            },
                            style = MaterialTheme.typography.bodySmall, color = Gray400
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.step != ScanStep.SELECT_INVOICE) viewModel.onReset()
                        else onNavigateBack()
                    }) {
                        Icon(
                            if (uiState.step == ScanStep.SELECT_INVOICE)
                                Icons.Rounded.ArrowBackIosNew
                            else Icons.Rounded.Close,
                            contentDescription = "Kembali", tint = Gray300
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy900),
            )
        },
        containerColor = Navy900,
    ) { padding ->

        // Step progress indicator
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            StepProgressBar(
                currentStep = uiState.step,
                modifier    = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )

            AnimatedContent(
                targetState = uiState.step,
                transitionSpec = {
                    slideInHorizontally { it } + fadeIn() togetherWith
                    slideOutHorizontally { -it } + fadeOut()
                },
                label = "step_transition"
            ) { step ->
                when (step) {
                    ScanStep.SELECT_INVOICE -> InvoiceSelectStep(
                        invoices = uiState.availableInvoices,
                        onSelect = viewModel::onInvoiceSelect,
                    )
                    ScanStep.SCAN_ITEM -> ScanItemStep(
                        viewModel = viewModel,
                        uiState   = uiState,
                    )
                    ScanStep.RESULT -> ScanResultStep(
                        entries  = uiState.scannedEntries,
                        invoice  = uiState.selectedInvoice,
                        onReset  = viewModel::onReset,
                        onBack   = onNavigateBack,
                    )
                }
            }
        }
    }
}

// ─── Step 1: Pilih Invoice ────────────────────────────────────────────────────

@Composable
fun InvoiceSelectStep(
    invoices: List<Invoice>,
    onSelect: (Invoice) -> Unit,
) {
    LazyColumn(
        contentPadding      = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InfoBanner(
                text = "Pilih faktur yang akan diverifikasi secara fisik. Hanya faktur belum selesai yang ditampilkan.",
                icon = Icons.Rounded.Info,
                color = Blue500,
            )
        }
        items(invoices, key = { it.id }) { invoice ->
            InvoiceSelectCard(invoice = invoice, onClick = { onSelect(invoice) })
        }
    }
}

@Composable
fun InvoiceSelectCard(invoice: Invoice, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Navy700),
        border    = BorderStroke(1.dp, Navy600),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            modifier               = Modifier.padding(16.dp),
            horizontalArrangement  = Arrangement.spacedBy(14.dp),
            verticalAlignment      = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Blue500.copy(.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Receipt, contentDescription = null,
                    tint = Blue400, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(invoice.invoiceNumber, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = Gray100)
                Text(invoice.supplierName, style = MaterialTheme.typography.bodySmall,
                    color = Gray400)
                Text("${invoice.totalItems} item · DO: ${invoice.doNumber}",
                    style = MaterialTheme.typography.labelSmall, color = Gray500)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge(invoice.overallStatus)
                Icon(Icons.Rounded.ChevronRight, contentDescription = null,
                    tint = Gray600, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ─── Step 2: Scan Item ────────────────────────────────────────────────────────

@Composable
fun ScanItemStep(viewModel: ScanViewModel, uiState: QuickScanUiState) {
    val invoice = uiState.selectedInvoice ?: return
    val item    = invoice.items.getOrNull(uiState.currentItemIndex) ?: return

    LazyColumn(
        contentPadding      = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Current item card
        item {
            CurrentItemCard(item = item)
        }

        // Camera simulator
        item {
            CameraSimulator(
                isScanning   = uiState.isSimulatingCamera,
                barcodeValue = uiState.barcodeInput,
                onSimulate   = viewModel::onSimulateScan,
                onBarcodeChange = viewModel::onBarcodeInput,
            )
        }

        // Qty input
        item {
            QtyInputCard(
                qty          = uiState.scannedQty,
                unit         = item.unit,
                qtyInvoice   = item.qtyInvoice,
                onQtyChange  = viewModel::onQtyChange,
            )
        }

        // Last scan feedback
        if (uiState.lastScanMessage.isNotEmpty() && uiState.currentItemIndex > 0) {
            item {
                InfoBanner(
                    text  = uiState.lastScanMessage,
                    icon  = when (uiState.lastScanStatus) {
                        InvoiceStatus.MATCH        -> Icons.Rounded.CheckCircle
                        InvoiceStatus.MISMATCH     -> Icons.Rounded.Cancel
                        InvoiceStatus.OVERDELIVERY -> Icons.Rounded.AddCircle
                        else                       -> Icons.Rounded.Info
                    },
                    color = when (uiState.lastScanStatus) {
                        InvoiceStatus.MATCH        -> Emerald500
                        InvoiceStatus.MISMATCH     -> Rose500
                        InvoiceStatus.OVERDELIVERY -> Violet500
                        else                       -> Amber500
                    },
                )
            }
        }

        // Action buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick  = viewModel::onConfirmScan,
                    enabled  = uiState.scannedQty.isNotBlank() && !uiState.isSimulatingCamera,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (uiState.scannedQty.isNotBlank())
                                    Brush.horizontalGradient(listOf(Blue600, Cyan500))
                                else Brush.horizontalGradient(listOf(Gray600, Gray600)),
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null,
                                tint = Color.White, modifier = Modifier.size(20.dp))
                            Text("Konfirmasi & Lanjut",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
                OutlinedButton(
                    onClick  = viewModel::onSkipItem,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape    = RoundedCornerShape(14.dp),
                    border   = BorderStroke(1.dp, Navy600),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = Gray400),
                ) {
                    Text("Lewati Item Ini", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun CurrentItemCard(item: com.logiflow.domain.model.InvoiceItem) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Navy700),
        border    = BorderStroke(1.dp, Blue500.copy(.3f)),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Item yang Sedang Diperiksa",
                style = MaterialTheme.typography.labelSmall,
                color = Blue400, fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp)
            Text(item.itemName, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = Gray100)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LabelValue("Kode", item.itemCode)
                LabelValue("Satuan", item.unit)
                LabelValue("Qty Faktur", "${item.qtyInvoice} ${item.unit}")
            }
        }
    }
}

@Composable
fun LabelValue(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Gray500)
        Text(value, style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold, color = Gray200)
    }
}

@Composable
fun CameraSimulator(
    isScanning: Boolean,
    barcodeValue: String,
    onSimulate: () -> Unit,
    onBarcodeChange: (String) -> Unit,
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Navy700),
        border    = BorderStroke(1.dp, Navy600),
    ) {
        Column(
            modifier            = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Scan viewfinder simulation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Navy950, RoundedCornerShape(12.dp))
                    .border(1.dp, Navy600, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (isScanning) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        PulsingDot(Blue500, Modifier.size(16.dp))
                        Text("Memindai barcode...",
                            style = MaterialTheme.typography.bodySmall, color = Gray400)
                    }
                    // Scan line animation
                    ScanLineAnimation()
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null,
                            tint = Gray600, modifier = Modifier.size(48.dp))
                        Text("Tekan tombol untuk simulasi scan",
                            style = MaterialTheme.typography.bodySmall, color = Gray600,
                            textAlign = TextAlign.Center)
                    }
                }
                // Corner brackets
                ScannerBrackets()
            }

            // Manual barcode input
            OutlinedTextField(
                value         = barcodeValue,
                onValueChange = onBarcodeChange,
                modifier      = Modifier.fillMaxWidth(),
                label         = { Text("Kode Barcode (input manual)", color = Gray500) },
                leadingIcon   = { Icon(Icons.Rounded.QrCode, null, tint = Gray500) },
                singleLine    = true,
                shape         = RoundedCornerShape(12.dp),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Blue500, unfocusedBorderColor = Navy600,
                    focusedContainerColor = Navy800, unfocusedContainerColor = Navy800,
                    focusedTextColor = Gray100, unfocusedTextColor = Gray100,
                    focusedLabelColor = Blue400,
                ),
            )

            Button(
                onClick   = onSimulate,
                enabled   = !isScanning,
                modifier  = Modifier.fillMaxWidth().height(46.dp),
                shape     = RoundedCornerShape(12.dp),
                colors    = ButtonDefaults.buttonColors(
                    containerColor = Blue500.copy(.2f),
                    contentColor   = Blue400,
                ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.PhotoCamera, null, modifier = Modifier.size(18.dp))
                    Text(if (isScanning) "Memindai..." else "Simulasi Scan Kamera",
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ScanLineAnimation() {
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "scan")
    val yOffset by infiniteTransition.animateFloat(
        initialValue = -60f, targetValue = 60f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(1000),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "scanLine"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
            .offset(y = yOffset.dp)
            .background(Brush.horizontalGradient(
                listOf(Color.Transparent, Blue400, Cyan400, Blue400, Color.Transparent)
            ))
    )
}

@Composable
fun ScannerBrackets() {
    val bracketColor = Blue400.copy(.6f)
    val size = 20.dp
    val thickness = 3.dp
    // Four corners
    listOf(
        Alignment.TopStart, Alignment.TopEnd,
        Alignment.BottomStart, Alignment.BottomEnd
    ).forEach { alignment ->
        Box(Modifier.fillMaxSize(), contentAlignment = alignment) {
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(size),
            ) {
                Box(Modifier.width(size).height(thickness).background(bracketColor))
                Box(Modifier.width(thickness).height(size).background(bracketColor))
            }
        }
    }
}

@Composable
fun QtyInputCard(
    qty: String,
    unit: String,
    qtyInvoice: Int,
    onQtyChange: (String) -> Unit,
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Navy700),
        border    = BorderStroke(1.dp, Navy600),
    ) {
        Column(modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Masukkan Jumlah Fisik",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = Gray100)
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value         = qty,
                    onValueChange = onQtyChange,
                    modifier      = Modifier.weight(1f),
                    label         = { Text("Jumlah Fisik", color = Gray500) },
                    placeholder   = { Text("0", color = Gray600) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine    = true,
                    shape         = RoundedCornerShape(12.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Blue500, unfocusedBorderColor = Navy600,
                        focusedContainerColor = Navy800, unfocusedContainerColor = Navy800,
                        focusedTextColor = Gray100, unfocusedTextColor = Gray100,
                        focusedLabelColor = Blue400,
                    ),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold, color = Gray100
                    ),
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(unit, style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = Gray400)
                    Text("Faktur: $qtyInvoice",
                        style = MaterialTheme.typography.labelSmall, color = Gray500)
                }
            }

            // Qty diff preview
            val inputQty = qty.toIntOrNull()
            if (inputQty != null) {
                val diff = inputQty - qtyInvoice
                val (color, label) = when {
                    diff == 0 -> Emerald500 to "✓ Sesuai faktur"
                    diff > 0  -> Violet500  to "⚠ Lebih $diff $unit dari faktur"
                    else      -> Rose500    to "✗ Kurang ${-diff} $unit dari faktur"
                }
                Surface(
                    color = color.copy(.1f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text     = label,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style    = MaterialTheme.typography.labelLarge,
                        color    = color,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// ─── Step 3: Result ───────────────────────────────────────────────────────────

@Composable
fun ScanResultStep(
    entries: List<ScannedEntry>,
    invoice: Invoice?,
    onReset: () -> Unit,
    onBack: () -> Unit,
) {
    val matchCount   = entries.count { it.status == InvoiceStatus.MATCH }
    val totalScanned = entries.size
    val matchRate    = if (totalScanned > 0) matchCount.toFloat() / totalScanned else 0f

    LazyColumn(
        contentPadding      = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Result hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            if (matchRate == 1f)
                                listOf(GradientGreenStart, GradientGreenEnd)
                            else
                                listOf(GradientAmberStart, GradientAmberEnd)
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        if (matchRate == 1f) Icons.Rounded.VerifiedUser else Icons.Rounded.ReportProblem,
                        contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(48.dp)
                    )
                    Text(
                        if (matchRate == 1f) "Semua Item Cocok!" else "Verifikasi Selesai",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold, color = Color.White
                    )
                    Text("${invoice?.invoiceNumber ?: ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(.7f))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "$matchCount dari $totalScanned item cocok (${(matchRate * 100).toInt()}%)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold, color = Color.White.copy(.9f)
                    )
                }
            }
        }

        // Scanned entries
        item {
            Text("Detail Hasil Scan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = Gray100)
        }

        items(entries) { entry ->
            ScanResultCard(
                itemName   = entry.item.itemName,
                itemCode   = entry.item.itemCode,
                qtyInvoice = entry.item.qtyInvoice,
                qtyScanned = entry.scannedQty,
                unit       = entry.item.unit,
                status     = entry.status,
            )
        }

        // Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick  = onReset,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = Blue500),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.QrCodeScanner, null, modifier = Modifier.size(20.dp))
                        Text("Scan Faktur Lain", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick  = onBack,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape    = RoundedCornerShape(14.dp),
                    border   = BorderStroke(1.dp, Navy600),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = Gray400),
                ) {
                    Text("Kembali ke Dashboard", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────

@Composable
fun StepProgressBar(currentStep: ScanStep, modifier: Modifier = Modifier) {
    val steps = listOf("Pilih Faktur", "Scan Item", "Hasil")
    val currentIdx = ScanStep.values().indexOf(currentStep)

    Row(modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        steps.forEachIndexed { idx, label ->
            val active   = idx <= currentIdx
            val isCurrent = idx == currentIdx
            // Dot
            Box(
                modifier = Modifier
                    .size(if (isCurrent) 28.dp else 22.dp)
                    .background(
                        if (active) Blue500 else Navy700,
                        CircleShape
                    )
                    .border(1.dp, if (isCurrent) Blue400 else Navy600, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (active && !isCurrent) {
                    Icon(Icons.Rounded.Check, null, tint = Color.White,
                        modifier = Modifier.size(14.dp))
                } else {
                    Text("${idx + 1}", style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold, color = if (active) Color.White else Gray600)
                }
            }
            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier.weight(1f).height(2.dp)
                        .background(if (idx < currentIdx) Blue500 else Navy600, RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

@Composable
fun InfoBanner(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color.copy(.08f), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment     = Alignment.Top,
    ) {
        Icon(icon, contentDescription = null, tint = color,
            modifier = Modifier.size(18.dp).padding(top = 1.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = color.copy(.9f))
    }
}
