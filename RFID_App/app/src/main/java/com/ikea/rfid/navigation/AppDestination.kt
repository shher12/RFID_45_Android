package com.ikea.rfid.navigation

import androidx.annotation.StringRes
import com.ikea.rfid.R

enum class AppDestination(
    val route: String,
    @field:StringRes val titleRes: Int,
    @field:StringRes val tabLabelRes: Int
) {
    Home(
        NavigationConstants.HOME_ROUTE, R.string.home, R.string.home),
    WriteTag(
        NavigationConstants.WRITE_TAG_ROUTE,
        R.string.encode_rfid,
        R.string.encode_tab
    ),
    ValidateTag(
        NavigationConstants.VALIDATE_TAG_ROUTE,
        R.string.validate_rfid,
        R.string.check_tab
    ),
    SearchPalette(
        NavigationConstants.SEARCH_PALETTE_ROUTE,
        R.string.inventory,
        R.string.search_tab
    ),
    LocateTag(
        NavigationConstants.LOCATE_TAG_ROUTE,
        R.string.locate_tag,
        R.string.locate_tag
    ),
    Settings(
        NavigationConstants.SETTINGS_ROUTE,
        R.string.settings,
        R.string.settings
    ),
    Connect(
        NavigationConstants.CONNECT_ROUTE,
        R.string.connect,
        R.string.connect
    )
}
