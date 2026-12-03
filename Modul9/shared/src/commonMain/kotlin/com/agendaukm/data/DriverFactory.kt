package com.agendaukm.data // Deklarasi nama package tempat kelas DriverFactory berada

import app.cash.sqldelight.db.SqlDriver // Mengimpor antarmuka SqlDriver dari SQLDelight

// Kelas expect yang mendeklarasikan janji bahwa setiap platform akan menyediakan implementasi driver SQLite-nya masing-masing
expect class DriverFactory {
    // Fungsi expect untuk membuat dan mengembalikan objek SqlDriver yang sesuai dengan platform
    fun createDriver(): SqlDriver
}
