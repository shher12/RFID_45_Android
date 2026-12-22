//package com.ikea.rfid
//
//import android.Manifest
//import android.app.ProgressDialog
//import android.bluetooth.BluetoothAdapter
//import android.bluetooth.BluetoothDevice
//import android.content.Context
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.graphics.Color
//import android.os.Bundle
//import android.os.Handler
//import android.util.Log
//import android.view.LayoutInflater
//import android.view.Menu
//import android.view.MenuItem
//import android.view.View
//import android.view.ViewGroup
//import android.widget.AdapterView
//import android.widget.ArrayAdapter
//import android.widget.Button
//import android.widget.ListAdapter
//import android.widget.ListView
//import android.widget.TextView
//import android.widget.Toast
//import androidx.annotation.RequiresPermission
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import com.honeywell.rfidservice.EventListener
//import com.honeywell.rfidservice.RfidManager
//import com.honeywell.rfidservice.TriggerMode
//import com.honeywell.rfidservice.rfid.RfidReader
//import com.ikea.rfid.rfid.WorkMode
//import com.ikea.rfid.utils.SpUtils
//
//class MainActivity : AppCompatActivity() {
//    private val mPermissions = arrayOf<String>(
//        Manifest.permission.ACCESS_FINE_LOCATION,
//        Manifest.permission.WRITE_EXTERNAL_STORAGE,
//        Manifest.permission.BLUETOOTH_CONNECT,
//        Manifest.permission.BLUETOOTH_SCAN,
//    )
//    private val mRequestPermissions: MutableList<String?> = ArrayList<String?>()
//    private val mPermissionGranted = booleanArrayOf(
//        false, false, false, false
//    )
//
//    private val TAG = "RfidSampleCode"
//    private lateinit var mMyApplication: MyApplication
//    private lateinit var mRfidMgr: RfidManager
//    private var mBluetoothAdapter: BluetoothAdapter? = null
//
//    private val mHandler = Handler()
//    private var mWaitDialog: ProgressDialog? = null
//    private lateinit var mTvInfo: TextView
//    private lateinit var mBtnConnect: Button
//    private lateinit var mBtnCreateReader:Button
//    private lateinit var mBtnRead:Button
//    private lateinit var mBtnSettings:Button
//    private lateinit var mBtnEdit:Button
//    private var mLv: ListView? = null
//    private var mAdapter: MyAdapter<BtDeviceInfo>? = null
//    private val mDevices: MutableList<BtDeviceInfo> = ArrayList<BtDeviceInfo>()
//    private var mSelectedIdx = -1
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        mMyApplication = MyApplication.Companion.getInstance()
//        RfidManager.create(this, object : RfidManager.CreatedCallback {
//            override fun onCreated(rfidManager: RfidManager) {
//                mRfidMgr = rfidManager
//                mMyApplication.rfidMgr = mRfidMgr
//                mRfidMgr.addEventListener(mEventListener)
//                runOnUiThread(object : Runnable {
//                    override fun run() {
//                        showBtn()
//                    }
//                })
//            }
//        })
//        setContentView(R.layout.activity_main)
//        mTvInfo = findViewById<TextView>(R.id.tv_info)
//        mBtnConnect = findViewById<Button>(R.id.btn_connect)
//        mBtnCreateReader = findViewById<Button>(R.id.btn_create_reader)
//        mBtnRead = findViewById<Button>(R.id.btn_read)
//        mBtnSettings = findViewById<Button>(R.id.btn_settings)
//        mBtnEdit = findViewById<Button>(R.id.btn_edit)
//        showBtn()
//        mLv = findViewById<ListView>(R.id.lv)
//        mAdapter = MyAdapter(this, mDevices)
//        mLv!!.setAdapter(mAdapter as ListAdapter?)
//        mLv!!.setOnItemClickListener(mItemClickListener)
//
//        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
//        requestPermissions()
//    }
//
//    override fun onResume() {
//        super.onResume()
//        if (mRfidMgr != null) {
//            mRfidMgr.addEventListener(mEventListener)
//        }
//        showBtn()
//    }
//
//    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
//    override fun onPause() {
//        super.onPause()
//        stopScan()
//        mHandler.removeCallbacksAndMessages(null)
//        if (mRfidMgr != null) {
//            mRfidMgr.removeEventListener(mEventListener)
//        }
//    }
//
//    override fun onStop() {
//        super.onStop()
//    }
//
//    override fun onDestroy() {
//        disconnect()
//        super.onDestroy()
//    }
//
//    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
//        getMenuInflater().inflate(R.menu.menu_bt, menu)
//        return super.onCreateOptionsMenu(menu)
//    }
//
//    override fun onOptionsItemSelected(item: MenuItem): Boolean {
//        val id = item.getItemId()
//        if (R.id.scan === id) {
//            scan()
//        }
//        return super.onOptionsItemSelected(item)
//    }
//
//    private fun requestPermissions() {
//        for (mPermission in mPermissions) {
//            if (ContextCompat.checkSelfPermission(this, mPermission)
//                != PackageManager.PERMISSION_GRANTED
//            ) {
//                mRequestPermissions.add(mPermission)
//            }
//        }
//
//        if (mRequestPermissions.size > 0) {
//            ActivityCompat.requestPermissions(
//                this,
//                mPermissions, PERMISSION_REQUEST_CODE
//            )
//        }
//    }
//
//    override fun onRequestPermissionsResult(
//        requestCode: Int,
//        permissions: Array<String>,
//        grantResults: IntArray
//    ) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        if (PERMISSION_REQUEST_CODE == requestCode) {
//            for (i in permissions.indices) {
//                for (j in mPermissions.indices) {
//                    if (permissions[i] == mPermissions[j]
//                        && PackageManager.PERMISSION_GRANTED == grantResults[i]
//                    ) {
//                        mPermissionGranted[j] = true
//                        break
//                    }
//                }
//            }
//        }
//    }
//
//    private val isBluetoothPermissionGranted: Boolean
//        get() {
//            for (i in mPermissions.indices) {
//                if (Manifest.permission.ACCESS_FINE_LOCATION == mPermissions[i]) {
//                    return mPermissionGranted[i]
//                }
//            }
//            return false
//        }
//
//    private fun showBtn() {
//        mTvInfo!!.setTextColor(Color.rgb(128, 128, 128))
//        Log.i(TAG, "showBtn isConnected()=" + this.isConnected)
//        if (this.isConnected) {
//            if (mRfidMgr.isSerialDevice()) {
//                mTvInfo.setText("Connected")
//            } else {
//                mTvInfo.setText(mMyApplication!!.macAddress + " connected.")
//            }
//            mTvInfo.setTextColor(Color.rgb(0, 128, 0))
//            mBtnConnect.setText("Disconnect")
//            mBtnCreateReader!!.setEnabled(true)
//            mBtnRead!!.setEnabled(this.isAvailable)
//            mBtnSettings!!.setEnabled(this.isAvailable)
//            mBtnEdit!!.setEnabled(this.isAvailable)
//        } else {
//            mTvInfo!!.setText("Device not connected.")
//            //mBtnConnect.setEnabled(mSelectedIdx != -1);
//            mBtnConnect!!.setText("Connect")
//            mBtnCreateReader!!.setEnabled(false)
//            mBtnRead!!.setEnabled(false)
//            mBtnSettings!!.setEnabled(false)
//            mBtnEdit!!.setEnabled(false)
//        }
//    }
//
//    private val isConnected: Boolean
//        get() = mRfidMgr != null && mRfidMgr.isConnected()
//
//    private val isAvailable: Boolean
//        get() = null != MyApplication.Companion.getInstance().mRfidReader
//                && MyApplication.Companion.getInstance().mRfidReader?.available() == true
//
//    fun clickBtnConn(v: View?) {
//        if (this.isConnected) {
//            disconnect()
//        } else {
//            connect()
//            //            connectSerial();
//        }
//    }
//
////    fun clickBtnInventory(v: View?) {
////        val intent = Intent(this@MainActivity, ReadActivity::class.java)
////        startActivity(intent)
////    }
//
//    fun clickBtnCreateReader(view: View?) {
//        mHandler.postDelayed(object : Runnable {
//            override fun run() {
//                mRfidMgr.createReader()
//            }
//        }, 1000)
//
//        mWaitDialog = ProgressDialog.show(this, null, "Creating reader...")
//    }
//
////    fun clickBtnSettings(view: View?) {
////        val intent = Intent(this, SettingsActivity::class.java)
////        startActivity(intent)
////    }
////
////    fun clickBtnEdit(view: View?) {
////        val intent = Intent(this, EditActivity::class.java)
////        startActivity(intent)
////    }
//
//    private fun scan() {
//        if (!this.isBluetoothPermissionGranted) {
//            return
//        }
//
//        mDevices.clear()
//        mSelectedIdx = -1
//        mAdapter?.notifyDataSetChanged()
//        mBluetoothAdapter?.startLeScan(mLeScanCallback)
//
//        mWaitDialog = ProgressDialog.show(
//            this, null,
//            "Scanning Bluetooth devices..."
//        )
//        mWaitDialog?.setCancelable(false)
//
//        mHandler.postDelayed(object : Runnable {
//            @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
//            override fun run() {
//                stopScan()
//            }
//        }, (5 * 1000).toLong())
//    }
//
//    @RequiresPermission(Manifest.permission.BLUETOOTH_SCAN)
//    private fun stopScan() {
//        mBluetoothAdapter?.stopLeScan(mLeScanCallback)
//        closeWaitDialog()
//    }
//
//    private fun connect() {
//        if (mRfidMgr == null) return
//        mWaitDialog = ProgressDialog.show(this, null, "Connecting...")
//        if (mRfidMgr.isSerialDevice() || mSelectedIdx == -1 || mSelectedIdx >= mDevices.size) {
//            mHandler.post(object : Runnable {
//                override fun run() {
//                    if (!mRfidMgr.connect(null)) {
//                        mWaitDialog?.dismiss()
//                        Toast.makeText(
//                            this@MainActivity, "Connect failed",
//                            Toast.LENGTH_SHORT
//                        ).show()
//                    }
//                }
//            })
//        } else if (mRfidMgr.isUsbDevice()) {
//            if (!mRfidMgr.connect(null)) {
//                mWaitDialog?.dismiss()
//                Toast.makeText(this, "Connect failed", Toast.LENGTH_SHORT).show()
//            }
//        } else {
//            if (!mRfidMgr.connect(mDevices.get(mSelectedIdx).dev.getAddress())) {
//                mWaitDialog?.dismiss()
//                Toast.makeText(this, "Connect failed", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//
//    private fun disconnect() {
//        if (mRfidMgr != null) {
//            mRfidMgr.disconnect()
//        }
//    }
//
//    private fun closeWaitDialog() {
//        if (mWaitDialog != null) {
//            mWaitDialog!!.dismiss()
//            mWaitDialog = null
//        }
//    }
//
//    private val mEventListener: EventListener = object : EventListener {
//        public override fun onDeviceConnected(o: Any?) {
//            mMyApplication!!.macAddress = o as String?
//
//            runOnUiThread(object : Runnable {
//                override fun run() {
//                    Log.i(TAG, "onDeviceConnected")
//                    showBtn()
//                    closeWaitDialog()
//                }
//            })
//        }
//
//        public override fun onDeviceDisconnected(o: Any?) {
//            runOnUiThread(object : Runnable {
//                override fun run() {
//                    Log.i(TAG, "onDeviceDisconnected")
//                    MyApplication.Companion.getInstance().mRfidReader = null
//                    showBtn()
//                    closeWaitDialog()
//                }
//            })
//        }
//
//        public override fun onUsbDeviceAttached(o: Any?) {
//        }
//
//        public override fun onUsbDeviceDetached(o: Any?) {
//        }
//
//        public override fun onReaderCreated(b: Boolean, rfidReader: RfidReader) {
//            mHandler.post(object : Runnable {
//                override fun run() {
//                    if (rfidReader != null) {
//                        MyApplication.Companion.getInstance().mRfidReader = rfidReader
//                    }
//                    WorkMode.Companion.getInstance()
//                        .enableMode(
//                            SpUtils.getString(
//                                getResources().getString(R.string.settings_key_scenario),
//                                "" + WorkMode.Companion.MODE_ANTI_INTERENCE
//                            )?.toInt() ?: 0,
//                            //TODO : check above 0
//                            rfidReader
//                        )
//                    mBtnRead!!.isEnabled = true
//                    mBtnSettings!!.isEnabled = true
//                    mBtnEdit!!.isEnabled = true
//                    mWaitDialog?.dismiss()
//                }
//            })
//        }
//
//        public override fun onRfidTriggered(b: Boolean) {
//        }
//
//        public override fun onTriggerModeSwitched(triggerMode: TriggerMode?) {
//        }
//
//        public override fun onReceivedFindingTag(i: Int) {
//        }
//    }
//
//    private var mPrevListUpdateTime: Long = 0
//    private val mLeScanCallback: BluetoothAdapter.LeScanCallback = object :
//        BluetoothAdapter.LeScanCallback {
//        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
//        override fun onLeScan(device: BluetoothDevice, rssi: Int, scanRecord: ByteArray?) {
//            if (device.getName() != null && !device.getName().isEmpty()) {
//                synchronized(mDevices) {
//                    var newDevice = true
//                    for (info in mDevices) {
//                        if (device.getAddress() == info.dev.getAddress()) {
//                            newDevice = false
//                            info.rssi = rssi
//                        }
//                    }
//
//                    if (newDevice) {
//                        mDevices.add(BtDeviceInfo(device, rssi))
//                    }
//
//                    val cur = System.currentTimeMillis()
//                    if (newDevice || cur - mPrevListUpdateTime > 500) {
//                        mPrevListUpdateTime = cur
//
//                        runOnUiThread(object : Runnable {
//                            override fun run() {
//                                mAdapter?.notifyDataSetChanged()
//                            }
//                        })
//                    }
//                }
//            }
//        }
//    }
//
//    private class BtDeviceInfo(dev: BluetoothDevice, rssi: Int) {
//        var dev: BluetoothDevice
//        var rssi: Int
//
//        init {
//            this.dev = dev
//            this.rssi = rssi
//        }
//    }
//
//    private inner class MyAdapter<T>(private val ctx: Context, ls: MutableList<T>) :
//        ArrayAdapter<T>(
//            ctx, 0, ls
//        ) {
//        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
//        override fun getView(position: Int, v: View?, parent: ViewGroup): View {
//            var v = v
//            val vh: ViewHolder
//
//            if (v == null) {
//                val inflater: LayoutInflater = LayoutInflater.from(ctx)
//                v = inflater.inflate(R.layout.list_item_bt_device, null)
//                vh = ViewHolder()
//                vh.tvName = v!!.findViewById<TextView>(R.id.tvName)
//                vh.tvAddr = v.findViewById<TextView>(R.id.tvAddr)
//                vh.tvRssi = v.findViewById<TextView>(R.id.tvRssi)
//                v.setTag(vh)
//            } else {
//                vh = v.getTag() as ViewHolder
//            }
//
//            val item = mDevices.get(position)
//            vh.tvName.setText(item.dev.getName())
//            vh.tvAddr.setText(item.dev.getAddress())
//            vh.tvRssi.setText(item.rssi.toString())
//
//            if (position == mSelectedIdx) {
//                v.setBackgroundColor(Color.rgb(220, 220, 220))
//            } else {
//                v.setBackgroundColor(Color.argb(0, 0, 0, 0))
//            }
//
//            return v
//        }
//    }
//
//    private class ViewHolder {
//        lateinit var tvName: TextView
//        lateinit var tvAddr: TextView
//        lateinit var tvRssi: TextView
//    }
//
//    private val mItemClickListener: AdapterView.OnItemClickListener =
//        object : AdapterView.OnItemClickListener {
//            override fun onItemClick(adapterView: AdapterView<*>?, view: View?, i: Int, l: Long) {
//                mSelectedIdx = i
//                mAdapter?.notifyDataSetChanged()
//                showBtn()
//            }
//        }
//
//    companion object {
//        private const val PERMISSION_REQUEST_CODE = 1
//    }
//}
