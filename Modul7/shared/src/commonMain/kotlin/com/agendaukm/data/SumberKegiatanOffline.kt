package com.agendaukm.data // Deklarasi package untuk kelas SumberKegiatanOffline

import app.cash.sqldelight.coroutines.asFlow // Mengimpor ekstensi asFlow untuk mengubah Query SQLDelight menjadi Flow
import app.cash.sqldelight.coroutines.mapToList // Mengimpor ekstensi mapToList untuk memetakan hasil query menjadi Flow List
import com.agendaukm.db.AgendaUKMDb // Mengimpor kelas database AgendaUKMDb buatan SQLDelight
import com.agendaukm.db.KegiatanEntity // Mengimpor entitas KegiatanEntity dari SQLDelight
import com.agendaukm.model.Kegiatan // Mengimpor data class domain Kegiatan
import com.agendaukm.model.StatusKegiatan // Mengimpor sealed class StatusKegiatan
import com.agendaukm.model.UKM // Mengimpor data class domain UKM
import kotlinx.coroutines.Dispatchers // Mengimpor Dispatchers coroutines untuk eksekusi I/O
import kotlinx.coroutines.flow.Flow // Mengimpor Flow dari kotlinx.coroutines
import kotlinx.coroutines.flow.map // Mengimpor operator map untuk mentransformasi isi Flow

// Kelas SumberKegiatanOffline yang mengimplementasikan arsitektur offline-first (database sebagai sumber utama)
class SumberKegiatanOffline(
    private val db: AgendaUKMDb, // Referensi ke instansi database lokal AgendaUKMDb
    private val api: SumberKegiatanPalsu = SumberKegiatanPalsu() // Referensi ke sumber data jaringan/mock (dummy API)
) {
    // Flag opsional untuk mensimulasikan mode offline secara manual jika diperlukan
    var simulasikanOffline: Boolean = false

    // Memantau seluruh daftar kegiatan dari database lokal secara real-time menggunakan Flow
    fun pantauSemua(): Flow<List<Kegiatan>> {
        // Mengubah query 'semua' dari SQLDelight menjadi Flow, mengeksekusi di Dispatcher Default, lalu memetakan dari KegiatanEntity ke Kegiatan (domain)
        return db.kegiatanQueries.semua()
            .asFlow() // Mengubah query database menjadi Flow yang akan memancarkan emisi tiap kali ada perubahan tabel
            .mapToList(Dispatchers.Default) // Mengambil hasil query dalam bentuk list secara asynchronous di Dispatchers.Default
            .map { entityList -> // Mentransformasi setiap item KegiatanEntity menjadi objek domain Kegiatan
                entityList.map { entity -> entity.keKegiatan() } // Pemetaan per elemen menggunakan fungsi ekstensi keKegiatan()
            }
    }

    // Menyegarkan isi database lokal dengan mengambil data terbaru dari server jaringan
    suspend fun segarkan() {
        // 1. Memeriksa simulasi offline manual jika diaktifkan
        if (simulasikanOffline) {
            throw Exception("Mode pesawat aktif (Simulasi).")
        }

        // 2. Memeriksa koneksi jaringan sungguhan per platform (akan melempar Exception jika mode pesawat aktif / tidak ada internet)
        cekKoneksiJaringan()

        // 3. Mengambil daftar kegiatan terbaru dari jaringan/mock setelah koneksi terverifikasi
        val dariServer = api.semuaKegiatan

        // 4. Menulis hasil dari jaringan ke database di dalam satu transaksi utuh (transaction)
        db.transaction {
            // Menghapus data lama di tabel lokal terlebih dahulu agar tidak menumpuk
            db.kegiatanQueries.hapusSemua()

            // Menyimpan setiap data yang didapat dari server ke dalam database lokal
            dariServer.forEach { k ->
                db.kegiatanQueries.simpan(
                    id = k.id.toLong(), // Mengubah ID bertipe Int dari domain menjadi Long untuk SQLDelight
                    namaKegiatan = k.namaKegiatan, // Nama kegiatan
                    deskripsiKegiatan = k.deskripsiKegiatan, // Deskripsi kegiatan (opsional/nullable)
                    tanggalKegiatan = k.tanggalKegiatan, // Tanggal pelaksanaan
                    waktuMulai = k.waktuMulai, // Waktu mulai
                    waktuSelesai = k.waktuSelesai, // Waktu selesai
                    ruangan = k.ruangan, // Lokasi atau ruangan
                    namaUKM = k.ukm.namaUKM, // Nama UKM penyelenggara
                    penanggungJawab = k.ukm.penanggungJawab, // Nama penanggung jawab
                    kontakPerson = k.ukm.kontakPerson, // Kontak person
                    status = statusKeTeks(k.status) // Mengubah objek StatusKegiatan menjadi String teks
                )
            }
        }
    }

    // Menyimpan satu kegiatan baru secara langsung ke database lokal (misalnya saat pengguna membuat kegiatan baru)
    fun tambahKegiatan(kegiatan: Kegiatan) {
        // Menjalankan query simpan untuk menambahkan/menimpa data kegiatan ke database lokal
        db.kegiatanQueries.simpan(
            id = kegiatan.id.toLong(), // Konversi ID ke Long
            namaKegiatan = kegiatan.namaKegiatan, // Nama kegiatan
            deskripsiKegiatan = kegiatan.deskripsiKegiatan, // Deskripsi kegiatan
            tanggalKegiatan = kegiatan.tanggalKegiatan, // Tanggal kegiatan
            waktuMulai = kegiatan.waktuMulai, // Waktu mulai
            waktuSelesai = kegiatan.waktuSelesai, // Waktu selesai
            ruangan = kegiatan.ruangan, // Ruangan
            namaUKM = kegiatan.ukm.namaUKM, // Nama UKM
            penanggungJawab = kegiatan.ukm.penanggungJawab, // Penanggung jawab
            kontakPerson = kegiatan.ukm.kontakPerson, // Kontak person
            status = statusKeTeks(kegiatan.status) // Status kegiatan dalam teks
        )
    }

    // Fungsi pembantu privat untuk mengonversi status bertipe sealed class StatusKegiatan menjadi Teks String
    private fun statusKeTeks(status: StatusKegiatan): String {
        return when (status) { // Memeriksa tipe objek status
            is StatusKegiatan.Berlangsung -> "Berlangsung" // Jika Berlangsung, kembalikan String "Berlangsung"
            is StatusKegiatan.Selesai -> "Selesai"         // Jika Selesai, kembalikan String "Selesai"
            else -> "Mendatang"                             // Selain itu, kembalikan String "Mendatang"
        }
    }
}

// Fungsi ekstensi privat untuk mengonversi KegiatanEntity (SQLDelight) menjadi objek domain Kegiatan
private fun KegiatanEntity.keKegiatan(): Kegiatan {
    // Mengonversi teks status kembali menjadi objek sealed class StatusKegiatan
    val statusObj = when (this.status) {
        "Berlangsung" -> StatusKegiatan.Berlangsung // Jika teks "Berlangsung", gunakan StatusKegiatan.Berlangsung
        "Selesai" -> StatusKegiatan.Selesai         // Jika teks "Selesai", gunakan StatusKegiatan.Selesai
        else -> StatusKegiatan.Mendatang             // Teks lainnya dianggap StatusKegiatan.Mendatang
    }

    // Membentuk kembali objek UKM dari kolom-kolom UKM yang tersimpan di database
    val ukmObj = UKM(
        id = 1, // ID dummy untuk UKM
        namaUKM = this.namaUKM, // Nama UKM dari database
        penanggungJawab = this.penanggungJawab, // Penanggung jawab dari database
        kontakPerson = this.kontakPerson // Kontak person dari database
    )

    // Mengembalikan objek Kegiatan domain dengan seluruh properti terisi dari database lokal
    return Kegiatan(
        id = this.id.toInt(), // Mengonversi ID bertipe Long kembali menjadi Int
        namaKegiatan = this.namaKegiatan, // Nama kegiatan
        deskripsiKegiatan = this.deskripsiKegiatan, // Deskripsi kegiatan
        tanggalKegiatan = this.tanggalKegiatan, // Tanggal kegiatan
        waktuMulai = this.waktuMulai, // Waktu mulai
        waktuSelesai = this.waktuSelesai, // Waktu selesai
        ruangan = this.ruangan, // Ruangan
        ukm = ukmObj, // Objek UKM
        status = statusObj // Objek StatusKegiatan
    )
}
