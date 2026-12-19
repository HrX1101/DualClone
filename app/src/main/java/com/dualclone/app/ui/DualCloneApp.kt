package com.dualclone.app.ui

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dualclone.app.admin.CloneAdminReceiver
import com.dualclone.app.core.clone.WorkProfileEngine
import com.dualclone.app.core.detect.DeviceCapabilityDetector

private enum class Tab { HOME, CLONES, SETTINGS }

@Composable
fun DualCloneApp() {
    val context = LocalContext.current
    val caps = remember { DeviceCapabilityDetector(context).detect() }
    val engine = remember { WorkProfileEngine(context) }
    var tab by remember { mutableStateOf(Tab.HOME) }
    var refresh by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    val clones = remember(refresh) { engine.cloned() }
    val apps = remember(refresh) {
        context.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .mapNotNull { info -> val pkg = info.activityInfo.packageName; if (pkg == context.packageName) null else runCatching { Triple(pkg, info.loadLabel(context.packageManager).toString(), info.loadIcon(context.packageManager)) }.getOrNull() }
            .distinctBy { it.first }.sortedBy { it.second.lowercase() }
    }
    Scaffold(bottomBar = { NavigationBar {
        NavigationBarItem(tab == Tab.HOME, { tab = Tab.HOME }, { Icon(Icons.Default.Home, null) }, label = { Text("হোম") })
        NavigationBarItem(tab == Tab.CLONES, { tab = Tab.CLONES }, { Icon(Icons.Default.Apps, null) }, label = { Text("ক্লোন") })
        NavigationBarItem(tab == Tab.SETTINGS, { tab = Tab.SETTINGS }, { Icon(Icons.Default.Settings, null) }, label = { Text("সেটিংস") })
    } }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Dual Clone", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            when (tab) {
                Tab.HOME -> {
                    Tile("এখন চালু", "${clones.size} টি ক্লোন", true)
                    Spacer(Modifier.height(12.dp)); Text("ক্লোন করার মতো অ্যাপ", style = MaterialTheme.typography.titleMedium)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(apps) { app ->
                        Card(shape = RoundedCornerShape(20.dp)) { Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(app.second, Modifier.weight(1f))
                            TextButton(onClick = { if (!engine.isReady()) message = "আগে Work Profile সেটআপ সম্পন্ন করুন।" else { if (clones.any { it.packageName == app.first }) engine.open(app.first).onFailure { message = it.message } else engine.create(app.first).onFailure { message = it.message }; refresh++ } }) { Text(if (clones.any { it.packageName == app.first }) "খুলুন" else "ক্লোন করুন") }
                        } }
                    } }
                }
                Tab.CLONES -> {
                    Tile("আমার ক্লোন", "${clones.size} টি অ্যাপ", true)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(clones) { clone ->
                        Card(shape = RoundedCornerShape(20.dp)) { Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(clone.label, fontWeight = FontWeight.SemiBold); Text(clone.packageName, style = MaterialTheme.typography.bodySmall)
                            Row {
                                TextButton(onClick = { engine.open(clone.packageName).onFailure { message = it.message } }) { Text("খুলুন") }
                                TextButton(onClick = { message = "শর্টকাট তৈরির জন্য অ্যাপ আইকন ব্যবস্থাপনা ব্যবহার করুন।" }) { Text("হোমে আইকন") }
                                TextButton(onClick = { engine.remove(clone.packageName).onSuccess { message = "অ্যাপটি লুকানো হয়েছে।" }.onFailure { message = it.message }; refresh++ }) { Text("সরান") }
                            }
                        } }
                    } }
                }
                Tab.SETTINGS -> {
                    Tile("ডিভাইস অবস্থা", "Android ${caps.androidVersion} • ${caps.manufacturer}", false)
                    Spacer(Modifier.height(8.dp)); Text(if (caps.supported) "Work Profile সমর্থিত" else "Work Profile সমর্থন পাওয়া যায়নি")
                    Spacer(Modifier.height(12.dp)); Text("থিম: সিস্টেম অনুযায়ী"); Text("ভাষা: বাংলা")
                    Spacer(Modifier.height(12.dp)); Text("সতর্কতা", fontWeight = FontWeight.Bold)
                    Text("Dual Clone আনইনস্টল করলে Work Profile এবং এর ভেতরের ক্লোন অ্যাপের ডেটা মুছে যেতে পারে।")
                }
            }
            if (tab == Tab.HOME && !engine.isReady()) {
                Spacer(Modifier.height(10.dp))
                Button(onClick = { val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, ComponentName(context, CloneAdminReceiver::class.java)); runCatching { context.startActivity(intent) }.onFailure { message = "সেটআপ শুরু করা যায়নি: ${it.message}" } }, modifier = Modifier.fillMaxWidth()) { Text("অনুমতি দিয়ে সেটআপ শুরু করুন") }
                Text("ডিভাইসের Work Profile সুবিধা না থাকলে এই পদ্ধতি কাজ করবে না।", style = MaterialTheme.typography.bodySmall)
            }
            message?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.primary) }
        }
    } }
}

@Composable
private fun Tile(title: String, subtitle: String, accent: Boolean) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(20.dp)) {
            Text(title, color = if (accent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = if (accent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}
