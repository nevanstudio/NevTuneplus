package com.nevanstudio.nevtuneplus.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.settings.AppSettings

/** Save the selected folder only after Android retains access to it. */
internal fun saveDownloadFolderSelection(context: Context, folder: Uri) {
    val retained = runCatching {
        context.contentResolver.takePersistableUriPermission(
            folder,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
        )
    }.isSuccess
    if (retained) {
        AppSettings.setExportDownloadsFolderUri(folder.toString())
    } else {
        Toast.makeText(context, R.string.download_folder_access_failed, Toast.LENGTH_LONG).show()
    }
}
