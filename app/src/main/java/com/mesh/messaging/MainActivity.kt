
package com.mesh.messaging

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkBackground = Color(0xFF07111D)
private val Cyan = Color(0xFF00CFFF)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val meshId = IdentityManager.getMeshId(this)

        setContent {
            MeshMessagingApp(meshId)
        }
    }
}

@Composable
fun MeshMessagingApp(meshId: String) {

    val context = androidx.compose.ui.platform.LocalContext.current
    val manager = remember { BluetoothMeshManager(context) }

    val devices = remember { mutableStateListOf<String>() }
    var status by remember { mutableStateOf("Bluetooth scan বন্ধ") }
    var scanning by remember { mutableStateOf(false) }

    fun startBluetoothScan() {
        devices.clear()
        status = "কাছাকাছি ডিভাইস খোঁজা হচ্ছে..."
        scanning = true

        manager.startScan(
            onFound = { name, rssi ->
                val entry = "$name  •  Signal: $rssi dBm"
                if (entry !in devices) {
                    devices.add(entry)
                }
            },
            onError = {
                status = it
                scanning = false
            }
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->

            if (result.values.all { it }) {
                startBluetoothScan()
            } else {
                status = "Bluetooth permission দেওয়া হয়নি"
            }
        }

    fun requestAndScan() {
        val permissions = if (Build.VERSION.SDK_INT >= 31) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        permissionLauncher.launch(permissions)
    }

    DisposableEffect(Unit) {
        onDispose {
            manager.stopScan()
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                "MESH MESSAGING",
                color = Cyan,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Offline • Private • Connected",
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF132437)
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "YOUR MESH ID",
                        color = Cyan,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        meshId,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    if (scanning) {
                        manager.stopScan()
                        scanning = false
                        status = "Scan বন্ধ হয়েছে"
                    } else {
                        requestAndScan()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cyan
                )
            ) {
                Text(
                    if (scanning) "STOP SCANNING"
                    else "FIND NEARBY DEVICES",
                    color = DarkBackground
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                status,
                color = Color.White,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "NEARBY DEVICES",
                color = Cyan,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(devices) { device ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF132437)
                        )
                    ) {
                        Text(
                            device,
                            color = Color.White,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
