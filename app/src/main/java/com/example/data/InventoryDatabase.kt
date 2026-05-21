package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [ToolEntity::class, SpecialistEntity::class, TransactionEntity::class], version = 1, exportSchema = false)
abstract class InventoryDatabase : RoomDatabase() {
    abstract fun dao(): InventoryDao

    companion object {
        @Volatile
        private var INSTANCE: InventoryDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): InventoryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    InventoryDatabase::class.java,
                    "inventory_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.dao())
                    }
                }
            }

            suspend fun populateDatabase(dao: InventoryDao) {
                // Seed Specialists (الموظفين)
                dao.insertSpecialist(SpecialistEntity(name = "أحمد محمد (Ahmed)"))
                dao.insertSpecialist(SpecialistEntity(name = "عماد حسن (Emad)"))
                dao.insertSpecialist(SpecialistEntity(name = "خالد محمود (Khaled)"))
                dao.insertSpecialist(SpecialistEntity(name = "سارة علي (Sara)"))

                // Seed Tools (الأدوات)
                dao.insertTool(ToolEntity(qrId = "TL-1", name = "Laptop Lenovo", category = "أجهزة ذكية (IT)", status = "Available"))
                dao.insertTool(ToolEntity(qrId = "TL-2", name = "Barcode Scanner", category = "ملحقات (IT)", status = "Available"))
                dao.insertTool(ToolEntity(qrId = "TL-3", name = "Cordless Drill Bosch", category = "معدات وفني (Tools)", status = "Available"))
                dao.insertTool(ToolEntity(qrId = "TL-4", name = "Soldering Iron Set", category = "معدات وفني (Tools)", status = "Available"))
                dao.insertTool(ToolEntity(qrId = "TL-5", name = "Projector Epson UX", category = "أجهزة ذكية (IT)", status = "Available"))
                
                // Seed some initial demo transactions for a fully completed, ready-to-use look on launch
                val now = System.currentTimeMillis()
                dao.insertTransaction(TransactionEntity(
                    date = now - 7200000,
                    qrId = "TL-1",
                    toolName = "Laptop Lenovo",
                    specialist = "أحمد محمد (Ahmed)",
                    action = "CHECKOUT"
                ))
                dao.insertTransaction(TransactionEntity(
                    date = now - 3600000,
                    qrId = "TL-1",
                    toolName = "Laptop Lenovo",
                    specialist = "أحمد محمد (Ahmed)",
                    action = "CHECKIN"
                ))
            }
        }
    }
}
