package com.agendaukm.ai

import kotlinx.serialization.Serializable

@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null
)

val SKEMA_SARAN = Skema(
    "OBJECT",
    properties = mapOf(
        "namaKegiatan" to Skema("STRING"),
        "kategori" to Skema("STRING", enum = KATEGORI),
        "gedung" to Skema("STRING", enum = GEDUNG),
        "alasan" to Skema("STRING")
    ),
    required = listOf("namaKegiatan", "kategori", "gedung")
)
