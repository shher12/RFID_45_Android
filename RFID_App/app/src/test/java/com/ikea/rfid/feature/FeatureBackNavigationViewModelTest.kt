package com.ikea.rfid.feature

import com.ikea.rfid.feature.connect.ConnectViewModel
import com.ikea.rfid.feature.connect.contract.ConnectEffect
import com.ikea.rfid.feature.connect.contract.ConnectEvent
import com.ikea.rfid.feature.connect.domain.RfidDevice
import com.ikea.rfid.feature.connect.domain.RfidDeviceRepository
import com.ikea.rfid.feature.locate.LocateTagViewModel
import com.ikea.rfid.feature.locate.contract.LocateTagEffect
import com.ikea.rfid.feature.locate.contract.LocateTagEvent
import com.ikea.rfid.feature.settings.SettingsViewModel
import com.ikea.rfid.feature.settings.contract.SettingsEffect
import com.ikea.rfid.feature.settings.contract.SettingsEvent
import com.ikea.rfid.feature.validate.ValidateTagViewModel
import com.ikea.rfid.feature.validate.contract.ValidateTagEffect
import com.ikea.rfid.feature.validate.contract.ValidateTagEvent
import com.ikea.rfid.feature.write.WriteTagViewModel
import com.ikea.rfid.feature.write.contract.WriteTagEffect
import com.ikea.rfid.feature.write.contract.WriteTagEvent
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FeatureBackNavigationViewModelTest {
    @Test
    fun backEventsEmitNavigationEffects() = runTest {
        val settings = SettingsViewModel()
        assertEffect(settings.effects, SettingsEffect.NavigateBackToHome) {
            settings.onEvent(SettingsEvent.BackClicked)
        }

        val locateTag = LocateTagViewModel()
        assertEffect(locateTag.effects, LocateTagEffect.NavigateBackToHome) {
            locateTag.onEvent(LocateTagEvent.BackClicked)
        }

        val connect = ConnectViewModel(BackNavigationRepository(), backgroundScope)
        assertEffect(connect.effects, ConnectEffect.NavigateBackToHome) {
            connect.onEvent(ConnectEvent.BackClicked)
        }

        val validateTag = ValidateTagViewModel()
        assertEffect(validateTag.effects, ValidateTagEffect.NavigateBackToHome) {
            validateTag.onEvent(ValidateTagEvent.BackClicked)
        }

        private class BackNavigationRepository : RfidDeviceRepository {
            override val connectedDevice = MutableStateFlow<RfidDevice?>(null)
            override fun isBluetoothSupported() = true
            override fun isBluetoothEnabled() = true
            override suspend fun initialize() = Unit
            override fun pairedDevices() = emptyList<RfidDevice>()
            override fun scanDevices(): Flow<RfidDevice> = emptyFlow()
            override suspend fun connect(device: RfidDevice) = Unit
            override suspend fun cancelConnection() = Unit
            override suspend fun disconnect() = Unit
        }

        val writeTag = WriteTagViewModel()
        assertEffect(writeTag.effects, WriteTagEffect.NavigateBackToHome) {
            writeTag.onEvent(WriteTagEvent.BackClicked)
        }
    }

    private suspend fun <Effect> assertEffect(
        effects: Flow<Effect>,
        expected: Effect,
        dispatch: () -> Unit
    ) = coroutineScope {
        val emittedEffect = async(start = CoroutineStart.UNDISPATCHED) {
            effects.first()
        }
        dispatch()
        assertEquals(expected, emittedEffect.await())
    }
}
