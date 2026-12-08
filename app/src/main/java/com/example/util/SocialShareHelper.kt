package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast

object SocialShareHelper {

    private const val INSTAGRAM_PACKAGE = "com.instagram.android"
    private val TIKTOK_PACKAGES = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")

    fun shareToInstagram(context: Context, imageUri: Uri) {
        if (isPackageInstalled(context, INSTAGRAM_PACKAGE)) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                setPackage(INSTAGRAM_PACKAGE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Fall back to chooser below
            }
        } else {
            Toast.makeText(
                context,
                "Instagram no está instalado; abriendo menú para compartir.",
                Toast.LENGTH_SHORT
            ).show()
        }
        shareGeneral(context, imageUri, "Compartir en Instagram")
    }

    fun shareToTikTok(context: Context, imageUri: Uri) {
        val installedPkg = TIKTOK_PACKAGES.firstOrNull { isPackageInstalled(context, it) }
        if (installedPkg != null) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                setPackage(installedPkg)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Fall back to chooser below
            }
        } else {
            Toast.makeText(
                context,
                "TikTok no está instalado; abriendo menú para compartir.",
                Toast.LENGTH_SHORT
            ).show()
        }
        shareGeneral(context, imageUri, "Compartir en TikTok")
    }

    fun shareGeneral(context: Context, imageUri: Uri, title: String = "Compartir foto NeoCam Y2K") {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, title)
        context.startActivity(chooser)
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}
