package uk.org.openseizuredetector;

// BOUNDARY: frontend-ui (Activity) — UI only; no executable business logic here

import android.app.ListActivity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ListView;

import androidx.preference.PreferenceManager;

import uk.org.openseizuredetector.openseizuredetector.utils.OsdUtil;
import uk.org.openseizuredetector.openseizuredetector.client.SdServiceConnection;

/**
 * BLEScanActivity - Handles Bluetooth LE Device Scanning
 * Merged logic for OSD architecture.
 */
public class BLEScanActivity extends ListActivity {
    private static final String TAG = "BLEScanActivity";
    private OsdUtil mUtil;
    private BluetoothAdapter mBluetoothAdapter;
    private boolean mScanning;
    private Handler mHandler;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mHandler = new Handler(Looper.getMainLooper());
        mUtil = new OsdUtil(getApplicationContext(), mHandler);

        final BluetoothManager bluetoothManager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        mBluetoothAdapter = bluetoothManager.getAdapter();
    }

    @Override
    protected void onListItemClick(ListView l, View v, int position, long id) {
        // Logic to select device and save to preferences
        finish();
    }
}
