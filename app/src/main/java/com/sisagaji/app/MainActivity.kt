package com.sisagaji.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sisagaji.app.data.TransactionEntity
import com.sisagaji.app.ui.MainViewModel
import com.sisagaji.app.ui.components.AddEditTransactionSheet
import com.sisagaji.app.ui.screens.HistoryScreen
import com.sisagaji.app.ui.screens.HomeScreen
import com.sisagaji.app.ui.screens.StatsScreen
import com.sisagaji.app.ui.theme.SisaGajiTheme

enum class AppDestination(val label: String, val icon: ImageVector) {
    BERANDA("Beranda", Icons.Rounded.Home),
    RIWAYAT("Riwayat", Icons.Rounded.History),
    STATISTIK("Statistik", Icons.Rounded.BarChart)
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SisaGajiTheme {
                val windowSizeClass = calculateWindowSizeClass(this)
                SisaGajiApp(widthSizeClass = windowSizeClass.widthSizeClass)
            }
        }
    }
}

@Composable
fun SisaGajiApp(
    widthSizeClass: WindowWidthSizeClass,
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentDestination by remember { mutableStateOf(AppDestination.BERANDA) }
    var showSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    val useNavigationRail = widthSizeClass != WindowWidthSizeClass.Compact

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        bottomBar = {
            if (!useNavigationRail) {
                NavigationBar {
                    AppDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination == destination,
                            onClick = { currentDestination = destination },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransaction = null
                    showSheet = true
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Tambah Transaksi"
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavigationRail) {
                NavigationRail {
                    AppDestination.entries.forEach { destination ->
                        NavigationRailItem(
                            selected = currentDestination == destination,
                            onClick = { currentDestination = destination },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (currentDestination) {
                    AppDestination.BERANDA -> HomeScreen(
                        uiState = uiState,
                        onEditTransaction = {
                            editingTransaction = it
                            showSheet = true
                        },
                        onDeleteTransaction = { viewModel.deleteTransaction(it) }
                    )

                    AppDestination.RIWAYAT -> HistoryScreen(
                        uiState = uiState,
                        onFilterChange = { viewModel.setFilter(it) },
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        onEditTransaction = {
                            editingTransaction = it
                            showSheet = true
                        },
                        onDeleteTransaction = { viewModel.deleteTransaction(it) }
                    )

                    AppDestination.STATISTIK -> StatsScreen(uiState = uiState)
                }
            }
        }
    }

    if (showSheet) {
        AddEditTransactionSheet(
            existingTransaction = editingTransaction,
            onDismiss = { showSheet = false },
            onSave = { title, amount, type, category, note ->
                viewModel.saveTransaction(
                    id = editingTransaction?.id ?: 0L,
                    title = title,
                    amount = amount,
                    type = type,
                    category = category,
                    note = note
                )
                showSheet = false
            }
        )
    }
}
