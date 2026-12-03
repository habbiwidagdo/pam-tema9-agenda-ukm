package com.agendaukm // Deklarasi package untuk MainViewController pada modul iosMain

import androidx.compose.ui.window.ComposeUIViewController // Mengimpor ComposeUIViewController pengait UI iOS untuk Jetpack Compose
import com.agendaukm.data.DriverFactory // Mengimpor DriverFactory khusus platform iOS

// Fungsi pengontrol layar utama untuk platform iOS yang menginisialisasi App dan DriverFactory
fun MainViewController() = ComposeUIViewController {
    // Membuat instansiasi DriverFactory khusus iOS (NativeSqliteDriver)
    val driverFactory = DriverFactory()
    // Mengembalikan komposable App utama dengan driverFactory iOS
    App(driverFactory = driverFactory)
}
