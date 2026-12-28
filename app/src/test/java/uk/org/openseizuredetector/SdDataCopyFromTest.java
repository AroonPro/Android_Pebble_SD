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

    public void testCopyFromCopiesAlarmSettingsAndMlFields() {
        SdData src = new SdData();
        SdData dst = new SdData();

        src.phoneBatteryPc = 77;
        src.alarmCause = "HR";
        src.faultCause = "NET";
        src.mSdMode = 1;
        src.mSampleFreq = 25;
        src.analysisPeriod = 5;
        src.alarmFreqMin = 3;
        src.alarmFreqMax = 8;
        src.alarmThresh = 100;
        src.alarmRatioThresh = 30;
        src.mHRAlarmActive = true;
        src.mHRThreshMin = 40.0;
        src.mHRThreshMax = 120.0;
        src.mAdaptiveHrAverage = 68.5;
        src.mAverageHrAverage = 69.0;
        src.mPseizure = 0.12;
        src.mAccelMagStdDev = 12.5;
        src.osdAlgState = 2;
        src.flapAlgState = 1;
        src.mlNumModels = 1;
        src.mlModelNames[0] = "cnn";
        src.mlModelProbs[0] = 0.42;
        src.mlModelStates[0] = 2;
        src.mlModelActive[0] = true;
        src.simpleSpec[0] = 11;
        src.flapSimpleSpec[0] = 3;

        dst.copyFrom(src);

        assertEquals(77, dst.phoneBatteryPc);
        assertEquals("HR", dst.alarmCause);
        assertEquals("NET", dst.faultCause);
        assertEquals(1, dst.mSdMode);
        assertEquals(25, dst.mSampleFreq);
        assertEquals(5, dst.analysisPeriod);
        assertEquals(3, dst.alarmFreqMin);
        assertEquals(8, dst.alarmFreqMax);
        assertEquals(100, dst.alarmThresh);
        assertEquals(30, dst.alarmRatioThresh);
        assertTrue(dst.mHRAlarmActive);
        assertEquals(40.0, dst.mHRThreshMin, 0.001);
        assertEquals(120.0, dst.mHRThreshMax, 0.001);
        assertEquals(68.5, dst.mAdaptiveHrAverage, 0.001);
        assertEquals(69.0, dst.mAverageHrAverage, 0.001);
        assertEquals(0.12, dst.mPseizure, 0.0001);
        assertEquals(12.5, dst.mAccelMagStdDev, 0.001);
        assertEquals(2, dst.osdAlgState);
        assertEquals(1, dst.flapAlgState);
        assertEquals(1, dst.mlNumModels);
        assertEquals("cnn", dst.mlModelNames[0]);
        assertEquals(0.42, dst.mlModelProbs[0], 0.0001);
        assertEquals(2, dst.mlModelStates[0]);
        assertTrue(dst.mlModelActive[0]);
        assertEquals(11, dst.simpleSpec[0]);
        assertEquals(3, dst.flapSimpleSpec[0]);
    }
}
