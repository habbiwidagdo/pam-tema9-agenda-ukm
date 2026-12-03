package com.agendaukm.data // Deklarasi package untuk implementasi actual pada Desktop / JVM

import app.cash.sqldelight.db.SqlDriver // Mengimpor SqlDriver dari SQLDelight
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver // Mengimpor driver JDBC SQLite untuk Desktop / JVM (JdbcSqliteDriver)
import com.agendaukm.db.AgendaUKMDb // Mengimpor kelas database buatan SQLDelight (AgendaUKMDb)
import java.util.Properties // Mengimpor kelas Properties untuk konfigurasi driver JDBC

// Implementasi actual DriverFactory untuk platform Desktop (JVM)
actual class DriverFactory {
    // Fungsi actual untuk membuat dan mengembalikan JdbcSqliteDriver yang terhubung ke file SQLite lokal agendaukm.db
    actual fun createDriver(): SqlDriver {
        // Menyiapkan driver JDBC dengan string koneksi file SQLite, Properties kosong, dan Schema database untuk inisialisasi otomatis
        val driver: SqlDriver = JdbcSqliteDriver("jdbc:sqlite:agendaukm.db", Properties(), AgendaUKMDb.Schema)
        // Mengembalikan driver yang sudah terkonfigurasi
        return driver
    }
}
