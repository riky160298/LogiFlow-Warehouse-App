package com.logiflow.data

import com.logiflow.domain.model.*
import java.util.*

// ─── Sample Data — dipakai untuk Preview & Demo Mode ─────────────────────────

object SampleData {

    private fun daysAgo(n: Int): Date = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -n)
    }.time

    private fun daysLater(n: Int): Date = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, n)
    }.time

    // ── Stock Items ────────────────────────────────────────────────────────────

    val stockItems = listOf(
        StockItem(
            id = "s001", itemCode = "BRG-001", itemName = "Kardus Packaging 30x20",
            category = "Packaging", unit = "PCS", currentStock = 12,
            reorderPoint = 100, maxStock = 500, location = "Rak A-01",
            lastUpdated = daysAgo(0), unitCost = 2500.0
        ),
        StockItem(
            id = "s002", itemCode = "BRG-002", itemName = "Bubble Wrap Roll 50m",
            category = "Packaging", unit = "ROLL", currentStock = 3,
            reorderPoint = 20, maxStock = 100, location = "Rak A-02",
            lastUpdated = daysAgo(1), unitCost = 45000.0
        ),
        StockItem(
            id = "s003", itemCode = "ELC-001", itemName = "Laptop Asus VivoBook",
            category = "Elektronik", unit = "UNIT", currentStock = 45,
            reorderPoint = 30, maxStock = 200, location = "Rak B-05",
            lastUpdated = daysAgo(0), unitCost = 8500000.0
        ),
        StockItem(
            id = "s004", itemCode = "ELC-002", itemName = "Mouse Wireless Logitech",
            category = "Elektronik", unit = "PCS", currentStock = 87,
            reorderPoint = 50, maxStock = 300, location = "Rak B-06",
            lastUpdated = daysAgo(2), unitCost = 150000.0
        ),
        StockItem(
            id = "s005", itemCode = "ALT-001", itemName = "Kertas HVS A4 70gr",
            category = "ATK", unit = "RIM", currentStock = 0,
            reorderPoint = 50, maxStock = 200, location = "Rak C-01",
            lastUpdated = daysAgo(3), unitCost = 55000.0
        ),
        StockItem(
            id = "s006", itemCode = "ALT-002", itemName = "Tinta Printer Canon",
            category = "ATK", unit = "SET", currentStock = 5,
            reorderPoint = 30, maxStock = 100, location = "Rak C-02",
            lastUpdated = daysAgo(1), unitCost = 125000.0
        ),
        StockItem(
            id = "s007", itemCode = "FRN-001", itemName = "Kursi Kantor Ergonomis",
            category = "Furniture", unit = "UNIT", currentStock = 15,
            reorderPoint = 10, maxStock = 50, location = "Rak D-01",
            lastUpdated = daysAgo(5), unitCost = 950000.0
        ),
    )

    // ── Invoices ───────────────────────────────────────────────────────────────

    val invoices = listOf(
        Invoice(
            id = "inv001",
            invoiceNumber = "INV-2024-0892",
            supplierName = "PT Maju Bersama Jaya",
            supplierCode = "SUP-001",
            receivedDate = daysAgo(0),
            dueDate = daysLater(30),
            receivedBy = "Budi Santoso",
            doNumber = "DO-2024-0445",
            items = listOf(
                InvoiceItem("BRG-001","Kardus Packaging 30x20","PCS",200,200,2500.0),
                InvoiceItem("BRG-002","Bubble Wrap Roll 50m","ROLL",10,10,45000.0),
                InvoiceItem("ALT-001","Kertas HVS A4 70gr","RIM",50,48,55000.0),
            )
        ),
        Invoice(
            id = "inv002",
            invoiceNumber = "INV-2024-0893",
            supplierName = "CV Elektronik Nusantara",
            supplierCode = "SUP-002",
            receivedDate = daysAgo(1),
            dueDate = daysLater(14),
            receivedBy = "Sari Dewi",
            doNumber = "DO-2024-0446",
            items = listOf(
                InvoiceItem("ELC-001","Laptop Asus VivoBook","UNIT",10,10,8500000.0),
                InvoiceItem("ELC-002","Mouse Wireless Logitech","PCS",20,20,150000.0),
                InvoiceItem("ALT-002","Tinta Printer Canon","SET",15,15,125000.0),
            )
        ),
        Invoice(
            id = "inv003",
            invoiceNumber = "INV-2024-0888",
            supplierName = "Toko Furniture Prima",
            supplierCode = "SUP-003",
            receivedDate = daysAgo(2),
            dueDate = daysLater(7),
            receivedBy = "Ahmad Rifai",
            doNumber = "DO-2024-0440",
            items = listOf(
                InvoiceItem("FRN-001","Kursi Kantor Ergonomis","UNIT",5,3,950000.0),
                InvoiceItem("FRN-002","Meja Kerja L-Shape","UNIT",2,2,2500000.0),
            )
        ),
        Invoice(
            id = "inv004",
            invoiceNumber = "INV-2024-0880",
            supplierName = "PT Maju Bersama Jaya",
            supplierCode = "SUP-001",
            receivedDate = daysAgo(3),
            dueDate = daysLater(28),
            receivedBy = "Budi Santoso",
            doNumber = "DO-2024-0435",
            items = listOf(
                InvoiceItem("PKG-005","Lakban 50mm","ROLL",100,112,8000.0),
                InvoiceItem("PKG-006","Stretch Film","ROLL",30,30,35000.0),
            )
        ),
        Invoice(
            id = "inv005",
            invoiceNumber = "INV-2024-0875",
            supplierName = "Sumber Rezeki Mandiri",
            supplierCode = "SUP-004",
            receivedDate = daysAgo(4),
            dueDate = daysLater(21),
            receivedBy = "Sari Dewi",
            doNumber = "DO-2024-0430",
            items = listOf(
                InvoiceItem("ELC-010","Kabel HDMI 2m","PCS",50,50,35000.0),
                InvoiceItem("ELC-011","USB Hub 4 Port","PCS",25,0,85000.0),
                InvoiceItem("ELC-012","Power Strip 5 Stop","PCS",30,30,120000.0),
            )
        ),
    )

    // ── Delivery Orders ────────────────────────────────────────────────────────

    val deliveryOrders = listOf(
        DeliveryOrder(
            id = "do001", doNumber = "DO-2024-0445",
            invoiceRef = "INV-2024-0892",
            supplierName = "PT Maju Bersama Jaya",
            carrierName = "JNE Freight",
            vehicleNumber = "B 1234 XYZ",
            driverName = "Hendra Kusuma",
            estimatedArrival = daysAgo(0),
            actualArrival = daysAgo(0),
            status = DOStatus.ARRIVED,
            warehouseZone = "Zone A — Dock 2",
            totalWeight = 350.5, totalVolume = 2.8,
        ),
        DeliveryOrder(
            id = "do002", doNumber = "DO-2024-0446",
            invoiceRef = "INV-2024-0893",
            supplierName = "CV Elektronik Nusantara",
            carrierName = "SiCepat Express",
            vehicleNumber = "D 5678 ABC",
            driverName = "Rizky Firmansyah",
            estimatedArrival = daysLater(1),
            actualArrival = null,
            status = DOStatus.IN_TRANSIT,
            warehouseZone = "Zone B — Dock 1",
            totalWeight = 125.0, totalVolume = 1.2,
        ),
        DeliveryOrder(
            id = "do003", doNumber = "DO-2024-0440",
            invoiceRef = "INV-2024-0888",
            supplierName = "Toko Furniture Prima",
            carrierName = "Internal Truck",
            vehicleNumber = "F 9012 DEF",
            driverName = "Sugeng Priyanto",
            estimatedArrival = daysAgo(2),
            actualArrival = daysAgo(2),
            status = DOStatus.VERIFIED,
            warehouseZone = "Zone D — Oversized",
            totalWeight = 780.0, totalVolume = 8.5,
        ),
    )

    // ── Dashboard Summary ──────────────────────────────────────────────────────

    val dashboardSummary = DashboardSummary(
        todayInbound        = 7,
        todayOutbound       = 12,
        pendingVerification = 3,
        criticalStockItems  = 3,
        matchRate           = 0.82f,
        totalStockValue     = 456_750_000.0,
        recentTransactions  = invoices.take(4),
        criticalItems       = stockItems.filter {
            it.status == StockStatus.CRITICAL || it.status == StockStatus.OUT_OF_STOCK
        },
    )
}
