package com.agendaukm.data // Deklarasi package sumber data

import com.agendaukm.model.Kegiatan // Mengimpor model Kegiatan
import kotlinx.coroutines.flow.Flow // Mengimpor Flow untuk memantau perubahan data

// Interface sebagai kontrak sumber data daftar kegiatan
interface SumberDaftarKegiatan {

    // Mengambil dan memantau seluruh daftar kegiatan
    fun pantauSemua(): Flow<List<Kegiatan>>

    // Memperbarui data kegiatan dari sumber data
    suspend fun segarkan()
}