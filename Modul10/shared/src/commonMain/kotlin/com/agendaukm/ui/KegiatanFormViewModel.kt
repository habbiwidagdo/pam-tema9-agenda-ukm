package com.agendaukm.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agendaukm.data.PenyimpananAgendaUKM
import com.agendaukm.data.PenyimpanKegiatan
import com.agendaukm.data.SumberKegiatanOffline
import com.agendaukm.db.AgendaUKMDb
import com.agendaukm.model.Kegiatan
import com.agendaukm.model.StatusKegiatan
import com.agendaukm.model.UKM
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

// ViewModel untuk mengelola form kegiatan, validasi, penyimpanan, dan draf.
@OptIn(FlowPreview::class)
class KegiatanFormViewModel(
    // Database lokal untuk menyimpan dan memulihkan draf form.
    private val db: AgendaUKMDb? = null,

    // Repository offline untuk penyimpanan kegiatan.
    private val sumberOffline: SumberKegiatanOffline? = null,

    // Interface penyimpanan yang dapat menerima repository asli atau fake.
    // Jika tidak diberikan, gunakan sumberOffline sebagai penyimpanan.
    private val penyimpan: PenyimpanKegiatan? = sumberOffline
) : ViewModel() {

    // State internal yang dapat diperbarui oleh ViewModel.
    private val _uiState = MutableStateFlow(KegiatanFormUiState())

    // State yang dapat diamati oleh UI.
    val uiState = _uiState.asStateFlow()

    // Menginisialisasi pemulihan draf dan fitur auto-save.
    init {
        if (db != null) {

            // Memulihkan draf yang sebelumnya tersimpan di database.
            db.drafQueries.ambilDraf().executeAsOneOrNull()?.let { draf ->
                _uiState.update {
                    it.copy(
                        namaKegiatan = draf.namaKegiatan,
                        deskripsiKegiatan = draf.deskripsiKegiatan,
                        tanggalKegiatan = draf.tanggalKegiatan,
                        waktuMulai = draf.waktuMulai,
                        waktuSelesai = draf.waktuSelesai,
                        ruangan = draf.ruangan,
                        namaUKM = draf.namaUKM,
                        penanggungJawab = draf.penanggungJawab,
                        kontakPerson = draf.kontakPerson
                    )
                }
            }

            // Menyimpan perubahan form secara otomatis setelah pengguna berhenti mengetik.
            viewModelScope.launch {
                _uiState
                    .debounce(500)
                    .collect { state ->
                        db.drafQueries.simpanDraf(
                            namaKegiatan = state.namaKegiatan,
                            deskripsiKegiatan = state.deskripsiKegiatan,
                            tanggalKegiatan = state.tanggalKegiatan,
                            waktuMulai = state.waktuMulai,
                            waktuSelesai = state.waktuSelesai,
                            ruangan = state.ruangan,
                            namaUKM = state.namaUKM,
                            penanggungJawab = state.penanggungJawab,
                            kontakPerson = state.kontakPerson
                        )
                    }
            }
        }
    }

    // Memperbarui nama kegiatan.
    fun ubahNamaKegiatan(nilai: String) {
        _uiState.update {
            it.copy(namaKegiatan = nilai, pesan = null)
        }
    }

    // Memperbarui deskripsi kegiatan.
    fun ubahDeskripsiKegiatan(nilai: String) {
        _uiState.update {
            it.copy(deskripsiKegiatan = nilai, pesan = null)
        }
    }

    // Memperbarui tanggal kegiatan.
    fun ubahTanggalKegiatan(nilai: String) {
        _uiState.update {
            it.copy(tanggalKegiatan = nilai, pesan = null)
        }
    }

    // Memperbarui waktu mulai kegiatan.
    fun ubahWaktuMulai(nilai: String) {
        _uiState.update {
            it.copy(waktuMulai = nilai, pesan = null)
        }
    }

    // Memperbarui waktu selesai kegiatan.
    fun ubahWaktuSelesai(nilai: String) {
        _uiState.update {
            it.copy(waktuSelesai = nilai, pesan = null)
        }
    }

    // Memperbarui ruangan kegiatan.
    fun ubahRuangan(nilai: String) {
        _uiState.update {
            it.copy(ruangan = nilai, pesan = null)
        }
    }

    // Memperbarui ID UKM yang dipilih.
    fun ubahUKM(id: Int?) {
        _uiState.update {
            it.copy(idUKM = id, pesan = null)
        }
    }

    // Memperbarui nama UKM.
    fun ubahNamaUKM(nilai: String) {
        _uiState.update {
            it.copy(namaUKM = nilai, pesan = null)
        }
    }

    // Memperbarui nama penanggung jawab.
    fun ubahPenanggungJawab(nilai: String) {
        _uiState.update {
            it.copy(penanggungJawab = nilai, pesan = null)
        }
    }

    // Memperbarui kontak person.
    fun ubahKontakPerson(nilai: String) {
        _uiState.update {
            it.copy(kontakPerson = nilai, pesan = null)
        }
    }

    // Memvalidasi form sebelum penyimpanan dimulai.
    fun mulaiMenyimpan(): Boolean {
        val state = _uiState.value

        // Menolak penyimpanan jika kolom wajib belum lengkap.
        if (!state.bisaSimpan) {
            _uiState.update {
                it.copy(
                    pesan = "Lengkapi semua kolom wajib terlebih dahulu."
                )
            }
            return false
        }

        // Mengubah status menjadi sedang menyimpan.
        _uiState.update {
            it.copy(sedangMenyimpan = true, pesan = null)
        }

        return true
    }

    // Membentuk objek Kegiatan dan menjalankan proses penyimpanan.
    fun kirim(
        idKegiatan: Int,
        ukm: UKM?,
        simpan: (suspend (Kegiatan) -> Unit)? = null
    ): Boolean {

        // Memastikan form valid sebelum diproses.
        if (!mulaiMenyimpan()) return false

        val state = _uiState.value

        // Memastikan UKM tersedia dan ID-nya sesuai dengan pilihan pada form.
        if (ukm == null || ukm.id != state.idUKM) {
            gagalMenyimpan("UKM yang dipilih tidak valid.")
            return false
        }

        // Membentuk objek kegiatan dari isian form.
        val kegiatan = Kegiatan(
            id = if (idKegiatan != 0) idKegiatan else (100..999).random(),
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

        // Menjalankan penyimpanan dan menangani kemungkinan kegagalan.
        return try {

            // Menggunakan fungsi penyimpanan khusus jika diberikan.
            if (simpan != null) {
                runBlocking {
                    simpan(kegiatan)
                }
            }
            // Menggunakan interface penyimpanan jika tersedia.
            else if (penyimpan != null) {
                runBlocking {
                    penyimpan.simpan(kegiatan)
                }
            }
            // Menggunakan penyimpanan lama sebagai fallback.
            else {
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

            // Mengosongkan form dan menghapus draf setelah berhasil.
            selesaiMenyimpan()
            true

        } catch (e: Exception) {

            // Menampilkan pesan jika penyimpanan gagal.
            gagalMenyimpan(
                e.message ?: "Kegiatan gagal disimpan."
            )
            false
        }
    }

    // Mengakhiri proses penyimpanan dengan menampilkan pesan kegagalan.
    fun gagalMenyimpan(pesan: String) {
        _uiState.update {
            it.copy(
                sedangMenyimpan = false,
                pesan = pesan
            )
        }
    }

    // Mengembalikan form ke kondisi awal setelah penyimpanan berhasil.
    fun selesaiMenyimpan() {

        // Menghapus draf dari database jika database tersedia.
        db?.drafQueries?.hapusDraf()

        // Mengembalikan seluruh state form ke nilai awal.
        _uiState.update {
            KegiatanFormUiState()
        }
    }
}
