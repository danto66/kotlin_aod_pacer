package com.example.aodpacer

import android.Manifest
import android.os.Bundle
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
    }
}

@Composable
fun AodControlScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isRunning by remember { mutableStateOf(AodUtil.isRunning(context)) }

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("AOD Pacer", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (isRunning) {
                    AodUtil.stopLoop(context)
                    isRunning = false
                    Toast.makeText(context, "Stopped", Toast.LENGTH_SHORT).show()
                } else {
                    AodUtil.startLoop(context)
                    isRunning = true
                    Toast.makeText(context, "Started", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = if (isRunning) {
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            } else {
                ButtonDefaults.buttonColors()
            }
        ) {
            Text(if (isRunning) "Stop" else "Start")
        }
    }
}