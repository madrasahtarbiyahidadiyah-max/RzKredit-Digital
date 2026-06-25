package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Debitur
import com.example.data.HistorySetoran
import com.example.data.KreditRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KreditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KreditRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = KreditRepository(db.debiturDao(), db.historySetoranDao())
    }

    // Auth state
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // UI theme state
    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Active Debitur list and historical records
    val listDebitur: StateFlow<List<Debitur>> = repository.allDebitur
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val listHistory: StateFlow<List<HistorySetoran>> = repository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Form states
    private val _newBorrowerName = MutableStateFlow("")
    val newBorrowerName = _newBorrowerName.asStateFlow()

    private val _newBorrowerNominal = MutableStateFlow(1000000.0)
    val newBorrowerNominal = _newBorrowerNominal.asStateFlow()

    private val _newBorrowerTenor = MutableStateFlow(12)
    val newBorrowerTenor = _newBorrowerTenor.asStateFlow()

    private val _selectedDebiturForPayment = MutableStateFlow<Debitur?>(null)
    val selectedDebiturForPayment = _selectedDebiturForPayment.asStateFlow()

    private val _paymentAmount = MutableStateFlow("")
    val paymentAmount = _paymentAmount.asStateFlow()

    // Dialog & Notification States
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    private val _deletingDebitur = MutableStateFlow<Debitur?>(null)
    val deletingDebitur = _deletingDebitur.asStateFlow()

    private val _deleteSandi = MutableStateFlow("")
    val deleteSandi = _deleteSandi.asStateFlow()

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError = _deleteError.asStateFlow()

    private val _receiptBitmap = MutableStateFlow<Bitmap?>(null)
    val receiptBitmap = _receiptBitmap.asStateFlow()

    private val _receiptDebiturName = MutableStateFlow<String?>(null)
    val receiptDebiturName = _receiptDebiturName.asStateFlow()

    // Live Metrics derived from active debitur flow
    val totalNasabah: StateFlow<Int> = listDebitur
        .combine(MutableStateFlow(0)) { list, _ -> list.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalUangDihutang: StateFlow<Double> = listDebitur
        .combine(MutableStateFlow(0.0)) { list, _ -> list.sumOf { it.plafonPinjaman } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalUangMasuk: StateFlow<Double> = listDebitur
        .combine(MutableStateFlow(0.0)) { list, _ -> list.sumOf { it.terbayar } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPiutang: StateFlow<Double> = listDebitur
        .combine(MutableStateFlow(0.0)) { list, _ -> list.sumOf { it.sisaTagihan } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)


    // Auth functions
    fun login(usernameInput: String, passwordInput: String) {
        val u = usernameInput.trim().lowercase()
        val p = passwordInput.trim()
        if (u == "rzkarim" && (p == "rzkarim123" || p == "admin" || p == "123")) {
            _isLoggedIn.value = true
            _loginError.value = null
            showToast("🚪 Selamat datang, RzKarim!")
        } else {
            _loginError.value = "❌ Username atau Sandi Salah!"
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _loginError.value = null
        showToast("🚪 Berhasil keluar dari sistem.")
    }

    // Theme function
    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    // Form inputs mutations
    fun updateNewBorrowerName(name: String) {
        _newBorrowerName.value = name
    }

    fun updateNewBorrowerNominal(nominal: Double) {
        _newBorrowerNominal.value = nominal
    }

    fun updateNewBorrowerTenor(tenor: Int) {
        _newBorrowerTenor.value = tenor
    }

    fun updateSelectedDebiturForPayment(debitur: Debitur?) {
        _selectedDebiturForPayment.value = debitur
        if (debitur != null) {
            _paymentAmount.value = debitur.angsuranPerBulan.toInt().toString()
        } else {
            _paymentAmount.value = ""
        }
    }

    fun updatePaymentAmount(amount: String) {
        _paymentAmount.value = amount
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // Operations
    fun simpanPeminjam() {
        val name = _newBorrowerName.value.trim()
        if (name.isEmpty()) {
            showToast("⚠️ Nama debitur wajib diisi!")
            return
        }
        viewModelScope.launch {
            val res = repository.simpanPeminjam(name, _newBorrowerNominal.value, _newBorrowerTenor.value)
            showToast(res)
            if (res.startsWith("✔")) {
                _newBorrowerName.value = ""
            }
        }
    }

    fun simpanSetoran() {
        val debitur = _selectedDebiturForPayment.value
        if (debitur == null) {
            showToast("⚠️ Silakan pilih nasabah terlebih dahulu!")
            return
        }
        val amountStr = _paymentAmount.value.trim()
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            showToast("⚠️ Masukkan nominal setoran yang valid!")
            return
        }
        viewModelScope.launch {
            val res = repository.simpanSetoran(debitur.nama, amount)
            showToast(res)
            if (res.startsWith("💰")) {
                _selectedDebiturForPayment.value = null
                _paymentAmount.value = ""
            }
        }
    }

    fun confirmDelete(debitur: Debitur) {
        _deletingDebitur.value = debitur
        _deleteSandi.value = ""
        _deleteError.value = null
    }

    fun updateDeleteSandi(sandi: String) {
        _deleteSandi.value = sandi
    }

    fun cancelDelete() {
        _deletingDebitur.value = null
        _deleteSandi.value = ""
        _deleteError.value = null
    }

    fun executeDelete() {
        val debitur = _deletingDebitur.value ?: return
        val sandi = _deleteSandi.value.trim()
        if (sandi == "rzkarim123") {
            viewModelScope.launch {
                val res = repository.hapusPeminjam(debitur.nama)
                showToast("🗑️ $res")
                cancelDelete()
            }
        } else {
            _deleteError.value = "❌ Sandi salah! Hak akses ditolak."
        }
    }

    fun generateReceipt(debitur: Debitur) {
        viewModelScope.launch {
            val bitmap = ReceiptGenerator.generateReceipt(
                nama = debitur.nama,
                pokok = debitur.plafonPinjaman,
                tenor = debitur.tenorKontrak,
                sisaTenor = debitur.sisaTenor,
                sisaTagihan = debitur.sisaTagihan,
                angsuran = debitur.angsuranPerBulan
            )
            _receiptBitmap.value = bitmap
            _receiptDebiturName.value = debitur.nama
            showToast("🖨️ Memuat Preview Struk...")
        }
    }

    // Google Sheets Synchronization States
    private val _syncing = MutableStateFlow(false)
    val syncing = _syncing.asStateFlow()

    private val _googleSheetUrl = MutableStateFlow("https://docs.google.com/spreadsheets/d/1fEwG17Ii7GLqDIvY2X5D8TQ5p5wq8-0qHJrWX6vnVVU/edit?usp=sharing")
    val googleSheetUrl = _googleSheetUrl.asStateFlow()

    private val _lastSyncTime = MutableStateFlow<String?>(null)
    val lastSyncTime = _lastSyncTime.asStateFlow()

    fun updateGoogleSheetUrl(url: String) {
        _googleSheetUrl.value = url
    }

    private fun extractSpreadsheetId(url: String): String? {
        val pattern = "/d/([a-zA-Z0-9-_]+)".toRegex()
        val match = pattern.find(url)
        return match?.groupValues?.get(1)
    }

    fun syncWithGoogleSheet() {
        if (_syncing.value) return
        _syncing.value = true
        showToast("🔄 Menghubungkan ke Google Sheets...")

        viewModelScope.launch {
            try {
                val currentUrl = _googleSheetUrl.value
                val sheetId = extractSpreadsheetId(currentUrl)
                if (sheetId == null) {
                    showToast("❌ URL Google Sheet tidak valid!")
                    _syncing.value = false
                    return@launch
                }

                val dataPeminjamUrl = "https://docs.google.com/spreadsheets/d/$sheetId/gviz/tq?tqx=out:csv&sheet=DataPeminjam"
                val historySetoranUrl = "https://docs.google.com/spreadsheets/d/$sheetId/gviz/tq?tqx=out:csv&sheet=HistorySetoran"

                val listDebiturParsed = mutableListOf<Debitur>()
                val listHistoryParsed = mutableListOf<HistorySetoran>()

                // Fetch DataPeminjam
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val conn = java.net.URL(dataPeminjamUrl).openConnection() as java.net.HttpURLConnection
                    conn.connectTimeout = 15000
                    conn.readTimeout = 15000
                    conn.requestMethod = "GET"
                    if (conn.responseCode == 200) {
                        val reader = java.io.BufferedReader(java.io.InputStreamReader(conn.inputStream))
                        var line: String? = reader.readLine()
                        var isHeader = true
                        while (line != null) {
                            if (isHeader) {
                                isHeader = false
                                line = reader.readLine()
                                continue
                            }
                            val cols = parseCsvLine(line)
                            if (cols.size >= 3) {
                                val nama = cols[0].removeSurrounding("\"").trim()
                                if (nama.isNotEmpty()) {
                                    val plafon = cols[1].removeSurrounding("\"").replace(",", "").toDoubleOrNull() ?: 0.0
                                    val tenor = cols[2].removeSurrounding("\"").toIntOrNull() ?: 0
                                    val angsuran = if (cols.size > 3) cols[3].removeSurrounding("\"").replace(",", "").toDoubleOrNull() ?: com.example.data.hitungAngsuran(plafon) else com.example.data.hitungAngsuran(plafon)
                                    val totalTagihan = if (cols.size > 4) cols[4].removeSurrounding("\"").replace(",", "").toDoubleOrNull() ?: (angsuran * tenor) else (angsuran * tenor)
                                    val terbayar = if (cols.size > 5) cols[5].removeSurrounding("\"").replace(",", "").toDoubleOrNull() ?: 0.0 else 0.0
                                    val sisaTagihan = if (cols.size > 6) cols[6].removeSurrounding("\"").replace(",", "").toDoubleOrNull() ?: (totalTagihan - terbayar) else (totalTagihan - terbayar)
                                    val sisaTenor = if (cols.size > 7) cols[7].removeSurrounding("\"").toIntOrNull() ?: tenor else tenor

                                    listDebiturParsed.add(
                                        Debitur(
                                            nama = nama,
                                            plafonPinjaman = plafon,
                                            tenorKontrak = tenor,
                                            angsuranPerBulan = angsuran,
                                            totalTagihanAwal = totalTagihan,
                                            terbayar = terbayar,
                                            sisaTagihan = sisaTagihan,
                                            sisaTenor = sisaTenor
                                        )
                                    )
                                }
                            }
                            line = reader.readLine()
                        }
                        reader.close()
                    } else {
                        throw Exception("Gagal mengunduh sheet DataPeminjam (HTTP ${conn.responseCode})")
                    }
                }

                // Fetch HistorySetoran
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val conn = java.net.URL(historySetoranUrl).openConnection() as java.net.HttpURLConnection
                    conn.connectTimeout = 15000
                    conn.readTimeout = 15000
                    conn.requestMethod = "GET"
                    if (conn.responseCode == 200) {
                        val reader = java.io.BufferedReader(java.io.InputStreamReader(conn.inputStream))
                        var line: String? = reader.readLine()
                        var isHeader = true
                        while (line != null) {
                            if (isHeader) {
                                isHeader = false
                                line = reader.readLine()
                                continue
                            }
                            val cols = parseCsvLine(line)
                            if (cols.size >= 3) {
                                val rawDate = cols[0].removeSurrounding("\"").trim()
                                val nama = cols[1].removeSurrounding("\"").trim()
                                val jumlah = cols[2].removeSurrounding("\"").replace(",", "").toDoubleOrNull() ?: 0.0
                                if (nama.isNotEmpty()) {
                                    val timestamp = parseDateString(rawDate)
                                    listHistoryParsed.add(
                                        HistorySetoran(
                                            tanggal = timestamp,
                                            namaDebitur = nama,
                                            jumlahSetoran = jumlah
                                        )
                                    )
                                }
                            }
                            line = reader.readLine()
                        }
                        reader.close()
                    } else {
                        throw Exception("Gagal mengunduh sheet HistorySetoran (HTTP ${conn.responseCode})")
                    }
                }

                // Database Synchronization
                repository.clearAllData()
                for (debitur in listDebiturParsed) {
                    repository.insertDebitur(debitur)
                }
                for (history in listHistoryParsed) {
                    repository.insertHistory(history)
                }

                _lastSyncTime.value = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                showToast("✔ Sinkronisasi ${listDebiturParsed.size} Debitur Berhasil!")
            } catch (e: Exception) {
                e.printStackTrace()
                showToast("❌ Gagal Sinkronisasi: ${e.localizedMessage ?: "Terjadi kesalahan"}")
            } finally {
                _syncing.value = false
            }
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var inQuotes = false
        val current = StringBuilder()
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '\"') {
                inQuotes = !inQuotes
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString())
                current.setLength(0)
            } else {
                current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    private fun parseDateString(dateStr: String): Long {
        val formats = listOf(
            "M/d/yyyy H:mm:ss",
            "M/d/yyyy HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "dd/MM/yyyy HH:mm:ss",
            "d/M/yyyy H:mm:ss"
        )
        for (fmtStr in formats) {
            try {
                val sdf = java.text.SimpleDateFormat(fmtStr, java.util.Locale.US)
                val d = sdf.parse(dateStr)
                if (d != null) return d.time
            } catch (e: Exception) {}
        }
        return System.currentTimeMillis()
    }

    fun closeReceipt() {
        _receiptBitmap.value = null
        _receiptDebiturName.value = null
    }
}
