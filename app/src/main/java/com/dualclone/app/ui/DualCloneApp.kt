package com.dualclone.app.ui

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dualclone.app.admin.CloneAdminReceiver
import com.dualclone.app.core.clone.CloneApp
import com.dualclone.app.core.clone.WorkProfileEngine
import com.dualclone.app.core.detect.DeviceCapabilityDetector

private enum class MainTab { HOME, CLONES, SETTINGS }
private enum class Screen { DETECT, HOME, CREATE, CLONES, SETTINGS }

private val BentoLight = Color(0xFFE6EEEC)
private val BentoDark = Color(0xFF0A1312)
private val BentoMuted = Color(0xFF71837F)

@Composable
fun DualCloneApp() {
    val context = LocalContext.current
    val capabilities = remember { DeviceCapabilityDetector(context).detect() }
    val engine = remember { WorkProfileEngine(context) }
    var screen by remember { mutableStateOf(if (engine.isReady()) Screen.HOME else Screen.DETECT) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    var selectedPackage by remember { mutableStateOf<String?>(null) }
    var notifications by remember { mutableStateOf(true) }
    var background by remember { mutableStateOf(false) }
    var multipleClones by remember { mutableStateOf(false) }

    val clones = remember(refreshKey) { engine.cloned() }
    val installedApps = remember(refreshKey) {
        context.packageManager
            .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .mapNotNull { info ->
                val pkg = info.activityInfo.packageName
                if (pkg == context.packageName) null else runCatching {
                    Triple(pkg, info.loadLabel(context.packageManager).toString(), info.loadIcon(context.packageManager))
                }.getOrNull()
            }.distinctBy { it.first }.sortedBy { it.second.lowercase() }
    }

    fun setupProfile() {
        val setup = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
            .putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                ComponentName(context, CloneAdminReceiver::class.java))
        runCatching { context.startActivity(setup) }
            .onFailure { message = "সেটআপ শুরু করা যায়নি: ${it.message}" }
    }

    fun createClone(pkg: String) {
        if (!engine.isReady()) {
            message = "আগে Work Profile সেটআপ সম্পন্ন করুন।"
            screen = Screen.DETECT
            return
        }
        selectedPackage = pkg
        message = "ক্লোন তৈরি শুরু হয়েছে। কাজ শেষ হলে তালিকা রিফ্রেশ করো।"
        engine.create(pkg).onSuccess {
            message = "অ্যাপটি Work Profile-এ যোগ করার অনুরোধ পাঠানো হয়েছে।"
        }.onFailure { message = "ক্লোন তৈরি হয়নি: ${it.message}" }
        refreshKey++
        screen = Screen.CLONES
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Surface(
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onBackground,
                shadowElevation = 8.dp
            ) {
                NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
                    NavigationBarItem(
                        selected = screen == Screen.HOME || screen == Screen.DETECT || screen == Screen.CREATE,
                        onClick = { screen = if (engine.isReady()) Screen.HOME else Screen.DETECT },
                        icon = { Icon(Icons.Default.Home, contentDescription = "হোম") },
                        label = { Text("হোম") }
                    )
                    NavigationBarItem(
                        selected = screen == Screen.CLONES,
                        onClick = { screen = Screen.CLONES; refreshKey++ },
                        icon = { Icon(Icons.Default.Apps, contentDescription = "ক্লোন") },
                        label = { Text("ক্লোন") }
                    )
                    NavigationBarItem(
                        selected = screen == Screen.SETTINGS,
                        onClick = { screen = Screen.SETTINGS },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "সেটিংস") },
                        label = { Text("সেটিংস") }
                    )
                }
            }
        }
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (screen) {
                Screen.DETECT -> {
                    ScreenHeading("ফোন পরীক্ষা", "তোমার ফোনের জন্য সেরা পদ্ধতি বেছে নেওয়া হচ্ছে")
                    BentoTile(accent = true) {
                        SmallMeta("নির্বাচিত পদ্ধতি", true)
                        Text("ওয়ার্ক প্রোফাইল", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                        SmallMeta("আলাদা লগইন, আলাদা ডেটা, আলাদা নোটিফিকেশন।", true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BentoTile(Modifier.weight(1f)) {
                            StatusDot(capabilities.androidVersion >= 28)
                            Text("Android ${capabilities.androidVersion}", fontWeight = FontWeight.SemiBold)
                            SmallMeta(if (capabilities.androidVersion >= 28) "সাপোর্টেড" else "পুরোনো ভার্সন")
                        }
                        BentoTile(Modifier.weight(1f)) {
                            StatusDot(capabilities.managedUsersFeature)
                            Text("ওয়ার্ক প্রোফাইল", fontWeight = FontWeight.SemiBold)
                            SmallMeta(if (capabilities.managedUsersFeature) "সুবিধা আছে" else "সুবিধা নেই")
                        }
                    }
                    BentoTile {
                        Text("ডিভাইস", fontWeight = FontWeight.SemiBold)
                        Text(capabilities.manufacturer, style = MaterialTheme.typography.titleLarge)
                        SmallMeta(if (capabilities.supported) "Work Profile প্রস্তুত" else "এই ফোনে Work Profile সাপোর্ট নাও থাকতে পারে")
                    }
                    Button(onClick = { setupProfile() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Text("অনুমতি দিয়ে সেটআপ শুরু করুন")
                    }
                    SmallMeta("আগে থেকেই Work Profile থাকলে Android সেটআপ আটকে দিতে পারে।")
                }

                Screen.HOME -> {
                    ScreenHeading("ক্লোন", "একই অ্যাপে দুই অ্যাকাউন্ট, একসাথে")
                    BentoTile(accent = true) {
                        SmallMeta("এখন চালু", true)
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(clones.size.toString(), style = MaterialTheme.typography.displayLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            SmallMeta("${clones.size} টি ক্লোন", true)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        clones.take(2).forEachIndexed { index, clone ->
                            BentoTile(Modifier.weight(1f)) {
                                CloneBadge(index + 1)
                                Text(clone.label, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                TextButton(onClick = { engine.open(clone.packageName).onFailure { message = it.message } }) { Text("খুলুন") }
                            }
                        }
                        if (clones.isEmpty()) BentoTile(Modifier.weight(1f)) {
                            Text("এখনো ক্লোন নেই", fontWeight = FontWeight.SemiBold)
                            SmallMeta("নিচের অ্যাপ থেকে শুরু করো")
                        }
                    }
                    BentoTile {
                        Text("ক্লোন করার মতো অ্যাপ", fontWeight = FontWeight.SemiBold)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f, fill = false)) {
                            items(installedApps.take(30)) { app ->
                                AppRow(app.first, app.second, app.third, clones.any { it.packageName == app.first },
                                    onAction = { if (clones.any { it.packageName == app.first }) {
                                        engine.open(app.first).onFailure { message = it.message }
                                    } else createClone(app.first) })
                            }
                        }
                    }
                    OutlinedButton(onClick = { screen = Screen.CREATE }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, null); Spacer(Modifier.size(6.dp)); Text("নতুন ক্লোন")
                    }
                }

                Screen.CREATE -> {
                    ScreenHeading("ক্লোন তৈরি", "যে অ্যাপটি আলাদা প্রোফাইলে চালাতে চাও")
                    BentoTile(accent = true) {
                        SmallMeta("তৈরির ধাপ", true)
                        Text("আলাদা জায়গা তৈরি → অ্যাপ কপি → আইকন ও ব্যাজ", color = Color.White, fontWeight = FontWeight.SemiBold)
                        SmallMeta("Android Work Profile ব্যবহার করা হবে।", true)
                    }
                    BentoTile {
                        Text("অ্যাপ বেছে নাও", fontWeight = FontWeight.SemiBold)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f, fill = false)) {
                            items(installedApps.take(40)) { app ->
                                AppRow(app.first, app.second, app.third, clones.any { it.packageName == app.first }, onAction = {
                                    if (clones.any { it.packageName == app.first }) {
                                        message = "এই অ্যাপটি ইতিমধ্যে ক্লোন তালিকায় আছে।"
                                    } else createClone(app.first)
                                })
                            }
                        }
                    }
                    message?.let { BentoTile { Text(it) } }
                }

                Screen.CLONES -> {
                    ScreenHeading("আমার ক্লোন", "চাপ দিলে ক্লোনটা সরাসরি চালু হবে")
                    BentoTile(accent = true) {
                        SmallMeta("মোট ক্লোন", true)
                        Text(clones.size.toString(), style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    if (clones.isEmpty()) BentoTile {
                        Text("এখনো কোনো ক্লোন নেই", fontWeight = FontWeight.SemiBold)
                        SmallMeta("হোম থেকে অ্যাপ বেছে ক্লোন তৈরি করো।")
                        Button(onClick = { screen = Screen.HOME }) { Text("হোমে যাও") }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            items(clones) { clone ->
                                BentoTile {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CloneBadge(1, clone.icon)
                                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                            Text(clone.label, fontWeight = FontWeight.SemiBold)
                                            SmallMeta(clone.packageName)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(onClick = { engine.open(clone.packageName).onFailure { message = it.message } }) { Text("খুলুন") }
                                        TextButton(onClick = { message = "হোম স্ক্রিন শর্টকাটের জন্য Android-এর অনুমতি প্রয়োজন।" }) { Text("হোমে আইকন") }
                                        TextButton(onClick = {
                                            engine.remove(clone.packageName).onSuccess { message = "অ্যাপটি Work Profile-এ লুকানো হয়েছে।" }
                                                .onFailure { message = it.message }
                                            refreshKey++
                                        }) { Text("সরান") }
                                    }
                                }
                            }
                        }
                    }
                    message?.let { SmallMeta(it) }
                }

                Screen.SETTINGS -> {
                    ScreenHeading("সেটিংস", "অ্যাপ কীভাবে চলবে ঠিক করো")
                    BentoTile(accent = true) {
                        SmallMeta("ডিভাইস অবস্থা", true)
                        Text(if (engine.isReady()) "ওয়ার্ক প্রোফাইল চালু আছে" else "ওয়ার্ক প্রোফাইল সেটআপ হয়নি",
                            color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    SettingTile("একাধিক ক্লোন", "ব্যাজে ১, ২, ৩", multipleClones) { multipleClones = it }
                    SettingTile("নোটিফিকেশন", "সব ক্লোন", notifications) { notifications = it }
                    SettingTile("ব্যাকগ্রাউন্ডে চালু রাখুন", "ব্যাটারি বেশি খরচ হতে পারে", background) { background = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BentoTile(Modifier.weight(1f)) {
                            SmallMeta("থিম")
                            Text("সিস্টেম অনুযায়ী", fontWeight = FontWeight.SemiBold)
                        }
                        BentoTile(Modifier.weight(1f)) {
                            SmallMeta("ভাষা")
                            Text("বাংলা", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    BentoTile {
                        Text("সতর্কতা", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        SmallMeta("Dual Clone আনইনস্টল করলে Work Profile এবং এর ভেতরের ক্লোন অ্যাপের ডেটা মুছে যেতে পারে।")
                    }
                }
            }
            message?.takeIf { screen != Screen.CLONES && screen != Screen.CREATE }?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SmallMeta(subtitle)
    }
}

@Composable
private fun BentoTile(
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val bg = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (accent) Color.White else MaterialTheme.colorScheme.onSurface
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = if (accent) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            content = content
        )
    }
}

@Composable
private fun SmallMeta(text: String, onAccent: Boolean = false) {
    Text(text, style = MaterialTheme.typography.bodySmall,
        color = if (onAccent) Color.White.copy(alpha = .78f) else BentoMuted)
}

@Composable
private fun StatusDot(ok: Boolean) {
    Box(
        modifier = Modifier.size(28.dp).clip(CircleShape)
            .background(if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error),
        contentAlignment = Alignment.Center
    ) { Icon(if (ok) Icons.Default.Check else Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
}

@Composable
private fun CloneBadge(number: Int, source: Drawable? = null) {
    Box(contentAlignment = Alignment.BottomEnd) {
        Box(
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFF2D6BE4)),
            contentAlignment = Alignment.Center
        ) {
            if (source != null) Image(bitmap = source.toBitmap().asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize())
            else Text("A", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        }
        Box(
            modifier = Modifier.size(22.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) { Text(number.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun AppRow(packageName: String, label: String, icon: Drawable, cloned: Boolean, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) { Image(bitmap = icon.toBitmap().asImageBitmap(), contentDescription = label, modifier = Modifier.fillMaxSize()) }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(label, fontWeight = FontWeight.SemiBold)
            SmallMeta(packageName)
        }
        TextButton(onClick = onAction) { Text(if (cloned) "খুলুন" else "ক্লোন করুন") }
    }
}

@Composable
private fun SettingTile(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    BentoTile {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                SmallMeta(subtitle)
            }
            Switch(checked = checked, onCheckedChange = onChecked)
        }
    }
}

private fun Drawable.toBitmap(): Bitmap {
    val width = intrinsicWidth.takeIf { it > 0 } ?: 96
    val height = intrinsicHeight.takeIf { it > 0 } ?: 96
    return Bitmap.createBitmap(width.coerceAtMost(256), height.coerceAtMost(256), Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
    }
}
