package com.agendaukm.platform // Mendeklarasikan package abstraksi platform di commonMain

import androidx.compose.runtime.Composable // Mengimpor anotasi Composable

// Fungsi expect composable untuk menyiapkan peluncur permintaan izin notifikasi per platform
@Composable
expect fun rememberPemicuNotifikasi(
    pemberitahu: Pemberitahu, // Objek pemberitahu yang akan menampilkan notifikasi jika izin diberikan
    onDitolak: () -> Unit // Callback yang dipanggil saat pengguna menolak izin notifikasi
): (judul: String, isi: String) -> Unit // Mengembalikan fungsi pemanggil yang menerima judul dan isi notifikasi

// Fungsi expect untuk membuka halaman Pengaturan aplikasi pada masing-masing platform
expect fun bukaPengaturanAplikasi()