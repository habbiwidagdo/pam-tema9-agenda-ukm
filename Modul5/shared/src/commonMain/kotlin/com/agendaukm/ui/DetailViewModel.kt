package com.agendaukm.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agendaukm.data.Sumber
import com.agendaukm.model.Kegiatan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DetailUiState {
    data object Memuat : DetailUiState()
    data class Ada(val laporan: Kegiatan) : DetailUiState()
    data object TidakDitemukan : DetailUiState()
}

class DetailViewModel(private val sumber: Sumber<Kegiatan>, id: Int) : ViewModel() {
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Memuat)
    val uiState = _uiState.asStateFlow()

    init {
        muat(id)
    }

    fun muat(id: Int) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Memuat
            _uiState.value = try {
                val laporan = sumber.ambil(id)
                DetailUiState.Ada(laporan)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DetailUiState.TidakDitemukan
            }
        }
    }
}
