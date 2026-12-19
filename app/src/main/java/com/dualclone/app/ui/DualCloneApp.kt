package com.dualclone.app.ui

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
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
    val capabilities = remember { DeviceCapabilityDetector(context).detect() }
    val engine = remember { WorkProfileEngine(context) }
    var selectedTab by remember { mutableStateOf(Tab.HOME) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }

    val clones = remember(refreshKey) { engine.cloned() }
    val installedApps = remember(refreshKey) {
        context.packageManager
            .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .mapNotNull { info ->
                val packageName = info.activityInfo.packageName
                if (packageName == context.packageName) null
                else runCatching {
                    Triple(
                        packageName,
                        info.loadLabel(context.packageManager).toString(),
                        info.loadIcon(context.packageManager)
                    )
                }.getOrNull()
            }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase() }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == Tab.HOME,
                    onClick = { selectedTab = Tab.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "হোম") },
                    label = { Text("হোম") }
                )
                NavigationBarItem(
                    selected = selectedTab == Tab.CLONES,
                    onClick = { selectedTab = Tab.CLONES },
                    icon = { Icon(Icons.Default.Apps, contentDescription = "ক্লোন") },
                    label = { Text("ক্লোন") }
                )
                NavigationBarItem(
                    selected = selectedTab == Tab.SETTINGS,
                    onClick = { selectedTab = Tab.SETTINGS },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "সেটিংস") },
                    label = { Text("সেটিংস") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Dual Clone",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            when (selectedTab) {
                Tab.HOME -> {
                    SummaryTile("এখন চালু", "${clones.size} টি ক্লোন", true)
                    Spacer(Modifier.height(12.dp))
                    Text("ক্লোন করার মতো অ্যাপ", style = MaterialTheme.typography.titleMedium)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(installedApps) { app ->
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.second, modifier = Modifier.weight(1f))
                                    TextButton(
                                        onClick = {
                                            if (!engine.isReady()) {
                                                message = "আগে Work Profile সেটআপ সম্পন্ন করুন।"
                                            } else {
                                                val result = if (clones.any { it.packageName == app.first }) {
                                                    engine.open(app.first)
                                                } else {
                                                    engine.create(app.first)
                                                }
                                                result.onFailure { message = it.message }
                                                refreshKey++
                                            }
                                        }
                                    ) {
                                        Text(if (clones.any { it.packageName == app.first }) "খুলুন" else "ক্লোন করুন")
                                    }
                                }
                            }
                        }
                    }
                }

                Tab.CLONES -> {
                    SummaryTile("আমার ক্লোন", "${clones.size} টি অ্যাপ", true)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(clones) { clone ->
                            Card(shape = RoundedCornerShape(20.dp)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                    Text(clone.label, fontWeight = FontWeight.SemiBold)
                                    Text(clone.packageName, style = MaterialTheme.typography.bodySmall)
                                    Row {
                                        TextButton(onClick = {
                                            engine.open(clone.packageName).onFailure { message = it.message }
                                        }) { Text("খুলুন") }
                                        TextButton(onClick = {
                                            engine.remove(clone.packageName)
                                                .onSuccess { message = "অ্যাপটি লুকানো হয়েছে।" }
                                                .onFailure { message = it.message }
                                            refreshKey++
                                        }) { Text("সরান") }
                                    }
                                }
                            }
                        }
                    }
                }

                Tab.SETTINGS -> {
                    SummaryTile(
                        "ডিভাইস অবস্থা",
                        "Android ${capabilities.androidVersion} • ${capabilities.manufacturer}",
                        false
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(if (capabilities.supported) "Work Profile সমর্থিত" else "Work Profile সমর্থন পাওয়া যায়নি")
                    Spacer(Modifier.height(12.dp))
                    Text("থিম: সিস্টেম অনুযায়ী")
                    Text("ভাষা: বাংলা")
                    Spacer(Modifier.height(12.dp))
                    Text("সতর্কতা", fontWeight = FontWeight.Bold)
                    Text("Dual Clone আনইনস্টল করলে Work Profile এবং এর ভেতরের ক্লোন অ্যাপের ডেটা মুছে যেতে পারে।")
                }
            }

            if (selectedTab == Tab.HOME && !engine.isReady()) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val setupIntent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
                            .putExtra(
                                DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                                ComponentName(context, CloneAdminReceiver::class.java)
                            )
                        runCatching { context.startActivity(setupIntent) }
                            .onFailure { message = "সেটআপ শুরু করা যায়নি: ${it.message}" }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("অনুমতি দিয়ে সেটআপ শুরু করুন")
                }
                Text(
                    "ডিভাইসের Work Profile সুবিধা না থাকলে এই পদ্ধতি কাজ করবে না।",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            message?.let { status ->
                Spacer(Modifier.height(8.dp))
                Text(status, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun SummaryTile(title: String, subtitle: String, accent: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (accent) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                title,
                color = if (accent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                subtitle,
                color = if (accent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
