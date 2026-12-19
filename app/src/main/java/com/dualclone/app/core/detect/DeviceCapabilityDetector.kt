package com.dualclone.app.core.detect

import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

data class DeviceCapabilities(val androidVersion: Int, val manufacturer: String, val managedUsersFeature: Boolean, val provisioningAllowed: Boolean, val supported: Boolean)

class DeviceCapabilityDetector(private val context: Context) {
    fun detect(): DeviceCapabilities {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        val managed = context.packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)
        val allowed = if (Build.VERSION.SDK_INT >= 28) runCatching { dpm?.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE) == true }.getOrDefault(false) else false
        return DeviceCapabilities(Build.VERSION.SDK_INT, Build.MANUFACTURER.replaceFirstChar { it.uppercase() }, managed, allowed, Build.VERSION.SDK_INT >= 28 && managed && allowed)
    }
}
