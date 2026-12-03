package com.agendaukm.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agendaukm.ai.AsistenPalsu

@Composable
fun AsistenScreen(
    asistenVm: AsistenViewModel = viewModel { AsistenViewModel(AsistenPalsu()) }
) {
    var drafCatatan by remember { mutableStateOf("") }
    val stateAsisten by asistenVm.ui.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Asisten AI Kegiatan UKM")

        OutlinedTextField(
            value = drafCatatan,
            onValueChange = { drafCatatan = it },
            label = { Text("Deskripsi / Rencana Kegiatan UKM") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { asistenVm.minta(drafCatatan) },
            enabled = drafCatatan.isNotBlank() && stateAsisten != AsistenUiState.Memuat,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (stateAsisten == AsistenUiState.Memuat) "Meminta saran..." else "Minta Saran AI")
        }

        when (val s = stateAsisten) {
            is AsistenUiState.Saran -> {
                KartuSaran(
                    saran = s.isi,
                    onPakai = {
                        asistenVm.abaikan()
                    },
                    onAbaikan = { asistenVm.abaikan() }
                )
            }
            is AsistenUiState.Gagal -> {
                Text(text = s.pesan, color = Color.Red)
            }
            else -> {
                Text("Masukkan deskripsi kegiatan di atas lalu ketuk 'Minta Saran AI' untuk mendapatkan draf kegiatan secara otomatis.")
            }
        }
    }
}
