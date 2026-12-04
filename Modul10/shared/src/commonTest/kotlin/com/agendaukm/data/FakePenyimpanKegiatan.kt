
package com.agendaukm.data

import com.agendaukm.model.Kegiatan

// Fake penyimpanan kegiatan untuk kebutuhan unit testing.
class FakePenyimpanKegiatan : PenyimpanKegiatan {

    // Menyimpan daftar kegiatan yang berhasil disimpan.
    val daftarTersimpan = mutableListOf<Kegiatan>()

    // Mengatur apakah proses penyimpanan akan disimulasikan gagal.
    var gagalSimpan = false

    // Menghitung jumlah pemanggilan fungsi simpan.
    var jumlahPemanggilan = 0
        private set

    // Mengimplementasikan fungsi simpan dari PenyimpanKegiatan.
    override suspend fun simpan(kegiatan: Kegiatan) {

        // Menambah jumlah pemanggilan fungsi.
        jumlahPemanggilan++

        // Jika mode gagal aktif, lemparkan exception.
        if (gagalSimpan) {
            throw Exception("Simulasi penyimpanan kegiatan gagal.")
        }

        // Jika berhasil, masukkan kegiatan ke daftar penyimpanan.
        daftarTersimpan.add(kegiatan)
    }
}
