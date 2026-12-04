package com.cellradar.domain.model;

/** A locally observed wireless endpoint or advertised LAN service. */
public final class NearbyDevice {
    private final String source;
    private final String key;
    private final String name;
    private final String address;
    private final Integer rssi;
    private final String details;
    private final long lastSeenMillis;

    public NearbyDevice(String source, String key, String name, String address,
                        Integer rssi, String details, long lastSeenMillis) {
        this.source = source == null ? "UNKNOWN" : source;
        this.key = key == null ? this.source + ":" + System.identityHashCode(this) : key;
        this.name = name == null || name.trim().isEmpty() ? "Unknown device" : name;
        this.address = address;
        this.rssi = rssi;
        this.details = details == null ? "" : details;
        this.lastSeenMillis = lastSeenMillis;
    }

    public String getSource() { return source; }
    public String getKey() { return key; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Integer getRssi() { return rssi; }
    public String getDetails() { return details; }
    public long getLastSeenMillis() { return lastSeenMillis; }
}
