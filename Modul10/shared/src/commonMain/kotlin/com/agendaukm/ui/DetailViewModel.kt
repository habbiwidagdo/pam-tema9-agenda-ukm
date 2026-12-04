package com.agendaukm.ui // Deklarasi package untuk kelas DetailViewModel

import androidx.lifecycle.ViewModel // Mengimpor ViewModel dari androidx.lifecycle
import androidx.lifecycle.viewModelScope // Mengimpor viewModelScope untuk Coroutines
import com.agendaukm.data.PenyimpananAgendaUKM // Mengimpor PenyimpananAgendaUKM sebagai fallback
import com.agendaukm.data.SumberKegiatanOffline // Mengimpor repository offline-first SumberKegiatanOffline
import com.agendaukm.model.Kegiatan // Mengimpor data class domain Kegiatan
import kotlinx.coroutines.flow.SharingStarted // Mengimpor SharingStarted untuk StateFlow
import kotlinx.coroutines.flow.StateFlow // Mengimpor StateFlow
import kotlinx.coroutines.flow.map // Mengimpor operator map untuk mentransformasi isi Flow
import kotlinx.coroutines.flow.stateIn // Mengimpor fungsi stateIn untuk mengonversi Flow ke StateFlow

// Sealed class DetailUiState untuk merepresentasikan state UI pada layar detail kegiatan
sealed class DetailUiState {
    data object Memuat : DetailUiState() // State saat data detail sedang dimuat
    data class Ada(val laporan: Kegiatan) : DetailUiState() // State saat data kegiatan ditemukan
    data object TidakDitemukan : DetailUiState() // State saat data kegiatan dengan ID tersebut tidak ditemukan
}

// ViewModel untuk mengelola state UI pada layar detail kegiatan dari database lokal
class DetailViewModel(
    id: Int, // ID kegiatan yang ingin ditampilkan detailnya
    sumberOffline: SumberKegiatanOffline? = null // Referensi opsional ke SumberKegiatanOffline
) : ViewModel() {

    // StateFlow uiState yang memantau data kegiatan dari database lokal secara real-time
    val uiState: StateFlow<DetailUiState> = if (sumberOffline != null) {
        // Mengamati database lokal via sumberOffline.pantauSemua()
        sumberOffline.pantauSemua()
            .map { semua -> // Memetakan list semua kegiatan menjadi state detail
                val laporan = semua.find { it.id == id } // Mencari kegiatan yang memiliki ID sesuai
                if (laporan == null) DetailUiState.TidakDitemukan // Jika tidak ditemukan, kembalikan state TidakDitemukan
                else DetailUiState.Ada(laporan) // Jika ditemukan, kembalikan state Ada
            }
            .stateIn(
                scope = viewModelScope, // Scope coroutine mengikuti siklus hidup ViewModel
                started = SharingStarted.WhileSubscribed(5000), // Berhenti memantau 5 detik setelah UI tidak aktif
                initialValue = DetailUiState.Memuat // Nilai awal berupa state Memuat
            )
    } else {
        // Fallback jika sumberOffline bernilai null (membaca dari PenyimpananAgendaUKM in-memory)
        PenyimpananAgendaUKM.daftar
            .map { semua ->
                val laporan = semua.find { it.id == id }
                if (laporan == null) DetailUiState.TidakDitemukan
                else DetailUiState.Ada(laporan)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)
    }
}
