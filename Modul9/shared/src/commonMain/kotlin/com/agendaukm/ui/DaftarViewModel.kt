package com.agendaukm.ui // Deklarasi package untuk kelas DaftarViewModel

import androidx.lifecycle.ViewModel // Mengimpor ViewModel dari androidx.lifecycle
import androidx.lifecycle.viewModelScope // Mengimpor CoroutineScope yang terikat pada siklus hidup ViewModel
import com.agendaukm.data.SumberKegiatanOffline // Mengimpor sumber data offline-first SumberKegiatanOffline
import com.agendaukm.model.Kegiatan // Mengimpor data class domain Kegiatan
import kotlinx.coroutines.CancellationException // Mengimpor CancellationException untuk menangani pembatalan coroutine
import kotlinx.coroutines.flow.MutableStateFlow // Mengimpor MutableStateFlow untuk state internal yang dapat diubah
import kotlinx.coroutines.flow.SharingStarted // Mengimpor strategi dimulainya emisi SharingStarted
import kotlinx.coroutines.flow.StateFlow // Mengimpor StateFlow read-only untuk diamati UI
import kotlinx.coroutines.flow.asStateFlow // Mengimpor fungsi asStateFlow
import kotlinx.coroutines.flow.stateIn // Mengimpor fungsi stateIn untuk mengonversi Flow biasa menjadi StateFlow
import kotlinx.coroutines.launch // Mengimpor fungsi peluncuran coroutine launch

// ViewModel pengelola daftar kegiatan yang membaca data secara offline-first dari database lokal
class DaftarViewModel(
    private val sumber: SumberKegiatanOffline // Injeksikan SumberKegiatanOffline sebagai sumber utama data
) : ViewModel() {

    // StateFlow daftar kegiatan yang selalu memantau database lokal real-time
    val kegiatan: StateFlow<List<Kegiatan>> = sumber.pantauSemua()
        .stateIn(
            scope = viewModelScope, // Scope coroutine mengikuti siklus hidup ViewModel
            started = SharingStarted.WhileSubscribed(5000), // Berhenti memantau 5 detik setelah tidak ada pelanggan UI
            initialValue = emptyList() // Nilai awal berupa list kosong saat pertama kali dimuat
        )

    // StateFlow internal mutable untuk menyimpan pesan status (misalnya pesan offline)
    private val _pesan = MutableStateFlow<String?>(null)

    // StateFlow publik read-only yang diamati oleh UI LayarDaftar
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    // Inisialisasi ViewModel: otomatis mencoba menyegarkan data dari server saat dibuat
    init {
        segarkan()
    }

    // Fungsi untuk menyegarkan data dari server ke database lokal
    fun segarkan() {
        // Meluncurkan coroutine di viewModelScope
        viewModelScope.launch {
            _pesan.value = try {
                // Mencoba memanggil fungsi segarkan() pada sumber offline
                sumber.segarkan()
                // Jika berhasil, pesan bernilai null (tidak ada error/banner)
                null
            } catch (e: CancellationException) {
                // Jangan menangkap CancellationException agar pembatalan coroutine berjalan normal
                throw e
            } catch (e: Exception) {
                // Jika gagal (misalnya karena mode pesawat/offline), pesan disetel ke peringatan offline
                "Offline. Menampilkan data terakhir."
            }
        }
    }
}
