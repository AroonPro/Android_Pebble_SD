package uk.org.openseizuredetector;

import junit.framework.TestCase;

import uk.org.openseizuredetector.openseizuredetector.data.AlarmState;

public class AlarmStateTest extends TestCase {

    public void testAlarmStateConstants() {
        assertEquals(0, AlarmState.OK);
        assertEquals(1, AlarmState.WARNING);
        assertEquals(2, AlarmState.ALARM);
        assertEquals(3, AlarmState.FALL);
        assertEquals(4, AlarmState.FAULT);
        assertEquals(5, AlarmState.MANUAL);
        assertEquals(6, AlarmState.MUTE);
        assertEquals(7, AlarmState.NETFAULT);
    }
}
