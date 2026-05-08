package com.bukuwarung.app.util

import android.content.Context
import com.bukuwarung.app.domain.model.Store
import com.bukuwarung.app.domain.model.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PrinterManager {

    // Bluetooth printing via ESC/POS. Uses escpos-coffee library.
    // Caller must hold BLUETOOTH_CONNECT permission on Android 12+.
    suspend fun printViaBluetooth(context: Context, transaction: Transaction, store: Store?): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                // TODO: implement device picker + BluetoothConnection from escpos-coffee
                // Example flow:
                // 1. BluetoothAdapter → paired devices → user picks printer
                // 2. BluetoothConnection(address) → EscPos(connection)
                // 3. Build PrintTextBuilder with store name, items, total, footer
                // 4. escPos.print(style, text)
                error("Bluetooth print belum diimplementasi")
            }
        }
}
