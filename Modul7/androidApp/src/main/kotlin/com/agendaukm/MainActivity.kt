package com.agendaukm // Deklarasi package untuk MainActivity pada modul androidApp

import android.os.Bundle // Mengimpor Bundle untuk penanganan state siklus hidup Activity
import androidx.activity.ComponentActivity // Mengimpor ComponentActivity basis activity modern Android
import androidx.activity.compose.setContent // Mengimpor setContent untuk mengatur tata letak Jetpack Compose
import androidx.activity.enableEdgeToEdge // Mengimpor enableEdgeToEdge untuk tampilan transparan edge-to-edge
import androidx.compose.runtime.Composable // Mengimpor anotasi @Composable
import androidx.compose.ui.tooling.preview.Preview // Mengimpor Preview untuk pratinjau Compose UI
import com.agendaukm.data.DriverFactory // Mengimpor DriverFactory khusus platform Android

// Activity utama aplikasi Android AgendaUKM
class MainActivity : ComponentActivity() {
    // Fungsi siklus hidup onCreate yang dipanggil saat Activity pertama kali dibuat
    override fun onCreate(savedInstanceState: Bundle?) {
        // Mengaktifkan fitur tampilan edge-to-edge pada layar Android
        enableEdgeToEdge()
        // Memanggil fungsi onCreate kelas induk
        super.onCreate(savedInstanceState)

        // Membuat instansiasi DriverFactory dengan menyerahkan applicationContext Android
        val driverFactory = DriverFactory(applicationContext)

        // Mengatur tampilan UI utama aplikasi dengan memanggil komposable App dan mengoper driverFactory
        setContent {
            // Memanggil fungsi utama App dengan driverFactory khusus Android
            App(driverFactory = driverFactory)
        }
    }
}
