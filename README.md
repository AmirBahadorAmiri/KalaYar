<p align="center">
  📄 Read in Persian: <a href="README.fa.md"><b>فارسی</b></a>
</p>

<p align="center">
  <img src="app/src/main/res/drawable/ic_launcher.webp" width="400" title="KalaYar Logo">
</p>

# KalaYar (کالایار) 📦
### Modern Inventory Management and Smart Store Management App

**KalaYar** is a powerful and user-friendly solution for managing product inventory, recording financial transactions, and accurately analyzing store performance. This app is designed to simplify complex inventory processes for small and medium business owners.

---

## 📥 Download the App

You can now download and install the latest version of KalaYar directly from Myket:

<p align="center">
  <a href="https://myket.ir/app/com.amirbahadoramiri.kalayar"><b>⬇️ Download KalaYar from Myket</b></a>
</p>

---

## 🆕 What's New in v1.1.0 — Performance Release

This release focuses on making the app faster and more reliable:

*   **Faster data layer:** database indexes on products, transactions and transaction items; WAL journal mode so reads no longer block on writes.
*   **Atomic transactions:** saving a transaction with its items and stock changes is now one SQLite transaction — no more partially written invoices if the app is interrupted.
*   **Instant reports:** report numbers are now aggregated directly by SQLite instead of loading every record into memory.
*   **Smooth lists:** all list screens use `DiffUtil`-based adapters, so only the changed rows are redrawn.
*   **Faster startup:** both databases are prewarmed in the background while the splash screen is up.
*   **Live prices fetched once per session** and served from cache afterwards.
*   **R8 Full Mode** optimizer enabled for smaller, faster release builds.
*   **Bug fixes:** safer number parsing, fixed back-stack growth on tab switches, fixed navigation graph resolution, and memory-lean dark-mode transition.

---

## 🌟 Key Features

### 📋 Smart Inventory Management
*   Register and edit products with full details (name, unit, buy/sell price).
*   Fast search among a large number of goods.
*   Real-time view of stock count and inventory status.

### 💰 Transaction & Invoice System
*   Record incoming (stock increase) and outgoing (sale) transactions.
*   Ability to add custom descriptions and titles for each transaction.
*   **PDF Invoice Export:** Quickly generate and share professional invoices with your store information.

### 📊 Advanced Reports & Analytics
*   **Sales Report:** View sales over different time ranges (today, last 1 month, 3 months, 6 months, and last 1 year).
*   **Inventory Value:** Automatic calculation of total inventory value based on registered prices.
*   **Product Stats:** See total product count and variety at a glance.

### 📈 Live Prices (Updated from Tasnim)
*   Real-time display of gold, coin, and common currency prices (Dollar, Euro, Pound, etc.) for better cost management.

### 🔒 Security & Personalization
*   Ability to set a password for app login.
*   Support for **Dark Mode** for eye comfort in low-light environments.
*   Contact and customer management for more accurate invoicing.

### 💾 Backup & Restore
*   Backup your database and restore it to prevent data loss.

---

## 🛠 Technologies Used

KalaYar is developed with the latest Android tools and libraries:

*   **Language:** Kotlin & Java
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Database:** Room Database (for fast offline storage)
*   **Networking:** Retrofit & Gson (for live prices)
*   **UI:** Data Binding, ViewModels, Navigation Component
*   **Date Support:** PrimeCalendar (for Jalali and Gregorian calendars)
*   **Design:** Material Design 3

---

## 🚀 Installation & Run Guide

1. First, clone the project from GitHub:
```bash
git clone https://github.com/your-username/KalaYar.git
```
2. Open the project in **Android Studio**.
3. Wait until the **Gradle Sync** process finishes.
4. Run the app on an emulator or a real device.

---

## 📸 Screenshots

The store screens below are designed in Adobe XD. The whole app UI is **Persian and fully right-to-left (RTL)**.

| 🚀 Splash | 🏠 Home | 📊 Reports | 📦 Products |
|:---:|:---:|:---:|:---:|
| <img width="220" height="391" alt="Splash screen with the KalaYar logo and tagline" src="adobe%20xd/store_screen/screen0.png" /> | <img width="220" height="391" alt="Home dashboard with quick action tiles and live gold prices" src="adobe%20xd/store_screen/screen1.png" /> | <img width="220" height="391" alt="Reports screen with total inventory value, product stats and sales report" src="adobe%20xd/store_screen/screen6.png" /> | <img width="220" height="391" alt="Product list with prices in Toman" src="adobe%20xd/store_screen/screen4.png" /> |

| 💳 Transactions | 🧾 New transaction | 👥 Customers | ⚙️ Profile |
|:---:|:---:|:---:|:---:|
| <img width="220" height="391" alt="Transaction history with title and date columns" src="adobe%20xd/store_screen/screen5.png" /> | <img width="220" height="391" alt="New transaction sheet for a customer with item rows and final total" src="adobe%20xd/store_screen/screen7.png" /> | <img width="220" height="391" alt="Customer list with call and message actions" src="adobe%20xd/store_screen/screen2.png" /> | <img width="220" height="391" alt="Profile with store information, app password and dark mode toggle" src="adobe%20xd/store_screen/screen3.png" /> |

---

## 👨‍💻 Developer
Developed by **Amir Bahador Amiri**

> [!TIP]
> For best use of the invoice section, first complete your store information in the profile settings.
