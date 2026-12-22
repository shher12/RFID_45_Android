package com.ikea.rfid.feature.home.contract

import com.ikea.rfid.navigation.AppDestination

sealed interface HomeEffect {
    data class Navigate(val destination: AppDestination) : HomeEffect
}
