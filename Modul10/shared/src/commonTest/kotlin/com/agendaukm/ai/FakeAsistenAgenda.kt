package com.agendaukm.ai

// Membuat fake (tiruan) dari AsistenAgenda untuk kebutuhan pengujian.
class FakeAsistenAgenda : AsistenAgenda {

    // Menyimpan hasil saran yang akan dikembalikan saat pengujian.
    // Default-nya adalah kondisi berhasil.
    var hasilSaran: Result<SaranAgenda> = Result.success(
        SaranAgenda(
            namaKegiatan = "Latihan Basket",
            kategori = "Olahraga & Seni",
            gedung = "GKU 1",
            alasan = "Saran untuk pengujian"
        )
    )

    // Menghitung berapa kali fungsi sarankan() dipanggil.
    var jumlahPemanggilan = 0
        private set

    // Menggantikan fungsi sarankan() dari AsistenAgenda.
    override suspend fun sarankan(isi: String): Result<SaranAgenda> {

        // Menambah jumlah pemanggilan setiap fungsi dijalankan.
        jumlahPemanggilan++

        // Mengembalikan hasil saran yang sudah diatur untuk pengujian.
        // Bisa diatur berhasil maupun gagal melalui hasilSaran.
        return hasilSaran
    }
}