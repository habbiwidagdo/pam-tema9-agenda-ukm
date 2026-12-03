package com.agendaukm.ai

import kotlinx.serialization.Serializable

@Serializable
data class SaranAgenda(
    val namaKegiatan: String,
    val kategori: String,
    val gedung: String,
    val alasan: String = ""
)
