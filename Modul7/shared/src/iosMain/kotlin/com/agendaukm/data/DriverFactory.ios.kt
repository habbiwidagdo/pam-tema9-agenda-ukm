package com.agendaukm.data // Deklarasi package untuk implementasi actual pada iOS

import app.cash.sqldelight.db.SqlDriver // Mengimpor SqlDriver dari SQLDelight
import app.cash.sqldelight.driver.native.NativeSqliteDriver // Mengimpor driver native SQLite untuk iOS (NativeSqliteDriver)
import com.agendaukm.db.AgendaUKMDb // Mengimpor kelas database buatan SQLDelight (AgendaUKMDb)

// Implementasi actual DriverFactory untuk platform iOS
actual class DriverFactory {
    // Fungsi actual untuk membuat dan mengembalikan NativeSqliteDriver yang terhubung ke agendaukm.db
    actual fun createDriver(): SqlDriver {
        // Mengembalikan objek NativeSqliteDriver dengan Schema database dan nama file database
        return NativeSqliteDriver(AgendaUKMDb.Schema, "agendaukm.db")
    }
}
