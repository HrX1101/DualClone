package com.dualclone.app.admin

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.util.Log

class ProfileCommandActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            val cmd = intent.getStringExtra("cmd")
            val pkg = intent.getStringExtra("pkg") ?: return@runCatching
            val dpm = getSystemService(DevicePolicyManager::class.java)
            val admin = ComponentName(this, CloneAdminReceiver::class.java)
            when (cmd) {
                "install" -> { dpm.installExistingPackage(admin, pkg); dpm.setApplicationHidden(admin, pkg, false) }
                "launch" -> packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                "hide" -> dpm.setApplicationHidden(admin, pkg, true)
            }
        }.onFailure { Log.e("DualClone", "Profile command failed", it) }
        finish()
    }
}
