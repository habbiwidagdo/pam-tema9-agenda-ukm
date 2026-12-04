
package com.agendaukm // Deklarasi package untuk pengujian aplikasi AgendaUKM

import androidx.compose.ui.test.ExperimentalTestApi // Mengimpor anotasi untuk API pengujian Compose
import androidx.compose.ui.test.assertIsDisplayed // Memastikan komponen tampil pada layar
import androidx.compose.ui.test.assertIsNotEnabled // Memastikan tombol tidak aktif
import androidx.compose.ui.test.onNodeWithText // Mencari komponen berdasarkan teks
import androidx.compose.ui.test.onNodeWithContentDescription // Mencari komponen berdasarkan deskripsi
import androidx.compose.ui.test.performClick // Menjalankan aksi klik pada komponen UI
import androidx.compose.ui.test.v2.runComposeUiTest // Mengimpor API UI Testing Compose versi 2
import com.agendaukm.ai.FakeAsistenAgenda // Mengimpor fake Asisten AI
import com.agendaukm.data.FakeSumberDaftarKegiatan // Mengimpor fake sumber data daftar kegiatan
import com.agendaukm.ui.AsistenScreen // Mengimpor layar Asisten AI
import com.agendaukm.ui.AsistenViewModel // Mengimpor ViewModel Asisten AI
import com.agendaukm.ui.LayarDaftar // Mengimpor layar daftar kegiatan
import com.agendaukm.ui.DaftarViewModel // Mengimpor ViewModel daftar kegiatan
import com.agendaukm.ui.KegiatanFormScreen // Mengimpor layar form kegiatan
import com.agendaukm.ui.KegiatanFormViewModel // Mengimpor ViewModel form kegiatan
import kotlin.test.Test // Mengimpor anotasi pengujian Kotlin
import kotlin.test.assertTrue // Memastikan kondisi bernilai benar

class AgendaUKMUiTest {

    // Menguji apakah komponen utama pada layar Asisten AI berhasil ditampilkan
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testAsistenScreenMenampilkanKomponenUtama() = runComposeUiTest {

        val fakeAsisten = FakeAsistenAgenda() // Membuat fake Asisten AI
        val asistenVm = AsistenViewModel(fakeAsisten) // Membuat ViewModel dengan fake Asisten AI

        setContent {
            AsistenScreen(
                asistenVm = asistenVm // Mengirim ViewModel secara langsung ke layar
            )
        }

        onNodeWithText("Asisten AI Kegiatan UKM").assertIsDisplayed() // Memastikan judul tampil
        onNodeWithText("Deskripsi / Rencana Kegiatan UKM").assertIsDisplayed() // Memastikan kolom deskripsi tampil
        onNodeWithText("Minta Saran AI").assertIsDisplayed() // Memastikan tombol AI tampil
        onNodeWithText("Minta Saran AI").assertIsNotEnabled() // Memastikan tombol belum aktif
    }

    // Menguji apakah layar daftar kegiatan dan tombol tambah berhasil ditampilkan
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testLayarDaftarMenampilkanKomponen() = runComposeUiTest {

        val fakeSumber = FakeSumberDaftarKegiatan() // Membuat fake sumber data daftar kegiatan
        val daftarVm = DaftarViewModel(fakeSumber) // Membuat ViewModel dengan fake sumber data

        var tombolTambahDiklik = false // Menyimpan status klik tombol tambah

        setContent {
            LayarDaftar(
                vm = daftarVm, // Mengirim ViewModel secara langsung ke layar
                bukaDetail = {}, // Callback detail tidak digunakan dalam pengujian
                bukaForm = { tombolTambahDiklik = true } // Menandai ketika tombol tambah diklik
            )
        }

        onNodeWithContentDescription("Buat kegiatan baru").assertIsDisplayed() // Memastikan tombol tambah tampil
        onNodeWithContentDescription("Buat kegiatan baru").performClick() // Menekan tombol tambah

        assertTrue(tombolTambahDiklik) // Memastikan callback tombol tambah berhasil dijalankan
    }

    // Menguji apakah komponen utama pada form tambah kegiatan berhasil ditampilkan
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun testKegiatanFormMenampilkanKomponenUtama() = runComposeUiTest {

        val fakeAsisten = FakeAsistenAgenda() // Membuat fake Asisten AI
        val formVm = KegiatanFormViewModel() // Membuat ViewModel form tanpa database asli
        val asistenVm = AsistenViewModel(fakeAsisten) // Membuat ViewModel Asisten AI dengan Fake

        setContent {
            KegiatanFormScreen(
                vm = formVm, // Mengirim ViewModel form secara langsung
                asistenVm = asistenVm, // Mengirim ViewModel Asisten AI secara langsung
                onSimpanKlik = {} // Callback kembali ke daftar tidak digunakan dalam pengujian
            )
        }

        onNodeWithText("Form Tambah Kegiatan").assertIsDisplayed() // Memastikan judul form tampil
        onNodeWithText("Nama Kegiatan").assertIsDisplayed() // Memastikan kolom nama kegiatan tampil
        onNodeWithText("Deskripsi").assertIsDisplayed() // Memastikan kolom deskripsi tampil
        onNodeWithText("Tanggal").assertIsDisplayed() // Memastikan kolom tanggal tampil
    }
}
