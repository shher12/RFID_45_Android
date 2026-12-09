package com.ikea.rfid.navigation

import androidx.annotation.StringRes
import com.ikea.rfid.R

enum class AppDestination(val route: String, @field:StringRes val titleRes: Int) {
    Home("home", R.string.home),
    WriteTag("write-tag", R.string.encode_rfid),
    ValidateTag("validate-tag", R.string.validate_rfid),
    SearchPalette("search-palette", R.string.inventory),
    LocateTag("locate-tag", R.string.locate_tag),
    Settings("settings", R.string.settings),
    Connect("connect", R.string.connect)
}
