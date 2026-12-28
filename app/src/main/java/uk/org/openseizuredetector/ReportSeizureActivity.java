package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Activity) — UI only; no executable business logic here

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

// Imports van de Core Logica
import uk.org.openseizuredetector.openseizuredetector.utils.OsdUtil;
import uk.org.openseizuredetector.openseizuredetector.client.SdServiceConnection;
import uk.org.openseizuredetector.openseizuredetector.comms.WebApiConnection;
import uk.org.openseizuredetector.openseizuredetector.data.logging.LogManager;

/**
 * ReportSeizureActivity - UI to manually report seizure events.
 * Transposed logic from 48cc2332.
 */
public class ReportSeizureActivity extends AppCompatActivity {
    private String TAG = "ReportSeizureActivity";
    private SdServiceConnection mConnection;
    private OsdUtil mUtil;
    private LogManager mLm;
    private WebApiConnection mWac;
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mUtil = new OsdUtil(getApplicationContext(), mHandler);
        
        int layoutId = mUtil.getResId("activity_report_seizure", "layout");
        if (layoutId != 0) setContentView(layoutId);

        mConnection = new SdServiceConnection(getApplicationContext());
    }

    @Override
    protected void onStart() {
        super.onStart();
        mConnection.doBindService();
        waitForConnection();
    }

    private void waitForConnection() {
        if (mConnection != null && mConnection.mBound && mConnection.mSdServer != null) {
            mLm = mConnection.mSdServer.mLm;
            if (mLm != null) {
                mWac = mLm.mWac;
            }
        } else {
            mHandler.postDelayed(this::waitForConnection, 500);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        mUtil.unbindFromServer(this, mConnection);
    }
}
