package com.agendaukm.data

// Mengimpor Flow untuk memantau perubahan data.
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

// Membuat fake sumber data yang menerapkan interface Sumber.
class FakeSumber<T>(
    // Menyimpan data pengujian berdasarkan ID.
    private val data: MutableMap<Int, T> = mutableMapOf()
) : Sumber<T> {

    // Mengatur apakah pengambilan data akan disimulasikan gagal.
    var gagalAmbil = false

    // Mengatur apakah pemantauan data akan disimulasikan gagal.
    var gagalPantau = false

    // Mengambil satu data berdasarkan ID secara asynchronous.
    override suspend fun ambil(id: Int): T {

        // Jika mode gagal aktif, lemparkan exception.
        if (gagalAmbil) {
            throw Exception("Simulasi gagal mengambil data")
        }

        // Mengembalikan data jika ID ditemukan.
        // Jika tidak ditemukan, tampilkan pesan kegagalan.
        return data[id]
            ?: throw Exception("Data tidak ditemukan")
    }

    // Memantau data berdasarkan ID menggunakan Flow.
    override fun pantau(id: Int): Flow<T> = flow {

        // Jika mode gagal aktif, lemparkan exception.
        if (gagalPantau) {
            throw Exception("Simulasi gagal memantau data")
        }

        // Mengirimkan data jika ID ditemukan.
        // Jika tidak ditemukan, tampilkan pesan kegagalan.
        emit(
            data[id] ?: throw Exception("Data tidak ditemukan")
        )
    }

    // Menambahkan data ke penyimpanan sementara untuk pengujian.
    fun tambahData(id: Int, nilai: T) {
        data[id] = nilai
    }
}