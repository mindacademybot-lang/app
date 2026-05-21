package com.example.data

import kotlinx.coroutines.flow.Flow

class InventoryRepository(private val dao: InventoryDao) {
    val allTools: Flow<List<ToolEntity>> = dao.getAllTools()
    val allSpecialists: Flow<List<SpecialistEntity>> = dao.getAllSpecialists()
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()

    suspend fun getToolByQrId(qrId: String): ToolEntity? = dao.getToolByQrId(qrId)

    suspend fun insertTool(tool: ToolEntity) = dao.insertTool(tool)

    suspend fun deleteToolByQrId(qrId: String) = dao.deleteToolByQrId(qrId)

    suspend fun insertSpecialist(specialist: SpecialistEntity) = dao.insertSpecialist(specialist)

    suspend fun getSpecialistById(id: Int): SpecialistEntity? = dao.getSpecialistById(id)

    suspend fun deleteSpecialist(id: Int) = dao.deleteSpecialist(id)

    suspend fun insertTransaction(transaction: TransactionEntity) = dao.insertTransaction(transaction)

    suspend fun clearTransactions() = dao.clearAllTransactions()

    suspend fun checkoutTool(qrId: String, specialistName: String): Boolean {
        val tool = dao.getToolByQrId(qrId) ?: return false
        val updatedTool = tool.copy(
            status = "Checked Out",
            currentSpecialist = specialistName,
            lastUpdate = System.currentTimeMillis()
        )
        dao.updateTool(updatedTool)
        dao.insertTransaction(
            TransactionEntity(
                qrId = qrId,
                toolName = tool.name,
                specialist = specialistName,
                action = "CHECKOUT"
            )
        )
        return true
    }

    suspend fun checkinTool(qrId: String): Boolean {
        val tool = dao.getToolByQrId(qrId) ?: return false
        val specialistName = tool.currentSpecialist
        val updatedTool = tool.copy(
            status = "Available",
            currentSpecialist = "",
            lastUpdate = System.currentTimeMillis()
        )
        dao.updateTool(updatedTool)
        dao.insertTransaction(
            TransactionEntity(
                qrId = qrId,
                toolName = tool.name,
                specialist = specialistName.ifEmpty { "Unknown" },
                action = "CHECKIN"
            )
        )
        return true
    }
}
