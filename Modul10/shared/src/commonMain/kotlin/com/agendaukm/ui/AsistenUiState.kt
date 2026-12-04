package com.agendaukm.ui

import com.agendaukm.ai.SaranAgenda

sealed interface AsistenUiState {
    data object Kosong : AsistenUiState
    data object Memuat : AsistenUiState
    data class Saran(val isi: SaranAgenda) : AsistenUiState
    data class Gagal(val pesan: String) : AsistenUiState
}
