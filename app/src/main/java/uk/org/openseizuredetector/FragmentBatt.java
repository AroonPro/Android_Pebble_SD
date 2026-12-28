package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Fragment) — UI only; no executable business logic here

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;

import uk.org.openseizuredetector.openseizuredetector.data.SdData;

/**
 * FragmentBatt - Battery History Display
 * Updated to use the new core server connection.
 */
public class FragmentBatt extends FragmentOsdBaseClass {
    private static final String TAG = "FragmentBatt";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        int layoutId = mUtil.getResId("fragment_batt", "layout");
        if (layoutId != 0) {
            mRootView = inflater.inflate(layoutId, container, false);
            return mRootView;
        }
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @Override
    protected void updateUi() {
        if (mRootView == null || !isAdded() || mConnection == null || !mConnection.mBound || mConnection.mSdServer == null) return;

        SdData data = mConnection.mSdServer.mSdData;
        TextView watchBattTv = (TextView) safeFind("watchBattTv");
        if (watchBattTv != null && data != null) {
            watchBattTv.setText("Watch Battery: " + data.batteryPc + "%");
        }
        
        TextView phoneBattTv = (TextView) safeFind("phoneBattTv");
        if (phoneBattTv != null && data != null) {
            phoneBattTv.setText("Phone Battery: " + data.phoneBatteryPc + "%");
        }
    }
}
