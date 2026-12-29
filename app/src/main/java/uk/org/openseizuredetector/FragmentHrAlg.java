package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Fragment) — UI only; no executable business logic here

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.TextView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.text.DecimalFormat;
import java.util.ArrayList;

import uk.org.openseizuredetector.openseizuredetector.utils.CircBuf;

/**
 * FragmentHrAlg - SDK 17 Integral 2024 Upgrade
 */
public class FragmentHrAlg extends FragmentOsdBaseClass {
    private String TAG = "FragmentHrAlg";

    private LineChart mLineChart;
    private LineDataSet lineDataSet;
    private TextView tvAvgAHr, tvHr, tv;
    private double[] mHrVals = new double[0];
    private final com.github.mikephil.charting.components.Description mDescription =
            new com.github.mikephil.charting.components.Description();

    public FragmentHrAlg() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        lineDataSet = new LineDataSet(new ArrayList<Entry>(), "Heart Rate History");
        lineDataSet.setValueTextColor(Color.BLACK);
        lineDataSet.setValueTextSize(18f);
        lineDataSet.setDrawValues(false);
        lineDataSet.setCircleSize(0f);
        lineDataSet.setLineWidth(3f);
        lineDataSet.setColor(0xFFFF0000); 
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mRootView != null) {
            View switchBtn = mRootView.findViewById(getResId("switch1", "id"));
            if (switchBtn != null) {
                switchBtn.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        updateUi();
                    }
                });
            }
            setupChart();
        }
    }

    private void setupChart() {
        mLineChart = (LineChart) mRootView.findViewById(getResId("lineChartBattHist", "id"));
        if (mLineChart == null) return;

        mLineChart.getLegend().setEnabled(false);
        XAxis xAxis = mLineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);

        YAxis yAxis = mLineChart.getAxisLeft();
        yAxis.setAxisMinimum(40f);
        yAxis.setAxisMaximum(240f);
        yAxis.setTextColor(Color.WHITE);

        yAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float v) {
                return new DecimalFormat("###").format(v);
            }
        });
        mLineChart.getAxisRight().setEnabled(false);
    }

    @Override
    protected void updateUi() {
        if (mRootView == null || !isAdded() || !isVisible()) return;

        tv = (TextView) mRootView.findViewById(getResId("fragment_hr_alg_tv1", "id"));
        tvHr = (TextView) mRootView.findViewById(getResId("current_hr_tv", "id"));
        tvAvgAHr = (TextView) mRootView.findViewById(getResId("adaptive_avg_hr_tv", "id"));

        if (mConnection != null && mConnection.mBound && mConnection.mSdServer != null) {
            if (tv != null) tv.setText("Bound to Server");

            if (tvHr != null)
                tvHr.setText(String.valueOf((short) mConnection.mSdServer.mSdData.mHR));

            if (mConnection.mSdServer.mSdDataSource != null &&
                    mConnection.mSdServer.mSdDataSource.mSdAlgHr != null) {

                CircBuf hrHist = mConnection.mSdServer.mSdDataSource.mSdAlgHr.getHrHistBuff();
                if (hrHist != null && hrHist.getNumVals() > 0) {
                    renderGraph(hrHist);
                }
            }
        }
    }

    private void renderGraph(CircBuf hrHist) {
        int nPoints = hrHist.getNumVals();
        if (mHrVals.length != nPoints) {
            mHrVals = new double[nPoints];
        }
        hrHist.copyTo(mHrVals);

        lineDataSet.clear();

        for (int i = 0; i < nPoints; i++) {
            lineDataSet.addEntry(new Entry((float) i, (float) mHrVals[i]));
        }

        LineData hrData = new LineData(lineDataSet);
        mLineChart.setData(hrData);

        float xSpan = (nPoints * 5.0f) / 60.0f;
        String descText = "HR Hist: " + String.format("%.1f", xSpan) + " mins";
        mDescription.setText(descText);
        mDescription.setTextColor(Color.WHITE);

        mLineChart.setDescription(mDescription);
        mLineChart.notifyDataSetChanged();
        mLineChart.invalidate();
    }

    private int getResId(String name, String type) {
        if (getActivity() == null) return 0;
        return getActivity().getResources().getIdentifier(name, type, getActivity().getPackageName());
    }
}
