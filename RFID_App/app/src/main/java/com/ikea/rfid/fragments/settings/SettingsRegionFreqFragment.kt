package com.ikea.rfid.fragments.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import android.widget.Toast
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.appcompat.widget.AppCompatSpinner
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.honeywell.rfidservice.rfid.Region
import com.honeywell.rfidservice.rfid.RfidReaderException
import com.ikea.rfid.MyApplication
import com.ikea.rfid.R
import java.lang.ref.WeakReference
import java.util.Arrays

class SettingsRegionFreqFragment : Fragment() {
    var mApp: MyApplication = MyApplication.getInstance()

    private var mEnableChangeFreq = false
    private var mRegion: Region? = Region.Unknown

    private var mDoSaveFrequencies = false

    private val mAdapter = FrequenciesAdapter(this)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view: View = inflater.inflate(
            R.layout.fragment_settings_region_frequency,
            container, false
        )
        init(view)
        return view
    }

    private fun init(view: View) {
        val spRegion: AppCompatSpinner = view.findViewById<AppCompatSpinner>(R.id.sp_region)
        val allowChangeFreq: SwitchCompat =
            view.findViewById<SwitchCompat>(R.id.sc_allow_change_frequency)

        var regions = getResources().getStringArray(R.array.settings_regions)
        val reader = mApp.mRfidReader
        if (reader?.available() == true) {
            val supportedRegions: Array<Region> = reader.supportRegions
            val regionsToShow: MutableList<String?> = ArrayList<String?>()
            for (regionStr in regions) {
                for (supportedRegion in supportedRegions) {
                    if (supportedRegion.getName().equals(regionStr)) {
                        regionsToShow.add(regionStr)
                    }
                }
            }
            regions = regionsToShow.toTypedArray<String?>()
        }
        val regionAdapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_list_item_1, regions
        )
        spRegion.setAdapter(regionAdapter)

        try {
            val region: Region = mApp.mRfidReader?.getRegion() ?: Region.Unknown
            mRegion = region
            for (i in regions.indices) {
                if (region.getName().equals(regions[i])) {
                    spRegion.setSelection(i)

                    updateFrequencies()
                    allowChangeFreq.setChecked(false)
                }
            }
        } catch (e: RfidReaderException) {
            e.printStackTrace()
        }

        spRegion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            private var mFirstEnter = true
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                if (mFirstEnter) {
                    mFirstEnter = false
                    return
                }
                val selected = parent.getSelectedItem().toString()
                val region: Region? = Region.get(selected)
                if (Region.Unknown === region) {
                    Toast.makeText(getContext(), "Unknown region", Toast.LENGTH_SHORT).show()
                    return
                }
                try {
                    mApp.mRfidReader?.setRegion(region)
                    mRegion = region
                    updateFrequencies()
                } catch (e: RfidReaderException) {
                    e.printStackTrace()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        allowChangeFreq.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
            override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
                mEnableChangeFreq = isChecked
            }
        })

        val frequencies: RecyclerView = view.findViewById<RecyclerView>(R.id.rv_frequencies)
        val layoutManager: LinearLayoutManager = LinearLayoutManager(context)
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL)
        frequencies.setLayoutManager(layoutManager)
        frequencies.setAdapter(mAdapter)
    }

    private fun updateFrequencies() {
        try {
            val freqHopTable: IntArray = mApp.mRfidReader?.getFreqHopTable() ?: intArrayOf()
            val entireFreqTable: IntArray? = mApp.mRfidReader?.getEntireFreqHopTable(mRegion)
            if (null != entireFreqTable) {
                Arrays.sort(entireFreqTable)
            }
            val frequencyInfos: MutableList<FrequencyInfo?> = ArrayList<FrequencyInfo?>()
            for (value in entireFreqTable!!) {
                val info = FrequencyInfo()
                info.check = false
                for (v in freqHopTable) {
                    if (v == value) {
                        info.check = true
                        break
                    }
                }
                info.frequency = value
                frequencyInfos.add(info)
            }
            mAdapter.setFrequencies(frequencyInfos)
        } catch (e: RfidReaderException) {
            e.printStackTrace()
        }
    }

    internal class FrequencyInfo {
        var frequency: Int = 0
        var check: Boolean = false
    }

    override fun onPause() {
        super.onPause()
        if (mEnableChangeFreq &&
            mDoSaveFrequencies &&
            mApp.checkIsRFIDReady()
        ) {
            mDoSaveFrequencies = false
            val frequencyInfoList =
                mAdapter.frequencies
            val frequencies: MutableList<Int?> = ArrayList<Int?>()
            for (frequencyInfo in frequencyInfoList) {
                if (frequencyInfo.check) {
                    frequencies.add(frequencyInfo.frequency)
                }
            }
            try {
                mApp.mRfidReader?.setFreqHopTable(frequencies)
            } catch (e: RfidReaderException) {
                e.printStackTrace()
            }
        }
    }

    internal class FrequenciesAdapter(fragment: SettingsRegionFreqFragment?) :
        RecyclerView.Adapter<FrequenciesAdapter.ViewHolder?>() {
        private val mRef: WeakReference<SettingsRegionFreqFragment?>
        val frequencies: MutableList<FrequencyInfo> = ArrayList<FrequencyInfo>()

        init {
            mRef = WeakReference<SettingsRegionFreqFragment?>(fragment)
        }

        fun setFrequencies(newFrequencies: MutableList<FrequencyInfo?>) {
            frequencies.clear()
            frequencies.addAll(newFrequencies.filterNotNull())
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view: View = LayoutInflater.from(
                parent.getContext()
            ).inflate(
                R.layout.recycler_region_frequency, parent, false
            )
            return SettingsRegionFreqFragment.FrequenciesAdapter.ViewHolder(
                view,
                mRef.get()
            )
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            if (position >= frequencies.size) {
                holder.check.isChecked = false
                holder.frequency?.text = "Unknown"
                return
            }
            holder.setFrequencyInfo(frequencies.get(position))
            holder.check.isChecked = frequencies.get(position).check
            holder.frequency?.text = frequencies.get(position).frequency.toString()
        }

        override fun getItemCount(): Int = frequencies.size

        class ViewHolder(itemView: View, fragment: SettingsRegionFreqFragment?) :
            RecyclerView.ViewHolder(itemView) {
            private val mRef: WeakReference<SettingsRegionFreqFragment?>
            private var mFrequencyInfo: FrequencyInfo? = null
            private val mCheck: AppCompatCheckBox
            private val mFrequency: AppCompatTextView?

            init {
                mRef = WeakReference<SettingsRegionFreqFragment?>(fragment)
                mCheck = itemView.findViewById<AppCompatCheckBox>(R.id.cb_check)
                mCheck.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
                    override fun onCheckedChanged(buttonView: CompoundButton, isChecked: Boolean) {
                        mFrequencyInfo!!.check = isChecked
                        val freqFragment = mRef.get()
                        if (null != freqFragment) {
                            freqFragment.mDoSaveFrequencies = true
                        }
                    }
                })
                mFrequency = itemView.findViewById<AppCompatTextView?>(R.id.tv_frequency)
            }

            val check: AppCompatCheckBox
                get() = mCheck
            val frequency: AppCompatTextView?
                get() = mFrequency

            fun setFrequencyInfo(info: FrequencyInfo) {
                mFrequencyInfo = info
            }
        }
    }
}
