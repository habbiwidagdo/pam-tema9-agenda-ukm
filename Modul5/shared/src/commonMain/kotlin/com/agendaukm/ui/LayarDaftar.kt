package com.agendaukm.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import com.agendaukm.model.Kegiatan

@Composable
fun LayarDaftar(semua: List<Kegiatan>, bukaDetail: (Int) -> Unit, bukaForm: () -> Unit) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
                Icon(Icons.Default.Add, contentDescription = "Buat kegiatan")
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            DaftarKegiatan(semua, onPilih = { bukaDetail(it.id) })
        }
    }
}
