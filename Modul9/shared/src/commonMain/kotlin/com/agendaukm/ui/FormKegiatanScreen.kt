package com.agendaukm.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agendaukm.ui.KegiatanFormViewModel

@Composable
fun FormKegiatanScreen(
    selesai: () -> Unit,
    vm: KegiatanFormViewModel = viewModel { KegiatanFormViewModel() }
) {
    val state by vm.uiState.collectAsState()
    LaunchedEffect(state.pesan) {
        if (state.pesan != null) selesai()
    }
// isi form sama seperti Modul 4
}