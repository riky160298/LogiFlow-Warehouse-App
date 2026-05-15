package com.logiflow.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.logiflow.domain.model.InvoiceStatus
import com.logiflow.ui.theme.*

// ─── Status Badge ─────────────────────────────────────────────────────────────

@Composable
fun StatusBadge(status: InvoiceStatus, modifier: Modifier = Modifier) {
    val (label, bg, text, icon) = when (status) {
        InvoiceStatus.MATCH        -> Quadruple("COCOK",       Emerald500.copy(.15f), Emerald400, Icons.Rounded.CheckCircle)
        InvoiceStatus.MISMATCH     -> Quadruple("TIDAK COCOK", Rose500.copy(.15f),    Rose400,    Icons.Rounded.Cancel)
        InvoiceStatus.PENDING      -> Quadruple("PENDING",     Amber500.copy(.15f),   Amber400,   Icons.Rounded.Schedule)
        InvoiceStatus.PARTIAL      -> Quadruple("SEBAGIAN",    Blue500.copy(.15f),    Blue400,    Icons.Rounded.RemoveCircle)
        InvoiceStatus.OVERDELIVERY -> Quadruple("LEBIH",       Violet500.copy(.15f),  Violet400,  Icons.Rounded.AddCircle)
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = text, modifier = Modifier.size(12.dp))
            Text(label, color = text, style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        }
    }
}

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

// ─── Gradient Stat Card ───────────────────────────────────────────────────────

@Composable
fun GradientStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(130.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .padding(18.dp)
        ) {
            // Decorative circle background
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 20.dp, y = (-20).dp)
                    .background(Color.White.copy(alpha = 0.08f), CircleShape)
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(icon, contentDescription = null,
                    tint = Color.White.copy(.85f), modifier = Modifier.size(22.dp))
                Column {
                    Text(value, style = MaterialTheme.typography.displaySmall,
                        color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(title, style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(.75f))
                    Text(subtitle, style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(.55f))
                }
            }
        }
    }
}

// ─── Section Header ───────────────────────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String = "Lihat Semua",
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold, color = Gray100)
        if (onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium,
                    color = Blue400)
            }
        }
    }
}

// ─── Invoice List Card ────────────────────────────────────────────────────────

@Composable
fun InvoiceCard(
    invoiceNumber: String,
    supplierName: String,
    itemCount: Int,
    matchedCount: Int,
    status: InvoiceStatus,
    totalValue: String,
    date: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val completionPercent = if (itemCount > 0) matchedCount.toFloat() / itemCount else 0f

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Navy700),
        border = BorderStroke(1.dp, Navy600),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = invoiceNumber,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Gray100,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = supplierName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray400,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusBadge(status)
            }

            Spacer(Modifier.height(14.dp))

            // Progress bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Item Cocok: $matchedCount/$itemCount",
                        style = MaterialTheme.typography.labelSmall, color = Gray400)
                    Text("${(completionPercent * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (completionPercent == 1f) Emerald400 else Blue400,
                        fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressBar(progress = completionPercent, status = status)
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = Navy600, thickness = 1.dp)
            Spacer(Modifier.height(10.dp))

            // Bottom row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null,
                        tint = Gray500, modifier = Modifier.size(12.dp))
                    Text(date, style = MaterialTheme.typography.labelSmall, color = Gray500)
                }
                Text(totalValue, style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold, color = Blue400)
            }
        }
    }
}

// ─── Linear Progress Bar ─────────────────────────────────────────────────────

@Composable
fun LinearProgressBar(progress: Float, status: InvoiceStatus, modifier: Modifier = Modifier) {
    val barColor = when (status) {
        InvoiceStatus.MATCH        -> Emerald500
        InvoiceStatus.MISMATCH     -> Rose500
        InvoiceStatus.OVERDELIVERY -> Violet500
        InvoiceStatus.PARTIAL      -> Blue500
        InvoiceStatus.PENDING      -> Amber500
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "progress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(Navy600)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(listOf(barColor, barColor.copy(.6f)))
                )
        )
    }
}

// ─── Critical Stock Row ───────────────────────────────────────────────────────

@Composable
fun CriticalStockRow(
    itemCode: String,
    itemName: String,
    currentStock: Int,
    reorderPoint: Int,
    unit: String,
    location: String,
    modifier: Modifier = Modifier,
) {
    val fillRate = currentStock.toFloat() / reorderPoint.toFloat()
    val (barColor, labelColor, label) = when {
        currentStock == 0 -> Triple(Rose500, Rose400, "HABIS")
        fillRate < 0.2f   -> Triple(Rose500, Rose400, "KRITIS")
        else              -> Triple(Amber500, Amber400, "RENDAH")
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Navy700, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Stock level indicator dot
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(barColor, CircleShape)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(itemName, style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold, color = Gray100, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Text("$itemCode · $location", style = MaterialTheme.typography.labelSmall,
                color = Gray500)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("$currentStock/$reorderPoint $unit",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold, color = labelColor)
            Text(label, style = MaterialTheme.typography.labelSmall, color = labelColor)
        }
    }
}

// ─── Scan Result Card ─────────────────────────────────────────────────────────

@Composable
fun ScanResultCard(
    itemName: String,
    itemCode: String,
    qtyInvoice: Int,
    qtyScanned: Int,
    unit: String,
    status: InvoiceStatus,
    modifier: Modifier = Modifier,
) {
    val (bgColor, borderColor, textColor) = when (status) {
        InvoiceStatus.MATCH        -> Triple(Emerald500.copy(.08f), Emerald500.copy(.4f), Emerald400)
        InvoiceStatus.MISMATCH     -> Triple(Rose500.copy(.08f),    Rose500.copy(.4f),    Rose400)
        InvoiceStatus.OVERDELIVERY -> Triple(Violet500.copy(.08f),  Violet500.copy(.4f),  Violet400)
        else                       -> Triple(Amber500.copy(.08f),   Amber500.copy(.4f),   Amber400)
    }
    val statusIcon = when (status) {
        InvoiceStatus.MATCH        -> Icons.Rounded.CheckCircle
        InvoiceStatus.MISMATCH     -> Icons.Rounded.Cancel
        InvoiceStatus.OVERDELIVERY -> Icons.Rounded.AddCircle
        else                       -> Icons.Rounded.Schedule
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(statusIcon, contentDescription = null,
                tint = textColor, modifier = Modifier.size(32.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(itemName, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, color = Gray100)
                Text(itemCode, style = MaterialTheme.typography.bodySmall, color = Gray400)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$qtyScanned $unit", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, color = textColor)
                val diff = qtyScanned - qtyInvoice
                val diffText = if (diff >= 0) "+$diff" else "$diff"
                Text("Faktur: $qtyInvoice  ($diffText)",
                    style = MaterialTheme.typography.labelSmall, color = textColor.copy(.7f))
            }
        }
    }
}

// ─── Pulse Animation (for scan indicator) ────────────────────────────────────

@Composable
fun PulsingDot(color: Color, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.6f, targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = modifier
            .size(10.dp)
            .scale(scale)
            .background(color.copy(alpha = alpha), CircleShape)
    )
}

// ─── Top App Bar ──────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogiFlowTopBar(
    title: String,
    subtitle: String = "",
    onNotificationClick: () -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    TopAppBar(
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, color = Gray100)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Gray400)
                }
            }
        },
        actions = {
            IconButton(onClick = onNotificationClick) {
                BadgedBox(badge = {
                    Badge(containerColor = Rose500) { Text("3") }
                }) {
                    Icon(Icons.Rounded.NotificationsNone, contentDescription = "Notifikasi",
                        tint = Gray300)
                }
            }
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        Brush.linearGradient(listOf(Blue500, Cyan500)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text("RK", style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(Modifier.width(16.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor        = Navy900,
            scrolledContainerColor = Navy800,
        ),
        scrollBehavior = scrollBehavior,
    )
}
