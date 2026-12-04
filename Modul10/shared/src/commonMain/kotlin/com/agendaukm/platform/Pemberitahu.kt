package com.agendaukm.platform // Mendeklarasikan package khusus abstraksi fitur platform di commonMain

// Kontrak interface untuk menampilkan notifikasi lokal di berbagai platform (Android, Desktop, iOS)
interface Pemberitahu {
    // Fungsi untuk memunculkan notifikasi dengan judul dan isi pesan tertentu
    fun tampilkan(judul: String, isi: String)
}

// Implementasi palsu (fake) untuk pengujian tanpa memanggil API notifikasi sistem operasi
class PemberitahuPalsu : Pemberitahu {
    // Menyimpan daftar pasangan (judul, isi) notifikasi yang pernah dipanggil ke dalam list
    val riwayatNotifikasi = mutableListOf<Pair<String, String>>()

    // Menyimpan judul dan isi pesan ke list sebagai bukti pemanggilan notifikasi
    override fun tampilkan(judul: String, isi: String) {
        riwayatNotifikasi.add(judul to isi) // Menambahkan pasangan judul dan isi ke daftar riwayat
    }
}