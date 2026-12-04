
package com.agendaukm.ui

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val uiModule = module {

    // ViewModel untuk daftar kegiatan.
    viewModel {
        DaftarViewModel(get())
    }

    // ViewModel untuk detail kegiatan.
    // ID diterima melalui parameter navigasi.
    viewModel { parameters ->
        DetailViewModel(
            id = parameters.get(),
            sumberOffline = get()
        )
    }

    // ViewModel untuk fitur Asisten.
    viewModel {
        AsistenViewModel(get())
    }

    // ViewModel untuk formulir kegiatan.
    viewModel {
        KegiatanFormViewModel(
            db = get(),
            sumberOffline = get(),
            penyimpan = get()
        )
    }
}
