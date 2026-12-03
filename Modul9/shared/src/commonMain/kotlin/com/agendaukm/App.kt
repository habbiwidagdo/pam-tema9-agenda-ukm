package com.agendaukm // Deklarasi package untuk kelas utama aplikasi App

import androidx.compose.foundation.layout.Box // Mengimpor komponen tata letak Box
import androidx.compose.foundation.layout.padding // Mengimpor pengubah padding
import androidx.compose.material.icons.Icons // Mengimpor kumpulan ikon bawaan Material
import androidx.compose.material.icons.filled.Face // Mengimpor ikon Face untuk tab Asisten
import androidx.compose.material.icons.filled.Home // Mengimpor ikon Home untuk tab Beranda
import androidx.compose.material.icons.filled.Person // Mengimpor ikon Person untuk tab Profil
import androidx.compose.material3.Icon // Mengimpor komponen Icon
import androidx.compose.material3.MaterialTheme // Mengimpor tema MaterialTheme
import androidx.compose.material3.NavigationBar // Mengimpor komponen bilah navigasi bawah NavigationBar
import androidx.compose.material3.NavigationBarItem // Mengimpor item item navigasi bawah NavigationBarItem
import androidx.compose.material3.Scaffold // Mengimpor kerangka halaman Scaffold
import androidx.compose.material3.Text // Mengimpor komponen penampil teks Text
import androidx.compose.runtime.Composable // Mengimpor anotasi @Composable
import androidx.compose.runtime.collectAsState // Mengimpor collectAsState untuk mengamati StateFlow
import androidx.compose.runtime.getValue // Mengimpor getValue delegate untuk sintaks 'by'
import androidx.compose.runtime.remember // Mengimpor remember untuk menyimpan objek selama rekomendasi UI
import androidx.compose.ui.Modifier // Mengimpor Modifier
import androidx.compose.ui.unit.dp // Mengimpor satuan dp
import androidx.lifecycle.viewmodel.compose.viewModel // Mengimpor viewModel factory fungsi compose
import androidx.navigation.compose.NavHost // Mengimpor kontainer rute NavHost
import androidx.navigation.compose.composable // Mengimpor pembangun rute composable
import androidx.navigation.compose.currentBackStackEntryAsState // Mengimpor pemantau entri rute saat ini
import androidx.navigation.compose.rememberNavController // Mengimpor pembuatNavController
import androidx.navigation.toRoute // Mengimpor ekstensi parsing parameter toRoute
import com.agendaukm.data.DriverFactory // Mengimpor DriverFactory per platform
import com.agendaukm.data.SumberKegiatanOffline // Mengimpor repository SumberKegiatanOffline
import com.agendaukm.db.AgendaUKMDb // Mengimpor database buatan SQLDelight AgendaUKMDb
import com.agendaukm.nav.RuteAsisten // Mengimpor rute navigasi Asisten
import com.agendaukm.nav.RuteBeranda // Mengimpor rute navigasi Beranda
import com.agendaukm.nav.RuteDetail // Mengimpor rute navigasi Detail
import com.agendaukm.nav.RuteForm // Mengimpor rute navigasi Form
import com.agendaukm.nav.RuteProfil // Mengimpor rute navigasi Profil
import com.agendaukm.nav.Tab // Mengimpor data class Tab
import com.agendaukm.ai.AsistenAgenda
import com.agendaukm.ai.AsistenPalsu
import com.agendaukm.ui.AsistenScreen
import com.agendaukm.ui.AsistenViewModel
import com.agendaukm.nav.pindahTab // Mengimpor fungsi pembantu pindahTab
import com.agendaukm.ui.DaftarViewModel // Mengimpor DaftarViewModel
import com.agendaukm.ui.DetailViewModel // Mengimpor DetailViewModel
import com.agendaukm.ui.KegiatanFormScreen // Mengimpor komposable KegiatanFormScreen
import com.agendaukm.ui.KegiatanFormViewModel // Mengimpor KegiatanFormViewModel
import com.agendaukm.ui.LayarDaftar // Mengimpor komposable LayarDaftar
import com.agendaukm.ui.LayarDetail // Mengimpor komposable LayarDetail
import androidx.compose.runtime.DisposableEffect // Mengimpor efek siklus hidup Compose
import androidx.lifecycle.Lifecycle // Mengimpor event siklus hidup Lifecycle
import androidx.lifecycle.LifecycleEventObserver // Mengimpor pengamat perubahan siklus hidup
import androidx.lifecycle.compose.LocalLifecycleOwner // Mengimpor pemilik Lifecycle aktif saat ini
import com.agendaukm.platform.Pemberitahu // Mengimpor interface Pemberitahu dari package platform
import com.agendaukm.platform.PemberitahuPalsu // Mengimpor implementasi bawaan PemberitahuPalsu

// Daftar item tab pada bilah navigasi bawah (Beranda, Asisten, Profil)
val TAB = listOf(
    Tab("Beranda", Icons.Default.Home, RuteBeranda), // Tab 1: Beranda dengan ikon Home
    Tab("Asisten", Icons.Default.Face, RuteAsisten), // Tab 2: Asisten dengan ikon Face
    Tab("Profil", Icons.Default.Person, RuteProfil)   // Tab 3: Profil dengan ikon Person
)

// Komposable utama App yang menerima instansiasi DriverFactory sesuai platform pengguna
@Composable
fun App(
    driverFactory: DriverFactory, // Factory pembuat driver SQLDelight per platform
    pemberitahu: Pemberitahu = PemberitahuPalsu(), // Implementasi notifikasi per platform yang diberikan dari titik masuk
    asisten: AsistenAgenda = AsistenPalsu() // Implementasi AsistenAgenda per platform
) = MaterialTheme {
    // Membuat instansiasi database AgendaUKMDb satu kali dan disimpan menggunakan remember
    val db = remember { AgendaUKMDb(driverFactory.createDriver()) }

    // Membuat instansiasi repository SumberKegiatanOffline dengan injeksi database AgendaUKMDb
    val sumberOffline = remember { SumberKegiatanOffline(db) }

    // Inisialisasi controller navigasi aplikasi
    val nav = rememberNavController()

    // Kerangka tampilan aplikasi dengan bottom bar navigasi
    Scaffold(
        bottomBar = {
            // Bilah navigasi bawah yang menampilkan seluruh tab
            NavigationBar {
                // Memantau entri navigasi saat ini
                val entry by nav.currentBackStackEntryAsState()

                // Melakukan iterasi untuk setiap item tab pada bilah navigasi
                TAB.forEach { tab ->
                    // Mengambil nama rute tab
                    val routeName = tab.rute::class.qualifiedName
                    // Mengambil rute saat ini yang sedang aktif
                    val currentRoute = entry?.destination?.route

                    // Komponen item navigasi bawah
                    NavigationBarItem(
                        selected = currentRoute == routeName || currentRoute?.contains(tab.rute::class.simpleName ?: "") == true, // Menandai tab yang sedang dipilih
                        onClick = { pindahTab(nav, tab.rute) }, // Menangani event klik untuk pindah tab
                        icon = { Icon(tab.ikon, contentDescription = tab.label) }, // Menampilkan ikon tab
                        label = { Text(tab.label) } // Menampilkan teks label tab
                    )
                }
            }
        }
    ) { padding ->
        // Kontainer NavHost untuk mengatur rute perpindahan layar aplikasi
        NavHost(
            navController = nav, // NavController pengelola rute
            startDestination = RuteBeranda, // Destinasi awal saat aplikasi dibuka
            modifier = Modifier.padding(padding) // Menyesuaikan padding dari Scaffold
        ) {
            // Rute Beranda yang menampilkan daftar kegiatan dari database lokal
            composable<RuteBeranda> {
                val daftarVm = viewModel { DaftarViewModel(sumberOffline) }
                val lifecycleOwner = LocalLifecycleOwner.current // Mengamati siklus hidup layar Beranda

                // Otomatis menyegarkan data setiap kali pengguna kembali ke aplikasi (misal setelah mematikan mode pesawat)
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            daftarVm.segarkan() // Menyegarkan status jaringan & data saat layar kembali aktif
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                LayarDaftar(
                    vm = daftarVm,
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) }
                )
            }

            // Rute Asisten
            composable<RuteAsisten> {
                val asistenVm = viewModel { AsistenViewModel(asisten) }
                AsistenScreen(asistenVm = asistenVm)
            }

            // Rute Profil
            composable<RuteProfil> {
                Box(modifier = Modifier.padding(16.dp)) {
                    Text("Profil & Pengaturan UKM")
                }
            }

            // Rute Detail Kegiatan berdasarkan ID dari database lokal
            composable<RuteDetail> { entry ->
                val id = entry.toRoute<RuteDetail>().id // Mengambil parameter ID kegiatan dari rute
                val vm = viewModel { DetailViewModel(id, sumberOffline) } // Inisialisasi DetailViewModel dengan ID dan sumberOffline DB
                val state by vm.uiState.collectAsState() // Memantau state detail kegiatan
                LayarDetail(state, kembali = { nav.popBackStack() }) // Menampilkan layar detail kegiatan
            }

            // Rute Form Tambah Kegiatan dengan fitur Auto-Save Draf Form & Notifikasi Platform
            composable<RuteForm> {
                val formVm = viewModel { KegiatanFormViewModel(db, sumberOffline) } // ViewModel form & draf SQLDelight
                val asistenVm = viewModel { AsistenViewModel(asisten) }

                KegiatanFormScreen(
                    vm = formVm, // Mengoper KegiatanFormViewModel
                    asistenVm = asistenVm,
                    pemberitahu = pemberitahu, // Mengoper Pemberitahu sesuai platform (Android / Desktop)
                    onSimpanKlik = { nav.popBackStack() } // Kembali ke layar daftar setelah selesai
                )
            }
        }
    }
}
