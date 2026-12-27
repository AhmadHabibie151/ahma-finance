package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.SavingsGoalEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WishlistEntity
import com.example.ui.util.CurrencyUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        TransactionEntity::class,
        WishlistEntity::class,
        WalletEntity::class,
        SavingsGoalEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class AhmaDatabase : RoomDatabase() {
    abstract fun ahmaDao(): AhmaDao

    companion object {
        @Volatile
        private var instance: AhmaDatabase? = null

        val DEFAULT_WALLETS = listOf(
            WalletEntity(
                id = "w_tunai",
                name = "Tunai",
                iconKey = "cash",
                colorKey = "emerald",
                createdAt = 1L,
            ),
            WalletEntity(
                id = "w_bank",
                name = "Bank",
                iconKey = "bank",
                colorKey = "sky",
                createdAt = 2L,
            ),
            WalletEntity(
                id = "w_ewallet",
                name = "E-Wallet",
                iconKey = "ewallet",
                colorKey = "violet",
                createdAt = 3L,
            ),
        )

        val DEFAULT_SAVINGS_GOALS = listOf(
            SavingsGoalEntity(
                id = "sg_reksadana",
                name = "Reksa Dana Pasar Uang",
                target = 5_000_000L,
                balance = 750_000L,
                kind = SavingsGoalEntity.KIND_REKSADANA,
                createdAt = 1L,
            ),
        )

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `wallets` (" +
                        "`id` TEXT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`iconKey` TEXT NOT NULL, " +
                        "`colorKey` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO `wallets` (`id`, `name`, `iconKey`, `colorKey`, `createdAt`) VALUES " +
                        "('w_tunai', 'Tunai', 'cash', 'emerald', 1), " +
                        "('w_bank', 'Bank', 'bank', 'sky', 2), " +
                        "('w_ewallet', 'E-Wallet', 'ewallet', 'violet', 3)"
                )
                db.execSQL(
                    "ALTER TABLE `transactions` ADD COLUMN `walletId` TEXT NOT NULL DEFAULT 'w_tunai'"
                )
                db.execSQL(
                    "ALTER TABLE `wishlists` ADD COLUMN `priority` TEXT NOT NULL DEFAULT 'medium'"
                )
                db.execSQL(
                    "ALTER TABLE `wishlists` ADD COLUMN `deadlineDate` TEXT"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `savings_goals` (" +
                        "`id` TEXT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`target` INTEGER NOT NULL, " +
                        "`balance` INTEGER NOT NULL, " +
                        "`kind` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO `savings_goals` (`id`, `name`, `target`, `balance`, `kind`, `createdAt`) VALUES " +
                        "('sg_reksadana', 'Reksa Dana Pasar Uang', 5000000, 750000, 'reksadana', 1)"
                )
            }
        }

        fun getInstance(context: Context): AhmaDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(appContext: Context): AhmaDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                appContext,
                AhmaDatabase::class.java,
                "ahma_finance.db",
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch {
                            seedDefaults(getInstance(appContext).ahmaDao())
                        }
                    }
                })
                .build()
        }

        private suspend fun seedDefaults(dao: AhmaDao) {
            val today = CurrencyUtils.getTodayIso()
            val now = System.currentTimeMillis()
            dao.insertWallets(DEFAULT_WALLETS)
            dao.insertSavingsGoals(DEFAULT_SAVINGS_GOALS)
            dao.insertTransactions(
                listOf(
                    TransactionEntity(
                        id = "t1",
                        type = "in",
                        amount = 1_500_000L,
                        category = "Uang Saku",
                        note = "Uang saku bulanan",
                        date = today,
                        walletId = "w_bank",
                        createdAt = now - 3000L,
                    ),
                    TransactionEntity(
                        id = "t2",
                        type = "out",
                        amount = 25_000L,
                        category = "Makan",
                        note = "Makan siang",
                        date = today,
                        walletId = "w_tunai",
                        createdAt = now - 2000L,
                    ),
                    TransactionEntity(
                        id = "t3",
                        type = "out",
                        amount = 15_000L,
                        category = "Transport",
                        note = "Bensin motor",
                        date = today,
                        walletId = "w_ewallet",
                        createdAt = now - 1000L,
                    ),
                )
            )
            dao.insertWishlists(
                listOf(
                    WishlistEntity(
                        id = "w1",
                        name = "Dana Darurat",
                        target = 1_000_000L,
                        saved = 350_000L,
                        priority = WishlistEntity.PRIORITY_HIGH,
                        deadlineDate = null,
                        createdAt = now - 2000L,
                    ),
                    WishlistEntity(
                        id = "w2",
                        name = "Sepatu Kuliah Baru",
                        target = 450_000L,
                        saved = 150_000L,
                        priority = WishlistEntity.PRIORITY_MEDIUM,
                        deadlineDate = null,
                        createdAt = now - 1000L,
                    ),
                )
            )
        }
    }
}
