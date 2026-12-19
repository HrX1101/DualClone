package com.dualclone.app.admin

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.os.Bundle
import android.util.Log

class AdminPolicyComplianceActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { getSystemService(DevicePolicyManager::class.java).setProfileEnabled(ComponentName(this, CloneAdminReceiver::class.java)) }
            .onFailure { Log.e("DualClone", "Could not enable work profile", it) }
        setResult(RESULT_OK)
        finish()
    }
}
