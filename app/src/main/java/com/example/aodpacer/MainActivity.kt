package com.example.aodpacer

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.aodpacer.ui.theme.AodPacerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)

        setContent {
            AodPacerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AodControlScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }

        // LOGIC TAMBAHAN: JUMP START
        // Cek saat aplikasi baru dibuka/restart, jika sedang charge, langsung gas!
        if (AodUtil.isCharging(this)) {
            AodUtil.startLoop(this)
        }
    }

    // Cek juga saat aplikasi kembali dari background ke foreground
    override fun onResume() {
        super.onResume()
        if (AodUtil.isCharging(this)) {
            // Opsional: Trigger ulang untuk memastikan loop jalan
             AodUtil.startLoop(this)
        }
    }
}

@Composable
fun AodControlScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("AOD Pacer", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                AodUtil.startLoop(context)
                Toast.makeText(context, "Loop Started Manual", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Test Start Loop")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                AodUtil.stopLoop(context)
                Toast.makeText(context, "Loop Stopped Manual", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Force Stop Loop")
        }

        // ... (Tombol setting lainnya sama seperti sebelumnya) ...
    }
}