package com.dualclone.app.core.badge

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.os.Build
import com.dualclone.app.core.clone.WorkProfileBridge

object ShortcutHelper {
    fun pin(context: Context, packageName: String, label: String, icon: Bitmap): Boolean {
        if (Build.VERSION.SDK_INT < 26) return false
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return false
        if (!manager.isRequestPinShortcutSupported) return false
        val intent = Intent(WorkProfileBridge.ACTION_CMD).addCategory(Intent.CATEGORY_DEFAULT).putExtra("cmd", "launch").putExtra("pkg", packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val shortcut = ShortcutInfo.Builder(context, "clone_$packageName").setShortLabel(label.take(25)).setLongLabel("$label (Clone)").setIcon(Icon.createWithBitmap(icon)).setIntent(intent).build()
        return manager.requestPinShortcut(shortcut, null)
    }
}
