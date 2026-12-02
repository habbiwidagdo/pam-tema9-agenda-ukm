package com.agendaukm.ui

import com.agendaukm.model.Kegiatan

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val laporan: List<Kegiatan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
