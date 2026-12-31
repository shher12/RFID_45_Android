package com.ikea.rfid.feature.about

import com.ikea.rfid.feature.about.contract.AboutEffect
import com.ikea.rfid.feature.about.contract.AboutEvent
import com.ikea.rfid.feature.about.contract.AboutState
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutViewModelTest {
    @Test
    fun initialStateIsExposedUnchanged() {
        val initialState = aboutState()
        val viewModel = AboutViewModel(initialState)

        assertEquals(initialState, viewModel.state.value)
    }

    @Test
    fun validatesSupportEmail() {
        assertTrue(aboutState(email = "rfid.support+store@example.co.uk").isSupportEmailValid)
        assertFalse(aboutState(email = "Not configured").isSupportEmailValid)
        assertFalse(aboutState(email = "support@localhost").isSupportEmailValid)
        assertFalse(aboutState(email = "invalid-email").isSupportEmailValid)
    }

    @Test
    fun validatesSupportPhone() {
        assertTrue(aboutState(phone = "+1 (555) 123-4567").isSupportPhoneValid)
        assertFalse(aboutState(phone = "Not configured").isSupportPhoneValid)
        assertFalse(aboutState(phone = "55512").isSupportPhoneValid)
        assertFalse(aboutState(phone = "1234567letters").isSupportPhoneValid)
    }

    @Test
    fun supportEmailClickedEmitsEffectForValidEmail() = runBlocking {
        val viewModel = AboutViewModel(aboutState(email = "support@example.com"))
        val effect = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.effects.first()
        }

        viewModel.onEvent(AboutEvent.SupportEmailClicked)

        assertEquals(AboutEffect.OpenSupportEmail("support@example.com"), effect.await())
    }

    @Test
    fun supportPhoneClickedEmitsEffectForValidPhone() = runBlocking {
        val viewModel = AboutViewModel(aboutState(phone = "+1 555 123 4567"))
        val effect = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.effects.first()
        }

        viewModel.onEvent(AboutEvent.SupportPhoneClicked)

        assertEquals(AboutEffect.OpenSupportPhone("+1 555 123 4567"), effect.await())
    }

    @Test
    fun backClickedEmitsNavigationEffect() = runBlocking {
        val viewModel = AboutViewModel(aboutState())
        val effect = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.effects.first()
        }

        viewModel.onEvent(AboutEvent.BackClicked)

        assertEquals(AboutEffect.NavigateBackToHome, effect.await())
    }

    @Test
    fun invalidSupportDetailsEmitNoEffects() = runBlocking {
        val invalidEmailViewModel = AboutViewModel(aboutState(email = "invalid"))
        val invalidPhoneViewModel = AboutViewModel(aboutState(phone = "Not configured"))

        invalidEmailViewModel.onEvent(AboutEvent.SupportEmailClicked)
        invalidPhoneViewModel.onEvent(AboutEvent.SupportPhoneClicked)

        assertEquals(
            null,
            withTimeoutOrNull(100) { invalidEmailViewModel.effects.first() }
        )
        assertEquals(
            null,
            withTimeoutOrNull(100) { invalidPhoneViewModel.effects.first() }
        )
    }

    private fun aboutState(
        email: String = "Not configured",
        phone: String = "Not configured"
    ) = AboutState(
        appName = "IKEA RFID Scan",
        version = "1.0",
        disclaimer = "Authorized use only.",
        usageHelp = listOf("Connect the reader."),
        supportEmail = email,
        supportPhone = phone
    )
}
