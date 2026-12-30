
package com.mesh.messaging

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

class BluetoothMeshManager(context: Context) {

    private val appContext = context.applicationContext

    private val scanner = appContext
        .getSystemService(BluetoothManager::class.java)
        ?.adapter
        ?.bluetoothLeScanner

    private var scanCallback: ScanCallback? = null

    @SuppressLint("MissingPermission")
    fun startScan(
        onFound: (String, Int) -> Unit,
        onError: (String) -> Unit
    ) {
        if (appContext.checkSelfPermission(
                android.Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED &&
            Build.VERSION.SDK_INT >= 31
        ) {
            onError("Bluetooth scan permission is required")
            return
        }

        if (scanner == null) {
            onError("Bluetooth is unavailable or switched off")
            return
        }

        stopScan()

        val callback = object : ScanCallback() {

            override fun onScanResult(
                callbackType: Int,
                result: ScanResult
            ) {
                val name = result.scanRecord?.deviceName
                    ?: "Nearby mesh device"

                onFound(name, result.rssi)
            }

            override fun onScanFailed(errorCode: Int) {
                onError("Bluetooth scan failed: $errorCode")
            }
        }

        scanCallback = callback

        try {
            scanner.startScan(callback)
        } catch (e: SecurityException) {
            onError("Bluetooth permission denied")
        } catch (e: Exception) {
            onError("Could not start Bluetooth scan")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        try {
            scanCallback?.let {
                scanner?.stopScan(it)
            }
        } catch (_: SecurityException) {
        } catch (_: Exception) {
        }

        scanCallback = null
    }
}
