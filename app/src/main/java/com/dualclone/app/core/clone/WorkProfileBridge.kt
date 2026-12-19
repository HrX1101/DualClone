package com.dualclone.app.core.clone

import android.content.Context
import android.content.Intent
import android.os.UserManager

object WorkProfileBridge {
    const val ACTION_CMD = "com.dualclone.app.CMD"
    fun workProfileUser(context: Context) = runCatching {
        @Suppress("DEPRECATION")
        context.getSystemService(UserManager::class.java).userProfiles.firstOrNull { it != android.os.Process.myUserHandle() }
    }.getOrNull()
    fun send(context: Context, command: String, packageName: String) {
        val intent = Intent(ACTION_CMD).addCategory(Intent.CATEGORY_DEFAULT).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("cmd", command).putExtra("pkg", packageName)
        context.startActivity(intent)
    }
}
