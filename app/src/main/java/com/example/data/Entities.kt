package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "data_peminjam")
data class Debitur(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val plafonPinjaman: Double,
    val tenorKontrak: Int,
    val angsuranPerBulan: Double,
    val totalTagihanAwal: Double,
    val terbayar: Double,
    val sisaTagihan: Double,
    val sisaTenor: Int
)

@Entity(tableName = "history_setoran")
data class HistorySetoran(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tanggal: Long = System.currentTimeMillis(),
    val namaDebitur: String,
    val jumlahSetoran: Double
)

fun hitungAngsuran(nominal: Double): Double {
    return when (nominal.toInt()) {
        1000000 -> 110000.0
        1500000 -> 170000.0
        2000000 -> 220000.0
        2500000 -> 270000.0
        3000000 -> 320000.0
        3500000 -> 370000.0
        4000000 -> 420000.0
        4500000 -> 470000.0
        5000000 -> 530000.0
        else -> 0.0
    }
}
