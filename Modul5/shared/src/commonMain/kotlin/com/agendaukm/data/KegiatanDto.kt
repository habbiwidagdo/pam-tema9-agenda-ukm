package com.agendaukm.data

import com.agendaukm.model.Kegiatan
import com.agendaukm.model.StatusKegiatan
import com.agendaukm.model.UKM
import kotlinx.serialization.Serializable

@Serializable
data class KegiatanDto(
    val id: Int,
    val namaKegiatan: String,
    val deskripsiKegiatan: String? = null,
    val tanggalKegiatan: String,
    val waktuMulai: String,
    val waktuSelesai: String,
    val ruangan: String,
    val status: String = "Mendatang",
    val namaUKM: String? = null,
    val penanggungJawab: String? = null,
    val kontakPerson: String? = null
)

@Serializable
data class KegiatanBaruDto(
    val namaKegiatan: String,
    val deskripsiKegiatan: String? = null,
    val tanggalKegiatan: String,
    val waktuMulai: String,
    val waktuSelesai: String,
    val ruangan: String,
    val namaUKM: String,
    val penanggungJawab: String,
    val kontakPerson: String
)

fun KegiatanDto.keKegiatan(): Kegiatan {
    val ukmObj = UKM(
        id = id,
        namaUKM = namaUKM.orEmpty().ifBlank { "UKM Agenda" },
        penanggungJawab = penanggungJawab.orEmpty().ifBlank { "Admin" },
        kontakPerson = kontakPerson.orEmpty().ifBlank { "-" }
    )
    val statusParsed = when {
        status.contains("Berlangsung", ignoreCase = true) -> StatusKegiatan.Berlangsung
        status.contains("Selesai", ignoreCase = true) -> StatusKegiatan.Selesai
        else -> StatusKegiatan.Mendatang
    }
    return Kegiatan(
        id = id,
        namaKegiatan = namaKegiatan,
        deskripsiKegiatan = deskripsiKegiatan,
        tanggalKegiatan = tanggalKegiatan,
        waktuMulai = waktuMulai,
        waktuSelesai = waktuSelesai,
        ruangan = ruangan,
        ukm = ukmObj,
        status = statusParsed
    )
}
