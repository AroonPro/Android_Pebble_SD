package uk.org.openseizuredetector;

import junit.framework.TestCase;

import uk.org.openseizuredetector.openseizuredetector.data.SdData;

public class SdDataCopyFromTest extends TestCase {

    public void testCopyFromCopiesKeyFields() {
        SdData src = new SdData();
        SdData dst = new SdData();

        src.haveData = true;
        src.batteryPc = 42;
        src.watchConnected = true;
        src.mHR = 77.0;
        src.mO2Sat = 98.0;
        src.alarmState = 2;
        src.alarmPhrase = "ALARM";
        src.mPhoneIsCharging = true;
        src.gistAck = true;

        dst.copyFrom(src);

        assertTrue(dst.haveData);
        assertEquals(42, dst.batteryPc);
        assertTrue(dst.watchConnected);
        assertEquals(77.0, dst.mHR, 0.001);
        assertEquals(98.0, dst.mO2Sat, 0.001);
        assertEquals(2, dst.alarmState);
        assertEquals("ALARM", dst.alarmPhrase);
        assertTrue(dst.mPhoneIsCharging);
        assertTrue(dst.gistAck);
    }

    public void testCopyFromNullIsNoOp() {
        SdData dst = new SdData();
        dst.batteryPc = 10;
        dst.copyFrom(null);
        assertEquals(10, dst.batteryPc);
    }

    public void testCopyFromCopiesArrayReferencesWithoutAlloc() {
        SdData src = new SdData();
        SdData dst = new SdData();
        double[] raw = new double[] {1.0, 2.0};
        src.rawData = raw;
        dst.copyFrom(src);
        assertSame(raw, dst.rawData);
    }
}
