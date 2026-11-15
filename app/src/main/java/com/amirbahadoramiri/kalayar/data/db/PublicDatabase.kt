package com.amirbahadoramiri.kalayar.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.amirbahadoramiri.kalayar.domain.models.Contact
import com.amirbahadoramiri.kalayar.domain.models.Product
import com.amirbahadoramiri.kalayar.domain.models.Store
import com.amirbahadoramiri.kalayar.domain.models.Transaction
import com.amirbahadoramiri.kalayar.domain.models.TransactionItem

@Database(
    version = 6,
    exportSchema = false,
    entities = [Store::class, Product::class, Contact::class,
        Transaction::class, TransactionItem::class]
)
abstract class PublicDatabase : RoomDatabase() {

    companion object {

        @Volatile
        private var publicDatabase: PublicDatabase? = null

        fun getPublicDatabase(context: Context): PublicDatabase {
            return publicDatabase ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PublicDatabase::class.java,
                    "public.db"
                )
                    // WAL lets reads (list/report screens) run while a write is in
                    // progress, which removes most of the "DB feels slow" jank.
                    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                    .addMigrations(migration_1_2, migration_2_3, migration_3_4, migration_4_5, migration_5_6)
                    .build()
                publicDatabase = instance
                instance
            }
        }

        private val migration_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transaction_item RENAME COLUMN last_value TO previous_value")
                db.execSQL("ALTER TABLE transaction_item RENAME COLUMN change_value TO change_amount")
                db.execSQL("ALTER TABLE transaction_item RENAME COLUMN new_value TO final_value")
            }
        }

        private val migration_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `contacts` (
                `contact_name` TEXT NOT NULL,
                `contact_number` TEXT NOT NULL,
                `contact_id` INTEGER PRIMARY KEY AUTOINCREMENT
            )
        """.trimIndent()
                )
            }
        }

        private val migration_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE product ADD COLUMN product_purchase_price INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE transaction_item ADD COLUMN purchase_price INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * Adds indexes used by the list and report queries. Without them every
         * "items of this transaction" lookup and every sales report was a full
         * table scan.
         */
        private val migration_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_product_name` ON `product` (`product_name`)")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_transaction_transaction_type_transaction_create_time` " +
                        "ON `transaction` (`transaction_type`, `transaction_create_time`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_transaction_item_transaction_id` " +
                        "ON `transaction_item` (`transaction_id`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_transaction_item_product_id` " +
                        "ON `transaction_item` (`product_id`)"
                )
            }
        }

        /**
         * Serves the "newest first" transaction list without a filesort, which is
         * the most frequently opened list in the app.
         */
        private val migration_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_transaction_transaction_create_time` " +
                        "ON `transaction` (`transaction_create_time`)"
                )
            }
        }

        fun closeDatabase() {
            publicDatabase?.close()
            publicDatabase = null
        }
    }

    abstract fun getPublicDAO(): PublicDAO

}
