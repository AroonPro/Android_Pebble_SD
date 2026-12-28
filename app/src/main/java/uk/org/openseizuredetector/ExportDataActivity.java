package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Activity) — UI only; no executable business logic here

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Date;

// Imports van de Core Logica
import uk.org.openseizuredetector.openseizuredetector.utils.OsdUtil;
import uk.org.openseizuredetector.openseizuredetector.client.SdServiceConnection;
import uk.org.openseizuredetector.openseizuredetector.data.logging.LogManager;
import uk.org.openseizuredetector.openseizuredetector.SdServer;

/**
 * ExportDataActivity - Handles CSV data export from the OSD database.
 * Refactored for en_GB standards and ServiceConnection stability.
 * Source Merge: 48cc2332 & 6a44565d.
 */
public class ExportDataActivity extends AppCompatActivity implements View.OnClickListener {

    private String TAG = "ExportDataActivity";
    private static final int FILE_REQUEST_CODE = 1353;

    private Button mDateBtn, mTimeBtn, mExportBtn;
    private EditText mDateTxt, mTimeTxt, mDurationTxt;
    private ProgressBar mProgressBar;

    private int mYear, mMonth, mDay, mHour, mMinute;
    private double mDuration;
    private Date mEndDate;

    private OsdUtil mUtil;
    private SdServiceConnection mConnection;
    private LogManager mLm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        mUtil = new OsdUtil(getApplicationContext(), new Handler(Looper.getMainLooper()));
        
        // en_GB Fix: Dynamic layout lookup
        int layoutId = mUtil.getResId("activity_dbquery", "layout");
        if (layoutId != 0) {
            setContentView(layoutId);
        }

        mDateBtn = findViewById(mUtil.getResId("dateBtn", "id"));
        mTimeBtn = findViewById(mUtil.getResId("timeBtn", "id"));
        mExportBtn = findViewById(mUtil.getResId("exportBtn", "id"));
        mDateTxt = (EditText) findViewById(mUtil.getResId("endDateText", "id"));
        mTimeTxt = (EditText) findViewById(mUtil.getResId("endTimeText", "id"));
        mDurationTxt = (EditText) findViewById(mUtil.getResId("durationText", "id"));
        mProgressBar = findViewById(mUtil.getResId("exportPb", "id"));

        if (mDateBtn != null) mDateBtn.setOnClickListener(this);
        if (mTimeBtn != null) mTimeBtn.setOnClickListener(this);
        if (mExportBtn != null) {
            mExportBtn.setOnClickListener(this);
            mExportBtn.setEnabled(false);
        }

        // Initialize with current time
        final Calendar c = Calendar.getInstance();
        mYear = c.get(Calendar.YEAR);
        mMonth = c.get(Calendar.MONTH);
        mDay = c.get(Calendar.DAY_OF_MONTH);
        mHour = c.get(Calendar.HOUR_OF_DAY);
        mMinute = c.get(Calendar.MINUTE);

        if (mDateTxt != null) mDateTxt.setText(String.format("%02d-%02d-%04d", mDay, mMonth + 1, mYear));
        if (mTimeTxt != null) mTimeTxt.setText(String.format("%02d:%02d:00", mHour, mMinute));
        mDuration = 2.0;
        if (mDurationTxt != null) mDurationTxt.setText(String.format("%03.1f", mDuration));

        mConnection = new SdServiceConnection(getApplicationContext());
    }

    @Override
    public void onStart() {
        super.onStart();
        mConnection.doBindService();
        waitForConnection();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mUtil.unbindFromServer(this, mConnection);
    }

    private void waitForConnection() {
        if (mConnection != null && mConnection.mBound && mConnection.mSdServer != null) {
            Log.v(TAG, "waitForConnection - Bound!");
            mLm = mConnection.mSdServer.mLm;
            if (mLm != null && mExportBtn != null) {
                mExportBtn.setEnabled(true);
            }
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(this::waitForConnection, 500);
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == mUtil.getResId("dateBtn", "id")) {
            new DatePickerDialog(this, (v, y, m, d) -> {
                mYear = y; mMonth = m; mDay = d;
                mDateTxt.setText(String.format("%02d-%02d-%04d", mDay, mMonth + 1, mYear));
            }, mYear, mMonth, mDay).show();
        }
        else if (id == mUtil.getResId("timeBtn", "id")) {
            new TimePickerDialog(this, (v, h, min) -> {
                mHour = h; mMinute = min;
                mTimeTxt.setText(String.format("%02d:%02d:00", mHour, mMinute));
            }, mHour, mMinute, true).show();
        }
        else if (id == mUtil.getResId("exportBtn", "id")) {
            prepareExport();
        }
    }

    private void prepareExport() {
        mDuration = mUtil.parseToDouble(mDurationTxt.getText().toString());
        String dateTimeStr = String.format("%04d-%02d-%02dT%02d:%02d:00Z", mYear, mMonth + 1, mDay, mHour, mMinute);
        mEndDate = mUtil.string2date(dateTimeStr);

        showProgressBar();
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, "osd_export_" + System.currentTimeMillis() + ".csv");
        startActivityForResult(intent, FILE_REQUEST_CODE);
    }

    private void showProgressBar() {
        if (mProgressBar != null) mProgressBar.setVisibility(View.VISIBLE);
        if (mExportBtn != null) mExportBtn.setVisibility(View.INVISIBLE);
    }

    private void hideProgressBar() {
        runOnUiThread(() -> {
            if (mProgressBar != null) mProgressBar.setVisibility(View.INVISIBLE);
            if (mExportBtn != null) {
                mExportBtn.setVisibility(View.VISIBLE);
                mExportBtn.setEnabled(true);
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent resultData) {
        if (requestCode == FILE_REQUEST_CODE && resultCode == Activity.RESULT_OK && resultData != null) {
            Uri uri = resultData.getData();
            if (uri != null && mLm != null) {
                mLm.exportToCsvFile(mEndDate, mDuration, uri, (boolean success) -> {
                    hideProgressBar();
                });
            }
        } else {
            hideProgressBar();
        }
        super.onActivityResult(requestCode, resultCode, resultData);
    }
}
