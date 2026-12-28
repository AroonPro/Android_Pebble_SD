package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Activity) — UI only; no executable business logic here

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

// Imports van de Core Logica
import uk.org.openseizuredetector.openseizuredetector.utils.OsdUtil;
import uk.org.openseizuredetector.openseizuredetector.client.SdServiceConnection;
import uk.org.openseizuredetector.openseizuredetector.comms.WebApiConnection;
import uk.org.openseizuredetector.openseizuredetector.data.logging.LogManager;

/**
 * EditEventActivity - Display logic for editing seizure events.
 */
public class EditEventActivity extends AppCompatActivity {
    private OsdUtil mUtil;
    private WebApiConnection mWac;
    private LogManager mLm;
    private SdServiceConnection mConnection;
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Gebruik resId helper uit mUtil of OsdUtil voor R-Free werking
        mUtil = new OsdUtil(getApplicationContext(), mHandler);
        mConnection = new SdServiceConnection(getApplicationContext());
    }
}
