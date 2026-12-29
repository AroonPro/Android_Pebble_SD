package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Fragment) — UI only; no executable business logic here

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;

// Imports van de Core Logica
import uk.org.openseizuredetector.openseizuredetector.data.SdData;
import uk.org.openseizuredetector.openseizuredetector.AlarmState;

/**
 * FragmentCommon - Display logic for the main dashboard.
 * Merged with core logic from 48cc2332 & 6a44565d.
 */
public class FragmentCommon extends FragmentOsdBaseClass {
    private static final String TAG = "FragmentCommon";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        int layoutId = mUtil.getResId("fragment_common", "layout");
        if (layoutId != 0) {
            mRootView = inflater.inflate(layoutId, container, false);
            setupButtons(mRootView);
            return mRootView;
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    private void setupButtons(View root) {
        setupButton(root, "acceptAlarmButton", "acceptAlarm");
        setupButton(root, "cancelAudibleButton", "cancelAudible");
        setupButton(root, "manualAlarmButton", "raiseManualAlarm");
    }

    private void setupButton(View root, String resName, final String action) {
        int id = mUtil.getResId(resName, "id");
        Button b = root.findViewById(id);
        if (b != null) {
            b.setOnClickListener(v -> {
                if (mConnection != null && mConnection.mBound && mConnection.mSdServer != null) {
                    switch (action) {
                        case "acceptAlarm": mConnection.mSdServer.acceptAlarm(); break;
                        case "cancelAudible": mConnection.mSdServer.cancelAudible(); break;
                        case "raiseManualAlarm": mConnection.mSdServer.raiseManualAlarm(); break;
                    }
                }
            });
        }
    }

    @Override
    protected void updateUi() {
        if (mRootView == null || !isAdded() || mConnection == null || !mConnection.mBound || mConnection.mSdServer == null) return;

        SdData data = mConnection.mSdServer.mSdData;
        if (data == null) return;

        TextView tvStatus = (TextView) safeFind("serverStatusTv");
        if (tvStatus != null) {
            tvStatus.setText(mUtil.getStringById("ServerRunningOK"));
            tvStatus.setBackgroundColor(okColour);
        }

        TextView tvAlarm = (TextView) safeFind("alarmTv");
        if (tvAlarm != null) {
            String alarmText = data.alarmPhrase != null ? data.alarmPhrase : "";
            if (data.alarmCause != null && data.alarmCause.length() > 0
                    && data.alarmState != AlarmState.OK) {
                if (alarmText.length() > 0 && !alarmText.equals(data.alarmCause)) {
                    alarmText = alarmText + " — " + data.alarmCause;
                } else {
                    alarmText = data.alarmCause;
                }
            }
            tvAlarm.setText(alarmText);
            if (data.alarmState >= AlarmState.ALARM) tvAlarm.setBackgroundColor(alarmColour);
            else if (data.alarmState == AlarmState.WARNING) tvAlarm.setBackgroundColor(warnColour);
            else tvAlarm.setBackgroundColor(okColour);
        }
    }
}
