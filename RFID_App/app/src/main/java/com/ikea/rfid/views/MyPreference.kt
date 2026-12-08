package com.ikea.rfid.views

import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder

class MyPreference : Preference {
    private var mOnBindViewListener: OnBindViewListener? = null

    constructor(context: android.content.Context?) : super(context!!)

    constructor(context: android.content.Context?, attrs: android.util.AttributeSet?) : super(
        context!!,
        attrs
    )

    public override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        if (null != mOnBindViewListener) {
            mOnBindViewListener!!.onBindViewCalled(holder)
        }
    }

    interface OnBindViewListener {
        fun onBindViewCalled(view: PreferenceViewHolder?)
    }

    fun setOnBindViewListener(onBindViewListener: OnBindViewListener?) {
        mOnBindViewListener = onBindViewListener
    }
}
