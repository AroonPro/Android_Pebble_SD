package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Fragment) — UI only; no executable business logic here

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

// Imports van de Core Logica (uk.org.openseizuredetector.openseizuredetector)
import uk.org.openseizuredetector.openseizuredetector.data.SdData;
import uk.org.openseizuredetector.openseizuredetector.AlarmState;

/**
 * FragmentOsdAlg - Display logic for OSD Algorithm
 * Source Merge: 48cc2332 & 6a44565d.
 */
public class FragmentOsdAlg extends FragmentOsdBaseClass {
    private String TAG = "FragmentOsdAlg";
    private final List<BarEntry> mYBarVals = new ArrayList<>();
    private final List<Integer> mColors = new ArrayList<>();
    private final Description mDesc = new Description();
    private final ValueFormatter mIntFormatter = new ValueFormatter() {
        private final DecimalFormat mDf = new DecimalFormat("####");
        @Override
        public String getFormattedValue(float v) { return mDf.format(v); }
    };
    private final ValueFormatter mXAxisFormatter = new ValueFormatter() {
        @Override
        public String getFormattedValue(float value) { return (int) value + "-" + ((int) value + 1) + "Hz"; }
    };

    public FragmentOsdAlg() {
        // Required empty public constructor
    }

    public String getStr(String key) {
        if (mContext == null) return key;
        int id = resId(key, "string");
        return (id != 0) ? mContext.getString(id) : key;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        int layoutId = resId("fragment_osdalg", "layout");
        if (layoutId != 0) {
            mRootView = inflater.inflate(layoutId, container, false);
            return mRootView;
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    protected void updateUi() {
        if (mConnection == null || !mConnection.mBound || mConnection.mSdServer == null) {
            return;
        }

        SdData data = mConnection.mSdServer.mSdData;
        if (data == null) return;

        // 1. Calculate Progress percentages
        long powerPc = (data.alarmThresh != 0) ? (long)(data.roiPower * 100 / data.alarmThresh) : 0;
        long specPc = (data.specPower != 0 && data.alarmRatioThresh != 0) ?
                (long)(100 * (data.roiPower * 10 / data.specPower) / data.alarmRatioThresh) : 0;

        long specRatio = (data.specPower != 0) ? (long)(10 * data.roiPower / data.specPower) : 0;

        // 2. Update TextViews and ProgressBars
        updateAlgorithmRow("powerTv", "powerProgressBar", "PowerEquals", (double)data.roiPower, "Threshold", (double)data.alarmThresh, powerPc, 75, 100);
        updateAlgorithmRow("spectrumTv", "spectrumProgressBar", "SpectrumRatioEquals", (double)specRatio, "Threshold", (double)data.alarmRatioThresh, specPc, 75, 100);

        // 3. Update Spectrum Chart
        updateSpectrumChart(data);
    }

    private void updateAlgorithmRow(String tvId, String pbId, String labelKey, double val, String threshKey, double thresh, long pc, int warn, int crit) {
        TextView tv = (TextView) safeFind(tvId);
        ProgressBar pb = (ProgressBar) safeFind(pbId);
        if (tv != null) {
            tv.setText(getStr(labelKey) + " " + val + " (" + getStr(threshKey) + "=" + thresh + ")");
        }
        if (pb != null) {
            pb.setMax(100);
            pb.setProgress((int) pc);
            pb.setProgressDrawable(getOsdDrawable(pc, warn, crit));
        }
    }

    private Drawable getOsdDrawable(long percent, int warn, int crit) {
        int res = (percent > crit) ? resId("progress_bar_red", "drawable") :
                  (percent > warn) ? resId("progress_bar_yellow", "drawable") :
                                     resId("progress_bar_blue", "drawable");
        return (res != 0) ? mContext.getDrawable(res) : null;
    }

    private void updateSpectrumChart(SdData data) {
        BarChart mChart = (BarChart) safeFind("chart1");
        if (mChart == null) return;

        mYBarVals.clear();
        mColors.clear();

        for (int i = 0; i < 10; i++) {
            float val = (data.simpleSpec != null && i < data.simpleSpec.length) ? data.simpleSpec[i] : 0f;
            mYBarVals.add(new BarEntry((float) i, val));
            if (i < data.alarmFreqMin || i > data.alarmFreqMax) mColors.add(Color.GRAY);
            else mColors.add(Color.RED);
        }

        BarDataSet barDataSet = new BarDataSet(mYBarVals, "Spectrum");
        barDataSet.setColors(mColors);
        barDataSet.setDrawValues(true);
        barDataSet.setValueTextColor(Color.WHITE);

        BarData barData = new BarData(barDataSet);
        barData.setBarWidth(0.8f);
        barData.setValueFormatter(mIntFormatter);

        mChart.setData(barData);
        mDesc.setText("");
        mChart.setDescription(mDesc);
        mChart.getLegend().setEnabled(false);

        XAxis xAxis = mChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setDrawGridLines(false);
        xAxis.setValueFormatter(mXAxisFormatter);

        YAxis yAxis = mChart.getAxisLeft();
        yAxis.setAxisMinimum(0f);
        yAxis.setAxisMaximum(3000f);
        yAxis.setTextColor(Color.WHITE);
        mChart.getAxisRight().setEnabled(false);
        mChart.invalidate();
    }
}
