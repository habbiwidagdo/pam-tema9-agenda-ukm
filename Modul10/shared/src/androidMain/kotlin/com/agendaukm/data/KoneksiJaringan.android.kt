package com.agendaukm.data // Deklarasi package untuk Android

import android.content.Context // Mengimpor Context Android
import android.net.ConnectivityManager // Mengimpor layanan pengelola koneksi Android
import android.net.NetworkCapabilities // Mengimpor kapabilitas jaringan aktif
import java.io.IOException // Mengimpor IOException

// Simpan applicationContext agar bisa diakses fungsi cekKoneksiJaringan()
object KonteksJaringanAndroid {
    lateinit var appContext: Context // Diinisialisasi dari DriverFactory Android
}

// Implementasi actual fungsi cekKoneksiJaringan untuk platform Android
actual suspend fun cekKoneksiJaringan() {
    val cm = KonteksJaringanAndroid.appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val jaringanAktif = cm.activeNetwork // Mengambil jaringan aktif saat ini (null jika mode pesawat menyala)
        ?: throw IOException("Mode pesawat aktif atau tidak ada jaringan.")
    val kapabilitas = cm.getNetworkCapabilities(jaringanAktif) // Memeriksa kemampuan akses internet jaringan aktif
        ?: throw IOException("Tidak dapat membaca kapabilitas jaringan.")

    val punyaInternet = kapabilitas.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    if (!punyaInternet) {
        throw IOException("Jaringan terhubung tetapi tidak memiliki akses internet.")
    }
}