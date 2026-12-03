package com.agendaukm.ui // Deklarasi package untuk kelas KegiatanFormViewModel

import androidx.lifecycle.ViewModel // Mengimpor ViewModel dari androidx.lifecycle
import androidx.lifecycle.viewModelScope // Mengimpor viewModelScope untuk coroutine terikat siklus hidup
import com.agendaukm.data.PenyimpananAgendaUKM // Mengimpor penyimpanan fallback PenyimpananAgendaUKM
import com.agendaukm.data.SumberKegiatanOffline // Mengimpor SumberKegiatanOffline
import com.agendaukm.db.AgendaUKMDb // Mengimpor kelas database buatan SQLDelight AgendaUKMDb
import com.agendaukm.model.Kegiatan // Mengimpor data class domain Kegiatan
import com.agendaukm.model.StatusKegiatan // Mengimpor sealed class StatusKegiatan
import com.agendaukm.model.UKM // Mengimpor data class domain UKM
import kotlinx.coroutines.FlowPreview // Mengimpor anotasi FlowPreview untuk operator debounce
import kotlinx.coroutines.flow.MutableStateFlow // Mengimpor MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow // Mengimpor asStateFlow
import kotlinx.coroutines.flow.debounce // Mengimpor operator debounce untuk penundaan penulisan draf
import kotlinx.coroutines.flow.update // Mengimpor fungsi update pada StateFlow
import kotlinx.coroutines.launch // Mengimpor fungsi launch untuk coroutine
import kotlinx.coroutines.runBlocking // Mengimpor runBlocking

// Anotasi OptIn FlowPreview karena fungsi debounce masih tergolong pratinjau API coroutines
@OptIn(FlowPreview::class)
// Class KegiatanFormViewModel yang menangani pengisian form, validasi, auto-save draf, dan restorasi draf form
class KegiatanFormViewModel(
    private val db: AgendaUKMDb? = null, // Referensi opsional ke AgendaUKMDb untuk draf form
    private val sumberOffline: SumberKegiatanOffline? = null // Referensi opsional ke SumberKegiatanOffline
) : ViewModel() {

    // State internal yang dapat diubah oleh ViewModel
    private val _uiState = MutableStateFlow(KegiatanFormUiState())

    // State yang dapat diamati UI, tetapi tidak dapat diubah langsung dari luar
    val uiState = _uiState.asStateFlow()

    // Blok inisialisasi yang mengeksekusi pemuatan draf lama & menyiapkan pemantauan auto-save draf jika db tersedia
    init {
        // Memeriksa ketersediaan database lokal sebelum menginisialisasi draf
        if (db != null) {
            // Membaca draf tersimpan dari database lokal (ID = 1) jika ada
            db.drafQueries.ambilDraf().executeAsOneOrNull()?.let { draf ->
                // Mengembalikan seluruh isian draf ke state form UI saat form baru saja dibuka
                _uiState.update {
                    it.copy(
                        namaKegiatan = draf.namaKegiatan, // Restorasi nama kegiatan
                        deskripsiKegiatan = draf.deskripsiKegiatan, // Restorasi deskripsi kegiatan
                        tanggalKegiatan = draf.tanggalKegiatan, // Restorasi tanggal kegiatan
                        waktuMulai = draf.waktuMulai, // Restorasi waktu mulai
                        waktuSelesai = draf.waktuSelesai, // Restorasi waktu selesai
                        ruangan = draf.ruangan, // Restorasi ruangan
                        namaUKM = draf.namaUKM, // Restorasi nama UKM
                        penanggungJawab = draf.penanggungJawab, // Restorasi penanggung jawab
                        kontakPerson = draf.kontakPerson // Restorasi kontak person
                    )
                }
            }

            // Meluncurkan coroutine untuk memantau perubahan form & menyimpan draf secara otomatis
            viewModelScope.launch {
                _uiState
                    .debounce(500) // Menunggu pengguna berhenti mengetik selama 500ms (setengah detik) sebelum menyimpan ke database
                    .collect { state -> // Mengumpulkan state form terbaru setelah jeda debounce
                        // Menulis atau menimpa draf form ke tabel Draf di database lokal
                        db.drafQueries.simpanDraf(
                            namaKegiatan = state.namaKegiatan, // Menyimpan teks nama kegiatan
                            deskripsiKegiatan = state.deskripsiKegiatan, // Menyimpan teks deskripsi
                            tanggalKegiatan = state.tanggalKegiatan, // Menyimpan teks tanggal
                            waktuMulai = state.waktuMulai, // Menyimpan teks waktu mulai
                            waktuSelesai = state.waktuSelesai, // Menyimpan teks waktu selesai
                            ruangan = state.ruangan, // Menyimpan teks ruangan
                            namaUKM = state.namaUKM, // Menyimpan teks nama UKM
                            penanggungJawab = state.penanggungJawab, // Menyimpan teks penanggung jawab
                            kontakPerson = state.kontakPerson // Menyimpan teks kontak person
                        )
                    }
            }
        }
    }

    // Memperbarui nama kegiatan ketika pengguna mengetik
    fun ubahNamaKegiatan(nilai: String) {
        _uiState.update {
            it.copy(namaKegiatan = nilai, pesan = null)
        }
    }

    // Memperbarui deskripsi kegiatan
    fun ubahDeskripsiKegiatan(nilai: String) {
        _uiState.update {
            it.copy(deskripsiKegiatan = nilai, pesan = null)
        }
    }

    // Memperbarui tanggal kegiatan
    fun ubahTanggalKegiatan(nilai: String) {
        _uiState.update {
            it.copy(tanggalKegiatan = nilai, pesan = null)
        }
    }

    // Memperbarui waktu mulai kegiatan
    fun ubahWaktuMulai(nilai: String) {
        _uiState.update {
            it.copy(waktuMulai = nilai, pesan = null)
        }
    }

    // Memperbarui waktu selesai kegiatan
    fun ubahWaktuSelesai(nilai: String) {
        _uiState.update {
            it.copy(waktuSelesai = nilai, pesan = null)
        }
    }

    // Memperbarui ruangan tempat kegiatan dilaksanakan
    fun ubahRuangan(nilai: String) {
        _uiState.update {
            it.copy(ruangan = nilai, pesan = null)
        }
    }

    // Memperbarui ID UKM yang dipilih pengguna
    fun ubahUKM(id: Int?) {
        _uiState.update {
            it.copy(idUKM = id, pesan = null)
        }
    }

    // Memperbarui nama UKM
    fun ubahNamaUKM(nilai: String) {
        _uiState.update {
            it.copy(namaUKM = nilai, pesan = null)
        }
    }

    // Memperbarui penanggung jawab UKM
    fun ubahPenanggungJawab(nilai: String) {
        _uiState.update {
            it.copy(penanggungJawab = nilai, pesan = null)
        }
    }

    // Memperbarui kontak person UKM
    fun ubahKontakPerson(nilai: String) {
        _uiState.update {
            it.copy(kontakPerson = nilai, pesan = null)
        }
    }

    // Memvalidasi form sebelum proses penyimpanan dimulai
    fun mulaiMenyimpan(): Boolean {
        val state = _uiState.value

        // Menolak proses penyimpanan jika masih ada kolom wajib yang kosong
        if (!state.bisaSimpan) {
            _uiState.update {
                it.copy(
                    pesan = "Lengkapi semua kolom wajib terlebih dahulu."
                )
            }
            return false
        }

        // Menandai bahwa proses penyimpanan sedang berlangsung
        _uiState.update {
            it.copy(sedangMenyimpan = true, pesan = null)
        }

        return true
    }

    // Membentuk objek Kegiatan dan menyerahkannya ke fungsi penyimpanan
    fun kirim(
        idKegiatan: Int,
        ukm: UKM?,
        simpan: (suspend (Kegiatan) -> Unit)? = null
    ): Boolean {

        // Menghentikan proses jika form belum memenuhi validasi
        if (!mulaiMenyimpan()) return false

        // Mengambil data form terbaru
        val state = _uiState.value

        // Memastikan objek UKM tersedia sebelum membentuk data Kegiatan
        if (ukm == null) {
            gagalMenyimpan("UKM yang dipilih tidak valid.") // Menampilkan pesan error jika objek UKM kosong
            return false // Menghentikan proses penyimpanan
        }

        // Mengubah data form menjadi objek Kegiatan
        val kegiatan = Kegiatan(
            id = if (idKegiatan != 0) idKegiatan else (100..999).random(), // Generate ID acak jika baru
            namaKegiatan = state.namaKegiatan.trim(),
            deskripsiKegiatan = state.deskripsiKegiatan.trim()
                .takeIf { it.isNotEmpty() },
            tanggalKegiatan = state.tanggalKegiatan.trim(),
            waktuMulai = state.waktuMulai.trim(),
            waktuSelesai = state.waktuSelesai.trim(),
            ruangan = state.ruangan.trim(),
            ukm = ukm,
            status = StatusKegiatan.Mendatang
        )

        // Menyerahkan objek kegiatan kepada fungsi penyimpanan
        return try {
            if (simpan != null) {
                runBlocking { simpan(kegiatan) }
            } else if (sumberOffline != null) {
                sumberOffline.tambahKegiatan(kegiatan)
            } else {
                PenyimpananAgendaUKM.tambah(
                    kegiatan.namaKegiatan,
                    kegiatan.deskripsiKegiatan,
                    kegiatan.tanggalKegiatan,
                    kegiatan.waktuMulai,
                    kegiatan.waktuSelesai,
                    kegiatan.ruangan,
                    kegiatan.ukm
                )
            }
            // Mengosongkan form & menghapus draf setelah penyimpanan berhasil
            selesaiMenyimpan()
            true
        } catch (e: Exception) {
            // Menampilkan pesan jika penyimpanan mengalami kegagalan
            gagalMenyimpan(
                e.message ?: "Kegiatan gagal disimpan."
            )
            false
        }
    }

    // Mengakhiri proses penyimpanan dengan menampilkan pesan kegagalan
    fun gagalMenyimpan(pesan: String) {
        _uiState.update {
            it.copy(sedangMenyimpan = false, pesan = pesan)
        }
    }

    // Mengembalikan seluruh state form ke kondisi awal & menghapus draf setelah berhasil disimpan
    fun selesaiMenyimpan() {
        // Menghapus data draf dari database lokal setelah form berhasil terkirim/tersimpan
        db?.drafQueries?.hapusDraf()

        // Resets state form kembali ke awal/kosong
        _uiState.update {
            KegiatanFormUiState()
        }
    }
}
