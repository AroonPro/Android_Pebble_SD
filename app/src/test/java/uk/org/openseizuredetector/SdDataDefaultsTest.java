package uk.org.openseizuredetector;

import junit.framework.TestCase;

import uk.org.openseizuredetector.openseizuredetector.data.SdData;

public class SdDataDefaultsTest extends TestCase {

    public void testDefaults() {
        SdData sd = new SdData();
        assertFalse(sd.haveData);
        assertFalse(sd.haveSettings);
        assertEquals(0.0, sd.mHR, 0.001);
        assertEquals(0.0, sd.mO2Sat, 0.001);
        assertFalse(sd.watchConnected);
        assertFalse(sd.watchAppRunning);
        assertFalse(sd.alarmStanding);
        assertFalse(sd.gistAck);
        assertFalse(sd.mPhoneIsCharging);
    }
}
