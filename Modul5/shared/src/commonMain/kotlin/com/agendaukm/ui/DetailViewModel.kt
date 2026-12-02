package com.agendaukm.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agendaukm.model.Kegiatan
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import com.agendaukm.data.PenyimpananAgendaUKM

sealed class DetailUiState {
    data object Memuat : DetailUiState()
    data class Ada(val laporan: Kegiatan) : DetailUiState()
    data object TidakDitemukan : DetailUiState()
}
class DetailViewModel(id: Int) : ViewModel() {
    val uiState: StateFlow<DetailUiState> = PenyimpananAgendaUKM.daftar
        .map { semua ->
            val laporan = semua.find { it.id == id }
            if (laporan == null) DetailUiState.TidakDitemukan
            else DetailUiState.Ada(laporan)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState.Memuat)
}