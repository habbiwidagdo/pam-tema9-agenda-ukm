
package com.agendaukm.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.agendaukm.db.AgendaUKMDb
import com.agendaukm.db.KegiatanEntity
import com.agendaukm.model.Kegiatan
import com.agendaukm.model.StatusKegiatan
import com.agendaukm.model.UKM
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Repository offline-first yang menggunakan database SQLDelight.
class SumberKegiatanOffline(
    private val db: AgendaUKMDb,
    private val api: SumberKegiatanPalsu = SumberKegiatanPalsu()
) : PenyimpanKegiatan, SumberDaftarKegiatan { // Mengimplementasikan kontrak penyimpanan dan pemantauan daftar kegiatan

    // Mengatur simulasi kondisi offline.
    var simulasikanOffline: Boolean = false

    // Memantau seluruh kegiatan dari database lokal.
    override fun pantauSemua(): Flow<List<Kegiatan>> { // Mengimplementasikan fungsi dari SumberDaftarKegiatan
        return db.kegiatanQueries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { entityList ->
                entityList.map { entity ->
                    entity.keKegiatan()
                }
            }
    }

    // Mengambil data terbaru dari sumber jaringan dan memperbarui database.
    override suspend fun segarkan() { // Mengimplementasikan fungsi dari SumberDaftarKegiatan
        // Memeriksa simulasi mode offline.
        if (simulasikanOffline) {
            throw Exception("Mode pesawat aktif (Simulasi).")
        }

        // Memeriksa koneksi jaringan.
        cekKoneksiJaringan()

        // Mengambil seluruh kegiatan dari sumber data.
        val dariServer = api.semuaKegiatan

        // Menyimpan data ke database dalam satu transaksi.
        db.transaction {
            dariServer.forEach { kegiatan ->
                db.kegiatanQueries.simpan(
                    id = kegiatan.id.toLong(),
                    namaKegiatan = kegiatan.namaKegiatan,
                    deskripsiKegiatan = kegiatan.deskripsiKegiatan,
                    tanggalKegiatan = kegiatan.tanggalKegiatan,
                    waktuMulai = kegiatan.waktuMulai,
                    waktuSelesai = kegiatan.waktuSelesai,
                    ruangan = kegiatan.ruangan,
                    namaUKM = kegiatan.ukm.namaUKM,
                    penanggungJawab = kegiatan.ukm.penanggungJawab,
                    kontakPerson = kegiatan.ukm.kontakPerson,
                    status = statusKeTeks(kegiatan.status)
                )
            }
        }
    }

    // Menyimpan kegiatan baru ke database lokal.
    // Fungsi ini mengimplementasikan interface PenyimpanKegiatan.
    override suspend fun simpan(kegiatan: Kegiatan) {
        tambahKegiatan(kegiatan)
    }

    // Menyimpan satu kegiatan menggunakan SQLDelight.
    fun tambahKegiatan(kegiatan: Kegiatan) {
        db.kegiatanQueries.simpan(
            id = kegiatan.id.toLong(),
            namaKegiatan = kegiatan.namaKegiatan,
            deskripsiKegiatan = kegiatan.deskripsiKegiatan,
            tanggalKegiatan = kegiatan.tanggalKegiatan,
            waktuMulai = kegiatan.waktuMulai,
            waktuSelesai = kegiatan.waktuSelesai,
            ruangan = kegiatan.ruangan,
            namaUKM = kegiatan.ukm.namaUKM,
            penanggungJawab = kegiatan.ukm.penanggungJawab,
            kontakPerson = kegiatan.ukm.kontakPerson,
            status = statusKeTeks(kegiatan.status)
        )
    }

    // Mengubah status kegiatan menjadi teks untuk disimpan di database.
    private fun statusKeTeks(status: StatusKegiatan): String {
        return when (status) {
            is StatusKegiatan.Berlangsung -> "Berlangsung"
            is StatusKegiatan.Selesai -> "Selesai"
            else -> "Mendatang"
        }
    }
}

// Mengubah entitas database menjadi objek domain Kegiatan.
private fun KegiatanEntity.keKegiatan(): Kegiatan {

    // Mengubah teks status menjadi objek StatusKegiatan.
    val statusObj = when (this.status) {
        "Berlangsung" -> StatusKegiatan.Berlangsung
        "Selesai" -> StatusKegiatan.Selesai
        else -> StatusKegiatan.Mendatang
    }

    // Membentuk objek UKM dari data database.
    val ukmObj = UKM(
        id = 1,
        namaUKM = this.namaUKM,
        penanggungJawab = this.penanggungJawab,
        kontakPerson = this.kontakPerson
    )

    // Mengembalikan objek Kegiatan lengkap.
    return Kegiatan(
        id = this.id.toInt(),
        namaKegiatan = this.namaKegiatan,
        deskripsiKegiatan = this.deskripsiKegiatan,
        tanggalKegiatan = this.tanggalKegiatan,
        waktuMulai = this.waktuMulai,
        waktuSelesai = this.waktuSelesai,
        ruangan = this.ruangan,
        ukm = ukmObj,
        status = statusObj
    )
}