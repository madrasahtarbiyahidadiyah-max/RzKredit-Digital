package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DebiturDao {
    @Query("SELECT * FROM data_peminjam ORDER BY id DESC")
    fun getAllDebitur(): Flow<List<Debitur>>

    @Query("SELECT * FROM data_peminjam")
    suspend fun getDebiturList(): List<Debitur>

    @Query("SELECT * FROM data_peminjam WHERE LOWER(TRIM(nama)) = LOWER(TRIM(:nama)) LIMIT 1")
    suspend fun findDebiturByName(nama: String): Debitur?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebitur(debitur: Debitur): Long

    @Update
    suspend fun updateDebitur(debitur: Debitur)

    @Query("DELETE FROM data_peminjam WHERE id = :id")
    suspend fun deleteDebiturById(id: Int)

    @Query("DELETE FROM data_peminjam")
    suspend fun clearAllDebitur()

    @Query("DELETE FROM data_peminjam WHERE LOWER(TRIM(nama)) = LOWER(TRIM(:nama))")
    suspend fun deleteDebiturByName(nama: String): Int
}

@Dao
interface HistorySetoranDao {
    @Query("SELECT * FROM history_setoran ORDER BY tanggal DESC")
    fun getAllHistory(): Flow<List<HistorySetoran>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetoran(setoran: HistorySetoran): Long

    @Query("DELETE FROM history_setoran")
    suspend fun clearAllHistory()
}
