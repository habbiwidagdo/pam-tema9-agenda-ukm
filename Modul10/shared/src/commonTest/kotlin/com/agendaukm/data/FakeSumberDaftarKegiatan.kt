package com.agendaukm.data // Package untuk fake sumber data

import com.agendaukm.model.Kegiatan // Mengimpor model Kegiatan
import kotlinx.coroutines.flow.Flow // Mengimpor Flow
import kotlinx.coroutines.flow.MutableStateFlow // Mengimpor MutableStateFlow

class FakeSumberDaftarKegiatan : SumberDaftarKegiatan { // Fake untuk pengujian daftar kegiatan

    private val daftarKegiatan = MutableStateFlow<List<Kegiatan>>(emptyList()) // Menyimpan daftar kegiatan sementara

    var gagalSegarkan = false // Mengatur simulasi kegagalan saat memperbarui data

    var jumlahPemanggilan = 0 // Menghitung jumlah pemanggilan fungsi segarkan

    override fun pantauSemua(): Flow<List<Kegiatan>> { // Memantau daftar kegiatan
        return daftarKegiatan // Mengembalikan data sementara
    }

    override suspend fun segarkan() { // Memperbarui data kegiatan
        jumlahPemanggilan++ // Menambah jumlah pemanggilan

        if (gagalSegarkan) { // Memeriksa simulasi kegagalan
            throw Exception("Gagal memperbarui data") // Menghasilkan error untuk pengujian
        }
    }
}