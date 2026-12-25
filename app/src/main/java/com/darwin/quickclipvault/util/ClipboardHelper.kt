package com.darwin.quickclipvault.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context

object ClipboardHelper {
    fun copyText(context: Context, text: String, label: String = "QuickClip") {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return
        val clip = ClipData.newPlainText(label, text)
        manager.setPrimaryClip(clip)
    }
}
