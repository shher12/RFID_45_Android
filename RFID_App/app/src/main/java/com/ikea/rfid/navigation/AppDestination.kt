package com.ikea.rfid.navigation

enum class AppDestination(val route: String, val title: String) {
    Home("home", "Home"),
    WriteTag("write-tag", "Write Tag"),
    ValidateTag("validate-tag", "Validate Tag"),
    SearchPalette("search-palette", "Search Pallete"),
    Settings("settings", "Settings")
}
