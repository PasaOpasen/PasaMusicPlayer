package com.pasa.musicplayer.domain

object OutputDisconnect {
    const val TYPE_BLUETOOTH_SCO = 7
    const val TYPE_BLUETOOTH_A2DP = 8
    const val TYPE_WIRED_HEADSET = 3
    const val TYPE_WIRED_HEADPHONES = 4
    const val TYPE_USB_DEVICE = 11
    const val TYPE_USB_ACCESSORY = 12
    const val TYPE_USB_HEADSET = 22
    const val TYPE_BLE_HEADSET = 26
    const val TYPE_BLE_SPEAKER = 27

    enum class Kind { WIRED, BLUETOOTH, OTHER }

    fun kind(type: Int): Kind = when (type) {
        TYPE_BLUETOOTH_SCO, TYPE_BLUETOOTH_A2DP, TYPE_BLE_HEADSET, TYPE_BLE_SPEAKER -> Kind.BLUETOOTH
        TYPE_WIRED_HEADSET, TYPE_WIRED_HEADPHONES, TYPE_USB_HEADSET, TYPE_USB_DEVICE, TYPE_USB_ACCESSORY -> Kind.WIRED
        else -> Kind.OTHER
    }

    fun shouldPause(
        kind: Kind,
        pauseWired: Boolean,
        pauseBluetooth: Boolean,
    ): Boolean = when (kind) {
        Kind.WIRED -> pauseWired
        Kind.BLUETOOTH -> pauseBluetooth
        Kind.OTHER -> pauseWired || pauseBluetooth
    }
}
