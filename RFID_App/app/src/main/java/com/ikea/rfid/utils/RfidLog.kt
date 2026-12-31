package com.ikea.rfid.utils

import android.util.Log
import com.ikea.rfid.BuildConfig

object RfidLog {
    val LOGGING_ENABLED: Boolean = BuildConfig.DEBUG

    fun debug(tag: String, message: String) {
        if (LOGGING_ENABLED) Log.d(tag, message)
    }

    fun info(tag: String, message: String) {
        if (LOGGING_ENABLED) Log.i(tag, message)
    }

    fun warning(tag: String, message: String, throwable: Throwable? = null) {
        if (LOGGING_ENABLED) {
            if (throwable == null) Log.w(tag, message) else Log.w(tag, message, throwable)
        }
    }

    fun error(tag: String, message: String, throwable: Throwable? = null) {
        if (LOGGING_ENABLED) {
            if (throwable == null) Log.e(tag, message) else Log.e(tag, message, throwable)
        }
    }
}
