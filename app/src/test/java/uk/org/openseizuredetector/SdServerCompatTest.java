package uk.org.openseizuredetector;

import junit.framework.TestCase;

import uk.org.openseizuredetector.openseizuredetector.utils.SdServerCompat;

public class SdServerCompatTest extends TestCase {

    public void testShouldStartMainActivityWhenNull() {
        assertTrue(SdServerCompat.shouldStartMainActivity(null));
    }

    public void testShouldStartMainActivityWhenOtherPackage() {
        assertTrue(SdServerCompat.shouldStartMainActivity("com.example.other"));
    }

    public void testShouldNotStartMainActivityWhenOwnPackage() {
        assertFalse(SdServerCompat.shouldStartMainActivity("uk.org.openseizuredetector"));
    }

    public void testIsConnectedBoolean() {
        assertTrue(SdServerCompat.isConnected(true));
        assertFalse(SdServerCompat.isConnected(false));
    }

    public void testIsWifiBoolean() {
        assertTrue(SdServerCompat.isWifi(true));
        assertFalse(SdServerCompat.isWifi(false));
    }
}
