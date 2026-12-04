package com.agendaukm.platform // Mendeklarasikan package platform pada source set androidMain

import android.Manifest // Mengimpor konstanta izin sistem Android
import android.content.Intent // Mengimpor Intent untuk berpindah ke halaman Pengaturan sistem
import android.content.pm.PackageManager // Mengimpor konstanta status hasil pemeriksaan izin
import android.net.Uri // Mengimpor Uri untuk menunjuk package aplikasi ini
import android.os.Build // Mengimpor informasi versi SDK Android perangkat
import android.provider.Settings // Mengimpor konstanta layar pengaturan detail aplikasi
import androidx.activity.compose.rememberLauncherForActivityResult // Mengimpor peluncur hasil aktivitas di Compose
import androidx.activity.result.contract.ActivityResultContracts // Mengimpor kontrak permintaan izin runtime
import androidx.compose.runtime.Composable // Mengimpor anotasi Composable
import androidx.compose.runtime.getValue // Mengimpor delegate pembacaan state
import androidx.compose.runtime.mutableStateOf // Mengimpor pembuat state mutable
import androidx.compose.runtime.remember // Mengimpor penyimpanan state lintas rekomposisi
import androidx.compose.runtime.setValue // Mengimpor delegate penulisan state
import androidx.compose.ui.platform.LocalContext // Mengimpor penyedia Context aktif di Compose
import androidx.core.content.ContextCompat // Mengimpor utilitas pengecekan izin kompatibel
import com.agendaukm.data.KonteksJaringanAndroid // Mengimpor referensi applicationContext yang sudah disimpan

// Implementasi actual permintaan izin notifikasi saat tombol ditekan di Android
@Composable
actual fun rememberPemicuNotifikasi(
    pemberitahu: Pemberitahu, // Implementasi PemberitahuAndroid
    onDitolak: () -> Unit // Callback untuk menampilkan pesan jalur ditolak di UI
): (judul: String, isi: String) -> Unit {
    val context = LocalContext.current // Mengambil Context aktif dari komposisi saat ini
    var antreanNotif by remember { mutableStateOf<Pair<String, String>?>(null) } // Menyimpan pesan notifikasi sementara saat menunggu dialog izin

    // Menyiapkan peluncur dialog izin runtime Android
    val peluncurIzin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission() // Kontrak permintaan izin tunggal
    ) { diizinkan -> // Callback Boolean hasil pilihan pengguna pada dialog izin
        if (diizinkan) { // Jika pengguna menekan Izinkan
            antreanNotif?.let { (judul, isi) -> // Mengambil judul dan isi notifikasi yang tertunda
                pemberitahu.tampilkan(judul, isi) // Menampilkan notifikasi pengingat agenda UKM
            }
        } else { // Jika pengguna menekan Jangan izinkan (ditolak)
            onDitolak() // Menjalankan jalur alternatif tanpa menghentikan penyimpanan agenda
        }
        antreanNotif = null // Mengosongkan antrean notifikasi setelah diproses
    }

    // Mengembalikan lambda yang dipanggil tepat saat tombol Simpan Agenda ditekan
    return { judul, isi ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+ wajib izin runtime POST_NOTIFICATIONS
            val sudahDiizinkan = ContextCompat.checkSelfPermission(
                context, // Context aplikasi
                Manifest.permission.POST_NOTIFICATIONS // Nama izin notifikasi Android 13+
            ) == PackageManager.PERMISSION_GRANTED // Mengecek apakah izin sudah pernah diberikan

            if (sudahDiizinkan) { // Jika izin sudah aktif sebelumnya
                pemberitahu.tampilkan(judul, isi) // Langsung tampilkan notifikasi tanpa dialog
            } else { // Jika izin belum diberikan
                antreanNotif = judul to isi // Simpan data notifikasi yang akan ditampilkan setelah diizinkan
                peluncurIzin.launch(Manifest.permission.POST_NOTIFICATIONS) // Munculkan dialog permintaan izin sistem
            }
        } else { // Android 12 ke bawah tidak memerlukan dialog izin runtime notifikasi
            pemberitahu.tampilkan(judul, isi) // Langsung tampilkan notifikasi
        }
    }
}

// Implementasi actual pembuka halaman Pengaturan detail aplikasi di Android
actual fun bukaPengaturanAplikasi() {
    val context = KonteksJaringanAndroid.appContext // Mengambil applicationContext aplikasi
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS, // Aksi membuka layar Info Aplikasi di Pengaturan
        Uri.fromParts("package", context.packageName, null) // Menargetkan package com.agendaukm
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) // Wajib ditambahkan saat memulai Activity dari applicationContext
    }
    context.startActivity(intent) // Membuka layar Pengaturan aplikasi
}