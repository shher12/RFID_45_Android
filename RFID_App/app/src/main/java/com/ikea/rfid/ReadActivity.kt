package com.ikea.rfid

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.text.Editable
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatEditText
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.honeywell.rfidservice.EventListener
import com.honeywell.rfidservice.RfidManager
import com.honeywell.rfidservice.TriggerMode
import com.honeywell.rfidservice.rfid.OnTagReadListener
import com.honeywell.rfidservice.rfid.RfidReader
import com.honeywell.rfidservice.rfid.TagAdditionData
import com.honeywell.rfidservice.rfid.TagReadData
import com.honeywell.rfidservice.rfid.TagReadOption
import com.honeywell.rfidservice.utils.ByteUtils
import com.ikea.rfid.common.SpKeys
import com.ikea.rfid.rfid.WorkMode
import com.ikea.rfid.utils.SpUtils
import java.lang.ref.WeakReference
import kotlin.concurrent.Volatile

class ReadActivity : AppCompatActivity() {
    private lateinit var mRfidMgr: RfidManager
    private lateinit var mReader: RfidReader
    private val mApp: MyApplication = MyApplication.Companion.getInstance()
    private val mTagDataList: MutableList<TagInfo> = ArrayList<TagInfo>()

    private var mIsReadBtnClicked = false
    private var mBtnRead: Button? = null
    private var mAdapter: TagListAdapter? = null
    private var mTvRssi: TextView? = null

    private val NORMAL_READ = "Normal Read"
    private val FAST_READ = "Fast Read"
    private val LOCATE = "Locate"

    @Volatile
    private var mNormalReadThreadRun = false
    private var mNormalReadThread: Thread? = null

    private var mShowAddition = false
    private var mTargetSwitchInterval = 3000
    private var mCurrentTarget = 0 // 0 A, 1 B

    internal class TagInfo {
        lateinit var tagReadData: TagReadData
        var count: Int = 0
        var rssi: Int = -70
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mRfidMgr = mApp.rfidMgr
        mReader = mApp.mRfidReader!!

        setContentView(R.layout.activity_read)
        mBtnRead = findViewById<Button>(R.id.btn_read)
        mTvRssi = findViewById<TextView>(R.id.tv_rssi)

        mAdapter = TagListAdapter(this, mTagDataList)
        mAdapter!!.setOnItemClickListener(MyTagItemClickListener())
        mAdapter!!.setOnItemLongClickListener(object : TagListAdapter.OnItemLongClickListener {
            override fun onItemLongClicked(position: Int) {
                val menu: MutableMap<InventoryTagMenuDialog.Menu?, Any?> =
                    HashMap<InventoryTagMenuDialog.Menu?, Any?>()
                menu.put(
                    InventoryTagMenuDialog.Menu.LOCATE,
                    mApp.mInLocateMode &&
                            mTagDataList.get(position).tagReadData.getEpcHexStr()
                                .equals(mApp.mEPCSelected, ignoreCase = true)
                )
                val dialog = InventoryTagMenuDialog(
                    this@ReadActivity, menu
                )
                dialog.setOnMenuSelectListener(object : InventoryTagMenuDialog.OnMenuSelectListener {
                    override fun onMenuSelected(menu: InventoryTagMenuDialog.Menu?, value: Any?) {
                        if (InventoryTagMenuDialog.Menu.LOCATE == menu) {
                            mApp.mInLocateMode = java.lang.Boolean.TRUE == value
                            if (mApp.mInLocateMode) {
                                mApp.mEPCSelected =
                                    mTagDataList.get(position).tagReadData.getEpcHexStr()
                            }
                            mTvRssi!!.setVisibility(if (mApp.mInLocateMode) View.VISIBLE else View.GONE)
                        }
                    }
                })
                dialog.show()
            }
        })
        val layoutManager: LinearLayoutManager = LinearLayoutManager(this)
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL)
        val tags: RecyclerView = findViewById<RecyclerView>(R.id.rv_tags)
        tags.setAdapter(mAdapter)
        tags.setLayoutManager(layoutManager)
        tags.setHasFixedSize(false)

        mShowAddition = !TagAdditionData.NONE.getName().equals(
            SpUtils.getString(
                getString(R.string.settings_key_addition_data),
                TagAdditionData.NONE.getName()
            )
        )
    }

    override fun onResume() {
        super.onResume()
        mRfidMgr.addEventListener(mEventListener)
        showBtn()
    }

    override fun onPause() {
        super.onPause()
        mRfidMgr.removeEventListener(mEventListener)
        mIsReadBtnClicked = false
        stopRead()
    }

    private fun showBtn() {
        if (mIsReadBtnClicked) {
            mBtnRead!!.setText("Stop")
            mBtnRead!!.setTextColor(Color.rgb(255, 128, 0))
        } else {
            // see "settings_scan_mode_entries" and "settings_scan_mode_entryValues" in string.xml
            if (mApp.mInLocateMode) {
                mBtnRead!!.setText(LOCATE)
            } else if ("0" == SpUtils.getString(
                    getString(R.string.settings_key_scan_mode), "0"
                )
            ) {
                mBtnRead!!.setText(NORMAL_READ)
            } else {
                mBtnRead!!.setText(FAST_READ)
            }
            mBtnRead!!.setTextColor(Color.rgb(0, 0, 0))
        }
    }

    fun clickBtnRead(view: View?) {
        if (mApp.mInLocateMode) {
            if ("0" == SpUtils.getString(
                    getString(R.string.settings_key_scan_mode), "0"
                )
            ) {
                Toast.makeText(
                    this, "Only in fast mode can locate a tag.",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
            mIsReadBtnClicked = !mIsReadBtnClicked
            showBtn()
            mReader.setLocateEPC(mApp.mEPCSelected)
            if (mIsReadBtnClicked) {
                read()
            } else {
                stopRead()
            }
            return
        }
        mReader.setLocateEPC(null)
        if (mIsReadBtnClicked) {
            mIsReadBtnClicked = false
            stopRead()
        } else {
            mIsReadBtnClicked = true
            read()
        }

        showBtn()
    }

    private val mEventListener: EventListener = object : EventListener {
        public override fun onDeviceConnected(o: Any?) {
        }

        public override fun onDeviceDisconnected(o: Any?) {
        }

        public override fun onUsbDeviceAttached(o: Any?) {
        }

        public override fun onUsbDeviceDetached(o: Any?) {
        }

        public override fun onReaderCreated(b: Boolean, rfidReader: RfidReader) {
        }

        public override fun onRfidTriggered(trigger: Boolean) {
            if (mIsReadBtnClicked || !trigger) {
                mIsReadBtnClicked = false
                stopRead()

                runOnUiThread(object : Runnable {
                    override fun run() {
                        showBtn()
                    }
                })
            } else {
                runOnUiThread(Runnable { read() })
            }
        }

        public override fun onTriggerModeSwitched(triggerMode: TriggerMode?) {
        }

        public override fun onReceivedFindingTag(i: Int) {
        }
    }

    private val isReaderAvailable: Boolean
        get() = mReader != null && mReader.available()

    private fun getStringFromEditText(et: AppCompatEditText): String? {
        val text: Editable? = et.getText()
        if (null != text) {
            return text.toString()
        }
        return null
    }

    private fun read() {
        if (!this.isReaderAvailable) {
            return
        }
        mTagDataList.clear()
        mAdapter!!.update(mTagDataList)
        mTargetSwitchInterval = SpUtils.getString(
            SpKeys.KEY_RFID_TARGET_INTERVAL, "3000"
        )?.toInt() ?: 3000
        val mode: Int = WorkMode.Companion.getInstance().currentScenario
        if ("0" == SpUtils.getString(
                getString(R.string.settings_key_scan_mode), "0"
            )
        ) {
            // Normal mode
            mNormalReadThreadRun = true
            mNormalReadThread = Thread(object : Runnable {
                override fun run() {
                    val additionDataType: String? = SpUtils.getString(
                        getString(R.string.settings_key_addition_data), "None"
                    )
                    val tagAddition: TagAdditionData? = TagAdditionData.get(additionDataType)
                    var lastReadTime = System.currentTimeMillis()
                    while (mNormalReadThreadRun) {
                        val tags: Array<TagReadData?>? = mReader.syncRead(tagAddition, 200)
                        if (null != tags) {
                            dataListener.onTagRead(tags)

                            val currentTime = System.currentTimeMillis()
                            if (mode == WorkMode.Companion.MODE_MASS_TAG_MULTI_INVENTORY) {
                                if (0 == tags.size) {
                                    if (currentTime - lastReadTime > mTargetSwitchInterval) {
                                        switchTarget()
                                        lastReadTime = currentTime
                                    }
                                } else {
                                    lastReadTime = currentTime
                                }
                            } else {
                                lastReadTime = currentTime
                            }
                        }
                    }
                }
            })
            mNormalReadThread!!.start()
        } else {
            // Fast mode
            mReader.setOnTagReadListener(dataListener)
            mReader.read(
                TagAdditionData.get(
                    SpUtils.getString(
                        getString(R.string.settings_key_addition_data),
                        "None"
                    )
                ), createTagReadOption()
            )
        }
    }

    private fun switchTarget() {
        Log.i(TAG, "switchTarget mCurrentTarget=" + mCurrentTarget)
        if (null == mApp.mRfidReader) {
            return
        }
        if (0 == mCurrentTarget) {
            mApp.mRfidReader!!.setTarget(1)
            mCurrentTarget = 1
        } else {
            mApp.mRfidReader!!.setTarget(0)
            mCurrentTarget = 0
        }
    }

    private fun createTagReadOption(): TagReadOption {
        val readOption: TagReadOption = TagReadOption()
        readOption.setReadCount(
            SpUtils.getBoolean(getString(R.string.fast_mode_key_count), false)
        )
        readOption.setRssi(
            SpUtils.getBoolean(getString(R.string.fast_mode_key_rssi), false)
        )
        readOption.setAntennaId(
            SpUtils.getBoolean(getString(R.string.fast_mode_key_ant), false)
        )
        readOption.setFrequency(
            SpUtils.getBoolean(getString(R.string.fast_mode_key_freq), false)
        )
        readOption.setTimestamp(
            SpUtils.getBoolean(getString(R.string.fast_mode_key_time), false)
        )
        readOption.setProtocol(
            SpUtils.getBoolean(getString(R.string.fast_mode_key_pro), false)
        )
        readOption.setData(
            SpUtils.getBoolean(getString(R.string.fast_mode_key_data), false)
        )
        readOption.setStopPercent(
            SpUtils.getString(
                getString(R.string.settings_key_pause_percentage), "0"
            )?.toInt() ?: 0
        )
        return readOption
    }

    private fun stopRead() {
        if (!this.isReaderAvailable) {
            return
        }
        if ("0" == SpUtils.getString(
                getString(R.string.settings_key_scan_mode), "0"
            )
        ) {
            // Normal mode
            mNormalReadThreadRun = false
            if (null != mNormalReadThread) {
                mNormalReadThread!!.interrupt()
                mNormalReadThread = null
            }
        } else {
            // Fast mode
            mReader.stopRead()
            mReader.removeOnTagReadListener(dataListener)
        }
    }

    private val dataListener: OnTagReadListener = object : OnTagReadListener {
        public override fun onTagRead(t: Array<TagReadData>) {
            runOnUiThread(Runnable {
                for (trd in t) {
                    var epc: String? = trd.getEpcHexStr()
                    if (mShowAddition) {
                        epc += ByteUtils.bytes2HexStr(trd.getAdditionData())
                    }
                    var doUpdate = true
                    for (tagInfo in mTagDataList) {
                        if (mShowAddition) {
                            val key: String = (tagInfo.tagReadData.getEpcHexStr()
                                    + ByteUtils.bytes2HexStr(tagInfo.tagReadData.getAdditionData()))
                            if (key == epc) {
                                ++tagInfo.count
                                tagInfo.rssi = trd.getRssi()
                                doUpdate = false
                                break
                            }
                        } else {
                            if (tagInfo.tagReadData.getEpcHexStr().equals(trd.getEpcHexStr())) {
                                ++tagInfo.count
                                tagInfo.rssi = trd.getRssi()
                                doUpdate = false
                                break
                            }
                        }
                    }
                    if (doUpdate) {
                        val tagInfo = TagInfo()
                        tagInfo.tagReadData = trd
                        tagInfo.count = 1
                        tagInfo.rssi = trd.getRssi()
                        mTagDataList.add(tagInfo)
                    }
                }
                mAdapter!!.update(mTagDataList)
                if (mApp.mInLocateMode && 1 == mTagDataList.size) {
                    mTvRssi!!.setText("Rssi: " + mTagDataList.get(0).rssi)
                }
                mHandler.sendEmptyMessage(1)
            })
        }
    }

    private val mHandler: Handler = MyHandle(this)

    internal class MyHandle(activity: ReadActivity?) : Handler() {
        private val mRef: WeakReference<ReadActivity?>

        init {
            mRef = WeakReference<ReadActivity?>(activity)
        }

        override fun handleMessage(msg: Message) {
            val activity = mRef.get()
            if (null != activity) {
                if (msg.what == 1) {
                    activity.mAdapter?.notifyDataSetChanged()
                }
            }
            super.handleMessage(msg)
        }
    }

    internal class TagListAdapter(context: Context, private var mList: MutableList<TagInfo>) :
        RecyclerView.Adapter<RecyclerView.ViewHolder?>() {
        private val mHandler: Handler
        private var mSelectedPos = -1

        private val TYPE_HEADER = 0
        private val TYPE_DATA = 1

        private var mOnItemClickListener: OnItemClickListener? = null
        private var mOnItemLongClickListener: OnItemLongClickListener? = null

        private val itemColors: IntArray

        init {
            mHandler = Handler()
            itemColors = intArrayOf(
                context.getResources().getColor(R.color.colorTagInvItem1, null),
                context.getResources().getColor(R.color.colorTagInvItem2, null)
            )
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val view: View = LayoutInflater.from(
                parent.getContext()
            ).inflate(
                R.layout.list_item_tag_list, parent, false
            )
            if (TYPE_HEADER == viewType) {
                return HeaderViewHolder(view)
            } else {
                return DataViewHolder(view)
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (holder is DataViewHolder) {
                val position_ = position - 1
                val dvh = holder
                dvh.mEPC.setText(mList.get(position_).tagReadData.getEpcHexStr())
                dvh.mCount.setText(mList.get(position_).count.toString())
                dvh.mAddition.setText(
                    ByteUtils.bytes2HexStr(
                        mList.get(position_)
                            .tagReadData.getAdditionData()
                    )
                )

                if (position_ == mSelectedPos) {
                    dvh.mView.setBackgroundColor(Color.rgb(220, 220, 220))
                } else {
                    dvh.mView.setBackgroundColor(itemColors[(position_) % 2])
                }
                dvh.mView.setOnClickListener(object : View.OnClickListener {
                    override fun onClick(v: View?) {
                        if (null != mOnItemClickListener) {
                            mOnItemClickListener!!.onItemClick(v, position_)
                        }
                    }
                })
                dvh.mView.setOnLongClickListener(object : View.OnLongClickListener {
                    override fun onLongClick(v: View?): Boolean {
                        if (null != mOnItemLongClickListener) {
                            mOnItemLongClickListener!!.onItemLongClicked(position_)
                        }
                        return false
                    }
                })
            }
        }

        override fun getItemCount(): Int = mList.size + 1

        override fun getItemViewType(position: Int): Int {
            if (0 == position) {
                return TYPE_HEADER
            }
            return TYPE_DATA
        }

        fun update(list: MutableList<TagInfo>) {
            mHandler.post(object : Runnable {
                override fun run() {
                    mList = list
                    notifyDataSetChanged()
                }
            })
        }

        fun setSelected(position: Int) {
            mSelectedPos = position
            mHandler.post(object : Runnable {
                override fun run() {
                    notifyDataSetChanged()
                }
            })
        }

        internal interface OnItemClickListener {
            fun onItemClick(view: View?, position: Int)
        }

        fun setOnItemClickListener(listener: OnItemClickListener?) {
            mOnItemClickListener = listener
        }

        internal interface OnItemLongClickListener {
            fun onItemLongClicked(position: Int)
        }

        fun setOnItemLongClickListener(listener: OnItemLongClickListener?) {
            var listener = listener
            if (null == listener) {
                listener = object : OnItemLongClickListener {
                    override fun onItemLongClicked(position: Int) {
                    }
                }
            }
            mOnItemLongClickListener = listener
        }

        internal class DataViewHolder(var mView: View) : RecyclerView.ViewHolder(mView) {
            var mEPC: TextView
            var mCount: TextView
            var mAddition: TextView

            init {
                mEPC = mView.findViewById<TextView>(R.id.epc)
                mCount = mView.findViewById<TextView>(R.id.count)
                mAddition = mView.findViewById<TextView>(R.id.addition)
            }
        }

        internal class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            init {
                val epc = itemView.findViewById<TextView>(R.id.epc)
                val count = itemView.findViewById<TextView>(R.id.count)
                val addition = itemView.findViewById<TextView>(R.id.addition)

                epc.setText("EPC ID")
                count.setText("Count")
                addition.setText("Addition Data")

                epc.setTextColor(
                    itemView.getResources().getColor(
                        R.color.colorWhite, null
                    )
                )
                count.setTextColor(
                    itemView.getResources().getColor(
                        R.color.colorWhite, null
                    )
                )
                addition.setTextColor(
                    itemView.getResources().getColor(
                        R.color.colorWhite, null
                    )
                )
                itemView.setBackgroundColor(Color.rgb(0xcc, 0xcc, 0xff))

                epc.setGravity(Gravity.CENTER)
                //                count.setGravity(Gravity.CENTER);
                addition.setGravity(Gravity.CENTER)
            }
        }
    }

    internal inner class MyTagItemClickListener : TagListAdapter.OnItemClickListener {
        override fun onItemClick(view: View?, position: Int) {
            mAdapter!!.setSelected(position)
            if (position >= 0 && position < mTagDataList.size) {
                mApp.mEPCSelected = mTagDataList.get(position).tagReadData.getEpcHexStr()
            }
        }
    }

    companion object {
        private const val TAG = "ReadActivity"
    }
}
