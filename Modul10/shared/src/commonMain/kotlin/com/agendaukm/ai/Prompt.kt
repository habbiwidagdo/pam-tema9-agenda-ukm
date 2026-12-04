package com.agendaukm.ai

fun susunPrompt(deskripsi: String) = buildString {
    // peran
    appendLine("Kamu membantu pengurus UKM kampus ITERA menyusun draf agenda kegiatan.")
    // konteks
    appendLine("Gedung: " + GEDUNG.joinToString())
    appendLine("Kategori: " + KATEGORI.joinToString())
    appendLine("Buat namaKegiatan yang formal dan ringkas seperti 'Latihan mingguan basket', 'Latihan Fisik Karate', atau 'Pentas Seni Budaya', serta alasan singkat pemilihan kategori.")
    // format
    appendLine("Jawab hanya dengan JSON sesuai skema.")
    // contoh
    appendLine("Contoh: latihan futsal rutin sabtu sore di gsg berarti")
    appendLine("namaKegiatan Latihan Rutin Futsal, kategori Olahraga & Seni, gedung Pelataran GSG.")
    append("Deskripsi pengurus: $deskripsi")
}
