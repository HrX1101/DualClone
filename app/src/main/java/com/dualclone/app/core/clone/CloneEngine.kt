package com.dualclone.app.core.clone

import android.content.Context
import android.graphics.drawable.Drawable

data class CloneApp(val packageName: String, val label: String, val icon: Drawable)

interface CloneEngine {
    fun isReady(): Boolean
    fun cloned(): List<CloneApp>
    fun create(packageName: String): Result<Unit>
    fun open(packageName: String): Result<Unit>
    fun remove(packageName: String): Result<Unit>
}

class WorkProfileEngine(private val context: Context) : CloneEngine {
    override fun isReady() = WorkProfileBridge.workProfileUser(context) != null
    override fun cloned(): List<CloneApp> = runCatching {
        val user = WorkProfileBridge.workProfileUser(context) ?: return emptyList()
        val launcherApps = context.getSystemService(android.content.pm.LauncherApps::class.java)
        launcherApps.getActivityList(null, user).mapNotNull { item ->
            runCatching { CloneApp(item.applicationInfo.packageName, item.label.toString(), item.getBadgedIcon(0)) }.getOrNull()
        }.distinctBy { it.packageName }
    }.getOrDefault(emptyList())
    override fun create(packageName: String) = runCatching { WorkProfileBridge.send(context, "install", packageName) }
    override fun open(packageName: String) = runCatching { WorkProfileBridge.send(context, "launch", packageName) }
    override fun remove(packageName: String) = runCatching { WorkProfileBridge.send(context, "hide", packageName) }
}
