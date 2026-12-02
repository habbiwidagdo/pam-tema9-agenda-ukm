package com.agendaukm.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

const val BASE_URL = "https://6b102708c997849d0c5176e6.mockapi.io/api/agenda-ukm-v1/kegiatan"

class KegiatanApi(private val client: HttpClient) {
    suspend fun semua(): List<KegiatanDto> = client.get(BASE_URL).body()
    suspend fun ambil(id: Int): KegiatanDto = client.get("$BASE_URL/$id").body()
    suspend fun kirim(baru: KegiatanBaruDto): KegiatanDto = client.post(BASE_URL) {
        contentType(ContentType.Application.Json)
        setBody(baru)
    }.body()
}
