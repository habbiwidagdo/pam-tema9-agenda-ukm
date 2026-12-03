# pam-tema9-agenda-ukm

## Nomor & Nama Tema
- **Nomor tema:** 9
- **Nama tema:** Agenda kegiatan UKM

## Nama dan NIM Anggota Kelompok
- Arsa Salsabila (NIM 123140108) - Ketua
- Habbi Widagdo (NIM 123140204)
- Afifa Aulia (NIM 123140073)
- Najlatika (NIM 123140078)

## Praktikum 1

Tugas Praktikum Minggu 1 mencakup implementasi dasar Kotlin Multiplatform (KMP) dengan ketentuan sebagai berikut:
- **Judul Aplikasi:** Mengubah nama/judul aplikasi menjadi nama tema, yaitu **AgendaUKM**.
- **Implementasi Expect & Actual:** Menampilkan nama platform secara dinamis menggunakan mekanisme `expect` dan `actual` untuk memanggil informasi spesifik platform.
- **Multi-Platform Support:** Aplikasi berhasil dijalankan dan dites pada 2 platform target:
    1. **Desktop (JVM)**
    2. **Android**

### Hasil Pengujian Aplikasi

| Tampilan Aplikasi di Desktop | Tampilan Aplikasi di Android | 
|:----------------------------:|:----------------------------:| 
|   ![Android](img/android.png)   |   ![Desktop](img/desktopp.png)    | 

## Praktikum 2

Tugas Praktikum Minggu 2 mencakup penerapan Kotlin dasar lanjutan, data class, null safety, extension function, serta pengolahan data menggunakan Coroutines dan Flow.

- **Data Class:** Membuat dan mengelola data UKM serta kegiatan menggunakan `data class`.
- **Copy dan Null Safety:** Menggunakan fungsi `copy()` untuk membuat objek baru dan menangani nilai `null`.
- **Extension Function:** Menggunakan fungsi `label()` untuk membaca status kegiatan dan `ringkas()` untuk menghasilkan ringkasan kegiatan.
- **Coroutines dan Flow:** Menggunakan operator `filter`, `map`, dan `collect` untuk memantau serta mengolah data kegiatan.
- **Pengujian:** Menjalankan pengujian pada target JVM (Desktop) untuk memeriksa hasil implementasi.

### Hasil Pengujian Aplikasi

**Tampilan Aplikasi di Desktop**

<img src="img/desktopp.png" alt="Tampilan aplikasi di Desktop pada Praktikum 2" width="480">

**Tampilan Aplikasi di Android**

<img src="img/android.png" alt="Tampilan aplikasi di Android pada Praktikum 2" width="240">



### Hasil Pengujian Coroutines dan Flow

Pengujian dilakukan menggunakan Coroutines dan Flow untuk memantau perubahan status kegiatan. Operator `filter` digunakan untuk menyaring data kegiatan, `map` untuk mengubah data menjadi ringkasan, dan `collect` untuk menerima hasil aliran data.

### Pembagian Tugas Kelompok

| No. | Nama Anggota | Tugas |
|---|---|---|
| 1 | Afifa Aulia | Membuat data class `Kegiatan`, `UKM`, dan `StatusKegiatan`. |
| 2 | Arsa Salsabila | Membuat extension function `label()` dan `ringkas()`, serta menguji `copy()` dan null safety. |
| 3 | Habbi Widagdo | Membuat sumber data kegiatan menggunakan Coroutines dan Flow. |
| 4 | Najlatika | Menguji pengolahan data menggunakan `runBlocking`, `filter`, `map`, dan `collect`, serta menyusun dokumentasi README. |

**Output Pengujian:**

```text
Diterima dari Flow: #1 Latihan Rutin Basket | PJ: Joko
Jadwal: 10 Oktober 2026 (19:00 WIB - 21:00 WIB)
|Lokasi: GOR ITERA
Info: Latihan mingguan persiapan rekrutmen (Ada deskripsi? true)

Diterima dari Flow: #1 Latihan Rutin Basket | PJ: Joko
Jadwal: 10 Oktober 2026 (19:00 WIB - 21:00 WIB)
|Lokasi: GOR ITERA
Info: Latihan mingguan persiapan rekrutmen (Ada deskripsi? true)
```

**Status Pengujian:** Berhasil   1 pengujian dijalankan, 0 gagal, dan 0 error.

## Praktikum 3

Praktikum 3 mengimplementasikan antarmuka Agenda UKM dengan Compose Multiplatform berdasarkan pembagian tugas kelompok. Aplikasi menampilkan daftar kegiatan yang disediakan oleh `SumberKegiatanPalsu`, lengkap dengan nama kegiatan, UKM penyelenggara, jadwal, dan label status.

- **Label status:** Menampilkan `StatusKegiatan` dari Modul 2 sebagai badge berwarna dengan latar dan sudut membulat.
- **Pengolahan koleksi:** Menyediakan filter kegiatan berdasarkan status melalui extension function `filterByStatus`.
- **Kartu kegiatan:** Menampilkan informasi kegiatan dan status dalam kartu yang dapat merespons ketukan.
- **Daftar kegiatan:** Menampilkan data menggunakan `LazyColumn`, `items()`, dan key berdasarkan ID kegiatan.
- **Layar utama:** Menyusun header, daftar kegiatan, dan FloatingActionButton (FAB) dalam `Scaffold`. FAB saat ini hanya menjadi elemen kerangka antarmuka dan belum menjalankan aksi tambah kegiatan.
- **Pengujian:** Menjalankan pengujian mekanisme filter dan uji tampilan pada Desktop (JVM) serta Android.

### Hasil Pengujian Antarmuka

**Tampilan Aplikasi di Desktop**

<img src="img/dekstop-prak3.png" alt="Tampilan aplikasi di Desktop pada Praktikum 3" width="480">

**Tampilan Aplikasi di Android**

<img src="img/andro-prak3.png" alt="Tampilan aplikasi di Android pada Praktikum 3" width="240">

### Hasil Pengujian Mekanisme Filter Kegiatan

Pengujian dilakukan pada target JVM melalui `:shared:jvmTest` dan berhasil. Analisis kode menunjukkan dua mekanisme filter yang diuji:

1. Pada `testPantauKegiatanDenganFlowOperator`, Flow `pantau(id = 1)` memancarkan kegiatan dengan status Mendatang, Berlangsung, lalu Selesai. Operator `filter` membuang emisi berstatus Mendatang, `map` mengubah dua emisi yang tersisa menjadi ringkasan melalui `ringkas()`, dan `collect` mengumpulkan hasilnya. Pengujian memastikan ada dua hasil dan ringkasan memuat nama kegiatan yang diharapkan.
2. Pada `testFilterKegiatanBerdasarkanStatus`, extension function `filterByStatus(StatusKegiatan.Mendatang)` memilih hanya kegiatan yang statusnya sama persis dengan status yang diminta. Pengujian memastikan satu kegiatan terpilih dan statusnya Mendatang.

Filter berdasarkan status tersebut merupakan fungsi pengolahan koleksi yang tersedia dan diuji; layar utama saat ini masih menampilkan seluruh daftar kegiatan dan belum menyediakan kontrol filter interaktif.

### Pembagian Tugas Kelompok

#### Tugas 1 — Najlatika
- Membuat `LabelStatus.kt` untuk memvisualisasikan badge/pil dari `StatusKegiatan` menggunakan background dan `RoundedCornerShape`.
- Membuat fungsi pengolahan koleksi kegiatan berupa logika filter atau sorting. Implementasi saat ini menyediakan `filterByStatus` untuk menyaring kegiatan berdasarkan status.

#### Tugas 2 — Afifa Aulia
- Membuat `KartuKegiatan.kt`, komponen `Card` untuk menampilkan entitas `Kegiatan` beserta nama UKM dan label `StatusKegiatan` dari Modul 2, menggunakan layout `Row`, `Column`, dan `weight`.
- Menerapkan event handler lambda `onKlik: () -> Unit` agar kartu merespons ketukan.

#### Tugas 3 — Arsa Salsabila
- Memperbarui `SumberKegiatanPalsu.kt` dengan minimal 10 data dummy kegiatan yang memiliki variasi status dan UKM. Implementasi saat ini menyediakan 11 kegiatan.
- Membuat `DaftarKegiatan.kt` menggunakan `LazyColumn` dan `items()` dengan key ID untuk menampilkan daftar kartu secara efisien.

#### Tugas 4 — Habbi Widagdo
- Membuat `LayarUtama.kt` yang menyusun layar menggunakan `Scaffold`, header judul, dan FAB sebagai elemen kerangka antarmuka.
- Menghubungkan `LayarUtama` ke `App.kt`, menguji tampilan pada Desktop dan Android, serta memperbarui README dengan tangkapan layar UI.

## Praktikum 4 — Implementasi State & MVVM

Praktikum 4 mengimplementasikan arsitektur MVVM (Model-View-ViewModel) dan State Management pada aplikasi Agenda UKM sesuai panduan Modul 4 Compose Multiplatform.

### Pembagian Tugas Kelompok Modul 4

| No. | Nama Anggota | NIM | Tugas |
|---|---|---|---|
| 1 | Najlatika | 123140078 | **ViewModel & State Manager (Anggota 1):** Membuat `KegiatanFormUiState` (data class state form beserta kalkulasi properti `bisaSimpan`) dan `KegiatanFormViewModel` mengolah `MutableStateFlow` & `StateFlow`. |
| 2 | Afifa Aulia | 123140073 | **UI Form Builder (Anggota 2):** Membuat komponen stateless `KolomTeks` (`komponenUi.kt`) dan merakit antarmuka form pada `KegiatanFormScreen.kt`. |
| 3 | Arsa Salsabila | 123140108 | **Data Store Engineer (Anggota 3):** Membangun `PenyimpananAgendaUKM` berbasis Singleton `object` dan `MutableStateFlow` untuk menyimpan data kegiatan baru secara in-memory. |
| 4 | Habbi Widagdo | 123140204 | **Integrator & Documenter (Anggota 4):** Menggabungkan Layar Form dan Layar Daftar di `App.kt`, mengelola navigasi state `diForm`, mengamati data reaktif dengan `collectAsState()`, dan menyusun dokumentasi `README.md`. |

---

### Konsep State Management & MVVM yang Diterapkan

1. **Unidirectional Data Flow (Aliran Data Satu Arah):**
  - **State Turun:** Data dari `FormUiState` / `PenyimpananAgendaUKM` mengalir turun ke tampilan Composable (`KegiatanFormScreen` dan `LayarUtama`).
  - **Event Naik:** Setiap aksi pengguna (ketikan pada `KolomTeks`, klik tombol Simpan, atau klik FAB `+`) mengirimkan event naik ke ViewModel / `App.kt`.
2. **Stateless UI Component:**
  - `KolomTeks` tidak menyimpan state sendiri (`remember`), melainkan menerima `value` dan melaporkan perubahan via callback `onValueChange`.
3. **Penyimpanan State Terpisah (ViewModel & StateFlow):**
  - Menggunakan `StateFlow` dan `ViewModel` agar data form tidak hilang saat terjadi rotasi layar (Configuration Change).
  - Properti `bisaSimpan` dihitung secara dinamis dari kelengkapan kolom input tanpa perlu menyimpan variabel terpisah.

---

### Hasil Pengujian Aplikasi (Checkpoint Minggu 4)

#### Tampilan Mobile

| Tambah Kegiatan |                      Daftar Kegiatan                      |
| :---: |:---------------------------------------------------------:|
|<img src="img/mobile-4-TambahKegiatan.png" width="250" /> | <img src="img/mobile-4-DaftarKegiatan.png" width="250" /> |

---

#### Tampilan Desktop

| Tambah Kegiatan | Daftar Kegiatan |
| :---: | :---: |
| ![Tambah Kegiatan Desktop](img/desktop-4-TambahKegiatan.png) | ![Daftar Kegiatan Desktop](img/desktop-4-DaftarKegiatan.png) |

**Panduan Pengujian UI:**
1. Klik tombol **`+` (FAB)** pada layar utama untuk membuka Form Tambah Kegiatan.
2. Isi kolom isian (Nama Kegiatan, Deskripsi, Tanggal, Waktu, Ruangan).
3. Perhatikan tombol **Simpan Kegiatan** otomatis aktif ketika semua field wajib terisi.
4. Klik **Simpan Kegiatan**, aplikasi akan secara otomatis kembali ke layar utama dan data kegiatan baru muncul pada daftar kegiatan secara reaktif.

## Praktikum 5 — Navigasi Antar Layar

Praktikum 5 mengimplementasikan sistem navigasi multi-layar menggunakan **JetBrains Navigation Compose** dengan **Rute Bertipe (Type-safe Routes)** di Compose Multiplatform untuk aplikasi **AgendaUKM**.

### Peta Navigasi 5 Layar Agenda UKM

| Rute / Layar | Deskripsi / Tujuan | Dibuka Dari |
|---|---|---|
| `RuteBeranda` | Daftar kegiatan UKM | Tab Beranda (Layar Utama) |
| `RuteAsisten` | Fitur AI / Asisten Kegiatan | Tab Asisten |
| `RuteProfil` | Profil & Pengaturan UKM | Tab Profil |
| `RuteDetail(id)` | Detail lengkap suatu kegiatan berdasarkan ID | Ketuk kartu kegiatan di daftar |
| `RuteForm` | Formulir tambah / ubah kegiatan | Tombol FAB `+` di daftar |

### Konsep Navigasi yang Diterapkan
1. **Rute Bertipe (Type-Safe Routes):** Menggunakan anotasi `@Serializable` untuk mendefinisikan rute object (`RuteBeranda`, `RuteAsisten`, `RuteProfil`, `RuteForm`) dan data class (`RuteDetail(val id: Int)`).
2. **Menu Bawah (NavigationBar):** Tiga tab utama (`Beranda`, `Asisten`, `Profil`) dengan fungsi `pindahTab` yang menerapkan `popUpTo` (berbasis `findStartDestination`), `saveState = true`, `launchSingleTop = true`, dan `restoreState = true` untuk mencegah penumpukan `back stack` saat berpindah tab.
3. **Detail Memuat Sendiri (Self-Loading Detail):** Layar detail menerima `id` kegiatan, lalu menggunakan `DetailViewModel` untuk memantau data secara reaktif dari `PenyimpananAgendaUKM` menggunakan operator `map` dan `stateIn`, menangani tiga kondisi status UI (`Memuat`, `Ada(laporan)`, dan `TidakDitemukan`).
4. **State Turun, Event Naik:** Composable layar bertindak sebagai stateless atau hanya memancarkan event navigasi (`bukaDetail`, `bukaForm`, `kembali`) ke `App.kt` yang mengontrol penuh perpindahan navigasi via `NavController`.

## Praktikum 7 — Penyimpanan Lokal dan Offline-first (Checkpoint Minggu 7)

Praktikum 7 mengimplementasikan penyimpanan lokal berbasis database SQLite menggunakan **SQLDelight 2.0.2** serta menerapkan arsitektur **Offline-First** dan **Auto-Save Draf Form** pada aplikasi **AgendaUKM**.

### Konsep Offline-First & SQLDelight yang Diterapkan

1. **Skema SQLDelight (.sq):**
   - **`Kegiatan.sq`**: Mendefinisikan tabel `KegiatanEntity` untuk menyimpan entitas kegiatan utama dan query `semua`, `byId`, `simpan`, dan `hapusSemua`.
   - **`Draf.sq`**: Mendefinisikan tabel `DrafEntity` untuk menyimpan isian draf form secara lokal dan query `simpanDraf`, `ambilDraf`, dan `hapusDraf`.
2. **Driver Multiplatform (`DriverFactory` - expect/actual):**
   - Menggunakan `AndroidSqliteDriver` untuk Android (`Context`).
   - Menggunakan `NativeSqliteDriver` untuk iOS.
   - Menggunakan `JdbcSqliteDriver` untuk Desktop / JVM (`agendaukm.db`).
3. **Arsitektur Offline-First (`SumberKegiatanOffline`):**
   - Database lokal dijadikan sebagai **Single Source of Truth** (sumber utama kebenaran).
   - Tampilan UI mengamati database lokal secara reaktif menggunakan `Flow` (`asFlow().mapToList()`).
   - Fungsi `segarkan()` mengambil data dari jaringan/mock terlebih dahulu, lalu memperbarui database lokal di dalam `db.transaction`.
   - Apabila koneksi internet terputus atau dalam **Mode Pesawat**, exception ditangkap dan data lokal terakhir tetap tampil lengkap di layar.
4. **Indikator Banner Mode Pesawat / Offline:**
   - `DaftarViewModel` menangkap kegagalan penyegaran data dan menampilkan pesan `"Offline. Menampilkan data terakhir."` beserta tombol *"Coba lagi"* di bagian atas `LayarDaftar`.
5. **Auto-Save & Restorasi Draf Form:**
   - `KegiatanFormViewModel` membaca draf tersimpan dari tabel `Draf` saat layar form dibuka dan mengembalikan isian form secara otomatis.
   - Perubahan isian form dipantau dengan `debounce(500)` untuk menyimpan draf ke database lokal tanpa membebani I/O per ketikan.
   - Draf dihapus otomatis dari database (`hapusDraf()`) begitu kegiatan berhasil disimpan/dikirim.

---

### Hasil Pengujian Aplikasi (Praktikum Minggu 7)

#### 1. Tampilan Mode Pesawat / Offline (Menampilkan Data Terakhir & Banner Offline)

| Tampilan Android (Mode Pesawat) |
| :---: | 
| <img src="img/prak7-offline-android.png" width="250" alt="Tampilan Mode Pesawat Android" /> | <img src="img/prak7-offline-desktop.png" width="480" alt="Tampilan Mode Pesawat Desktop" /> |

#### 2. Tampilan Auto-Save & Restorasi Draf Form (Terisi Otomatis Saat Dibuka Ulang)

| Draf Form Tersimpan di Android | Draf Form Tersimpan di Desktop |
| :---: | :---: |
| <img src="img/prak7-draf-android.png" width="250" alt="Draf Form Android" /> | <img src="img/prak7-draf-desktop.png" width="480" alt="Draf Form Desktop" /> |