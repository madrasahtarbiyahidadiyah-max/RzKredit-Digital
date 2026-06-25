package com.example.data

import kotlinx.coroutines.flow.Flow

class KreditRepository(
    private val debiturDao: DebiturDao,
    private val historySetoranDao: HistorySetoranDao
) {
    val allDebitur: Flow<List<Debitur>> = debiturDao.getAllDebitur()
    val allHistory: Flow<List<HistorySetoran>> = historySetoranDao.getAllHistory()

    suspend fun getDebiturList(): List<Debitur> = debiturDao.getDebiturList()

    suspend fun simpanPeminjam(nama: String, nominal: Double, tenor: Int): String {
        val angsuran = hitungAngsuran(nominal)
        val total = angsuran * tenor
        val existing = debiturDao.findDebiturByName(nama)
        if (existing != null) {
            return "Gagal: Debitur dengan nama '$nama' sudah terdaftar."
        }
        val debitur = Debitur(
            nama = nama,
            plafonPinjaman = nominal,
            tenorKontrak = tenor,
            angsuranPerBulan = angsuran,
            totalTagihanAwal = total,
            terbayar = 0.0,
            sisaTagihan = total,
            sisaTenor = tenor
        )
        debiturDao.insertDebitur(debitur)
        return "✔ Kontrak Sudah Disimpan"
    }

    suspend fun simpanSetoran(nama: String, jumlahSetoran: Double): String {
        val debitur = debiturDao.findDebiturByName(nama) ?: return "TIDAK_DITEMUKAN"
        
        val curSetor = debitur.terbayar
        val tagihanAwal = debitur.totalTagihanAwal
        val angsuranBln = debitur.angsuranPerBulan
        val sisaTenor = debitur.sisaTenor

        val newSetor = curSetor + jumlahSetoran
        val newSisa = tagihanAwal - newSetor
        
        var newSisaTenor = sisaTenor
        if (jumlahSetoran >= angsuranBln && sisaTenor > 0) {
            newSisaTenor = sisaTenor - 1
        }

        val updatedDebitur = debitur.copy(
            terbayar = newSetor,
            sisaTagihan = newSisa,
            sisaTenor = newSisaTenor
        )
        debiturDao.updateDebitur(updatedDebitur)

        val setoran = HistorySetoran(
            namaDebitur = nama,
            jumlahSetoran = jumlahSetoran
        )
        historySetoranDao.insertSetoran(setoran)

        return "💰 Terimakasih, Uang Sudah Masuk"
    }

    suspend fun hapusPeminjam(nama: String): String {
        val rowsDeleted = debiturDao.deleteDebiturByName(nama)
        return if (rowsDeleted > 0) {
            "Data debitur '$nama' berhasil dilenyapkan."
        } else {
            "Gagal: Nasabah tidak ditemukan."
        }
    }

    suspend fun clearAllData() {
        debiturDao.clearAllDebitur()
        historySetoranDao.clearAllHistory()
    }

    suspend fun insertDebitur(debitur: Debitur) {
        debiturDao.insertDebitur(debitur)
    }

    suspend fun insertHistory(history: HistorySetoran) {
        historySetoranDao.insertSetoran(history)
    }
}
