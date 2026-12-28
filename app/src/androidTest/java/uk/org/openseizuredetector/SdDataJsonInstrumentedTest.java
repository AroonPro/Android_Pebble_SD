package uk.org.openseizuredetector;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import uk.org.openseizuredetector.openseizuredetector.data.SdData;

@RunWith(AndroidJUnit4.class)
public class SdDataJsonInstrumentedTest {

    @Test
    public void toDataStringFromJSON_roundTripCoreFields() throws Exception {
        SdData src = new SdData();
        src.haveData = true;
        src.mHR = 72.0;
        src.mO2Sat = 96.0;
        src.batteryPc = 55;
        src.watchConnected = true;
        src.alarmState = 1;
        src.alarmPhrase = "WARN";
        src.maxVal = 123;
        src.maxFreq = 5;
        src.specPower = 1000;
        src.roiPower = 200;
        src.haveSettings = true;
        src.mSampleFreq = 25;
        src.analysisPeriod = 5;
        src.alarmFreqMin = 3;
        src.alarmFreqMax = 8;

        String json = src.toDataString(false);
        assertTrue(json != null && json.contains("\"hr\""));

        SdData dst = new SdData();
        dst.fromJSON(json);

        assertEquals(72.0, dst.mHR, 0.001);
        assertEquals(96.0, dst.mO2Sat, 0.001);
        assertEquals(55, dst.batteryPc);
        assertTrue(dst.watchConnected);
        assertEquals(1, dst.alarmState);
        assertEquals("WARN", dst.alarmPhrase);
    }

    @Test
    public void toDataStringFromJSON_roundTripMlAndSimpleSpec() throws Exception {
        SdData src = new SdData();
        src.haveData = true;
        src.mHR = 60.0;
        src.simpleSpec[0] = 11;
        src.simpleSpec[1] = 22;
        src.mlNumModels = 1;
        src.mlModelNames[0] = "cnn";
        src.mlModelProbs[0] = 0.42;
        src.mlModelStates[0] = 2;
        src.mlModelActive[0] = true;

        String json = src.toDataString(false);
        assertTrue(json != null && json.contains("simpleSpec"));

        SdData dst = new SdData();
        dst.fromJSON(json);

        assertEquals(11, dst.simpleSpec[0]);
        assertEquals(22, dst.simpleSpec[1]);
        assertEquals(1, dst.mlNumModels);
        assertEquals("cnn", dst.mlModelNames[0]);
        assertEquals(0.42, dst.mlModelProbs[0], 0.0001);
        assertEquals(2, dst.mlModelStates[0]);
        assertTrue(dst.mlModelActive[0]);
    }

    @Test
    public void toDataStringFromJSON_roundTripSettingsAndAlarmFields() throws Exception {
        SdData src = new SdData();
        src.haveSettings = true;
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
        src.mHRAlarmStanding = false;
        src.mHRThreshMin = 40.0;
        src.mHRThreshMax = 120.0;
        src.mO2SatAlarmActive = true;
        src.mO2SatAlarmStanding = true;
        src.mO2SatThreshMin = 90.0;

        String json = src.toDataString(false);
        assertTrue(json != null);

        SdData dst = new SdData();
        dst.fromJSON(json);

        assertTrue(dst.haveSettings);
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
        assertEquals(false, dst.mHRAlarmStanding);
        assertEquals(40.0, dst.mHRThreshMin, 0.001);
        assertEquals(120.0, dst.mHRThreshMax, 0.001);
        assertTrue(dst.mO2SatAlarmActive);
        assertTrue(dst.mO2SatAlarmStanding);
        assertEquals(90.0, dst.mO2SatThreshMin, 0.001);
    }
}
