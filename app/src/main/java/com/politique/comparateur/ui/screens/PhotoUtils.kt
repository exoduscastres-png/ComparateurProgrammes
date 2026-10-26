package com.politique.comparateur.ui.screens

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object PhotoUtils {
    fun nouvelleUri(context: Context): Uri {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val fichier = File(dir, "programme_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "com.politique.comparateur.fileprovider",
            fichier
        )
    }
}
