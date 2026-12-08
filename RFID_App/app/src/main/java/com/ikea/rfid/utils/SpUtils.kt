package com.ikea.rfid.utils

import android.content.SharedPreferences
import androidx.preference.PreferenceManager
import com.ikea.rfid.MyApplication
import androidx.core.content.edit

object SpUtils {
    fun putBoolean(key: String?, value: Boolean) {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        sp.edit { putBoolean(key, value) }
    }

    fun getBoolean(key: String?, defValue: Boolean): Boolean {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        return sp.getBoolean(key, defValue)
    }

    fun putInt(key: String?, value: Int) {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        sp.edit { putInt(key, value) }
    }

    fun getInt(key: String?, defValue: Int): Int {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        return sp.getInt(key, defValue)
    }

    fun putLong(key: String?, value: Long) {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        sp.edit().putLong(key, value).apply()
    }

    fun getLong(key: String?, defValue: Long): Long {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        return sp.getLong(key, defValue)
    }

    fun putString(key: String?, value: String?) {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        sp.edit().putString(key, value).apply()
    }

    fun getString(key: String?, defValue: String?): String? {
        val sp: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(MyApplication.getInstance())
        return sp.getString(key, defValue)
    }
}
