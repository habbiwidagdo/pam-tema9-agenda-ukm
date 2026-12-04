
package com.agendaukm

import com.agendaukm.data.FakePenyimpanKegiatan
import com.agendaukm.data.SumberKegiatanPalsu
import com.agendaukm.model.Kegiatan
import com.agendaukm.model.StatusKegiatan
import com.agendaukm.model.UKM
import com.agendaukm.model.filterByStatus
import com.agendaukm.model.label
import com.agendaukm.model.ringkas
import com.agendaukm.ui.KegiatanFormUiState
import com.agendaukm.ui.KegiatanFormViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedCommonTest {
    @Test
    fun testVerifikasiTugasModul2ClassDanNullSafety() {
        // Membuat data UKM.
        val ukmBasket = UKM(
            id = 1,
            namaUKM = "ITERA Basketball",
            penanggungJawab = "Ucup",
            kontakPerson = "081234567890"
        )

        // Membuat data kegiatan.
        val kegiatanAwal = Kegiatan(
            id = 1,
            namaKegiatan = "Latihan rutin",
            deskripsiKegiatan = null,
            tanggalKegiatan = "20 Oktober 2026",
            waktuMulai = "15.00",
            waktuSelesai = "18.00",
            ruangan = "Lapangan basket",
            ukm = ukmBasket
        )

        // Menguji fungsi copy().
        val kegiatanBaru = kegiatanAwal.copy(
            deskripsiKegiatan = "Sparing antar divisi",
            status = StatusKegiatan.Berlangsung
        )

        // Memeriksa label status kegiatan.
        println("\nUJI LABEL STATUS")
        println("Status Awal: ${kegiatanAwal.status.label()}")
        println("Status Baru: ${kegiatanBaru.status.label()}")

        // Memeriksa ringkasan kegiatan.
        println("\nUJI RINGKAS KEGIATAN")
        println("Kegiatan Awal: ${kegiatanAwal.ringkas()}")
        println("Kegiatan Baru: ${kegiatanBaru.ringkas()}")

        // Memeriksa null safety.
        println("\nUJI NULL SAFETY")
        println("Deskripsi awal null: ${kegiatanAwal.deskripsiKegiatan == null}")
        println("Deskripsi baru null: ${kegiatanBaru.deskripsiKegiatan == null}")

        // Memastikan copy menghasilkan objek berbeda.
        assertFalse(kegiatanAwal === kegiatanBaru)
    }

    @Test
    fun testPantauKegiatanDenganFlowOperator() = runBlocking {
        // Membuat sumber data kegiatan palsu.
        val sumber = SumberKegiatanPalsu()
        val hasilDiterima = mutableListOf<String>()

        // Memantau kegiatan menggunakan Flow.
        sumber.pantau(id = 1)
            // Menyaring kegiatan yang bukan berstatus Mendatang.
            .filter { kegiatan ->
                kegiatan.status != StatusKegiatan.Mendatang
            }
            // Mengubah kegiatan menjadi ringkasan.
            .map { kegiatan ->
                kegiatan.ringkas()
            }
            // Mengumpulkan hasil Flow.
            .collect { ringkasanString ->
                hasilDiterima.add(ringkasanString)
            }

        // Memastikan jumlah hasil sesuai.
        assertEquals(2, hasilDiterima.size)

        // Memastikan ringkasan kegiatan sesuai.
        assertTrue(hasilDiterima[0].contains("Latihan Rutin Basket"))
    }

    @Test
    fun testFilterKegiatanBerdasarkanStatus() {
        // Membuat sumber data kegiatan palsu.
        val sumber = SumberKegiatanPalsu()

        runBlocking {
            // Mengambil satu data kegiatan.
            val kegiatan = sumber.ambil(id = 1)

            // Menyaring kegiatan berdasarkan status.
            val hasil = listOf(kegiatan)
                .filterByStatus(StatusKegiatan.Mendatang)

            // Memastikan hasil penyaringan sesuai.
            assertEquals(1, hasil.size)
            assertEquals(StatusKegiatan.Mendatang, hasil[0].status)
        }
    }

    // Menguji validasi form ketika seluruh kolom masih kosong.
    @Test
    fun testFormBelumLengkapTidakBisaDisimpan() {
        val state = KegiatanFormUiState()

        assertFalse(state.bisaSimpan)
    }

    // Menguji validasi form ketika seluruh kolom wajib sudah diisi.
    @Test
    fun testFormLengkapBisaDisimpan() {
        val state = KegiatanFormUiState(
            namaKegiatan = "Latihan Rutin",
            tanggalKegiatan = "30 Oktober 2026",
            waktuMulai = "19:00 WIB",
            waktuSelesai = "21:00 WIB",
            ruangan = "GOR ITERA",
            idUKM = 1
        )

        assertTrue(state.bisaSimpan)
    }

    // Menguji form yang tidak memiliki ID UKM.
    @Test
    fun testFormTanpaIdUKMTidakBisaDisimpan() {
        val state = KegiatanFormUiState(
            namaKegiatan = "Latihan Basket",
            tanggalKegiatan = "10 Desember 2026",
            waktuMulai = "09:00",
            waktuSelesai = "11:00",
            ruangan = "GKU 1",
            namaUKM = "UKM Basket",
            penanggungJawab = "Ucup",
            kontakPerson = "081234567890",
            idUKM = null
        )

        assertFalse(state.bisaSimpan)
    }

    // Menguji form ketika proses penyimpanan sedang berlangsung.
    @Test
    fun testFormSedangMenyimpanTidakBisaDisimpan() {
        val state = KegiatanFormUiState(
            namaKegiatan = "Latihan Basket",
            tanggalKegiatan = "10 Desember 2026",
            waktuMulai = "09:00",
            waktuSelesai = "11:00",
            ruangan = "GKU 1",
            namaUKM = "UKM Basket",
            penanggungJawab = "Ucup",
            kontakPerson = "081234567890",
            idUKM = 1,
            sedangMenyimpan = true
        )

        assertFalse(state.bisaSimpan)
    }

    // Menguji ViewModel dalam mengubah nama kegiatan.
    @Test
    fun testViewModelMengubahNamaKegiatan() {
        val viewModel = KegiatanFormViewModel()

        viewModel.ubahNamaKegiatan("Latihan Rutin Basket")

        assertEquals(
            "Latihan Rutin Basket",
            viewModel.uiState.value.namaKegiatan
        )
    }

    // Menguji penolakan proses penyimpanan ketika form kosong.
    @Test
    fun testMulaiMenyimpanMenolakFormKosong() {
        val viewModel = KegiatanFormViewModel()

        val hasil = viewModel.mulaiMenyimpan()

        assertFalse(hasil)
        assertEquals(
            "Lengkapi semua kolom wajib terlebih dahulu.",
            viewModel.uiState.value.pesan
        )
        assertFalse(viewModel.uiState.value.sedangMenyimpan)
    }

    // Menguji proses penyimpanan ketika form sudah valid.
    @Test
    fun testMulaiMenyimpanMenerimaFormValid() {
        val viewModel = KegiatanFormViewModel()

        // Mengisi seluruh kolom wajib.
        viewModel.ubahNamaKegiatan("Latihan Rutin")
        viewModel.ubahTanggalKegiatan("30 Oktober 2026")
        viewModel.ubahWaktuMulai("19:00 WIB")
        viewModel.ubahWaktuSelesai("21:00 WIB")
        viewModel.ubahRuangan("GOR ITERA")
        viewModel.ubahUKM(1)

        val hasil = viewModel.mulaiMenyimpan()

        assertTrue(hasil)
        assertTrue(viewModel.uiState.value.sedangMenyimpan)
        assertEquals(null, viewModel.uiState.value.pesan)
    }

    // Menguji penyimpanan kegiatan menggunakan fake ketika berhasil.
    @Test
    fun testKirimBerhasilMenggunakanFake() {
        val fake = FakePenyimpanKegiatan()
        val viewModel = KegiatanFormViewModel(penyimpan = fake)

        val ukm = UKM(
            id = 1,
            namaUKM = "UKM Basket",
            penanggungJawab = "Joko",
            kontakPerson = "12345678"
        )

        // Mengisi seluruh kolom wajib.
        viewModel.ubahNamaKegiatan("Latihan Rutin")
        viewModel.ubahTanggalKegiatan("2026-12-10")
        viewModel.ubahWaktuMulai("09:00")
        viewModel.ubahWaktuSelesai("11:00")
        viewModel.ubahRuangan("GOR ITERA")
        viewModel.ubahUKM(1)

        // Menjalankan proses penyimpanan.
        val hasil = viewModel.kirim(12, ukm)

        // Memastikan penyimpanan berhasil.
        assertTrue(hasil)

        // Memastikan fake menerima satu data kegiatan.
        assertEquals(1, fake.daftarTersimpan.size)

        // Memastikan nama kegiatan sesuai.
        assertEquals(
            "Latihan Rutin",
            fake.daftarTersimpan[0].namaKegiatan
        )

        // Memastikan form kembali kosong.
        assertEquals("", viewModel.uiState.value.namaKegiatan)
    }

    // Menguji penolakan penyimpanan ketika UKM tidak valid.
    @Test
    fun testKirimMenolakUKMTidakValid() = runBlocking {
        val viewModel = KegiatanFormViewModel()

        // Mengisi form.
        viewModel.ubahNamaKegiatan("Latihan Rutin")
        viewModel.ubahTanggalKegiatan("2026-11-01")
        viewModel.ubahWaktuMulai("09:00")
        viewModel.ubahWaktuSelesai("11:00")
        viewModel.ubahRuangan("Aula")
        viewModel.ubahUKM(1)

        // Membuat UKM dengan ID yang berbeda.
        val ukm = UKM(
            id = 2,
            namaUKM = "UKM Musik",
            penanggungJawab = "Rina",
            kontakPerson = "87654321"
        )

        val hasil = viewModel.kirim(12, ukm)

        assertFalse(hasil)
        assertFalse(viewModel.uiState.value.sedangMenyimpan)
        assertEquals(
            "UKM yang dipilih tidak valid.",
            viewModel.uiState.value.pesan
        )
    }

    // Menguji penyimpanan kegiatan menggunakan fake ketika gagal.
    @Test
    fun testKirimGagalMenggunakanFake() {
        val fake = FakePenyimpanKegiatan()

        // Mengaktifkan simulasi kegagalan penyimpanan.
        fake.gagalSimpan = true

        val viewModel = KegiatanFormViewModel(penyimpan = fake)

        val ukm = UKM(
            id = 1,
            namaUKM = "UKM Basket",
            penanggungJawab = "Joko",
            kontakPerson = "12345678"
        )

        // Mengisi seluruh kolom wajib.
        viewModel.ubahNamaKegiatan("Latihan Rutin")
        viewModel.ubahTanggalKegiatan("2026-12-10")
        viewModel.ubahWaktuMulai("09:00")
        viewModel.ubahWaktuSelesai("11:00")
        viewModel.ubahRuangan("GOR ITERA")
        viewModel.ubahUKM(1)

        // Menjalankan proses penyimpanan.
        val hasil = viewModel.kirim(12, ukm)

        // Memastikan penyimpanan gagal.
        assertFalse(hasil)

        // Memastikan pesan kegagalan ditampilkan.
        assertEquals(
            "Simulasi penyimpanan kegiatan gagal.",
            viewModel.uiState.value.pesan
        )

        // Memastikan status menyimpan kembali menjadi false.
        assertFalse(viewModel.uiState.value.sedangMenyimpan)

        // Memastikan data tidak masuk ke penyimpanan fake.
        assertTrue(fake.daftarTersimpan.isEmpty())
    }
}
