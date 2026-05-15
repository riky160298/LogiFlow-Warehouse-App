# LogiFlow-Warehouse-App
# LogiFlow — Warehouse Admin Assistant 📦
> Aplikasi portofolio admin gudang/logistik modern — Kotlin + Jetpack Compose + Material 3

---

## 🎨 Design Philosophy
LogiFlow dirancang seperti aplikasi **fintech/e-commerce premium** (bukan spreadsheet Excel biasa):
- **Deep Navy Dark Theme** (`#0D1321`) — profesional & tidak melelahkan mata
- **Electric Blue accent** (`#3B82F6`) — tegas dan tech-forward
- **Card-based layout** — informasi padat tapi mudah dipindai
- **Gradient stat cards** — data penting langsung terlihat tanpa harus membaca angka kecil

---

## 🏗️ Arsitektur: Clean Architecture

```
com.logiflow/
├── domain/                         ← BUSINESS LOGIC (tidak ada Android dependency)
│   ├── model/
│   │   └── Models.kt               ← Invoice, DeliveryOrder, StockItem, DashboardSummary
│   ├── repository/
│   │   └── Repositories.kt         ← Interface (kontrak) repo, bukan implementasi
│   └── usecase/
│       └── UseCases.kt             ← ValidateInvoice, GetDashboard, Search, Filter
│
├── data/                           ← DATA LAYER (Room, Firebase)
│   ├── local/
│   │   ├── entity/Entities.kt      ← Room Entity + TypeConverters
│   │   ├── dao/Daos.kt             ← InvoiceDao, StockDao, DeliveryOrderDao
│   │   └── AppDatabase.kt          ← Room Database singleton
│   ├── remote/                     ← (Firebase DataSource — extend di sini)
│   ├── repository/                 ← Implementasi repo (Room ↔ domain)
│   └── SampleData.kt               ← Data dummy untuk demo & Compose Preview
│
└── ui/                             ← PRESENTATION LAYER (Compose)
    ├── theme/
    │   ├── Color.kt                ← 30+ warna konsisten (Navy, Blue, Emerald, Rose...)
    │   ├── Type.kt                 ← Typography scale (DM Sans font)
    │   └── Theme.kt                ← Material3 DarkColorScheme
    ├── components/
    │   └── Components.kt           ← Reusable: InvoiceCard, StatusBadge, GradientStatCard...
    ├── navigation/
    │   └── NavGraph.kt             ← Bottom nav + NavHost (5 destinasi)
    ├── dashboard/
    │   ├── DashboardViewModel.kt   ← StateFlow, loadDashboard, formatRupiah
    │   └── DashboardScreen.kt      ← Hero banner + stat cards + recent invoices
    ├── invoice/
    │   ├── InvoiceViewModel.kt     ← Search + filter dengan debounce
    │   └── InvoiceListScreen.kt    ← List + filter chips + detail bottom sheet
    ├── scan/
    │   ├── ScanViewModel.kt        ← 3-step state machine
    │   └── QuickScanScreen.kt      ← Camera sim + qty input + result summary
    └── MainActivity.kt
```

---

## ✨ Fitur Utama

### 1. Dashboard Modern
- **Hero Match Rate Banner** — persentase cocok dengan color-coded status
- **4 Gradient Stat Cards** — Inbound, Outbound, Pending, Stok Kritis
- **Total Nilai Stok** — format Rupiah otomatis
- **Recent Invoices** — 4 faktur terbaru langsung dari dashboard
- **Critical Stock Rows** — item yang perlu reorder, dengan dot indicator

### 2. Modul Faktur & DO
- **Search real-time** dengan debounce 250ms
- **Filter chips** per status: Cocok, Mismatch, Pending, Sebagian
- **InvoiceCard** — progress bar animasi, status badge berwarna
- **Detail Bottom Sheet** — breakdown per item, validation summary
- **Validation Report** — count match/mismatch/over/pending otomatis

### 3. Quick Scan (3-Step Wizard)
- **Step 1** — Pilih faktur yang pending
- **Step 2** — Scan simulasi kamera + input qty manual + live diff preview
- **Step 3** — Summary hasil dengan hero card (hijau = semua cocok)

### 4. Core Business Logic (UseCase)
```kotlin
// ValidateInvoiceUseCase.validateSingleItem()
val (status, message) = validator.validateSingleItem(item, scannedQty = 48)
// → InvoiceStatus.MISMATCH, "✗ KURANG 2 RIM — Diterima 48, Faktur 50"
```

---

## 🚀 Setup & Cara Menjalankan

### Prerequisites
- Android Studio Hedgehog (2023.1.1) atau lebih baru
- JDK 17
- Android SDK 35
- Emulator/device Android 8.0+ (API 26+)

### Langkah Setup

**1. Buat project baru di Android Studio**
```
File → New → New Project → Empty Activity (Compose)
Package: com.logiflow
Language: Kotlin
Min SDK: 26
```

**2. Copy semua file dari folder ini** ke struktur yang sesuai di project Anda

**3. Tambahkan font DM Sans** (opsional tapi direkomendasikan):
- Download dari [Google Fonts](https://fonts.google.com/specimen/DM+Sans)
- Tambahkan ke `app/src/main/res/font/`
- Uncomment kode FontFamily di `Type.kt`

**4. Setup Firebase** (opsional untuk fitur cloud sync):
```
Tools → Firebase → Cloud Firestore → Get Started
```
Download `google-services.json` ke folder `app/`

**5. Build & Run**
```bash
./gradlew assembleDebug
```

---

## 🗃️ Data Model Singkat

```
Invoice
├── InvoiceItem[]     (itemCode, qtyInvoice, qtyPhysical → auto-status)
└── overallStatus     (MATCH / MISMATCH / PENDING / PARTIAL / OVERDELIVERY)

DeliveryOrder
└── status            (IN_TRANSIT / ARRIVED / VERIFIED / COMPLETED / REJECTED)

StockItem
└── status            (ADEQUATE / LOW / CRITICAL / OUT_OF_STOCK)
    // auto dari: currentStock vs reorderPoint
```

---

## 🧩 Komponen yang Bisa Langsung Dipakai

| Komponen | Kegunaan |
|---|---|
| `GradientStatCard` | Card statistik dengan gradient warna |
| `InvoiceCard` | Card faktur lengkap dengan progress bar |
| `StatusBadge` | Badge status dengan warna + ikon |
| `CriticalStockRow` | Baris item stok kritis |
| `ScanResultCard` | Hasil scan per item |
| `FilterChipRow` | Baris chip filter status |
| `SearchBar` | Search field styled |
| `LinearProgressBar` | Progress bar animasi dengan warna status |
| `PulsingDot` | Animasi dot pulsing (untuk pending indicator) |

---

## 📱 Screenshot Wireframe

```
Dashboard                Invoice List             Quick Scan
┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
│ LogiFlow   🔔 RK│      │ ← Daftar Faktur │      │ ← Quick Scan   │
│ Senin, 15 Jan   │      │ 5 dari 5 transaksi│     │ Item 1 / 3     │
├─────────────────┤      ├─────────────────┤      ├─────────────────┤
│ ┌─────────────┐ │      │ 🔍 Cari faktur..│      │ ●──────────────│
│ │  82%  [SCAN]│ │      │[Semua][Cocok]...│      │ Pilih > Scan > Hasil
│ │ Match Rate  │ │      ├─────────────────┤      ├─────────────────┤
│ └─────────────┘ │      │ INV-2024-0892   │      │ Item: Kardus    │
│ [+7]   [→12] │ │      │ PT Maju Bersama │      │ Kode: BRG-001   │
│ [⏳3]  [⚠3]  │ │      │ ████░░ 67%      │      │ Faktur: 200 PCS │
├─────────────────┤      │ SEBAGIAN        │      ├─────────────────┤
│ Faktur Terbaru  │      ├─────────────────┤      │ [📷 Simulasi]   │
│ INV-0892 SEBAG. │      │ INV-2024-0893   │      │ Qty: [___] PCS  │
│ INV-0893 COCOK  │      │ CV Elektronik   │      │ ✗ Kurang 2 PCS  │
│ INV-0888 MISMATCH      │ ██████ 100%     │      ├─────────────────┤
├─────────────────┤      │ COCOK ✓         │      │ [Konfirmasi →]  │
│ Stok Kritis     │      └─────────────────┘      │ [Lewati]        │
│ • Kardus KRITIS │                                └─────────────────┘
│ • HVS HABIS     │
└─────────────────┘
```

---

## 🛠️ Tech Stack

| Layer | Teknologi |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| Architecture | Clean Architecture (Domain / Data / UI) |
| State | ViewModel + StateFlow + collectAsState |
| Navigation | Navigation Compose |
| Local DB | Room 2.6 + TypeConverters |
| Remote DB | Firebase Firestore |
| DI | Hilt |
| Async | Coroutines + Flow |
| Image | Coil Compose |
| Font | DM Sans (Google Fonts) |

---

*Dibuat sebagai portofolio oleh Riky — Admin Gudang & Logistik*
*Stack: Kotlin · Jetpack Compose · Material 3 · Firebase · Room*
