package com.dualclone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.dualclone.app.ui.DualCloneApp
import com.dualclone.app.ui.theme.DualCloneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DualCloneTheme {
                Surface(color = MaterialTheme.colorScheme.background) { DualCloneApp() }
            }
        }
    }
}
