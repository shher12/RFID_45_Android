package com.ikea.rfid.fragments.settings

import android.content.DialogInterface
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.preference.EditTextPreference
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.ikea.rfid.MyApplication
import com.ikea.rfid.R
import com.ikea.rfid.common.SpKeys
import com.ikea.rfid.rfid.WorkMode
import org.json.JSONException
import org.json.JSONObject

class SettingsScenarioFragment : PreferenceFragmentCompat(), Preference.OnPreferenceChangeListener {
    var mApp: MyApplication = MyApplication.getInstance()
    private var mScenarioListPre: ListPreference? = null
    private var mTargetInterval: EditTextPreference? = null
    private var mEditPreference: Preference? = null

    public override fun onCreatePreferences(
        savedInstanceState: android.os.Bundle?,
        rootKey: kotlin.String?
    ) {
        setPreferencesFromResource(R.xml.fragment_settings_scenario, rootKey)
        initScenario()
        updatePreference()
    }

    private fun initScenario() {
        mEditPreference = findPreference(getString(R.string.settings_key_scenario_custom))
        mEditPreference?.setVisible(
            WorkMode.Companion.getInstance().currentScenario == WorkMode.Companion.MODE_CUSTOM
        )
        mEditPreference?.setOnPreferenceClickListener({ preference ->
            showScenarioEditDialog()
            true
        })
        mScenarioListPre = findPreference(SpKeys.KEY_SCENARIO)
        if (null == mScenarioListPre?.getEntry()) {
            mScenarioListPre?.setValue(
                WorkMode.Companion.getInstance().currentScenario.toString()
            )
        }
        mScenarioListPre?.setSummary(buildSummary())
        mScenarioListPre?.setOnPreferenceChangeListener(this)

        mTargetInterval = findPreference(getString(R.string.settings_key_scenario_target_interval))
        mTargetInterval?.setDialogLayoutResource(R.layout.dialog_edit)
        mTargetInterval?.setOnPreferenceChangeListener(this)
    }

    public override fun onPreferenceChange(
        preference: Preference,
        newValue: kotlin.Any?
    ): kotlin.Boolean {
        if (preference === mTargetInterval) {
            val value = newValue as kotlin.String
            try {
                if (value.length > 6 || newValue.toInt() <= 0) {
                    Toast.makeText(
                        getContext(),
                        getString(R.string.settings_scenario_invalid_value),
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
            } catch (e: java.lang.NumberFormatException) {
                e.printStackTrace()
                Toast.makeText(
                    getContext(),
                    getString(R.string.settings_scenario_invalid_value),
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else if (preference === mScenarioListPre) {
            val `val` = newValue as kotlin.String
            WorkMode.Companion.getInstance().enableMode(`val`.toInt(), mApp.mRfidReader)
            (preference as ListPreference).setValue(`val`)
            updatePreference()
            return true
        }
        return true
    }

    private fun buildSummary(): kotlin.String {
        val entry = mScenarioListPre?.getEntry()?.toString().orEmpty()
        val description = WorkMode.Companion.getInstance().getModeDescription(
                    WorkMode.Companion.getInstance().currentScenario,
                    mApp.mRfidReader
                )
        return "$entry ($description)"
    }

    private fun updatePreference() {
        mEditPreference?.setVisible(
            WorkMode.Companion.getInstance()
                .currentScenario == WorkMode.Companion.MODE_CUSTOM
        )
        mTargetInterval?.setVisible(
            WorkMode.Companion.getInstance()
                .currentScenario == WorkMode.Companion.MODE_MASS_TAG_MULTI_INVENTORY
        )
        mScenarioListPre?.setSummary(buildSummary())
    }

    private fun showScenarioEditDialog() {
        ScenarioEditDialog().show()
    }

    private inner class ScenarioEditDialog {
        var mSPSession: Spinner? = null
        var mSPProfile: Spinner? = null
        var mSPTarget: Spinner? = null
        var mSPQ: Spinner? = null

        var mDialog: android.app.AlertDialog? = null

        init {
            init()
        }

        inline fun <reified T : Any> createAdapter(values: Array<out T?>?): ArrayAdapter<T> {
            val items = values?.filterNotNull()?.toTypedArray() ?: emptyArray()
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                items
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            return adapter
        }

        fun init() {
            val editView: android.view.View = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_scenario_custom_edit, null)
            mSPSession = editView.findViewById<Spinner>(R.id.sp_session)
            mSPProfile = editView.findViewById<Spinner>(R.id.sp_profile)
            mSPTarget = editView.findViewById<Spinner>(R.id.sp_target)
            mSPQ = editView.findViewById<Spinner>(R.id.sp_qvalue)

            val customObject: JSONObject = WorkMode.Companion.getInstance().getMode(
                WorkMode.Companion.MODE_CUSTOM, mApp.mRfidReader
            ) ?: run {
                Toast.makeText(
                    requireContext(),
                    "Unable to load custom scenario settings",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val session_adapter: ArrayAdapter<kotlin.String> = createAdapter<kotlin.String>(
                WorkMode.Companion.getInstance().getSessions(mApp.mRfidReader)
            )
            mSPSession?.setAdapter(session_adapter)
            val target_adapter: ArrayAdapter<kotlin.String> = createAdapter<kotlin.String>(
                WorkMode.Companion.getInstance().getTargets(mApp.mRfidReader)
            )
            mSPTarget?.setAdapter(target_adapter)
            val profile_adapter: ArrayAdapter<kotlin.String> = createAdapter<kotlin.String>(
                WorkMode.Companion.getInstance().getProfiles(mApp.mRfidReader)
            )
            mSPProfile?.setAdapter(profile_adapter)
            val qval_adapter: ArrayAdapter<kotlin.String> = createAdapter<kotlin.String>(
                WorkMode.Companion.getInstance().getQValues(mApp.mRfidReader)
            )
            mSPQ?.setAdapter(qval_adapter)

            try {
                val sessionId = customObject.getInt(WorkMode.Companion.KEY_SESSION)
                mSPSession?.setSelection(sessionId)
                var profileId = customObject.getInt(WorkMode.Companion.KEY_PROFILEID)
                if (!mApp.checkIsRFIDReady() &&
                    WorkMode.Companion.getInstance().getProfiles(mApp.mRfidReader)?.size?.toInt()
                        ?.toInt()?.toInt()?.let { profileId > it } == true
                ) {
                    profileId =
                        WorkMode.Companion.getInstance().getProfiles(mApp.mRfidReader)?.size ?: 0
                }
                mSPProfile?.setSelection(profileId - 1)
                val targetId = customObject.getInt(WorkMode.Companion.KEY_TARGET)
                mSPTarget?.setSelection(targetId)
                val qValueId = customObject.getInt(WorkMode.Companion.KEY_QVALUE)
                mSPQ?.setSelection(qValueId)
            } catch (e: JSONException) {
                e.printStackTrace()
            }

            val builder = android.app.AlertDialog.Builder(getContext())
            mDialog = builder.setView(editView).setPositiveButton(
                R.string.ok,
                DialogInterface.OnClickListener { dialog: DialogInterface?, which: kotlin.Int ->
                    try {
                        customObject.put(
                            WorkMode.Companion.KEY_SESSION,
                            mSPSession?.getSelectedItemPosition() ?: 0
                        )
                        customObject.put(
                            WorkMode.Companion.KEY_TARGET,
                            mSPTarget?.getSelectedItemPosition() ?: 0
                        )

                        customObject.put(
                            WorkMode.Companion.KEY_QVALUE,
                            mSPQ?.getSelectedItemPosition() ?: 0
                        )
                        // profile value is 1, 2, 3, 4，position index is 0, 1, 2, 3, so profile = position + 1
                        customObject.put(
                            WorkMode.Companion.KEY_PROFILEID,
                            mSPProfile?.getSelectedItemPosition()?.plus(1) ?: 0 //TODO check this 0
                        )
                        WorkMode.Companion.getInstance().saveCustomMode(mApp.mRfidReader)
                        updatePreference()
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }).setNegativeButton(R.string.cancel, object : DialogInterface.OnClickListener {
                override fun onClick(dialog: DialogInterface?, which: kotlin.Int) {}
            }).setTitle(R.string.settings_scenario_custom_edit).create()
        }

        fun show() {
            mDialog!!.show()
        }
    }
}
