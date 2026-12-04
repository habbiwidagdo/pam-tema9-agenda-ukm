
package com.agendaukm

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.agendaukm.ai.AsistenAgenda
import com.agendaukm.ai.AsistenPalsu
import com.agendaukm.data.DriverFactory
import com.agendaukm.data.dataModule
import com.agendaukm.nav.RuteAsisten
import com.agendaukm.nav.RuteBeranda
import com.agendaukm.nav.RuteDetail
import com.agendaukm.nav.RuteForm
import com.agendaukm.nav.RuteProfil
import com.agendaukm.nav.Tab
import com.agendaukm.nav.pindahTab
import com.agendaukm.platform.Pemberitahu
import com.agendaukm.platform.PemberitahuPalsu
import com.agendaukm.ui.AsistenScreen
import com.agendaukm.ui.DaftarViewModel
import com.agendaukm.ui.DetailViewModel
import com.agendaukm.ui.KegiatanFormScreen
import com.agendaukm.ui.LayarDaftar
import com.agendaukm.ui.LayarDetail
import com.agendaukm.ui.uiModule
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

val TAB = listOf(
    Tab("Beranda", Icons.Default.Home, RuteBeranda),
    Tab("Asisten", Icons.Default.Face, RuteAsisten),
    Tab("Profil", Icons.Default.Person, RuteProfil)
)

@Composable
fun App(
    driverFactory: DriverFactory,
    pemberitahu: Pemberitahu = PemberitahuPalsu(),
    asisten: AsistenAgenda = AsistenPalsu()
) {
    KoinApplication(
        application = {
            modules(
                dataModule(driverFactory, asisten),
                uiModule
            )
        }
    ) {
        MaterialTheme {
            val nav = rememberNavController()

            Scaffold(
                bottomBar = {
                    NavigationBar {
                        val entry by nav.currentBackStackEntryAsState()

                        TAB.forEach { tab ->
                            val routeName = tab.rute::class.qualifiedName
                            val currentRoute = entry?.destination?.route

                            NavigationBarItem(
                                selected = currentRoute == routeName ||
                                        currentRoute?.contains(
                                            tab.rute::class.simpleName ?: ""
                                        ) == true,
                                onClick = {
                                    pindahTab(nav, tab.rute)
                                },
                                icon = {
                                    Icon(
                                        tab.ikon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(tab.label)
                                }
                            )
                        }
                    }
                }
            ) { padding ->

                NavHost(
                    navController = nav,
                    startDestination = RuteBeranda,
                    modifier = Modifier.padding(padding)
                ) {

                    // Layar Beranda
                    composable<RuteBeranda> {
                        val daftarVm: DaftarViewModel = koinViewModel()
                        val lifecycleOwner = LocalLifecycleOwner.current

                        DisposableEffect(lifecycleOwner, daftarVm) {
                            val observer = LifecycleEventObserver { _, event ->
                                if (event == Lifecycle.Event.ON_RESUME) {
                                    daftarVm.segarkan()
                                }
                            }

                            lifecycleOwner.lifecycle.addObserver(observer)

                            onDispose {
                                lifecycleOwner.lifecycle.removeObserver(observer)
                            }
                        }

                        LayarDaftar(
                            vm = daftarVm,
                            bukaDetail = { id ->
                                nav.navigate(RuteDetail(id))
                            },
                            bukaForm = {
                                nav.navigate(RuteForm)
                            }
                        )
                    }

                    // Layar Asisten
                    composable<RuteAsisten> {
                        val asistenVm = koinViewModel<
                                com.agendaukm.ui.AsistenViewModel
                                >()

                        AsistenScreen(asistenVm = asistenVm)
                    }

                    // Layar Profil
                    composable<RuteProfil> {
                        Box(modifier = Modifier.padding(16.dp)) {
                            Text("Profil & Pengaturan UKM")
                        }
                    }

                    // Layar Detail
                    composable<RuteDetail> { entry ->
                        val id = entry.toRoute<RuteDetail>().id

                        val vm: DetailViewModel = koinViewModel(
                            parameters = { parametersOf(id) }
                        )

                        val state by vm.uiState.collectAsState()

                        LayarDetail(
                            state,
                            kembali = {
                                nav.popBackStack()
                            }
                        )
                    }

                    // Layar Form Kegiatan
                    composable<RuteForm> {
                        val formVm = koinViewModel<
                                com.agendaukm.ui.KegiatanFormViewModel
                                >()

                        val asistenVm = koinViewModel<
                                com.agendaukm.ui.AsistenViewModel
                                >()

                        KegiatanFormScreen(
                            vm = formVm,
                            asistenVm = asistenVm,
                            pemberitahu = pemberitahu,
                            onSimpanKlik = {
                                nav.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
