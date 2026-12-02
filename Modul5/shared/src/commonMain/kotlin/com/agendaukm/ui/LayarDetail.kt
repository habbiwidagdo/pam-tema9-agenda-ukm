package com.agendaukm.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import com.agendaukm.model.label
import com.agendaukm.model.Kegiatan

@Composable
fun LayarDetail(state: DetailUiState, kembali: () -> Unit) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = kembali) { Text("Kembali") }
        when (state) {
            DetailUiState.Memuat -> CircularProgressIndicator()
            DetailUiState.TidakDitemukan -> Text("Laporan tidak ditemukan")
            is DetailUiState.Ada -> {
                Text(state.laporan.namaKegiatan, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(state.laporan.ruangan, color = Color.Gray)
                LabelStatus(state.laporan.status)
                Text(state.laporan.status.label())
            }
        }
    }
}
