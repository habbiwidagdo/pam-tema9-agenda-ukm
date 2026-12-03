package com.agendaukm.platform // Mendeklarasikan package platform pada source set androidMain

import android.annotation.SuppressLint // Mengimpor anotasi untuk menekan peringatan lint izin yang sudah dicek manual
import android.content.Context // Mengimpor Context Android untuk mengakses layanan sistem
import androidx.core.app.NotificationChannelCompat // Mengimpor pembangun channel notifikasi kompatibel
import androidx.core.app.NotificationCompat // Mengimpor pembangun tampilan notifikasi kompatibel
import androidx.core.app.NotificationManagerCompat // Mengimpor pengelola notifikasi kompatibel

// Implementasi Pemberitahu khusus platform Android yang menerima Context lewat constructor
class PemberitahuAndroid(private val context: Context) : Pemberitahu {

    init {
        // Membuat channel notifikasi sekali saat objek PemberitahuAndroid diinisialisasi
        val kanal = NotificationChannelCompat.Builder(
            "agenda_ukm", // ID unik channel notifikasi agenda UKM
            NotificationManagerCompat.IMPORTANCE_DEFAULT // Tingkat kepentingan notifikasi standar
        )
            .setName("Pengingat Agenda UKM") // Nama channel yang tampil di pengaturan notifikasi HP pengguna
            .build() // Membangun objek NotificationChannelCompat
        NotificationManagerCompat.from(context).createNotificationChannel(kanal) // Mendaftarkan channel ke sistem Android
    }

    // Menampilkan notifikasi lokal ke bilah status Android jika izin notifikasi aktif
    @SuppressLint("MissingPermission") // Izin sudah diperiksa aman lewat areNotificationsEnabled()
    override fun tampilkan(judul: String, isi: String) {
        val nm = NotificationManagerCompat.from(context) // Mengambil instance NotificationManagerCompat
        if (!nm.areNotificationsEnabled()) return // Berhenti dengan aman tanpa crash jika izin notifikasi ditolak

        val notif = NotificationCompat.Builder(context, "agenda_ukm") // Menyusun notifikasi pada channel agenda_ukm
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Menetapkan ikon kecil notifikasi pada status bar
            .setContentTitle(judul) // Mengisi judul utama notifikasi
            .setContentText(isi) // Mengisi teks rincian notifikasi
            .setAutoCancel(true) // Otomatis menutup notifikasi saat diketuk pengguna
            .build() // Membangun objek Notification siap tampil

        nm.notify(judul.hashCode(), notif) // Menampilkan notifikasi ke sistem dengan ID unik dari hash judul
    }
}