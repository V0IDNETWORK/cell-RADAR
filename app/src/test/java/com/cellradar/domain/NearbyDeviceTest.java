package com.cellradar.domain;

import com.cellradar.domain.model.NearbyDevice;

import org.junit.Test;
import static org.junit.Assert.*;

public class NearbyDeviceTest {
    @Test public void storesWirelessObservationWithoutInventingAnAddress() {
        NearbyDevice device = new NearbyDevice("BLE", "ble:anon-1", "Pulse sensor", null,
                -67, "Heart Rate service", 123456L);
        assertEquals("BLE", device.getSource());
        assertEquals("Pulse sensor", device.getName());
        assertNull(device.getAddress());
        assertEquals(Integer.valueOf(-67), device.getRssi());
        assertEquals(123456L, device.getLastSeenMillis());
    }

    @Test public void usesSafeFallbacksForMissingFields() {
        NearbyDevice device = new NearbyDevice(null, null, " ", null, null, null, 0L);
        assertEquals("UNKNOWN", device.getSource());
        assertTrue(device.getKey().startsWith("UNKNOWN:"));
        assertEquals("Unknown device", device.getName());
        assertEquals("", device.getDetails());
    }
}
