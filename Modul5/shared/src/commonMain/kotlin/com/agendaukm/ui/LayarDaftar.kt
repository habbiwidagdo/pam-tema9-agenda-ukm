package com.agendaukm.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.agendaukm.data.PenyimpananAgendaUKM
import com.agendaukm.ui.DaftarKegiatan
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add

@Composable
fun LayarDaftar(bukaDetail: (Int) -> Unit, bukaForm: () -> Unit) {
    val daftar by PenyimpananAgendaUKM.daftar.collectAsState()
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
                Icon(Icons.Default.Add, contentDescription = "Buat laporan")
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            DaftarKegiatan(daftar, onPilih = { bukaDetail(it.id) })
        }
    }
}