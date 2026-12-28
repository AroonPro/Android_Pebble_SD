package uk.org.openseizuredetector;

import junit.framework.TestCase;

import uk.org.openseizuredetector.openseizuredetector.data.SdData;

public class SdDataDefaultsTest extends TestCase {

    public void testDefaultStringsAndFlags() {
        SdData sd = new SdData();
        assertNull(sd.alarmPhrase);
        assertEquals("", sd.alarmCause);
        assertEquals("", sd.faultCause);
        assertFalse(sd.haveData);
        assertFalse(sd.haveSettings);
        assertEquals(0, sd.mlNumModels);
        assertNotNull(sd.simpleSpec);
        assertNotNull(sd.flapSimpleSpec);
    }
}
