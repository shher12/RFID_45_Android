package com.ikea.rfid.rfid

import android.util.Log
import com.honeywell.rfidservice.rfid.Region
import com.honeywell.rfidservice.rfid.RfidReader
import com.honeywell.rfidservice.rfid.RfidReaderException
import com.ikea.rfid.utils.SpUtils
import org.json.JSONException
import org.json.JSONObject
import java.lang.ref.WeakReference
import com.honeywell.rfidservice.rfid.Gen2
import com.ikea.rfid.navigation.NavigationConstants

class WorkMode private constructor() {
    var currentScenario: Int = MODE_ANTI_INTERENCE
        private set

    private val mScenarioSilion: ScenarioCommon = ScenarioSilion(this)
    private val mScenarioHon: ScenarioCommon = ScenarioHon(this)

    private var mRegion: Region? = null

    init {
        init()
    }

    private fun init() {
        this.currentScenario = SpUtils.getString(
            NavigationConstants.KEY_SCENARIO,
            "" + MODE_ANTI_INTERENCE
        )?.toInt() ?: MODE_ANTI_INTERENCE
        //TODO check above return
    }

    fun enableMode(mode: Int, rfidReader: RfidReader?): Boolean {
        if (null == mRegion && isHonReader(rfidReader)) {
            return updateRegion(mode, rfidReader)
        }
        val modeObj = getModeInternal(mode, rfidReader) ?: return false
        Log.i(TAG, "enableMode Mode =" + modeObj.toString() + " mode=" + mode)
        this.currentScenario = mode
        try {
            if (null != rfidReader) {
                var s: Gen2.Session? = Gen2.Session.Session0
                val sid = modeObj.getInt(KEY_SESSION)
                when (sid) {
                    0 -> s = Gen2.Session.Session0
                    1 -> s = Gen2.Session.Session1
                    2 -> s = Gen2.Session.Session2
                    3 -> s = Gen2.Session.Session3
                }
                return rfidReader.setWorkMode(
                    s, modeObj.getInt(KEY_PROFILEID),
                    modeObj.getInt(KEY_TARGET),
                    modeObj.getInt(KEY_QVALUE) - 1
                ) // Auto value is -1, minus 1
            }
        } catch (e: JSONException) {
            e.printStackTrace()
        }
        return false
    }

    private fun getScenarioImpl(rfidReader: RfidReader?): ScenarioCommon {
        return if (isHonReader(rfidReader)) mScenarioHon else mScenarioSilion
    }

    private fun getScenarioImpl(isHonReader: Boolean): ScenarioCommon {
        return if (isHonReader) mScenarioHon else mScenarioSilion
    }

    private fun getModeInternal(id: Int, rfidReader: RfidReader?): JSONObject? {
        return getScenarioImpl(rfidReader).getScenarioParams(id)?.jsonInternal
    }

    fun getMode(id: Int, rfidReader: RfidReader?): JSONObject? {
        return getScenarioImpl(rfidReader).getScenarioParams(id)?.json
    }

    fun getModeDescription(id: Int, rfidReader: RfidReader?): String {
        return getScenarioImpl(rfidReader).getScenarioParams(id).toString()
    }

    fun saveCustomMode(reader: RfidReader?): Boolean {
        val jsonObject = getModeInternal(MODE_CUSTOM, reader)
        if (null != jsonObject) {
            try {
                jsonObject.put(KEY_IS_HON_READER, isHonReader(reader))
            } catch (e: JSONException) {
                e.printStackTrace()
                return false
            }
            var doSave = true
            if (this.currentScenario == MODE_CUSTOM && null != reader) {
                if (!enableMode(this.currentScenario, reader)) {
                    doSave = false
                }
            }
            if (doSave) {
                SpUtils.putString(PRE_CUSTOM_SCENARIO, jsonObject.toString())
                getScenarioImpl(reader).updateCustomMode()
            }
            return doSave
        }
        return false
    }

    private fun readCustomMode(isHonReader: Boolean): JSONObject? {
        val json: String? = SpUtils.getString(PRE_CUSTOM_SCENARIO, null)
        if (null != json && json.length > 0) {
            val jsonObject: JSONObject?
            try {
                jsonObject = JSONObject(json)
            } catch (e: JSONException) {
                e.printStackTrace()
                return null
            }
            try {
                val isHonReaderSaved = jsonObject.getBoolean(KEY_IS_HON_READER)
                if (isHonReader == isHonReaderSaved) {
                    return jsonObject
                }
            } catch (e: JSONException) {
                // Does not contains the key, maybe upgrade the app from
                // the old version which is not support HonReader.
                // It is normal, so not print the error message.
            }
        }
        // Not set before, or connect a different module, regarded as anti-interference.
        // Get json for user to prevent the json object is modified in some case.
        return getScenarioImpl(isHonReader).getScenarioParamsAntiInterference().json
    }

    private fun isHonReader(reader: RfidReader?): Boolean {
        return null != reader && reader.available() && reader.isHonReader()
    }

    fun getSessions(reader: RfidReader?): Array<String?>? {
        return getScenarioImpl(reader).getSessions()
    }

    fun getProfiles(reader: RfidReader?): Array<String?>? {
        return getScenarioImpl(reader).getProfiles()
    }

    fun getTargets(reader: RfidReader?): Array<String?>? {
        return getScenarioImpl(reader).getTargets()
    }

    fun getQValues(reader: RfidReader?): Array<String?>? {
        return getScenarioImpl(reader).getQValues()
    }

    private fun updateRegion(mode: Int, reader: RfidReader?): Boolean {
        if (!isHonReader(reader)) {  // Silion module doesn't care about the region
            return true
        }
        try {
            return updateRegion(mode, reader?.getRegion() as Region?, reader)
        } catch (e: RfidReaderException) {
            e.printStackTrace()
        }
        return false
    }

    private fun updateRegion(mode: Int, region: Region?, reader: RfidReader?): Boolean {
        if (!isHonReader(reader)) {  // Silion module doesn't care about the region
            return true
        }
        if (region !== mRegion) {
            mRegion = region
            return enableMode(mode, reader)
        }
        return true
    }

    fun updateRegion(region: Region?, reader: RfidReader?): Boolean {
        return updateRegion(this.currentScenario, region, reader)
    }

    interface IToStrings {
        fun session2String(session: Int): String?
        fun profile2String(profile: Int): String?
        fun target2String(target: Int): String?
        fun qValue2String(qValue: Int): String?
    }

    abstract class ScenarioParams protected constructor(private val mToStrings: IToStrings?) {
        abstract fun getSession(): Int
        abstract fun getProfile(): Int
        abstract fun getTarget(): Int
        abstract fun getQValue(): Int

        abstract fun setSession(session: Int): Boolean
        abstract fun setProfile(profile: Int): Boolean
        abstract fun setTarget(target: Int): Boolean
        abstract fun setQValue(qValue: Int): Boolean

        abstract val json: JSONObject?
        abstract val jsonInternal: JSONObject

        override fun toString(): String {
            if (null != mToStrings) {
                return "Session: " + mToStrings.session2String(getSession()) +
                        " Profile: " + mToStrings.profile2String(getProfile()) +
                        " Target: " + mToStrings.target2String(getTarget()) +
                        " Q: " + mToStrings.qValue2String(getQValue())
            } else {
                return "Session: " + getSession() +
                        " Profile: " + getProfile() +
                        " Target: " + getTarget() +
                        " Q: " + getQValue()
            }
        }
    }

    private class ScenarioParamsMutable(
        session: Int, profile: Int, target: Int, qValue: Int,
        toStrings: IToStrings?
    ) : ScenarioParams(toStrings) {
        private val mJsonObj: JSONObject
        private var session = session
        private var profile = profile
        private var target = target
        private var qValue = qValue

        init {
            mJsonObj = JSONObject()
            try {
                mJsonObj.put(KEY_SESSION, session)
                mJsonObj.put(KEY_PROFILEID, profile)
                mJsonObj.put(KEY_TARGET, target)
                mJsonObj.put(KEY_QVALUE, qValue)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        }

        override fun getSession(): Int = session

        override fun getProfile(): Int = profile

        override fun getTarget(): Int = target

        override fun getQValue(): Int = qValue

        override fun setSession(session: Int): Boolean {
            try {
                mJsonObj.put(KEY_SESSION, session)
                this.session = session
                return true
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return false
        }

        override fun setProfile(profile: Int): Boolean {
            try {
                mJsonObj.put(KEY_PROFILEID, profile)
                this.profile = profile
                return true
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return false
        }

        override fun setTarget(target: Int): Boolean {
            try {
                mJsonObj.put(KEY_TARGET, target)
                this.target = target
                return true
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return false
        }

        override fun setQValue(qValue: Int): Boolean {
            try {
                mJsonObj.put(KEY_QVALUE, qValue)
                this.qValue = qValue
                return true
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return false
        }

        override val json: JSONObject
            get() = mJsonObj

        override val jsonInternal: JSONObject
            get() = mJsonObj
    }

    private class ScenarioParamsImmutable(
        private val sessionValue: Int,
        private val profileValue: Int,
        private val targetValue: Int,
        private val qValueValue: Int,
        toStrings: IToStrings?
    ) : ScenarioParams(toStrings) {
        private val mJsonObj: JSONObject
        private val mJsonObjForUser: JSONObject

        init {
            mJsonObj = JSONObject()
            mJsonObjForUser = JSONObject()
            try {
                mJsonObj.put(KEY_SESSION, sessionValue)
                mJsonObj.put(KEY_PROFILEID, profileValue)
                mJsonObj.put(KEY_TARGET, targetValue)
                mJsonObj.put(KEY_QVALUE, qValueValue)

                mJsonObjForUser.put(KEY_SESSION, sessionValue)
                mJsonObjForUser.put(KEY_PROFILEID, profileValue)
                mJsonObjForUser.put(KEY_TARGET, targetValue)
                mJsonObjForUser.put(KEY_QVALUE, qValueValue)
            } catch (e: JSONException) {
                e.printStackTrace()
            }
        }

        override fun getSession(): Int = sessionValue

        override fun getProfile(): Int = profileValue

        override fun getTarget(): Int = targetValue

        override fun getQValue(): Int = qValueValue

        override fun setSession(session: Int): Boolean {
            return false
        }

        override fun setProfile(profile: Int): Boolean {
            return false
        }

        override fun setTarget(target: Int): Boolean {
            return false
        }

        override fun setQValue(qValue: Int): Boolean {
            return false
        }

        override val json: JSONObject
            get() = mJsonObjForUser

        override val jsonInternal: JSONObject
            get() = mJsonObj
    }

    private abstract class ScenarioCommon(workMode: WorkMode?, private val mIsHonReader: Boolean) :
        IToStrings {
        private val mRef: WeakReference<WorkMode?>
        private var CUSTOM: ScenarioParams? = null

        init {
            mRef = WeakReference<WorkMode?>(workMode)
        }

        protected val workMode: WorkMode?
            get() = mRef.get()

        abstract fun getSessions(): Array<String?>?
        abstract fun getProfiles(): Array<String?>?
        abstract fun getTargets(): Array<String?>?
        abstract fun getQValues(): Array<String?>?

        abstract fun getScenarioParamsAntiInterference(): ScenarioParams
        abstract fun getScenarioParamsMultiTagsInventory(): ScenarioParams
        abstract fun getScenarioParamsMassTagsSingleInventory(): ScenarioParams
        abstract fun getScenarioParamsMassTagsMultiInventory(): ScenarioParams
        abstract fun getScenarioParamsSingleTagFast(): ScenarioParams
        abstract fun getScenarioParamsMultiTagsFast(): ScenarioParams

        val scenarioParamsCustom: ScenarioParams?
            get() {
                if (null == CUSTOM) {
                    if (!updateCustomMode()) {
                        return null
                    }
                }
                return CUSTOM
            }

        fun updateCustomMode(): Boolean {
            val workMode = this.workMode
            if (null == workMode) {
                return false
            }
            val customObject = workMode.readCustomMode(mIsHonReader)
            if (null != customObject) {
                try {
                    val sessionId = customObject.getInt(KEY_SESSION)
                    val profileId = customObject.getInt(KEY_PROFILEID)
                    val targetId = customObject.getInt(KEY_TARGET)
                    val qValueId = customObject.getInt(KEY_QVALUE)
                    CUSTOM = ScenarioParamsMutable(
                        sessionId, profileId, targetId, qValueId, this
                    )
                    return true
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
            return false
        }

        fun getScenarioParams(mode: Int): ScenarioParams? {
            val scenarioParams: ScenarioParams?
            when (mode) {
                MODE_ANTI_INTERENCE -> scenarioParams =
                    this.getScenarioParamsAntiInterference()

                MODE_MULTI_TAG_INVENTORY -> scenarioParams =
                    this.getScenarioParamsMultiTagsInventory()

                MODE_MASS_TAG_SINGLE_INVENTORY -> scenarioParams =
                    this.getScenarioParamsMassTagsSingleInventory()

                MODE_MASS_TAG_MULTI_INVENTORY -> scenarioParams =
                    this.getScenarioParamsMassTagsMultiInventory()

                MODE_SINGLE_FAST -> scenarioParams =
                    this.getScenarioParamsSingleTagFast()

                MODE_MULTI_FAST -> scenarioParams =
                    this.getScenarioParamsMultiTagsFast()

                MODE_CUSTOM -> scenarioParams = this.scenarioParamsCustom
                else -> scenarioParams = this.scenarioParamsCustom
            }
            return scenarioParams
        }
    }

    private class ScenarioSilion(workMode: WorkMode?) : ScenarioCommon(workMode, false) {
        private val SESSIONS = arrayOf<String?>("S0", "S1", "S2", "S3")
        private val PROFILES = arrayOf<String?>("Prof1", "Prof2", "Prof3", "Prof4")
        private val TARGETS = arrayOf<String?>("A", "B", "A->B", "B->A")
        private val QS = arrayOf<String?>(
            "Auto", "0", "1", "2", "3", "4", "5", "6", "7",
            "8", "9", "10", "11", "12", "13", "14", "15"
        )

        private val ANTI_INTERFERENCE: ScenarioParams =
            ScenarioParamsImmutable(0, 1, 3, Q_AUTO, this)
        private val MULTI_TAGS_INVENTORY: ScenarioParams =
            ScenarioParamsImmutable(1, 1, 0, Q_AUTO, this)
        private val MASS_TAGS_SINGLE_INVENTORY: ScenarioParams =
            ScenarioParamsImmutable(2, 1, 0, Q_AUTO, this)
        private val MASS_TAGS_MULTI_INVENTORY: ScenarioParams =
            ScenarioParamsImmutable(2, 1, 0, Q_AUTO, this)
        private val SINGLE_TAG_FAST: ScenarioParams = ScenarioParamsImmutable(0, 3, 2, 1, this)
        private val MULTI_TAGS_FAST: ScenarioParams = ScenarioParamsImmutable(0, 3, 2, Q_AUTO, this)

        override fun getSessions(): Array<String?> {
            return SESSIONS
        }

        override fun getProfiles(): Array<String?> {
            return PROFILES
        }

        override fun getTargets(): Array<String?> {
            return TARGETS
        }

        override fun getQValues(): Array<String?> {
            return QS
        }

        override fun getScenarioParamsAntiInterference(): ScenarioParams {
            return ANTI_INTERFERENCE
        }

        override fun getScenarioParamsMultiTagsInventory(): ScenarioParams {
            return MULTI_TAGS_INVENTORY
        }

        override fun getScenarioParamsMassTagsSingleInventory(): ScenarioParams {
            return MASS_TAGS_SINGLE_INVENTORY
        }

        override fun getScenarioParamsMassTagsMultiInventory(): ScenarioParams {
            return MASS_TAGS_MULTI_INVENTORY
        }

        override fun getScenarioParamsSingleTagFast(): ScenarioParams {
            return SINGLE_TAG_FAST
        }

        override fun getScenarioParamsMultiTagsFast(): ScenarioParams {
            return MULTI_TAGS_FAST
        }

        override fun session2String(session: Int): String? {
            if (session >= 0 && session < SESSIONS.size) {
                return SESSIONS[session]
            }
            return "Invalid<" + session + ">"
        }

        override fun profile2String(profile: Int): String? {
            if (profile > 0 && profile <= PROFILES.size) {
                return PROFILES[profile - 1]
            }
            return "Invalid<" + profile + ">"
        }

        override fun target2String(target: Int): String? {
            if (target >= 0 && target < TARGETS.size) {
                return TARGETS[target]
            }
            return "Invalid<" + target + ">"
        }

        override fun qValue2String(qValue: Int): String? {
            if (qValue >= 0 && qValue < QS.size) {
                return QS[qValue]
            }
            return "Invalid<" + qValue + ">"
        }
    }

    private class ScenarioHon(workMode: WorkMode?) : ScenarioCommon(workMode, true) {
        private val SESSIONS = arrayOf<String?>("S0", "S1", "S2", "S3")
        private val PROFILES = arrayOf<String?>(
            "Prof1", "Prof3", "Prof5", "Prof7",
            "Prof11", "Prof12", "Prof13", "Prof15"
        )
        private val TARGETS = arrayOf<String?>("A", "B", "A<->B")
        private val QS = arrayOf<String?>(
            "Auto", "0", "1", "2", "3", "4", "5", "6", "7",
            "8", "9", "10", "11", "12", "13", "14", "15"
        )

        private val ANTI_INTERFERENCE_FOR_NA: ScenarioParams =
            ScenarioParamsImmutable(0, 4, 2, Q_AUTO, this)
        private val MULTI_TAGS_INVENTORY_FOR_NA: ScenarioParams =
            ScenarioParamsImmutable(1, 4, 0, Q_AUTO, this)
        private val MASS_TAGS_SINGLE_INVENTORY_FOR_NA: ScenarioParams =
            ScenarioParamsImmutable(2, 4, 0, Q_AUTO, this)
        private val MASS_TAGS_MULTI_INVENTORY_FOR_NA: ScenarioParams =
            ScenarioParamsImmutable(2, 4, 0, Q_AUTO, this)
        private val SINGLE_TAG_FAST: ScenarioParams = ScenarioParamsImmutable(0, 5, 2, 1, this)
        private val MULTI_TAGS_FAST: ScenarioParams = ScenarioParamsImmutable(0, 5, 2, Q_AUTO, this)

        private val ANTI_INTERFERENCE: ScenarioParams =
            ScenarioParamsImmutable(0, 3, 2, Q_AUTO, this)
        private val MULTI_TAGS_INVENTORY: ScenarioParams =
            ScenarioParamsImmutable(1, 3, 0, Q_AUTO, this)
        private val MASS_TAGS_SINGLE_INVENTORY: ScenarioParams =
            ScenarioParamsImmutable(2, 3, 0, Q_AUTO, this)
        private val MASS_TAGS_MULTI_INVENTORY: ScenarioParams =
            ScenarioParamsImmutable(2, 3, 0, Q_AUTO, this)

        override fun getSessions(): Array<String?> {
            return SESSIONS
        }

        override fun getProfiles(): Array<String?>{
            return PROFILES
        }

        override fun getTargets(): Array<String?> {
            return TARGETS
        }

        override fun getQValues(): Array<String?> {
            return QS
        }

        val isNARegion: Boolean
            get() {
                val workMode = this.workMode
                return null != workMode && Region.NA === workMode.mRegion
            }

        override fun getScenarioParamsAntiInterference(): ScenarioParams {
            return if (this.isNARegion) ANTI_INTERFERENCE_FOR_NA else ANTI_INTERFERENCE
        }

        override fun getScenarioParamsMultiTagsInventory(): ScenarioParams {
            return if (this.isNARegion) MULTI_TAGS_INVENTORY_FOR_NA else MULTI_TAGS_INVENTORY
        }

        override fun getScenarioParamsMassTagsSingleInventory(): ScenarioParams {
            return if (this.isNARegion) MASS_TAGS_SINGLE_INVENTORY_FOR_NA else MASS_TAGS_SINGLE_INVENTORY
        }

        override fun getScenarioParamsMassTagsMultiInventory(): ScenarioParams {
            return if (this.isNARegion) MASS_TAGS_MULTI_INVENTORY_FOR_NA else MASS_TAGS_MULTI_INVENTORY
        }

        override fun getScenarioParamsSingleTagFast(): ScenarioParams {
            return SINGLE_TAG_FAST
        }

        override fun getScenarioParamsMultiTagsFast(): ScenarioParams {
            return MULTI_TAGS_FAST
        }

        override fun session2String(session: Int): String? {
            if (session >= 0 && session < SESSIONS.size) {
                return SESSIONS[session]
            }
            return "Invalid<" + session + ">"
        }

        override fun profile2String(profile: Int): String? {
            if (profile > 0 && profile <= PROFILES.size) {
                return PROFILES[profile - 1]
            }
            return "Invalid<" + profile + ">"
        }

        override fun target2String(target: Int): String? {
            if (target >= 0 && target < TARGETS.size) {
                return TARGETS[target]
            }
            return "Invalid<" + target + ">"
        }

        override fun qValue2String(qValue: Int): String? {
            if (qValue >= 0 && qValue < QS.size) {
                return QS[qValue]
            }
            return "Invalid<" + qValue + ">"
        }
    }

    companion object {
        private const val PRE_CUSTOM_SCENARIO = "custome_scenario"
        private const val TAG = "WorkMode"

        const val MODE_ANTI_INTERENCE: Int = 1001
        const val MODE_MULTI_TAG_INVENTORY: Int = 1002
        const val MODE_MASS_TAG_SINGLE_INVENTORY: Int = 1003
        const val MODE_MASS_TAG_MULTI_INVENTORY: Int = 1004
        const val MODE_SINGLE_FAST: Int = 1005
        const val MODE_MULTI_FAST: Int = 1006
        const val MODE_CUSTOM: Int = 1007

        const val KEY_PROFILEID: String = "key_profileid"
        const val KEY_SESSION: String = "key_session"
        const val KEY_QVALUE: String = "key_qvalue"
        const val KEY_TARGET: String = "key_target"
        const val KEY_IS_HON_READER: String = "key_is_hon_reader"

        const val Q_AUTO: Int = 0

        private var sInstance: WorkMode? = null

        @Synchronized
        fun getInstance(): WorkMode {
            if (null == sInstance) {
                sInstance = WorkMode()
            }
            return sInstance!!
        }
    }
}
