package com.agendaukm // Deklarasi package untuk fungsi utama aplikasi Desktop (JVM)

import androidx.compose.ui.window.Window // Mengimpor Window untuk membuat jendela aplikasi Desktop
import androidx.compose.ui.window.application // Mengimpor application penanda siklus hidup aplikasi Compose Desktop
import com.agendaukm.ai.AsistenGemini
import com.agendaukm.ai.AsistenPalsu
import com.agendaukm.data.DriverFactory // Mengimpor DriverFactory khusus platform Desktop/JVM
import com.agendaukm.data.client
import com.agendaukm.platform.PemberitahuDesktop // Mengimpor implementasi notifikasi khusus Desktop
import java.io.File
import java.util.Properties

// Fungsi entri utama (main function) untuk menjalankan aplikasi pada platform Desktop
fun main() = application {
    // Membuat instansiasi DriverFactory khusus Desktop (tanpa Context)
    val driverFactory = DriverFactory()

    // Membuka jendela tampilan aplikasi Desktop dengan judul AgendaUKM
    Window(
        onCloseRequest = ::exitApplication, // Menangani penutupan jendela aplikasi
        title = "AgendaUKM", // Mengatur judul jendela aplikasi
    ) {
        val apiKey = System.getenv("GEMINI_API_KEY").takeIf { !it.isNullOrBlank() } ?: run {
            val props = Properties()
            listOf(
                File("local.properties"),
                File("../local.properties"),
                File("../../local.properties")
            ).firstOrNull { it.exists() }?.let {
                it.inputStream().use { stream -> props.load(stream) }
            }
            props.getProperty("GEMINI_API_KEY", "").trim()
        }
        val asisten = if (apiKey.isNotBlank()) AsistenGemini(client, apiKey) else AsistenPalsu()

        // Memanggil komposable utama App dengan menyerahkan driverFactory khusus Desktop
        App(
            driverFactory = driverFactory, // Mengirim DriverFactory Desktop
            pemberitahu = PemberitahuDesktop(), // Mengirim implementasi notifikasi Desktop
            asisten = asisten
        )
    }
}
