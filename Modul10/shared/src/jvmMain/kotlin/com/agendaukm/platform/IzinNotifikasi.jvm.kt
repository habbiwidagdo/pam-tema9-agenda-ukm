package com.agendaukm.platform // Mendeklarasikan package platform pada source set jvmMain (Desktop)

import androidx.compose.runtime.Composable // Mengimpor anotasi Composable

// Implementasi actual pemicu notifikasi untuk platform Desktop JVM
@Composable
actual fun rememberPemicuNotifikasi(
    pemberitahu: Pemberitahu, // Implementasi PemberitahuDesktop
    onDitolak: () -> Unit // Tidak terpanggil di Desktop karena tidak ada pembatasan izin runtime
): (judul: String, isi: String) -> Unit {
    return { judul, isi -> // Mengembalikan fungsi pemanggil notifikasi langsung
        pemberitahu.tampilkan(judul, isi) // Mencetak notifikasi ke konsol Desktop
    }
}

// Implementasi actual pembuka pengaturan pada platform Desktop
actual fun bukaPengaturanAplikasi() {
    println("[Info] Pengaturan izin notifikasi hanya tersedia pada perangkat seluler.") // Mencetak info di konsol Desktop
}