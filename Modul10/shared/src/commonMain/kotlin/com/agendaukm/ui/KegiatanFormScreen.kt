package com.agendaukm.ui // Deklarasi package untuk komponen antarmuka pengguna (UI)

import androidx.compose.foundation.layout.Arrangement // Mengimpor pengaturan jarak antar elemen tata letak
import androidx.compose.foundation.layout.Column // Mengimpor tata letak vertikal Column
import androidx.compose.foundation.layout.Row // Mengimpor tata letak horizontal Row
import androidx.compose.foundation.layout.fillMaxWidth // Mengimpor pengubah lebar penuh layar
import androidx.compose.foundation.layout.padding // Mengimpor pengubah jarak tepi (padding)
import androidx.compose.foundation.rememberScrollState // Mengimpor penyimpan posisi gulir layar
import androidx.compose.foundation.verticalScroll // Mengimpor pengubah agar layar dapat digulir secara vertikal
import androidx.compose.material3.Button // Mengimpor tombol utama Material 3
import androidx.compose.material3.OutlinedButton // Mengimpor tombol sekunder bergaris tepi Material 3
import androidx.compose.material3.OutlinedTextField // Mengimpor kotak input teks dengan garis tepi
import androidx.compose.material3.Text // Mengimpor komponen penampil teks
import androidx.compose.material3.TextButton // Mengimpor tombol teks ringan untuk aksi Buka Pengaturan
import androidx.compose.runtime.Composable // Mengimpor anotasi @Composable
import androidx.compose.runtime.collectAsState // Mengimpor pengamat StateFlow menjadi State Compose
import androidx.compose.runtime.getValue // Mengimpor delegate pembacaan nilai state ('by')
import androidx.compose.runtime.mutableStateOf // Mengimpor pembuat state yang dapat berubah nilainya
import androidx.compose.runtime.remember // Mengimpor penyimpanan state agar bertahan saat rekomposisi UI
import androidx.compose.runtime.setValue // Mengimpor delegate penulisan nilai state ('by')
import androidx.compose.ui.Alignment // Mengimpor pengaturan perataan elemen di dalam Row/Column
import androidx.compose.ui.Modifier // Mengimpor Modifier untuk mengatur tata letak komponen
import androidx.compose.ui.graphics.Color // Mengimpor Color untuk menentukan warna teks indikator status
import androidx.compose.ui.unit.dp // Mengimpor satuan jarak dp
import org.koin.compose.viewmodel.koinViewModel // Mengimpor koinViewModel untuk mengambil ViewModel melalui dependency injection Koin
import com.agendaukm.model.UKM // Mengimpor data class domain UKM
import com.agendaukm.platform.Pemberitahu // Mengimpor kontrak interface notifikasi lintas platform
import com.agendaukm.platform.PemberitahuPalsu // Mengimpor implementasi notifikasi bawaan untuk pratinjau/pengujian
import com.agendaukm.platform.bukaPengaturanAplikasi // Mengimpor fungsi expect pembuka Pengaturan aplikasi
import com.agendaukm.platform.rememberPemicuNotifikasi // Mengimpor fungsi expect peminta izin dan pemicu notifikasi
// Layar form tambah kegiatan yang menggunakan ViewModel dari Koin

@Composable
fun KegiatanFormScreen(
    vm: KegiatanFormViewModel = koinViewModel(), // Mengambil KegiatanFormViewModel yang sudah didaftarkan pada UiModule
    asistenVm: AsistenViewModel = koinViewModel(), // Mengambil AsistenViewModel yang sudah didaftarkan pada UiModule
    pemberitahu: Pemberitahu = PemberitahuPalsu(), // Menggunakan implementasi pemberitahuan sesuai platform
    onSimpanKlik: () -> Unit // Callback untuk kembali ke layar daftar setelah penyimpanan
) {
    val state by vm.uiState.collectAsState() // Memantau perubahan state form dari ViewModel secara real-time
    var izinNotifDitolak by remember { mutableStateOf(false) } // Menyimpan status apakah izin notifikasi ditolak pengguna
    var agendaTersimpan by remember { mutableStateOf(false) } // Menyimpan status apakah agenda sudah berhasil masuk database
    var drafCatatan by remember { mutableStateOf("") } // Menyimpan teks catatan yang akan digunakan sebagai masukan untuk Asisten AI
    val stateAsisten by asistenVm.ui.collectAsState() // Memantau perubahan status Asisten AI dari ViewModel

    // Menyiapkan pemicu permintaan izin dan penampilan notifikasi saat tombol Simpan ditekan
    val picuNotifikasi = rememberPemicuNotifikasi(
        pemberitahu = pemberitahu, // Meneruskan implementasi Pemberitahu (Android / Desktop / Palsu)
        onDitolak = { izinNotifDitolak = true } // Menandai status ditolak agar jalur alternatif tampil di layar
    )

    Column(
        modifier = Modifier
            .padding(16.dp) // Memberi jarak tepi 16 dp di sekeliling form
            .verticalScroll(rememberScrollState()), // Mengizinkan layar form digulir ke bawah
        verticalArrangement = Arrangement.spacedBy(12.dp) // Memberi jarak 12 dp antar kotak isian
    ) {
        Text(text = "Form Tambah Kegiatan", modifier = Modifier.padding(bottom = 8.dp)) // Judul halaman form

        // Kotak isian nama kegiatan
        KolomTeks(
            label = "Nama Kegiatan", // Label kotak isian
            value = state.namaKegiatan, // Nilai teks saat ini dari state
            onValueChange = vm::ubahNamaKegiatan // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian deskripsi kegiatan
        KolomTeks(
            label = "Deskripsi", // Label kotak isian
            value = state.deskripsiKegiatan, // Nilai teks saat ini dari state
            onValueChange = vm::ubahDeskripsiKegiatan // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian tanggal pelaksanaan kegiatan
        KolomTeks(
            label = "Tanggal", // Label kotak isian
            value = state.tanggalKegiatan, // Nilai teks saat ini dari state
            onValueChange = vm::ubahTanggalKegiatan // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian waktu mulai kegiatan
        KolomTeks(
            label = "Waktu Mulai", // Label kotak isian
            value = state.waktuMulai, // Nilai teks saat ini dari state
            onValueChange = vm::ubahWaktuMulai // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian waktu selesai kegiatan
        KolomTeks(
            label = "Waktu Selesai", // Label kotak isian
            value = state.waktuSelesai, // Nilai teks saat ini dari state
            onValueChange = vm::ubahWaktuSelesai // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian ruangan atau lokasi kegiatan
        KolomTeks(
            label = "Ruangan / Lokasi", // Label kotak isian
            value = state.ruangan, // Nilai teks saat ini dari state
            onValueChange = vm::ubahRuangan // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian nama UKM penyelenggara
        KolomTeks(
            label = "Nama UKM", // Label kotak isian
            value = state.namaUKM, // Nilai teks saat ini dari state
            onValueChange = vm::ubahNamaUKM // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian nama penanggung jawab kegiatan
        KolomTeks(
            label = "Penanggung Jawab", // Label kotak isian
            value = state.penanggungJawab, // Nilai teks saat ini dari state
            onValueChange = vm::ubahPenanggungJawab // Mengirim perubahan ketikan ke ViewModel
        )

        // Kotak isian nomor atau kontak person kegiatan
        KolomTeks(
            label = "Kontak Person", // Label kotak isian
            value = state.kontakPerson, // Nilai teks saat ini dari state
            onValueChange = vm::ubahKontakPerson // Mengirim perubahan ketikan ke ViewModel
        )

        // Bagian Asisten AI
        OutlinedTextField(
            value = drafCatatan,
            onValueChange = { drafCatatan = it },
            label = { Text("Draf catatan kegiatan (opsional untuk Saran AI)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { asistenVm.minta(drafCatatan) },
            enabled = drafCatatan.isNotBlank() && stateAsisten != AsistenUiState.Memuat
        ) {
            Text(if (stateAsisten == AsistenUiState.Memuat) "Meminta saran..." else "Minta saran AI")
        }

        when (val s = stateAsisten) {
            is AsistenUiState.Saran -> {
                KartuSaran(
                    saran = s.isi,
                    onPakai = {
                        vm.ubahNamaKegiatan(s.isi.namaKegiatan)
                        vm.ubahRuangan(s.isi.gedung)
                        asistenVm.abaikan()
                    },
                    onAbaikan = { asistenVm.abaikan() }
                )
            }
            is AsistenUiState.Gagal -> {
                Text(text = s.pesan, color = Color.Red)
            }
            else -> Unit
        }

        // Tombol utama untuk menyimpan kegiatan sekaligus meminta izin & memunculkan notifikasi
        Button(
            onClick = {
                val judulAgenda = state.namaKegiatan // Menyimpan sementara judul agenda sebelum form dikosongkan
                val ukmPilihan = UKM(
                    id = state.idUKM ?: 1, // Menggunakan ID UKM dari state atau default 1
                    namaUKM = state.namaUKM.ifBlank { "UKM" }, // Menggunakan nama UKM atau default "UKM"
                    penanggungJawab = state.penanggungJawab.ifBlank { "Penanggung Jawab" }, // Nama penanggung jawab
                    kontakPerson = state.kontakPerson.ifBlank { "-" } // Kontak person UKM
                )

                // Menyimpan data kegiatan ke database lokal (tetap berjalan meskipun izin notifikasi ditolak)
                if (vm.kirim(idKegiatan = 0, ukm = ukmPilihan)) {
                    agendaTersimpan = true // Menandai bahwa data agenda sudah aman tersimpan di database
                    picuNotifikasi(
                        "Agenda UKM Tersimpan", // Judul notifikasi lokal
                        "Kegiatan \"$judulAgenda\" berhasil ditambahkan ke jadwal UKM." // Isi pesan notifikasi
                    )
                }
            },
            enabled = state.bisaSimpan // Mengunci tombol jika kolom wajib belum lengkap
        ) {
            Text(if (state.sedangMenyimpan) "Menyimpan..." else "Simpan Kegiatan") // Teks tombol dinamis
        }

        // Jalur alternatif saat izin notifikasi ditolak: agenda tetap tersimpan & tersedia tombol Buka Pengaturan
        if (izinNotifDitolak) {
            Row(
                modifier = Modifier.fillMaxWidth(), // Memenuhi lebar layar form
                verticalAlignment = Alignment.CenterVertically // Meratakan teks dan tombol secara vertikal
            ) {
                Text(
                    text = "Izin notifikasi dimatikan. Agenda tetap tersimpan dan bisa dilihat di layar daftar.", // Penjelasan spesifik
                    modifier = Modifier.weight(1f) // Mengambil sisa ruang lebar sebelum tombol pengaturan
                )
                TextButton(onClick = { bukaPengaturanAplikasi() }) { // Membuka layar Info Aplikasi di Pengaturan HP
                    Text("Buka Pengaturan") // Label tombol sesuai panduan Modul 8
                }
            }
        }

        // Menampilkan konfirmasi simpan dan tombol kembali ke daftar setelah agenda berhasil disimpan
        if (agendaTersimpan) {
            Text(
                text = "Agenda berhasil disimpan ke daftar kegiatan.", // Konfirmasi bahwa penyimpanan lokal sukses
                color = Color(0xFF2E7D32) // Warna hijau sebagai penanda berhasil
            )
            Button(onClick = onSimpanKlik) { // Kembali ke layar daftar kegiatan saat diketuk
                Text("Kembali ke Daftar") // Label tombol navigasi kembali
            }
        }

        // Tombol batal untuk kembali ke layar daftar tanpa menyimpan perubahan baru
        OutlinedButton(
            onClick = onSimpanKlik // Memanggil callback kembali ke layar daftar
        ) {
            Text("Batal") // Label tombol batal
        }

        // Menampilkan pesan kendala berwarna merah jika validasi form gagal
        state.pesan?.let { pesanError ->
            Text(text = pesanError, color = Color.Red) // Menampilkan teks galat dari ViewModel
        }
    }
}
