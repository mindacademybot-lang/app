package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    // Tools
    @Query("SELECT * FROM tools ORDER BY lastUpdate DESC")
    fun getAllTools(): Flow<List<ToolEntity>>

    @Query("SELECT * FROM tools WHERE qrId = :qrId LIMIT 1")
    suspend fun getToolByQrId(qrId: String): ToolEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTool(tool: ToolEntity)

    @Update
    suspend fun updateTool(tool: ToolEntity)

    @Query("DELETE FROM tools WHERE qrId = :qrId")
    suspend fun deleteToolByQrId(qrId: String)

    // Specialists
    @Query("SELECT * FROM specialists ORDER BY name ASC")
    fun getAllSpecialists(): Flow<List<SpecialistEntity>>

    @Query("SELECT * FROM specialists WHERE id = :id LIMIT 1")
    suspend fun getSpecialistById(id: Int): SpecialistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpecialist(specialist: SpecialistEntity)

    @Query("DELETE FROM specialists WHERE id = :id")
    suspend fun deleteSpecialist(id: Int)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun clearAllTransactions()
}
