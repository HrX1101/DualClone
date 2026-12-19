package com.dualclone.app.admin

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log

class CloneAdminReceiver : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)
        runCatching {
            val dpm = context.getSystemService(DevicePolicyManager::class.java)
            val admin = ComponentName(context, CloneAdminReceiver::class.java)
            dpm.setProfileName(admin, "Dual Clone")
            dpm.addCrossProfileIntentFilter(admin, IntentFilterBuilder.commandFilter(), DevicePolicyManager.FLAG_PARENT_CAN_ACCESS_MANAGED)
            context.packageManager.setComponentEnabledSetting(ComponentName(context, ProfileCommandActivity::class.java), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        }.onFailure { Log.e("DualClone", "Profile provisioning setup failed", it) }
    }
}
