package com.agendaukm // Deklarasi package untuk fungsi utama aplikasi Desktop (JVM)

import androidx.compose.ui.window.Window // Mengimpor Window untuk membuat jendela aplikasi Desktop
import androidx.compose.ui.window.application // Mengimpor application penanda siklus hidup aplikasi Compose Desktop
import com.agendaukm.data.DriverFactory // Mengimpor DriverFactory khusus platform Desktop/JVM
import com.agendaukm.platform.PemberitahuDesktop // Mengimpor implementasi notifikasi khusus Desktop

// Fungsi entri utama (main function) untuk menjalankan aplikasi pada platform Desktop
fun main() = application {
    // Membuat instansiasi DriverFactory khusus Desktop (tanpa Context)
    val driverFactory = DriverFactory()

    // Membuka jendela tampilan aplikasi Desktop dengan judul AgendaUKM
    Window(
        onCloseRequest = ::exitApplication, // Menangani penutupan jendela aplikasi
        title = "AgendaUKM", // Mengatur judul jendela aplikasi
    ) {
        // Memanggil komposable utama App dengan menyerahkan driverFactory khusus Desktop
        App(
            driverFactory = DriverFactory(), // Mengirim DriverFactory Desktop
            pemberitahu = PemberitahuDesktop() // Mengirim implementasi notifikasi Desktop
        )
    }
}
