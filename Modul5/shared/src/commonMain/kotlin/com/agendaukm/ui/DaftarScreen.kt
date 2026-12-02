package com.agendaukm.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DaftarScreen(
    vm: DaftarViewModel,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {
    val state by vm.uiState.collectAsState()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val s = state) {
            DaftarUiState.Memuat -> CircularProgressIndicator()
            is DaftarUiState.Berhasil -> LayarDaftar(s.laporan, bukaDetail, bukaForm)
            is DaftarUiState.Gagal -> PesanGagal(s.pesan, vm::muat)
        }
    }
}

@Composable
fun PesanGagal(pesan: String, onCobaLagi: () -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = pesan)
        Button(onClick = onCobaLagi, modifier = Modifier.padding(top = 8.dp)) {
            Text("Coba lagi")
        }
    }
}
