package com.jadxdroid.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.jadxdroid.app.R
import com.jadxdroid.app.UiState
import com.jadxdroid.app.update.UpdateUiState

private val tabTitles = listOf(R.string.tab_decompile, R.string.tab_update)

@Composable
fun MainScreen(
    decompile: UiState,
    update: UpdateUiState,
    onPick: (Uri, Boolean) -> Unit,
    onCancel: () -> Unit,
    updateActions: UpdateActions,
) {
    // rememberSaveable keeps the selected tab and the toggle across rotation, process recreation and tab switches.
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var skipResources by rememberSaveable { mutableStateOf(false) }
    // Scaffold applies the system-bar insets, so content stays clear of bars while drawing edge-to-edge.
    Scaffold { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                tabTitles.forEachIndexed { index, title ->
                    val mark = if (tab == index) "✓ " else ""
                    Tab(
                        selected = tab == index,
                        onClick = { tab = index },
                        text = { Text(mark + stringResource(title)) },
                    )
                }
            }
            if (tab == 0) {
                DecompileTab(decompile, skipResources, { skipResources = it }, onPick, onCancel)
            } else {
                UpdateScreen(update, updateActions)
            }
        }
    }
}
