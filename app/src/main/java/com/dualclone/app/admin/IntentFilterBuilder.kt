package com.dualclone.app.admin

import android.content.Intent
import android.content.IntentFilter
import com.dualclone.app.core.clone.WorkProfileBridge

object IntentFilterBuilder {
    fun commandFilter() = IntentFilter().apply {
        addAction(WorkProfileBridge.ACTION_CMD)
        addCategory(Intent.CATEGORY_DEFAULT)
    }
}
