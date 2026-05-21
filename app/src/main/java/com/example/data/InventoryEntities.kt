package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tools")
data class ToolEntity(
    @PrimaryKey val qrId: String,
    val name: String,
    val category: String,
    val status: String, // "Available", "Checked Out"
    val currentSpecialist: String = "",
    val lastUpdate: Long = System.currentTimeMillis()
)

@Entity(tableName = "specialists")
data class SpecialistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val qrId: String,
    val toolName: String,
    val specialist: String,
    val action: String // "CHECKOUT", "CHECKIN"
)
