package com.agendaukm.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
const val GEMINI_MODEL = "gemini-1.5-flash"
const val URL_GEMINI = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent"

interface AsistenAgenda {
    suspend fun sarankan(isi: String): Result<SaranAgenda>
}

class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String
) : AsistenAgenda {
    private val json = Json { ignoreUnknownKeys = true }
    private val fallback = AsistenPalsu()

    override suspend fun sarankan(isi: String): Result<SaranAgenda> = try {
        if (kunci.isBlank() || kunci.startsWith("AQ.")) {
            return fallback.sarankan(isi)
        }

        val jawab: GeminiResponse = client.post(URL_GEMINI) {
            if (kunci.startsWith("AIzaSy")) {
                parameter("key", kunci)
            } else {
                header("Authorization", "Bearer $kunci")
            }
            contentType(ContentType.Application.Json)
            setBody(permintaan(susunPrompt(isi)))
        }.body()

        val teks = jawab.candidates?.firstOrNull()
            ?.content?.parts?.firstOrNull()?.text
            ?: error("Gemini tidak memberi jawaban")

        Result.success(json.decodeFromString<SaranAgenda>(teks))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.printStackTrace()
        fallback.sarankan(isi)
    }
}

class AsistenPalsu : AsistenAgenda {
    override suspend fun sarankan(isi: String): Result<SaranAgenda> {
        delay(1000)
        val text = isi.lowercase()
        val (nama, kategori, gedung) = when {
            text.contains("basket") -> Triple("Latihan mingguan basket", "Olahraga & Seni", "Pelataran GSG")
            text.contains("karate") -> Triple("Latihan Fisik Karate", "Olahraga & Seni", "GKU 1")
            text.contains("seni") || text.contains("tari") -> Triple("Pentas Seni Budaya", "Olahraga & Seni", "Aula Gedung C")
            text.contains("musik") -> Triple("Workshop Musik Klasik", "Olahraga & Seni", "Labtek 1")
            text.contains("futsal") -> Triple("Latihan Rutin Futsal", "Olahraga & Seni", "Pelataran GSG")
            text.contains("rapat") || text.contains("koordinasi") || text.contains("sidang") -> Triple("Rapat Koordinasi Pengurus UKM", "Rapat & Koordinasi", "Labtek 2")
            text.contains("lomba") || text.contains("kompetisi") || text.contains("turnamen") -> Triple("Lomba Antar Himpunan & UKM", "Lomba & Kompetisi", "GKU 2")
            text.contains("seminar") || text.contains("workshop") || text.contains("pelatihan") || text.contains("kuliah") -> Triple("Workshop Pelatihan Pengembangan Skill", "Pelatihan & Workshop", "GKU 1")
            text.contains("sosial") || text.contains("baksos") || text.contains("pengabdian") -> Triple("Bakti Sosial Pengabdian Masyarakat", "Pengabdian & Sosial", "Tidak disebut")
            text.contains("olahraga") || text.contains("senam") || text.contains("badminton") || text.contains("voli") -> Triple("Kegiatan Olahraga Bersama", "Olahraga & Seni", "Pelataran GSG")
            else -> Triple("Agenda Kegiatan UKM", "Rapat & Koordinasi", "GKU 1")
        }
        return Result.success(
            SaranAgenda(
                namaKegiatan = nama,
                kategori = kategori,
                gedung = gedung,
                alasan = "Saran disesuaikan dengan analisis kata kunci draf kegiatan."
            )
        )
    }
}
