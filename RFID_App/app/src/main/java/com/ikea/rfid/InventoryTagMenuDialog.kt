package com.ikea.rfid

import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.view.ViewGroup
import android.view.Window
import android.widget.CheckBox
import android.widget.CompoundButton
import java.lang.Boolean
import kotlin.Any
import kotlin.Int

class InventoryTagMenuDialog : Dialog {
    enum class Menu {
        LOCATE,
    }

    interface OnMenuSelectListener {
        fun onMenuSelected(menu: Menu?, value: Any?)
    }

    private val mOldMenus: MutableMap<Menu?, Any?>

    private var mOnMenuSelectListener: OnMenuSelectListener? = object : OnMenuSelectListener {
        override fun onMenuSelected(menu: Menu?, value: Any?) {}
    }

    constructor(context: Context, oldMenus: MutableMap<Menu?, Any?>) : super(context) {
        mOldMenus = oldMenus
        init()
    }

    constructor(
        context: Context, themeResId: Int,
        oldMenus: MutableMap<Menu?, Any?>
    ) : super(context, themeResId) {
        mOldMenus = oldMenus
        init()
    }

//    protected constructor(
//        context: Context, cancelable: Boolean,
//        cancelListener: DialogInterface.OnCancelListener?,
//        oldMenus: MutableMap<Menu?, Any?>
//    ) : super(context, cancelable, cancelListener) {
//        mOldMenus = oldMenus
//        init()
//    }

    private fun init() {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_inv_tag_menu)

        val cbLocate = findViewById<CheckBox>(R.id.cb_locate)
        cbLocate.setChecked(Boolean.TRUE == mOldMenus.getOrDefault(Menu.LOCATE, false))
        cbLocate.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
            override fun onCheckedChanged(buttonView: CompoundButton, isChecked: kotlin.Boolean) {
                mOnMenuSelectListener!!.onMenuSelected(Menu.LOCATE, isChecked)
                dismiss()
            }
        })
    }

    fun setOnMenuSelectListener(listener: OnMenuSelectListener?) {
        var listener = listener
        if (null == listener) {
            listener = object : OnMenuSelectListener {
                override fun onMenuSelected(menu: Menu?, value: Any?) {}
            }
        }
        mOnMenuSelectListener = listener
    }

    public override fun onStart() {
        super.onStart()
        val window = getWindow()
        if (null != window) {
            window.setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }
}
