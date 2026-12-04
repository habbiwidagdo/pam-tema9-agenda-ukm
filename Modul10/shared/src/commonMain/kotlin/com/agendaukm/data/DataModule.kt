
package com.agendaukm.data

import com.agendaukm.ai.AsistenAgenda
import com.agendaukm.db.AgendaUKMDb
import org.koin.dsl.module

fun dataModule(
    driverFactory: DriverFactory,
    asisten: AsistenAgenda
) = module {

    single { driverFactory }

    single {
        AgendaUKMDb(get<DriverFactory>().createDriver())
    }

    single {
        SumberKegiatanOffline(get())
    }

    single<AsistenAgenda> {
        asisten
    }

    single<PenyimpanKegiatan> {
        get<SumberKegiatanOffline>()
    }

    single<SumberDaftarKegiatan> {
        get<SumberKegiatanOffline>() // Menghubungkan interface daftar kegiatan ke sumber data offline
    }
}
