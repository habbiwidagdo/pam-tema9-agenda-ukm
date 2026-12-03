package com.agendaukm.data // Deklarasi package untuk Desktop/JVM

import kotlinx.coroutines.Dispatchers // Mengimpor Dispatchers dari Coroutines
import kotlinx.coroutines.withContext // Mengimpor withContext untuk perpindahan Thread I/O
import java.io.IOException // Mengimpor IOException
import java.net.InetSocketAddress // Mengimpor InetSocketAddress
import java.net.Socket // Mengimpor Socket dari java.net

// Implementasi actual fungsi cekKoneksiJaringan untuk platform Desktop/JVM
actual suspend fun cekKoneksiJaringan() {
    // Menjalankan pengecekan koneksi pada Dispatchers.IO
    withContext(Dispatchers.IO) {
        try {
            // Membuka Socket untuk menguji koneksi internet ke DNS 8.8.8.8 port 53
            val socket = Socket()
            // Mencoba menghubungkan socket dengan batas waktu timeout 1.5 detik
            socket.connect(InetSocketAddress("8.8.8.8", 53), 1500)
            // Menutup socket setelah berhasil
            socket.close()
        } catch (e: Exception) {
            // Melempar IOException apabila jaringan terputus
            throw IOException("Koneksi jaringan tidak tersedia.", e)
        }
    }
}
