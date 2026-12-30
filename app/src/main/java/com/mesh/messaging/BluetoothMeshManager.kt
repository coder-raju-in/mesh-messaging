
package com.mesh.messaging

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context

class BluetoothMeshManager(context: Context) {

    private val adapter =
        context.applicationContext
            .getSystemService(BluetoothManager::class.java)
            ?.adapter

    private val scanner
        get() = adapter?.bluetoothLeScanner

    private var scanCallback: ScanCallback? = null

    @SuppressLint("MissingPermission")
    fun startScan(
        onFound: (String, Int) -> Unit,
        onError: (String) -> Unit
    ) {
        val bleScanner = scanner

        if (bleScanner == null) {
            onError("Bluetooth scanner unavailable")
            return
        }

        stopScan()

        val filter = ScanFilter.Builder()
            .setServiceUuid(MeshAdvertisingManager.SERVICE_UUID)
            .build()

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        val callback = object : ScanCallback() {

            override fun onScanResult(
                callbackType: Int,
                result: ScanResult
            ) {
                onFound(
                    result.device.address,
                    result.rssi
                )
            }

            override fun onScanFailed(errorCode: Int) {
                onError("BLE scan failed: $errorCode")
            }
        }

        scanCallback = callback

        try {
            bleScanner.startScan(
                listOf(filter),
                settings,
                callback
            )
        } catch (e: SecurityException) {
            onError("Bluetooth permission denied")
        } catch (e: Exception) {
            onError("Could not start BLE scan")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        try {
            scanCallback?.let {
                scanner?.stopScan(it)
            }
        } catch (_: Exception) {
        }

        scanCallback = null
    }
}
