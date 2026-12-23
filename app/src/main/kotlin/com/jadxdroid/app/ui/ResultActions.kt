package com.jadxdroid.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import com.jadxdroid.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal fun Context.copyText(text: String) {
    getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("JadxDroid", text))
}

/** Shares the exported ZIP, looked up in MediaStore from the relative path shown to the user. */
internal suspend fun Context.shareZip(path: String) {
    val uri = withContext(Dispatchers.IO) { findExport(path) }
    if (uri == null) {
        Toast.makeText(this, R.string.share_missing, Toast.LENGTH_LONG).show()
        return
    }
    val send = Intent(Intent.ACTION_SEND)
        .setType("application/zip")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(null, uri)
    startActivity(Intent.createChooser(send, null))
}

private fun Context.findExport(path: String): Uri? {
    val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    val selection = "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?"
    val args = arrayOf(path.substringAfterLast('/'), path.substringBeforeLast('/') + "/")
    return contentResolver.query(collection, arrayOf(MediaStore.MediaColumns._ID), selection, args, null)
        ?.use { if (it.moveToFirst()) ContentUris.withAppendedId(collection, it.getLong(0)) else null }
}
