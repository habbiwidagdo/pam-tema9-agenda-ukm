package com.agendaukm.platform

import androidx.compose.runtime.Composable

@Composable
actual fun rememberPemicuNotifikasi(
    pemberitahu: Pemberitahu,
    onDitolak: () -> Unit
): (judul: String, isi: String) -> Unit {
    return { judul, isi ->
        pemberitahu.tampilkan(judul, isi)
    }
}

actual fun bukaPengaturanAplikasi() {
    // Stub for iOS
}
