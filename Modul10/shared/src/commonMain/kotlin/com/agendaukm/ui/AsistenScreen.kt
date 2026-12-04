package com.agendaukm.ui // Deklarasi package untuk komponen antarmuka pengguna (UI)

import androidx.compose.foundation.layout.Arrangement // Mengimpor pengaturan jarak antar elemen
import androidx.compose.foundation.layout.Column // Mengimpor tata letak vertikal Column
import androidx.compose.foundation.layout.fillMaxSize // Mengimpor pengubah agar komponen memenuhi ukuran layar
import androidx.compose.foundation.layout.fillMaxWidth // Mengimpor pengubah agar komponen memenuhi lebar layar
import androidx.compose.foundation.layout.padding // Mengimpor pengubah jarak tepi komponen
import androidx.compose.material3.Button // Mengimpor komponen tombol Material 3
import androidx.compose.material3.OutlinedTextField // Mengimpor kotak input teks dengan garis tepi
import androidx.compose.material3.Text // Mengimpor komponen untuk menampilkan teks
import androidx.compose.runtime.Composable // Mengimpor anotasi @Composable
import androidx.compose.runtime.collectAsState // Mengimpor pengamat StateFlow menjadi State Compose
import androidx.compose.runtime.getValue // Mengimpor delegate pembacaan nilai state menggunakan by
import androidx.compose.runtime.mutableStateOf // Mengimpor pembuat state yang dapat berubah
import androidx.compose.runtime.remember // Mengimpor penyimpanan state selama rekomposisi UI
import androidx.compose.runtime.setValue // Mengimpor delegate penulisan nilai state menggunakan by
import androidx.compose.ui.Modifier // Mengimpor Modifier untuk mengatur tampilan komponen
import androidx.compose.ui.graphics.Color // Mengimpor Color untuk menentukan warna teks
import androidx.compose.ui.unit.dp // Mengimpor satuan ukuran dp
import org.koin.compose.viewmodel.koinViewModel // Mengimpor koinViewModel untuk mengambil ViewModel melalui Koin

// Layar Asisten AI untuk memberikan saran kegiatan UKM
@Composable
fun AsistenScreen(
    asistenVm: AsistenViewModel = koinViewModel() // Mengambil AsistenViewModel yang sudah didaftarkan pada UiModule
) {
    var drafCatatan by remember { mutableStateOf("") } // Menyimpan teks deskripsi kegiatan yang dimasukkan pengguna
    val stateAsisten by asistenVm.ui.collectAsState() // Memantau perubahan status Asisten AI dari ViewModel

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
