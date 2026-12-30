
package com.mesh.messaging

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelUuid

class MeshAdvertisingManager(context: Context) {

    private val appContext = context.applicationContext

    companion object {
        val SERVICE_UUID: ParcelUuid =
            ParcelUuid.fromString(
                "7f3a9c20-6b51-4d8e-9a12-3c5f7e8b9012"
            )
    }

    private val advertiser =
        appContext
            .getSystemService(BluetoothManager::class.java)
            ?.adapter
            ?.bluetoothLeAdvertiser

    private var callback: AdvertiseCallback? = null

    @SuppressLint("MissingPermission")
    fun startAdvertising(
        onStarted: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (
            Build.VERSION.SDK_INT >= 31 &&
            appContext.checkSelfPermission(
                Manifest.permission.BLUETOOTH_ADVERTISE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            onError("Bluetooth advertise permission required")
            return
        }

        if (advertiser == null) {
            onError("BLE advertising is unavailable")
            return
        }

        stopAdvertising()

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(
                AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY
            )
            .setTxPowerLevel(
                AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM
            )
            .setConnectable(true)
            .setTimeout(0)
            .build()

        val data = AdvertiseData.Builder()
            .addServiceUuid(SERVICE_UUID)
            .setIncludeDeviceName(false)
            .build()

        val newCallback = object : AdvertiseCallback() {

            override fun onStartSuccess(
                settingsInEffect: AdvertiseSettings?
            ) {
                onStarted()
            }

            override fun onStartFailure(errorCode: Int) {
                onError("Advertising failed: $errorCode")
            }
        }

        callback = newCallback

        try {
            advertiser.startAdvertising(
                settings,
                data,
                newCallback
            )
        } catch (e: SecurityException) {
            onError("Bluetooth permission denied")
        } catch (e: Exception) {
            onError("Could not start advertising")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopAdvertising() {
        try {
            callback?.let {
                advertiser?.stopAdvertising(it)
            }
        } catch (_: Exception) {
        }

        callback = null
    }
}
