package com.syd.qcpocket.maluku

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import com.syd.qcpocket.maluku.data.QcModule
import com.syd.qcpocket.maluku.data.RksRepository
import com.syd.qcpocket.maluku.ui.screens.CalculatorScreens
import com.syd.qcpocket.maluku.ui.screens.HomeScreen
import com.syd.qcpocket.maluku.ui.screens.ModuleDetailScreen
import com.syd.qcpocket.maluku.ui.screens.ModulesScreen
import com.syd.qcpocket.maluku.ui.screens.RfiScreen
import com.syd.qcpocket.maluku.ui.screens.TablesScreen
import com.syd.qcpocket.maluku.ui.theme.LocalNotionColors
import com.syd.qcpocket.maluku.ui.theme.QCPocketMalukuTheme

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Beranda", Icons.Rounded.Home),
    MODULES("Modul", Icons.AutoMirrored.Rounded.MenuBook),
    RFI("RFI", Icons.Rounded.WarningAmber),
    TABLES("Tabel", Icons.Rounded.TableChart),
    CALC("Hitung", Icons.Rounded.Calculate)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = RksRepository(applicationContext)
        val db = repository.loadDatabase()

        setContent {
            var darkTheme by remember { mutableStateOf(false) }

            DisposableEffect(darkTheme) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
                onDispose {}
            }

            QCPocketMalukuTheme(darkTheme = darkTheme) {
                QcPocketMalukuApp(
                    db = db,
                    darkTheme = darkTheme,
                    onToggleTheme = { darkTheme = !darkTheme },
                    onExitApp = { finish() }
                )
            }
        }
    }
}

@Composable
private fun QcPocketMalukuApp(
    db: com.syd.qcpocket.maluku.data.RksDatabase,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedModule by remember { mutableStateOf<QcModule?>(null) }
    var filterDivision by remember { mutableStateOf<String?>(null) }
    var rfiSeverity by remember { mutableStateOf<String?>(null) }
    var rfiQuery by remember { mutableStateOf<String?>(null) }
    var lastBackPressMs by remember { mutableLongStateOf(0L) }

    // Smart back navigation + double-back-press exit confirmation
    BackHandler {
        when {
            selectedModule != null -> selectedModule = null
            currentTab != AppTab.HOME -> {
                currentTab = AppTab.HOME
                filterDivision = null
                rfiSeverity = null
                rfiQuery = null
            }
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs < 2000L) {
                    onExitApp()
                } else {
                    lastBackPressMs = now
                    Toast.makeText(context, "Tekan kembali sekali lagi untuk keluar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (selectedModule == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = LocalNotionColors.current.slate
                ) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = {
                                if (tab != AppTab.MODULES) filterDivision = null
                                if (tab != AppTab.RFI) {
                                    rfiSeverity = null
                                    rfiQuery = null
                                }
                                currentTab = tab
                            },
                            icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val detailMod = selectedModule
            if (detailMod != null) {
                ModuleDetailScreen(
                    module = detailMod,
                    onBack = { selectedModule = null },
                    onOpenRfiId = { id ->
                        selectedModule = null
                        rfiSeverity = "Semua"
                        rfiQuery = id
                        currentTab = AppTab.RFI
                    }
                )
            } else {
                when (currentTab) {
                    AppTab.HOME -> HomeScreen(
                        db = db,
                        darkTheme = darkTheme,
                        onToggleTheme = onToggleTheme,
                        onOpenDivision = { div ->
                            filterDivision = div
                            currentTab = AppTab.MODULES
                        },
                        onOpenRfi = { sev ->
                            rfiSeverity = sev ?: "Semua"
                            rfiQuery = ""
                            currentTab = AppTab.RFI
                        },
                        onOpenCalculators = { currentTab = AppTab.CALC }
                    )
                    AppTab.MODULES -> ModulesScreen(
                        db = db,
                        initialDivision = filterDivision,
                        onSelectModule = { selectedModule = it }
                    )
                    AppTab.RFI -> RfiScreen(
                        db = db,
                        initialSeverity = rfiSeverity,
                        initialQuery = rfiQuery
                    )
                    AppTab.TABLES -> TablesScreen(db = db)
                    AppTab.CALC -> CalculatorScreens()
                }
            }
        }
    }
}
