package com.ikea.rfid.navigation

enum class AppDestination(val route: String, val title: String) {
    Home("home", "Home"),
    WriteTag("write-tag", "Encode RFID"),
    ValidateTag("validate-tag", "Validate RFID"),
    SearchPalette("search-palette", "Inventory"),
    LocateTag("locate-tag", "Locate Tag"),
    Settings("settings", "Settings"),
    Connect("connect", "Connect")
}
