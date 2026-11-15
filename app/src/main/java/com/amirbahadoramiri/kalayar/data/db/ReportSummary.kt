package com.amirbahadoramiri.kalayar.data.db

import androidx.room.ColumnInfo

/**
 * Aggregated inventory values calculated directly by SQLite so the app never has
 * to load every product into memory just to build the report screen.
 */
data class InventorySummary(
    @ColumnInfo(name = "total_inventory_value") val totalInventoryValue: Long,
    @ColumnInfo(name = "total_products_count") val totalProductsCount: Long,
    @ColumnInfo(name = "product_types_count") val productTypesCount: Int,
    @ColumnInfo(name = "low_stock_count") val lowStockCount: Int
)

/**
 * Sales/profit totals for every report time window, computed in a single query.
 */
data class SalesSummary(
    @ColumnInfo(name = "sales_today") val salesToday: Long,
    @ColumnInfo(name = "sales_1_month") val sales1Month: Long,
    @ColumnInfo(name = "sales_3_months") val sales3Months: Long,
    @ColumnInfo(name = "sales_6_months") val sales6Months: Long,
    @ColumnInfo(name = "sales_1_year") val sales1Year: Long,
    @ColumnInfo(name = "total_sales") val totalSales: Long,
    @ColumnInfo(name = "total_profit") val totalProfit: Long
)

/**
 * Total sold quantity per product. Used for the top/least selling rows.
 */
data class ProductSales(
    @ColumnInfo(name = "product_name") val productName: String,
    @ColumnInfo(name = "total_sold") val totalSold: Long
)
