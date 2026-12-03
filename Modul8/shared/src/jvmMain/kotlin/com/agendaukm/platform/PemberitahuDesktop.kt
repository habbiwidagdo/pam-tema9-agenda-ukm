package com.agendaukm.platform // Mendeklarasikan package platform pada source set jvmMain (Desktop)

// Implementasi Pemberitahu untuk platform Desktop JVM dengan mencetak ke konsol
class PemberitahuDesktop : Pemberitahu {
    // Mencetak judul dan isi notifikasi ke log konsol agar alur aplikasi tetap teruji di Desktop
    override fun tampilkan(judul: String, isi: String) {
        println("[Notifikasi AgendaUKM] $judul: $isi") // Menampilkan output notifikasi ke terminal/konsol
    }
}