package com.jadxdroid.app.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.jadxdroid.app.Phase
import com.jadxdroid.app.R
import com.jadxdroid.app.UiState
import kotlinx.coroutines.launch

private val busyPhases = setOf(Phase.QUEUED, Phase.COPYING, Phase.DECOMPILING, Phase.EXPORTING)

@Composable
fun DecompileTab(
    state: UiState,
    skipResources: Boolean,
    onSkipChange: (Boolean) -> Unit,
    onPick: (Uri, Boolean) -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    var lastInput by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            lastInput = uri.toString()
            onPick(uri, skipResources)
        }
    }
    // A decompile runs for many minutes, usually with the app in the background: ask once per launch to be exempt
    // from battery optimisation so the system does not throttle or stop it, then go on to the file picker.
    var askedBattery by rememberSaveable { mutableStateOf(false) }
    val batteryExemption = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        picker.launch(arrayOf("*/*"))
    }
    val pick: () -> Unit = {
        if (askedBattery || context.isIgnoringBatteryOptimizations()) {
            picker.launch(arrayOf("*/*"))
        } else {
            askedBattery = true
            runCatching { batteryExemption.launch(context.batteryExemptionIntent()) }
                .onFailure { picker.launch(arrayOf("*/*")) }
        }
    }
    val busy = state.phase in busyPhases
    val retry: (() -> Unit)? = lastInput?.let { input -> { onPick(input.toUri(), skipResources) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(stringResource(R.string.title), style = MaterialTheme.typography.headlineSmall)
        if (state.phase != Phase.IDLE) StatusCard(state, busy, onCancel, retry)
        if (!busy) SourceCard(skipResources, onSkipChange, pick)
    }
}

@Composable
private fun SourceCard(skipResources: Boolean, onSkipChange: (Boolean) -> Unit, onPick: () -> Unit) {
    SectionCard(stringResource(R.string.source_title)) {
        Text(stringResource(R.string.subtitle))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.option_skip_resources))
                Text(stringResource(R.string.option_skip_hint), style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = skipResources, onCheckedChange = onSkipChange)
        }
        Button(onClick = onPick, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(R.string.action_pick))
        }
    }
}

@Composable
private fun StatusCard(state: UiState, busy: Boolean, onCancel: () -> Unit, onRetry: (() -> Unit)?) {
    SectionCard(stringResource(phaseLabel(state.phase))) {
        state.fileName?.let { Text(it, style = MaterialTheme.typography.titleLarge) }
        if (busy) ProgressBlock(state, onCancel)
        if (state.phase == Phase.DONE) ResultBlock(state)
        state.failure?.let { FailureBlock(it) }
        if (onRetry != null && (state.phase == Phase.FAILED || state.phase == Phase.CANCELLED)) {
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_retry))
            }
        }
    }
}

@Composable
private fun ProgressBlock(state: UiState, onCancel: () -> Unit) {
    if (state.total > 0) {
        val fraction = (state.done.toFloat() / state.total).coerceIn(0f, 1f)
        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
        val percent = (fraction * 100).toInt()
        Text(stringResource(R.string.progress_format, percent, state.done, state.total))
    } else {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }
    Text(stringResource(R.string.background_hint), style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.action_cancel))
    }
}

@Composable
private fun ResultBlock(state: UiState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Text(stringResource(R.string.result_counts, state.errors, state.warnings))
    if (state.errors > 0) {
        Text(stringResource(R.string.result_partial), color = MaterialTheme.colorScheme.error)
    }
    val path = state.resultPath ?: return
    Text(stringResource(R.string.result_path, path), style = MaterialTheme.typography.bodySmall)
    Button(onClick = { scope.launch { context.shareZip(path) } }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.action_share))
    }
    OutlinedButton(onClick = { context.copyText(path) }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.action_copy_path))
    }
}

@Composable
private fun FailureBlock(failure: String) {
    val context = LocalContext.current
    OutlinedButton(onClick = { context.copyText(failure) }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.action_copy_failure))
    }
    Text(stringResource(R.string.failure_label), style = MaterialTheme.typography.titleSmall)
    SelectionContainer {
        Text(failure, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
    }
}

private fun Context.isIgnoringBatteryOptimizations(): Boolean =
    getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)

@SuppressLint("BatteryLife")
private fun Context.batteryExemptionIntent(): Intent =
    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:$packageName".toUri())

@StringRes
private fun phaseLabel(phase: Phase): Int = when (phase) {
    Phase.IDLE -> R.string.phase_idle
    Phase.QUEUED -> R.string.phase_queued
    Phase.COPYING -> R.string.phase_copying
    Phase.DECOMPILING -> R.string.phase_decompiling
    Phase.EXPORTING -> R.string.phase_exporting
    Phase.DONE -> R.string.phase_done
    Phase.FAILED -> R.string.phase_failed
    Phase.CANCELLED -> R.string.phase_cancelled
}
