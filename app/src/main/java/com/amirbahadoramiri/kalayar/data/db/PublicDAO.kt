package com.amirbahadoramiri.kalayar.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.amirbahadoramiri.kalayar.domain.models.Contact
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.domain.models.Store
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem

@Dao
interface PublicDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addStore(store: Store): Long?
    @Delete suspend fun deleteStore(store: Store)
    @Update(onConflict = OnConflictStrategy.REPLACE) suspend fun updateStore(store: Store)
    @Query("SELECT * FROM store limit 1") suspend fun getStore(): Store?


    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addProduct(product: Product): Long
    @Delete suspend fun deleteProduct(product: Product)
    @Update(onConflict = OnConflictStrategy.REPLACE) suspend fun updateProduct(product: Product)
    @Update(onConflict = OnConflictStrategy.REPLACE) suspend fun updateProducts(products: List<Product>)
    @Query("SELECT * FROM product WHERE product_id = :id") suspend fun getProduct(id: Long): Product?
    @Query("SELECT * FROM product ORDER BY product_id DESC") suspend fun getAllProduct(): List<Product>


    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addTransaction(transaction: Transaction): Long?
    @Delete suspend fun deleteTransaction(transaction: Transaction)
    @Update(onConflict = OnConflictStrategy.REPLACE) suspend fun updateTransaction(transaction: Transaction)
    @Query("SELECT * FROM `transaction` LIMIT :limit_count") suspend fun getAllTransaction(limit_count: Int): List<Transaction>
    @Query("SELECT * FROM `transaction` ORDER BY transaction_create_time DESC, transaction_id DESC") suspend fun getAllTransaction(): List<Transaction>
    @Query("SELECT * FROM `transaction` WHERE transaction_id=:id") suspend fun getTransaction(id: Long): Transaction?
    @Query("SELECT COUNT(*) FROM `transaction`") suspend fun getTransactionCount(): Int


    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addTransactionItem(transactionItem: TransactionItem): Long?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addTransactionItems(transactionItems: List<TransactionItem>)
    @Delete suspend fun deleteTransactionItem(transactionItem: TransactionItem)
    @Delete suspend fun deleteTransactionItems(transactionItems: List<TransactionItem>)
    @Query("DELETE FROM transaction_item WHERE transaction_id = :transaction_id") suspend fun deleteTransactionItemsByTransactionId(transaction_id: Long?)
    @Update(onConflict = OnConflictStrategy.REPLACE) suspend fun updateTransactionItem(transactionItem: TransactionItem)
    @Update(onConflict = OnConflictStrategy.REPLACE) suspend fun updateTransactionItems(transactionItems: List<TransactionItem>)
    @Query("SELECT * FROM transaction_item WHERE item_id = :item_id") suspend fun getTransactionItem(item_id: Long): TransactionItem?
    @Query("SELECT * FROM transaction_item WHERE transaction_id = :transaction_id ORDER BY item_id ASC") suspend fun getTransactionItems(transaction_id: Long): List<TransactionItem>
    @Query("SELECT * FROM transaction_item") suspend fun getAllTransactionItems(): List<TransactionItem>


    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun addContact(contact: Contact): Long?
    @Update(onConflict = OnConflictStrategy.REPLACE) suspend fun updateContact(contact: Contact)
    @Delete suspend fun deleteContact(contact: Contact)
    @Delete suspend fun deleteContacts(contacts: List<Contact>)
    @Query("SELECT * FROM contacts WHERE contact_id = :id") suspend fun getContact(id: Long): Contact?
    @Query("SELECT * FROM contacts ORDER BY contact_id DESC") suspend fun getContacts(): List<Contact>


    @Query(
        """
        SELECT
            COALESCE(SUM(product_price * product_count), 0) AS total_inventory_value,
            COALESCE(SUM(product_count), 0) AS total_products_count,
            COUNT(*) AS product_types_count,
            COALESCE(SUM(CASE WHEN product_count < 5 THEN 1 ELSE 0 END), 0) AS low_stock_count
        FROM product
        """
    )
    suspend fun getInventorySummary(): InventorySummary

    @Query(
        """
        SELECT product_name
        FROM product
        ORDER BY (product_price * product_count) DESC
        LIMIT 1
        """
    )
    suspend fun getHighestStockValueProduct(): String?

    @Query(
        """
        SELECT
            COALESCE(SUM(CASE WHEN t.transaction_create_time >= :todayStart
                THEN ti.product_price * ti.change_amount ELSE 0 END), 0) AS sales_today,
            COALESCE(SUM(CASE WHEN t.transaction_create_time >= :oneMonthStart
                THEN ti.product_price * ti.change_amount ELSE 0 END), 0) AS sales_1_month,
            COALESCE(SUM(CASE WHEN t.transaction_create_time >= :threeMonthsStart
                THEN ti.product_price * ti.change_amount ELSE 0 END), 0) AS sales_3_months,
            COALESCE(SUM(CASE WHEN t.transaction_create_time >= :sixMonthsStart
                THEN ti.product_price * ti.change_amount ELSE 0 END), 0) AS sales_6_months,
            COALESCE(SUM(CASE WHEN t.transaction_create_time >= :oneYearStart
                THEN ti.product_price * ti.change_amount ELSE 0 END), 0) AS sales_1_year,
            COALESCE(SUM(ti.product_price * ti.change_amount), 0) AS total_sales,
            COALESCE(SUM((ti.product_price - ti.purchase_price) * ti.change_amount), 0) AS total_profit
        FROM transaction_item ti
        INNER JOIN `transaction` t ON t.transaction_id = ti.transaction_id
        WHERE t.transaction_type = :type
        """
    )
    suspend fun getSalesSummary(
        type: Byte,
        todayStart: Long,
        oneMonthStart: Long,
        threeMonthsStart: Long,
        sixMonthsStart: Long,
        oneYearStart: Long
    ): SalesSummary

    @Query(
        """
        SELECT
            p.product_name AS product_name,
            COALESCE(SUM(CASE WHEN t.transaction_type = :type
                THEN ti.change_amount ELSE 0 END), 0) AS total_sold
        FROM product p
        LEFT JOIN transaction_item ti ON ti.product_id = p.product_id
        LEFT JOIN `transaction` t ON t.transaction_id = ti.transaction_id
        GROUP BY p.product_name
        """
    )
    suspend fun getProductSales(type: Byte): List<ProductSales>

}