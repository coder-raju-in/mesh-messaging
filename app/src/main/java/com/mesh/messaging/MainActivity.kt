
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

    val scanner = remember {
        BluetoothMeshManager(context)
    }

    val advertiser = remember {
        MeshAdvertisingManager(context)
    }

    val devices = remember {
        mutableStateListOf<String>()
    }

    var status by remember {
        mutableStateOf("Mesh বন্ধ")
    }

    var running by remember {
        mutableStateOf(false)
    }

    fun stopMesh() {
        scanner.stopScan()
        advertiser.stopAdvertising()
        running = false
        status = "Mesh বন্ধ হয়েছে"
    }

    fun startMesh() {
        devices.clear()
        running = true
        status = "Mesh চালু হচ্ছে..."

        advertiser.startAdvertising(
            onStarted = {
                status = "Advertising চালু • ডিভাইস খোঁজা হচ্ছে"

                scanner.startScan(
                    onFound = { address, rssi ->
                        val entry = "$address • Signal: $rssi dBm"
                        val index = devices.indexOfFirst {
                            it.startsWith(address)
                        }

                        if (index >= 0) {
                            devices[index] = entry
                        } else {
                            devices.add(entry)
                        }
                    },
                    onError = {
                        status = it
                        scanner.stopScan()
                        advertiser.stopAdvertising()
                        running = false
                    }
                )
            },
            onError = {
                status = it
                running = false
            }
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->

            if (result.values.all { it }) {
                startMesh()
            } else {
                status = "প্রয়োজনীয় Bluetooth permission দিন"
            }
        }

    fun requestPermissionsAndStart() {
        val permissions = if (Build.VERSION.SDK_INT >= 31) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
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
            scanner.stopScan()
            advertiser.stopAdvertising()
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

            Spacer(modifier = Modifier.height(25.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF132437)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "YOUR MESH ID",
                        color = Cyan,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        meshId,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (running) {
                        stopMesh()
                    } else {
                        requestPermissionsAndStart()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cyan
                )
            ) {
                Text(
                    if (running) "STOP MESH"
                    else "START MESH",
                    color = DarkBackground
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                status,
                color = Color.White,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                "NEARBY MESH DEVICES",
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
