/*
 * OpenSeizureDetector - RemoteDbActivity
 * SDK 17 (Android 4.2) "Eggshell" Foundation.
 * Integral 'Rip' - No Lambdas, No SDK 19+ Objects, No R-symbols.
 */

package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Activity) — UI only; no executable business logic here

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import androidx.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.TextView;

import java.util.HashMap;

// Imports van de Core Logica
import uk.org.openseizuredetector.openseizuredetector.utils.OsdUtil;
import uk.org.openseizuredetector.openseizuredetector.client.SdServiceConnection;
import uk.org.openseizuredetector.openseizuredetector.data.logging.LogManager;

public class RemoteDbActivity extends AppCompatActivity {
    private String TAG = "RemoteDbActivity";
    private Context mContext;
    private UiTimer mUiTimer;
    private LogManager mLm;
    private WebView mWebView;
    private SdServiceConnection mConnection;
    private OsdUtil mUtil;
    final Handler serverStatusHandler = new Handler(Looper.getMainLooper());
    private String TOKEN_ID = "webApiAuthToken";
    private String mRemtoteUrl = "https://osdapi.ddns.net/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = this;
        Log.v(TAG, "onCreate() - SDK 17 compliant start");

        // R-STRIP: Dynamic layout lookup to stay integral across modules
        int layoutId = getResources().getIdentifier("activity_remote_db", "layout", getPackageName());
        if (layoutId != 0) {
            setContentView(layoutId);
        }

        mUtil = new OsdUtil(getApplicationContext(), serverStatusHandler);

        // SDK 17 FIX: Objects.isNull() is SDK 19+. Use classic null check.
        if (mConnection == null) {
            mConnection = new SdServiceConnection(this);
        }

        if (mConnection != null && !mConnection.mBound) {
            mConnection.doBindService();
        }

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            String remoteUrl = extras.getString("url");
            if (remoteUrl != null) mRemtoteUrl = remoteUrl;
        }

        waitForConnection();

        // SDK 17: Explicit casting is MANDATORY
        Button authBtn = (Button) findViewById(getViewId("auth_button"));
        if (authBtn != null) {
            authBtn.setOnClickListener(onAuth);
        }

        mWebView = (WebView) findViewById(getViewId("remote_db_webview"));
        if (mWebView != null) {
            WebSettings webSettings = mWebView.getSettings();
            webSettings.setJavaScriptEnabled(true);
        }
    }

    private void waitForConnection() {
        // SDK 17 logic: Check bound state manually
        if (mConnection != null && mConnection.mBound) {
            Log.d(TAG, "waitForConnection - Bound!");
            initialiseServiceConnection();
        } else {
            // SDK 17 FIX: Use Anonymous Runnable, no Lambdas allowed
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    waitForConnection();
                }
            }, 100);
        }
    }

    /**
     * initialiseServiceConnection - SDK 17 Pull Logic
     */
    private void initialiseServiceConnection() {
        Log.v(TAG, "initialiseServiceConnection() - SDK 17 Path");

        if (mConnection != null && mConnection.mBound && mConnection.mSdServer != null) {
            this.mLm = mConnection.mSdServer.mLm;

            if (this.mLm != null && mWebView != null) {
                Log.d(TAG, "Success: mLm found in mSdServer via mSdService");
                mWebView.loadUrl(mRemtoteUrl, getAuthHeaders());
            }
        }
    }

    private HashMap<String, String> getAuthHeaders() {
        HashMap<String, String> headersMap = new HashMap<String, String>();
        String authToken = getAuthToken();
        if (authToken != null) {
            headersMap.put("Authorization", "Token " + authToken);
        }
        return headersMap;
    }

    public String getAuthToken() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(mContext);
        return prefs.getString(TOKEN_ID, null);
    }

    // SDK 17 FIX: Standard OnClickListener object
    View.OnClickListener onAuth = new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            Log.v(TAG, "onAuth triggered");
            Intent i = new Intent(mContext, AuthenticateActivity.class);
            startActivity(i);
        }
    };

    private void updateUi() {
        Log.v(TAG, "updateUi() - SDK 17 manual update");
        TextView tv = (TextView) findViewById(getViewId("authStatusTv"));
        Button btn = (Button) findViewById(getViewId("auth_button"));

        if (mLm != null && mLm.mWac != null) {
            if (mLm.mWac.isLoggedIn()) {
                if (tv != null) tv.setText("Authenticated");
                if (btn != null) btn.setText("Log Out");
            } else {
                if (tv != null) tv.setText("NOT AUTHENTICATED");
                if (btn != null) btn.setText("Log In");
            }
        }
    }

    private int getViewId(String name) {
        return getResources().getIdentifier(name, "id", getPackageName());
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.v(TAG, "onStart()");
        waitForConnection();
        updateUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.v(TAG, "onResume() - Starting UI Timer");
        startUiTimer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.v(TAG, "onPause() - Stopping UI Timer");
        stopUiTimer();
    }

    private void startUiTimer() {
        if (mUiTimer != null) {
            mUiTimer.cancel();
            mUiTimer = null;
        }
        mUiTimer = new UiTimer(1000, 1000);
        mUiTimer.start();
    }

    public void stopUiTimer() {
        if (mUiTimer != null) {
            mUiTimer.cancel();
            mUiTimer = null;
        }
    }

    private class UiTimer extends CountDownTimer {
        public UiTimer(long startTime, long interval) {
            super(startTime, interval);
        }

        @Override
        public void onTick(long l) {
        }

        @Override
        public void onFinish() {
            updateUi();
            start();
        }
    }
}
