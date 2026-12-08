package com.ikea.rfid.fragments.settings

import android.widget.CompoundButton
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceViewHolder
import androidx.preference.Preference.OnPreferenceChangeListener
import com.google.android.material.chip.Chip
import com.honeywell.rfidservice.ReaderVolume
import com.honeywell.rfidservice.rfid.AntennaPower
import com.honeywell.rfidservice.rfid.RfidReaderException
import com.honeywell.rfidservice.rfid.TagAdditionData
import com.ikea.rfid.MyApplication
import com.ikea.rfid.R
import com.ikea.rfid.utils.SpUtils
import com.ikea.rfid.views.MyPreference

class SettingsFragment : PreferenceFragmentCompat() {
    var mApp: MyApplication = MyApplication.getInstance()

    public override fun onCreatePreferences(
        savedInstanceState: android.os.Bundle?,
        rootKey: kotlin.String?
    ) {
        setPreferencesFromResource(R.xml.fragment_settings, rootKey)
        initCommonPreferences()
        initAntennaPowerPreferences()
        initAdditionData()
        initFastMode()
        initGeneral()
    }

    public override fun onDestroy() {
        super.onDestroy()
    }

    private fun initCommonPreferences() {
        findPreference<Preference>(getString(R.string.settings_key_scan_mode))
            ?.setOnPreferenceChangeListener(object : Preference.OnPreferenceChangeListener {
                public override fun onPreferenceChange(
                    preference: Preference,
                    newValue: kotlin.Any?
                ): kotlin.Boolean {
                    preference.setSummary(
                        getResources().getStringArray(R.array.settings_scan_mode_entries)
                            [(newValue as kotlin.String?)!!.toInt()]
                    )
                    return true
                }
            })
        findPreference<Preference>(getString(R.string.settings_key_scan_mode))?.setSummary(
            getResources().getStringArray(R.array.settings_scan_mode_entries)
                [SpUtils.getString(
                getResources().getString(
                    R.string.settings_key_scan_mode
                ), "0"
            )?.toInt() ?: 0]
        )
        findPreference<Preference>(getString(R.string.settings_key_rfid_sound))
            ?.setOnPreferenceChangeListener(object : Preference.OnPreferenceChangeListener {
                public override fun onPreferenceChange(
                    preference: Preference,
                    newValue: kotlin.Any
                ): kotlin.Boolean {
                    if (newValue as kotlin.Boolean) {
                        mApp.rfidMgr.setReaderVolume(ReaderVolume.MEDIUM)
                    } else {
                        mApp.rfidMgr.setReaderVolume(ReaderVolume.MUTE)
                    }
                    return true
                }
            })
    }

    private lateinit var mAntennaReadPower: ListPreference
    private lateinit var mAntennaWritePower: ListPreference
    private fun initAntennaPowerPreferences() {
        mAntennaReadPower =
            (findPreference(getString(R.string.settings_key_read_power)) as ListPreference?)!!
        mAntennaWritePower =
            (findPreference(getString(R.string.settings_key_write_power)) as ListPreference?)!!
        var ap: kotlin.Array<AntennaPower?>? = kotlin.arrayOfNulls<AntennaPower>(0)
        try {
            ap = mApp.mRfidReader?.getAntennaPower()
        } catch (e: RfidReaderException) {
            e.printStackTrace()
            return
        }
        if (null == ap || 0 >= ap.size) {
            return
        }
        mAntennaReadPower.setValue(java.lang.String.valueOf(ap[0]?.getReadPower() ?:0 ))
        mAntennaReadPower.setSummary(java.lang.String.valueOf(ap[0]?.getReadPower() ?:0 ))
        mAntennaWritePower.setValue(java.lang.String.valueOf(ap[0]?.getWritePower() ?:0 ))
        mAntennaWritePower.setSummary(java.lang.String.valueOf(ap[0]?.getWritePower() ?:0 ))
        mAntennaReadPower.onPreferenceChangeListener =
            OnPreferenceChangeListener { preference, newValue ->
                val `val` = newValue as kotlin.String
                try {
                    val ap: kotlin.Array<AntennaPower?> = kotlin.arrayOfNulls<AntennaPower>(1)
                    for (i in 0..0) {
                        ap[i] = AntennaPower(
                            i + 1, `val`.toInt(),
                            mAntennaWritePower.getValue().toInt()
                        )
                    }
                    mApp.mRfidReader?.setAntennaPower(ap)
                    preference.setSummary(`val`)
                } catch (e: RfidReaderException) {
                    e.printStackTrace()
                }
                true
            }
        mAntennaWritePower?.setOnPreferenceChangeListener { preference, newValue ->
            val `val` = newValue as kotlin.String
            val ap: kotlin.Array<AntennaPower?> = kotlin.arrayOfNulls<AntennaPower>(1)
            try {
                for (i in 0..0) {
                    ap[i] = AntennaPower(
                        i + 1,
                        mAntennaReadPower.getValue()?.toInt() ?: 0,
                        `val`.toInt()
                    )
                }
                mApp.mRfidReader?.setAntennaPower(ap)
                preference.setSummary(`val`)
            } catch (e: RfidReaderException) {
                e.printStackTrace()
            }
            true
        }
    }

    private fun initAdditionData() {
        val preference: Preference =
            findPreference<Preference>(getString(R.string.settings_key_addition_data))!!
        preference.setSummary(
            SpUtils.getString(
                getString(R.string.settings_key_addition_data),
                TagAdditionData.NONE.getName()
            )
        )
        preference.setOnPreferenceChangeListener(
            object : OnPreferenceChangeListener {
                public override fun onPreferenceChange(
                    preference: Preference,
                    newValue: kotlin.Any?
                ): kotlin.Boolean {
                    preference.setSummary(newValue as kotlin.String?)
                    return true
                }
            })
    }

    private val mChips: kotlin.collections.MutableList<Chip?> = java.util.ArrayList<Chip?>()
    private fun initFastMode() {
        findPreference<Preference>(getString(R.string.settings_key_pause_percentage))
            ?.setOnPreferenceChangeListener(object : Preference.OnPreferenceChangeListener {
                public override fun onPreferenceChange(
                    preference: Preference,
                    newValue: kotlin.Any?
                ): kotlin.Boolean {
                    preference.setSummary(
                        getResources().getStringArray(
                            R.array.settings_pause_percentage_entries
                        )
                            [(newValue as kotlin.String?)!!.toInt()] + "%"
                    )
                    return true
                }
            })
        findPreference<MyPreference>(getString(R.string.settings_key_fast_mode_params))
            ?.setOnBindViewListener(object : MyPreference.OnBindViewListener {
            override fun onBindViewCalled(view: PreferenceViewHolder?) {
                if (view == null) return
                initView(view)
                loadSettings()
            }
        })

        val array: kotlin.Array<kotlin.String?> =
            getResources().getStringArray(R.array.settings_pause_percentage_entryValues)
        val scenario: String? = SpUtils.getString(
            getResources().getString(R.string.settings_key_pause_percentage), "0"
        )
        for (i in array.indices) {
            if (scenario == array[i]) {
                val scenarios: kotlin.Array<kotlin.String?> = getResources().getStringArray(
                    R.array.settings_pause_percentage_entries
                )
                findPreference<Preference>(getString(R.string.settings_key_pause_percentage))
                    ?.setSummary(scenarios[i] + "%")
                break
            }
        }
    }

    private fun loadSettings() {
        for (i in mChips.indices) {
            mChips.get(i)?.setChecked(
                SpUtils.getBoolean((mChips.get(i)?.getTag()) as kotlin.String?, false)
            )
        }
    }

    private fun initView(view: PreferenceViewHolder) {
        val listener: CompoundButton.OnCheckedChangeListener =
            object : CompoundButton.OnCheckedChangeListener {
                override fun onCheckedChanged(
                    buttonView: CompoundButton,
                    isChecked: kotlin.Boolean
                ) {
                    val key = buttonView.getTag() as kotlin.String?
                    SpUtils.putBoolean(key, isChecked)
                }
            }
        val mCountChip: Chip = view.findViewById(R.id.cp_count) as Chip
        mCountChip.setOnCheckedChangeListener(listener)
        val mRssiChip: Chip = view.findViewById(R.id.cp_rssi) as Chip
        mRssiChip.setOnCheckedChangeListener(listener)
        val mAntChip: Chip = view.findViewById(R.id.cp_ant) as Chip
        mAntChip.setOnCheckedChangeListener(listener)
        val mFreqChip: Chip = view.findViewById(R.id.cp_frequency) as Chip
        mFreqChip.setOnCheckedChangeListener(listener)
        val mTimeChip: Chip = view.findViewById(R.id.cp_time) as Chip
        mTimeChip.setOnCheckedChangeListener(listener)
        val mRfuChip: Chip = view.findViewById(R.id.cp_rfu) as Chip
        mRfuChip.setOnCheckedChangeListener(listener)
        mRfuChip.setVisibility(android.view.View.GONE)
        val mProChip: Chip = view.findViewById(R.id.cp_pro) as Chip
        mProChip.setOnCheckedChangeListener(listener)
        val mDataChip: Chip = view.findViewById(R.id.cp_data) as Chip
        mDataChip.setOnCheckedChangeListener(listener)

        mCountChip.setTag(getString(R.string.fast_mode_key_count))
        mRssiChip.setTag(getString(R.string.fast_mode_key_rssi))
        mAntChip.setTag(getString(R.string.fast_mode_key_ant))
        mFreqChip.setTag(getString(R.string.fast_mode_key_freq))
        mTimeChip.setTag(getString(R.string.fast_mode_key_time))
        mRfuChip.setTag(getString(R.string.fast_mode_key_rfu))
        mProChip.setTag(getString(R.string.fast_mode_key_pro))
        mDataChip.setTag(getString(R.string.fast_mode_key_data))

        mChips.clear()
        mChips.add(mCountChip)
        mChips.add(mRssiChip)
        mChips.add(mAntChip)
        mChips.add(mFreqChip)
        mChips.add(mTimeChip)
        mChips.add(mRfuChip)
        mChips.add(mProChip)
        mChips.add(mDataChip)
    }

    private fun initGeneral() {
        findPreference<Preference>(getString(R.string.settings_key_temperature))
            ?.setOnPreferenceClickListener(object : Preference.OnPreferenceClickListener {
                public override fun onPreferenceClick(preference: Preference): kotlin.Boolean {
                    try {
                        preference.setSummary(mApp.mRfidReader?.getTemperature()?.let { "$it ℃" })
                    } catch (e: RfidReaderException) {
                        e.printStackTrace()
                    }
                    return true
                }
            })
        findPreference<Preference>(getString(R.string.settings_key_module_version))
            ?.setOnPreferenceClickListener(object : Preference.OnPreferenceClickListener {
                public override fun onPreferenceClick(preference: Preference): kotlin.Boolean {
                    try {
                        val hardwareVersion: kotlin.String? = mApp.mRfidReader?.getHardwareVersion()
                        val softwareVersion: kotlin.String? = mApp.mRfidReader?.getSoftwareVersion()
                        preference.setSummary(
                            java.lang.String.format(
                                getString(R.string.settings_version_result),
                                hardwareVersion, softwareVersion
                            )
                        )
                    } catch (e: RfidReaderException) {
                        e.printStackTrace()
                    }
                    return true
                }
            })
        findPreference<Preference>(getString(R.string.settings_key_battery_level))
            ?.setOnPreferenceClickListener(object : Preference.OnPreferenceClickListener {
                public override fun onPreferenceClick(preference: Preference): kotlin.Boolean {
                    preference.setSummary(mApp.rfidMgr.getBatteryLevel() + "%")
                    return true
                }
            })
        findPreference<Preference>(getString(R.string.settings_key_battery_temperature))
            ?.setOnPreferenceClickListener(object : Preference.OnPreferenceClickListener {
                public override fun onPreferenceClick(preference: Preference): kotlin.Boolean {
                    preference.setSummary("${mApp.rfidMgr.getBatteryTemperature()} ℃")
                    return true
                }
            })
        findPreference<Preference>(getString(R.string.settings_key_ble_module_version))
            ?.setOnPreferenceClickListener(object : Preference.OnPreferenceClickListener {
                public override fun onPreferenceClick(preference: Preference): kotlin.Boolean {
                    val softwareVersion: kotlin.String? = mApp.rfidMgr.getBluetoothModuleSwVersion()
                    val hardwareVersion: kotlin.String? = mApp.rfidMgr.getBluetoothModuleHwVersion()
                    preference.setSummary(
                        java.lang.String.format(
                            getString(R.string.settings_version_result),
                            hardwareVersion, softwareVersion
                        )
                    )
                    return true
                }
            })
    }
}
