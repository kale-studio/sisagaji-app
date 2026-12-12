package com.sisagaji.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    PEMASUKAN,
    PENGELUARAN
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Long,
    val type: TransactionType,
    val category: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

object DefaultCategories {
    val pemasukan = listOf("Gaji", "Bonus", "Usaha", "Investasi", "Lainnya")
    val pengeluaran = listOf("Makan & Minum", "Transportasi", "Tagihan", "Belanja", "Kesehatan", "Hiburan", "Lainnya")
}
