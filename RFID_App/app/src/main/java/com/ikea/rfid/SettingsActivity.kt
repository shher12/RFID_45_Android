package com.ikea.rfid

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ikea.rfid.fragments.settings.SettingsFragment

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        getSupportFragmentManager()
            .beginTransaction()
            .replace(R.id.container, SettingsFragment())
            .commit()
    }
}