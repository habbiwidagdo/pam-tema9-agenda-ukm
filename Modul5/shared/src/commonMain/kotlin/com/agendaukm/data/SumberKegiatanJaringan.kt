package com.agendaukm.data

import com.agendaukm.model.Kegiatan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SumberKegiatanJaringan(private val api: KegiatanApi) : Sumber<Kegiatan> {
    override suspend fun semua(): List<Kegiatan> = api.semua().map { it.keKegiatan() }
    override suspend fun ambil(id: Int): Kegiatan = api.ambil(id).keKegiatan()
    override fun pantau(id: Int): Flow<Kegiatan> = flow { emit(ambil(id)) }
    override suspend fun kirim(baru: Kegiatan): Kegiatan {
        val baruDto = KegiatanBaruDto(
            namaKegiatan = baru.namaKegiatan,
            deskripsiKegiatan = baru.deskripsiKegiatan,
            tanggalKegiatan = baru.tanggalKegiatan,
            waktuMulai = baru.waktuMulai,
            waktuSelesai = baru.waktuSelesai,
            ruangan = baru.ruangan,
            namaUKM = baru.ukm.namaUKM,
            penanggungJawab = baru.ukm.penanggungJawab,
            kontakPerson = baru.ukm.kontakPerson
        )
        return api.kirim(baruDto).keKegiatan()
    }
}
