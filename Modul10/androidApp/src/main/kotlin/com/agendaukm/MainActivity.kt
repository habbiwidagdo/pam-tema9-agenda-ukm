package com.agendaukm // Deklarasi package untuk MainActivity pada modul androidApp

import android.os.Bundle // Mengimpor Bundle untuk penanganan state siklus hidup Activity
import androidx.activity.ComponentActivity // Mengimpor ComponentActivity basis activity modern Android
import androidx.activity.compose.setContent // Mengimpor setContent untuk mengatur tata letak Jetpack Compose
import androidx.activity.enableEdgeToEdge // Mengimpor enableEdgeToEdge untuk tampilan transparan edge-to-edge
import com.agendaukm.ai.AsistenGemini
import com.agendaukm.data.DriverFactory // Mengimpor DriverFactory khusus platform Android
import com.agendaukm.data.client
import com.agendaukm.platform.PemberitahuAndroid // Mengimpor implementasi notifikasi khusus platform Android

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

        // Membuat instansiasi PemberitahuAndroid dengan menyerahkan applicationContext Android
        val pemberitahu = PemberitahuAndroid(applicationContext)

        val asisten = AsistenGemini(client, BuildConfig.GEMINI_API_KEY)

        // Mengatur tampilan UI utama aplikasi dengan memanggil komposable App
        setContent {
            // Memanggil fungsi utama App dengan driverFactory dan pemberitahu khusus Android
            App(
                driverFactory = driverFactory, // Mengoper DriverFactory Android
                pemberitahu = pemberitahu, // Mengoper PemberitahuAndroid dari titik masuk
                asisten = asisten
            )
        }
    }
}
