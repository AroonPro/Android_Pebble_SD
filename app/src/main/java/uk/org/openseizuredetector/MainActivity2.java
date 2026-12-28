package uk.org.openseizuredetector;

// BOUNDARY: review-needed

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;

// Imports van de Core Logica
import uk.org.openseizuredetector.openseizuredetector.utils.OsdUtil;
import uk.org.openseizuredetector.openseizuredetector.client.SdServiceConnection;

/**
 * MainActivity2 - Hoofdscherm UI Layout
 * Koppelt de display-schermen aan de centrale core logica.
 */
public class MainActivity2 extends AppCompatActivity {
    private static final String TAG = "MainActivity2";
    private OsdUtil mUtil;
    private SdServiceConnection mConnection;
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Gebruik dynamische resource engine
        mUtil = new OsdUtil(getApplicationContext(), mHandler);
        int layoutId = mUtil.getResId("activity_main2", "layout");
        if (layoutId != 0) setContentView(layoutId);

        mConnection = new SdServiceConnection(getApplicationContext());
        setupViewPager();
    }

    private void setupViewPager() {
        ViewPager2 viewPager = findViewById(mUtil.getResId("fragment_pager", "id"));
        if (viewPager != null) {
            viewPager.setAdapter(new FragmentStateAdapter(this) {
                @NonNull
                @Override
                public Fragment createFragment(int position) {
                    switch (position) {
                        case 0: return new FragmentCommon();
                        case 1: return new FragmentOsdAlg();
                        case 2: return new FragmentBatt();
                        default: return new FragmentCommon();
                    }
                }

                @Override
                public int getItemCount() { return 3; }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mUtil.isServerRunning()) mConnection.doBindService();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mUtil.unbindFromServer(this, mConnection);
    }
}
