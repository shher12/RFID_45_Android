package com.ikea.rfid

import android.os.Bundle
import android.text.Editable
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.AppCompatSpinner
import androidx.appcompat.widget.SwitchCompat
import com.honeywell.rfidservice.rfid.BankInfo
import com.honeywell.rfidservice.rfid.Gen2
import com.honeywell.rfidservice.rfid.RfidReaderException
import com.ikea.rfid.R

class EditActivity : AppCompatActivity() {
    private val mApp: MyApplication = MyApplication.Companion.getInstance()

    // Common
    private lateinit var mFilterBank: AppCompatSpinner
    private lateinit var mFilterData: AppCompatEditText
    private lateinit var mFilterStartAddress: AppCompatEditText
    private lateinit var mPassword: AppCompatEditText
    private lateinit var mUsePassword: SwitchCompat

    // Read/Write
    private lateinit var mBank: AppCompatSpinner
    private lateinit var mStartAddress: AppCompatEditText
    private lateinit var mBlocks: AppCompatEditText
    private lateinit var mData: AppCompatEditText

    // Lock
    private lateinit var mLockArea: AppCompatSpinner
    private lateinit var mLockType: AppCompatSpinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)
        initViews()
        mFilterData?.setText(mApp.mEPCSelected)
    }

    private fun initViews() {
        mFilterBank = findViewById<AppCompatSpinner>(R.id.sp_filter_bank)
        mFilterData = findViewById<AppCompatEditText>(R.id.et_epc)
        mFilterStartAddress = findViewById<AppCompatEditText>(R.id.et_filter_startAddr)
        mPassword = findViewById<AppCompatEditText>(R.id.et_password)
        mUsePassword = findViewById<SwitchCompat>(R.id.sc_usePassword)
        mBank = findViewById<AppCompatSpinner>(R.id.sp_bank)
        mStartAddress = findViewById<AppCompatEditText>(R.id.et_startAddr)
        mBlocks = findViewById<AppCompatEditText>(R.id.et_blocks)
        mData = findViewById<AppCompatEditText>(R.id.et_data)
        val mRead: AppCompatButton = findViewById<AppCompatButton>(R.id.btn_read)
        mRead.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                try {
//                    doReadOld();
                    doRead()
                } catch (e: RfidReaderException) {
                    e.printStackTrace()
                    Toast.makeText(
                        this@EditActivity, "Read failure",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })
        val mWrite: AppCompatButton = findViewById<AppCompatButton>(R.id.btn_write)
        mWrite.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                try {
                    doWrite()
                } catch (e: RfidReaderException) {
                    e.printStackTrace()
                    Toast.makeText(
                        this@EditActivity, "Write failure",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })
        mLockArea = findViewById<AppCompatSpinner>(R.id.sp_lockArea)
        mLockType = findViewById<AppCompatSpinner>(R.id.sp_lockType)
        val mLock: AppCompatButton = findViewById<AppCompatButton>(R.id.btn_lock)
        mLock.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                try {
                    doLock()
                } catch (e: RfidReaderException) {
                    e.printStackTrace()
                    Toast.makeText(
                        this@EditActivity, "Lock failure",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })
    }

    public override fun onDestroy() {
        super.onDestroy()
    }

    fun getEditTextText(et: AppCompatEditText?): String? {
        val editable: Editable? = et?.getText()
        if (null != editable) {
            return editable.toString()
        }
        return null
    }

    private fun getEditTextIntValue(et: AppCompatEditText?): Int {
        val text = getEditTextText(et)
        if (text.isNullOrEmpty()) {
            return 0
        }
        return text.toInt()
    }

    private val filterInfo: BankInfo
        get() {
            val filterBank =
                mFilterBank.selectedItemPosition + 1 // Cannot filter reserved bank
            val filterStartAddr = getEditTextIntValue(mFilterStartAddress)
            val filterData = getEditTextText(mFilterData)
            val filterInfo: BankInfo = BankInfo(filterBank)
            filterInfo.startAddr = filterStartAddr
            filterInfo.bankValue = filterData
            return filterInfo
        }

    /**
     * Do the read tag operation
     * 
     * This method can only filter out the tag according to the EPC bank
     * 
     * 
     * 
     * note:
     * You have to take notice the start address and the block number(the block count).
     * The failure would happened while the read range is out of the bound of the tag.
     * For example, if the address range of a TID bank is from 0 to 12, you can only
     * pass the start address and block number inside [0, 12]. Once the range is out
     * of the bound, the failure is returned.
     * For example, start address with value 2 and block number with value 11,
     * which means the range [2, 13], would cause a failure call.
     * 
     * 
     * @throws RfidReaderException The [RfidReaderException] may thrown
     */
    @Throws(RfidReaderException::class)
    private fun doReadOld() {
        val bank = mBank.getSelectedItemPosition()
        val startAddr = getEditTextIntValue(mStartAddress)
        val blockCnt = getEditTextIntValue(mBlocks)
        val data: String? = mApp.mRfidReader?.readTagData(
            getEditTextText(mFilterData), bank, startAddr, blockCnt,
            if (mUsePassword.isChecked ?: false) getEditTextText(mPassword) else null
        )
        if (null != data) {
            mData?.setText(data)
        } else {
            mData?.setText("")
        }
    }

    /**
     * Do the read tag operation
     * 
     * 
     * 
     * note:
     * You have to take notice the start address and the block number(the block count).
     * The failure would happened while the read range is out of the bound of the tag.
     * For example, if the address range of a TID bank is from 0 to 12, you can only
     * pass the start address and block number inside [0, 12]. Once the range is out
     * of the bound, the failure is returned.
     * For example, start address with value 2 and block number with value 11,
     * which means the range [2, 13], would cause a failure call.
     * 
     * 
     * @throws RfidReaderException The [RfidReaderException] may thrown
     */
    @Throws(RfidReaderException::class)
    private fun doRead() {
        val bank = mBank.getSelectedItemPosition()
        val startAddr = getEditTextIntValue(mStartAddress)
        val blockCnt = getEditTextIntValue(mBlocks)
        val filterData = getEditTextText(mFilterData)
        val password = if (mUsePassword?.isChecked ?: false) getEditTextText(mPassword) else null

        val data: String? = mApp.mRfidReader?.readTagData(
            filterData, bank, startAddr, blockCnt, password
        )
        if (null != data) {
            mData.setText(data)
        } else {
            mData.setText("")
        }
    }

    @Throws(RfidReaderException::class)
    private fun doWrite() {
        val bank = mBank.getSelectedItemPosition()
        var data = getEditTextText(mData)
        var startAddress = getEditTextIntValue(mStartAddress)
        val password = if (mUsePassword?.isChecked() ?: false) getEditTextText(mPassword) else null
        val blockCnt = getEditTextIntValue(mBlocks)
        val filterData = getEditTextText(mFilterData)
        // When the number of blocks is larger than 18, we split the data into two parts to write
        if (blockCnt > 18) {
            mApp.mRfidReader?.writeTagData(filterData, bank, startAddress, password, data)
            startAddress = startAddress.plus(18)
            data = data?.substring(18 shl 2)
        }
        mApp.mRfidReader?.writeTagData(filterData, bank, startAddress, password, data)
        Toast.makeText(this, "Write successfully", Toast.LENGTH_SHORT).show()
    }

    @Throws(RfidReaderException::class)
    private fun doLock() {
        val arrBank = resources.getStringArray(R.array.edit_lock_area)
        val arrType = resources.getStringArray(R.array.edit_lock_type)
        val lockBank: Gen2.LockBank? =
            Gen2.LockBank.get(arrBank[mLockArea.selectedItemPosition])
        val lockType: Gen2.LockType? =
            Gen2.LockType.get(arrType[mLockType.selectedItemPosition])
        val password = if (mUsePassword.isChecked ?: false) getEditTextText(mPassword) else null
        val filterData = getEditTextText(mFilterData)
        mApp.mRfidReader?.lockTag(filterData, lockBank, lockType, password)
        Toast.makeText(this, "Lock successfully", Toast.LENGTH_SHORT).show()
    }

    private fun getText(et: AppCompatEditText): String {
        val editable: Editable = et.getText() ?: return ""
        return editable.toString()
    }
}