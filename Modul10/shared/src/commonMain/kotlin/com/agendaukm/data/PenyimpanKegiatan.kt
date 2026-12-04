
package com.agendaukm.data

import com.agendaukm.model.Kegiatan

// Interface untuk mengatur proses penyimpanan kegiatan.
// Interface ini memungkinkan penggunaan penyimpanan asli maupun fake.
interface PenyimpanKegiatan {

    // Fungsi untuk menyimpan satu kegiatan.
    // Menggunakan suspend agar bisa dijalankan secara asynchronous.
    suspend fun simpan(kegiatan: Kegiatan)
}
