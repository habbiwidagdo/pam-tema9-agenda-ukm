package com.agendaukm

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.agendaukm.data.KegiatanApi
import com.agendaukm.data.Sumber
import com.agendaukm.data.SumberKegiatanJaringan
import com.agendaukm.data.buatClient
import com.agendaukm.model.Kegiatan
import com.agendaukm.nav.RuteAsisten
import com.agendaukm.nav.RuteBeranda
import com.agendaukm.nav.RuteDetail
import com.agendaukm.nav.RuteForm
import com.agendaukm.nav.RuteProfil
import com.agendaukm.nav.Tab
import com.agendaukm.nav.pindahTab
import com.agendaukm.ui.DaftarScreen
import com.agendaukm.ui.DaftarViewModel
import com.agendaukm.ui.DetailViewModel
import com.agendaukm.ui.FormKegiatanScreen
import com.agendaukm.ui.LayarDetail

val TAB = listOf(
    Tab("Beranda", Icons.Default.Home, RuteBeranda),
    Tab("AI", Icons.Default.Star, RuteAsisten),
    Tab("Profil", Icons.Default.Person, RuteProfil)
)

@Composable
fun App() = MaterialTheme {
    val sumber: Sumber<Kegiatan> = remember {
        SumberKegiatanJaringan(KegiatanApi(buatClient()))
    }
    val nav = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val entry by nav.currentBackStackEntryAsState()
                TAB.forEach { tab ->
                    val routeName = tab.rute::class.qualifiedName
                    val currentRoute = entry?.destination?.route
                    val selected = currentRoute == routeName || currentRoute?.contains(tab.rute::class.simpleName ?: "") == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = { pindahTab(nav, tab.rute) },
                        icon = { Icon(tab.ikon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2563EB),
                            selectedTextColor = Color(0xFF2563EB),
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8),
                            indicatorColor = Color(0xFFDBEAFE)
                        )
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
            composable<RuteBeranda> {
                val vm = viewModel { DaftarViewModel(sumber) }
                DaftarScreen(
                    vm = vm,
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) }
                )
            }
            composable<RuteAsisten> {
                Box(modifier = Modifier.padding(16.dp)) {
                    Text("Fitur Asisten AI (Diisi di Modul 9)")
                }
            }
            composable<RuteProfil> {
                Box(modifier = Modifier.padding(16.dp)) {
                    Text("Profil & Pengaturan UKM")
                }
            }
            composable<RuteDetail> { entry ->
                val id = entry.toRoute<RuteDetail>().id
                val vm = viewModel { DetailViewModel(sumber, id) }
                val state by vm.uiState.collectAsState()
                LayarDetail(state, kembali = { nav.popBackStack() })
            }
            composable<RuteForm> {
                FormKegiatanScreen(onSimpanKlik = { nav.popBackStack() })
            }
        }
    }
}
