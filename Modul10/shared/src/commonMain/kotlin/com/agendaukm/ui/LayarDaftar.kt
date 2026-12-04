package com.agendaukm.ui // Deklarasi package untuk komponen UI LayarDaftar

import androidx.compose.foundation.background // Mengimpor pengubah latar belakang warna
import androidx.compose.foundation.layout.Box // Mengimpor komponen tata letak Box
import androidx.compose.foundation.layout.Column // Mengimpor komponen tata letak Column
import androidx.compose.foundation.layout.Row // Mengimpor komponen tata letak Row
import androidx.compose.foundation.layout.fillMaxWidth // Mengimpor pengubah lebar penuh
import androidx.compose.foundation.layout.padding // Mengimpor pengubah jarak tepi
import androidx.compose.material.icons.Icons // Mengimpor kumpulan ikon bawaan Material Icons
import androidx.compose.material.icons.filled.Add // Mengimpor ikon tambah (+)
import androidx.compose.material3.FloatingActionButton // Mengimpor tombol melayang
import androidx.compose.material3.Icon // Mengimpor komponen Icon
import androidx.compose.material3.Scaffold // Mengimpor tata letak Scaffold Material 3
import androidx.compose.material3.Text // Mengimpor komponen teks
import androidx.compose.material3.TextButton // Mengimpor tombol teks
import androidx.compose.runtime.Composable // Mengimpor anotasi @Composable
import androidx.compose.runtime.collectAsState // Mengimpor pengamat StateFlow menjadi State Compose
import androidx.compose.runtime.getValue // Mengimpor delegate pembacaan nilai state menggunakan by
import androidx.compose.ui.Alignment // Mengimpor pengaturan perataan elemen
import androidx.compose.ui.Modifier // Mengimpor Modifier untuk mengatur tampilan komponen
import androidx.compose.ui.graphics.Color // Mengimpor Color untuk menentukan warna
import androidx.compose.ui.unit.dp // Mengimpor satuan jarak dp
import org.koin.compose.viewmodel.koinViewModel // Mengimpor koinViewModel untuk mengambil ViewModel melalui Koin

// Komposable LayarDaftar untuk menampilkan daftar kegiatan dari database lokal dan indikator offline
@Composable
fun LayarDaftar(
    vm: DaftarViewModel = koinViewModel(), // Mengambil DaftarViewModel yang sudah didaftarkan pada UiModule
    bukaDetail: (Int) -> Unit, // Callback navigasi saat item kegiatan dipilih
    bukaForm: () -> Unit // Callback navigasi saat tombol tambah kegiatan ditekan
) {
    // Memantau daftar kegiatan terbaru dari database lokal secara otomatis
    val semuaKegiatan by vm.kegiatan.collectAsState()

    // Memantau pesan status/offline dari ViewModel secara otomatis
    val pesanOffline by vm.pesan.collectAsState()

    // Struktur Scaffold menyediakan slot tombol melayang (FAB) dan konten utama
    Scaffold(
        floatingActionButton = {
            // Tombol tambah kegiatan melayang di pojok kanan bawah
            FloatingActionButton(onClick = bukaForm) {
                // Menampilkan ikon tambah (+) dengan deskripsi aksesibilitas
                Icon(Icons.Default.Add, contentDescription = "Buat kegiatan baru")
            }
        }
    ) { paddingValues ->
        // Column menyusun banner offline dan daftar kegiatan secara vertikal
        Column(modifier = Modifier.padding(paddingValues)) {

            // Menampilkan banner peringatan offline jika ada pesan offline (pesan != null)
            pesanOffline?.let { teks ->
                // Baris banner berwarna kuning hangat (0xFFF6EDCF) di bagian atas layar
                Row(
                    modifier = Modifier
                        .fillMaxWidth() // Memenuhi lebar layar
                        .background(Color(0xFFF6EDCF)) // Warna latar belakang banner peringatan offline
                        .padding(horizontal = 16.dp, vertical = 8.dp), // Padding sekeliling banner
                    verticalAlignment = Alignment.CenterVertically // Meratakan teks dan tombol secara vertikal di tengah
                ) {
                    // Teks indikator pesan offline
                    Text(
                        text = teks, // Menampilkan isi teks pesan ("Offline. Menampilkan data terakhir.")
                        modifier = Modifier.weight(1f), // Teks mengambil sisa ruang yang tersedia
                        color = Color(0xFF5C4033) // Warna teks cokelat tua agar kontras dan terbaca
                    )

                    // Tombol untuk mencoba menyegarkan jaringan kembali
                    TextButton(onClick = { vm.segarkan() }) {
                        // Teks tombol
                        Text("Coba lagi")
                    }
                }
            }

            // Menampilkan daftar kegiatan yang dibaca dari database lokal
            DaftarKegiatan(
                semua = semuaKegiatan, // Mengoper list kegiatan dari database ke DaftarKegiatan
                modifier = Modifier.weight(1f), // Daftar mengisi sisa ruang layar
                onPilih = { k -> bukaDetail(k.id) } // Menangani event klik kartu untuk membuka layar detail
            )
        }
    }
}
