package com.custom.datawidget

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.custom.datawidget.ui.theme.SimDataTheme
import com.custom.datawidget.widget.DataWidget
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimDataTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SetupScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun SetupScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPhonePermission by remember { 
        mutableStateOf(hasPermission(context, Manifest.permission.READ_PHONE_STATE)) 
    }
    var hasUsagePermission by remember { 
        mutableStateOf(hasUsageStatsPermission(context)) 
    }
    
    var dailyLimitGB by remember { mutableStateOf("1.5") }

    // Load saved limit on startup
    LaunchedEffect(Unit) {
        val savedLimit = SimRepository.getSavedDataLimitGB(context)
        dailyLimitGB = String.format(Locale.getDefault(), "%.2f", savedLimit)
    }

    // Refresh permissions when returning to app
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            hasPhonePermission = hasPermission(context, Manifest.permission.READ_PHONE_STATE)
            hasUsagePermission = hasUsageStatsPermission(context)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPhonePermission = isGranted
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Realme Data Widget",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Spacer(Modifier.height(32.dp))

        // Permissions
        PermissionRow(
            title = "Phone State",
            isGranted = hasPhonePermission,
            onGrantClick = { launcher.launch(Manifest.permission.READ_PHONE_STATE) }
        )

        Spacer(Modifier.height(16.dp))

        PermissionRow(
            title = "Usage Access",
            isGranted = hasUsagePermission,
            onGrantClick = {
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
        )

        Spacer(Modifier.height(32.dp))

        // Daily Limit Setting
        Text(
            text = "Daily Data Limit",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = dailyLimitGB,
                onValueChange = { dailyLimitGB = it },
                label = { Text("Limit in GB") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(16.dp))
            Button(onClick = {
                val limit = dailyLimitGB.toDoubleOrNull() ?: 1.5
                val limitBytes = (limit * 1024 * 1024 * 1024).toLong()
                
                val sims = SimRepository.getActiveSims(context)
                if (sims.isNotEmpty()) {
                    sims.forEach { sim ->
                        SimRepository.saveDataLimit(context, sim.subscriptionId, limitBytes)
                    }
                } else {
                    // Save as global default even if no sims are detected yet
                    val prefs = context.getSharedPreferences("sim_data_prefs", Context.MODE_PRIVATE)
                    prefs.edit().putLong("data_limit_global", limitBytes).apply()
                }

                // Refresh the widget immediately
                scope.launch {
                    DataWidget().updateAll(context)
                }

                Toast.makeText(context, "Limit Saved", Toast.LENGTH_SHORT).show()
            }) {
                Text("Save")
            }
        }
        
        Spacer(Modifier.height(40.dp))
        
        Text(
            text = "Tip: After saving, your widget will update automatically to reflect the new limit.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PermissionRow(
    title: String,
    isGranted: Boolean,
    onGrantClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (isGranted) {
            Text(text = "Granted", color = MaterialTheme.colorScheme.primary)
        } else {
            Button(onClick = onGrantClick) {
                Text("Grant")
            }
        }
    }
}

private fun hasPermission(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

private fun hasUsageStatsPermission(context: Context): Boolean {
    return SimRepository.hasUsageAccess(context)
}
