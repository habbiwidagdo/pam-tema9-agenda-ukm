package com.agendaukm.data // Deklarasi package untuk implementasi actual pada Android

import android.content.Context // Mengimpor Context dari sistem Android untuk mengakses lingkungan aplikasi
import app.cash.sqldelight.db.SqlDriver // Mengimpor SqlDriver dari SQLDelight
import app.cash.sqldelight.driver.android.AndroidSqliteDriver // Mengimpor driver khusus platform Android (AndroidSqliteDriver)
import com.agendaukm.db.AgendaUKMDb // Mengimpor kelas database buatan SQLDelight (AgendaUKMDb)

// Implementasi actual DriverFactory untuk platform Android yang membutuhkan Context
actual class DriverFactory(private val context: Context) {

    init {
        // Menyimpan applicationContext agar bisa dipakai oleh cekKoneksiJaringan() tanpa memory leak
        KonteksJaringanAndroid.appContext = context.applicationContext
    }

    // Fungsi actual untuk membuat dan mengembalikan AndroidSqliteDriver yang terhubung ke file agendaukm.db
    actual fun createDriver(): SqlDriver {
        // Mengembalikan objek AndroidSqliteDriver dengan Schema database, Context Android, dan nama file database
        return AndroidSqliteDriver(AgendaUKMDb.Schema, context, "agendaukm.db")
    }
}