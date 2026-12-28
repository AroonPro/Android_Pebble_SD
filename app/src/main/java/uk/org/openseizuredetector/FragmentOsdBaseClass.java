package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Fragment) — UI only; no executable business logic here

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Timer;
import java.util.TimerTask;

// --- CRUCIALE IMPORTS VAN DE NIEUWE CORE LAYOUT ---
import uk.org.openseizuredetector.openseizuredetector.utils.OsdUtil;
import uk.org.openseizuredetector.openseizuredetector.client.SdServiceConnection;
import uk.org.openseizuredetector.openseizuredetector.data.SdData;

/**
 * FragmentOsdBaseClass - Display Base Class
 * Gekoppeld aan de nieuwe Core logica in uk.org.openseizuredetector.openseizuredetector.
 */
public class FragmentOsdBaseClass extends Fragment {
    protected String TAG = "FragmentOsdBaseClass";
    protected Context mContext;
    protected OsdUtil mUtil;
    protected SdServiceConnection mConnection;
    protected final Handler updateUiHandler = new Handler(Looper.getMainLooper());
    protected Timer mUiTimer;
    protected View mRootView;

    protected int okColour = Color.BLUE;
    protected int warnColour = Color.MAGENTA;
    protected int alarmColour = Color.RED;
    protected int okTextColour = Color.WHITE;
    protected int warnTextColour = Color.WHITE;
    protected int alarmTextColour = Color.BLACK;

    public FragmentOsdBaseClass() {
        // Required empty public constructor
    }

    protected int resId(String name, String type) {
        if (isAdded()) {
            return getResources().getIdentifier(name, type, requireContext().getPackageName());
        }
        return 0;
    }

    protected View safeFind(String idName) {
        int id = resId(idName, "id");
        return (mRootView != null && id != 0) ? mRootView.findViewById(id) : null;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mContext = getContext();
        mUtil = new OsdUtil(mContext, updateUiHandler);
        mConnection = new SdServiceConnection(mContext);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mUtil.isServerRunning()) {
            mConnection.doBindService();
        }
        mUiTimer = new Timer();
        mUiTimer.schedule(new TimerTask() {
            @Override
            public void run() { updateUiOnUiThread(); }
        }, 0, 1000);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mUiTimer != null) { mUiTimer.cancel(); mUiTimer = null; }
        if (mConnection != null && mConnection.mBound) {
            try {
                mContext.unbindService(mConnection);
                mConnection.mBound = false;
            } catch (Exception e) { Log.e(TAG, "Unbind Error: " + e.toString()); }
        }
    }

    private void updateUiOnUiThread() {
        updateUiHandler.post(() -> {
            if (isAdded() && mContext != null && mRootView != null) {
                try { updateUi(); } catch (Exception e) { Log.e(TAG, "UI Update error: " + e.getMessage()); }
            }
        });
    }

    protected void updateUi() {
        // Wordt overschreven door sub-classes
    }
}
