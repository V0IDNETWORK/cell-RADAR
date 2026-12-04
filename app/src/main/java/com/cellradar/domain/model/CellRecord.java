package com.cellradar.domain.model;

import java.util.Objects;

/** A normalized observation of one logical cell reported by Android's telephony framework. */
public final class CellRecord {
    private final String technology, mcc, mnc, cellId, areaCode, physicalCellId, channelNumber;
    private final Integer signalDbm, signalLevel, rsrp, rsrq, rssi, sinr, timingAdvance;
    private final Integer subscriptionId, simSlotIndex;
    private final boolean registered;
    private final long observationTimestampNanos, retrievalTimestampMillis;

    public CellRecord(String technology, String mcc, String mnc, String cellId, String areaCode,
                      String physicalCellId, String channelNumber, Integer signalDbm, Integer signalLevel,
                      Integer rsrp, Integer rsrq, Integer rssi, Integer sinr, Integer timingAdvance,
                      Integer subscriptionId, Integer simSlotIndex, boolean registered,
                      long observationTimestampNanos, long retrievalTimestampMillis) {
        this.technology = technology; this.mcc = mcc; this.mnc = mnc; this.cellId = cellId;
        this.areaCode = areaCode; this.physicalCellId = physicalCellId; this.channelNumber = channelNumber;
        this.signalDbm = signalDbm; this.signalLevel = signalLevel; this.rsrp = rsrp; this.rsrq = rsrq;
        this.rssi = rssi; this.sinr = sinr; this.timingAdvance = timingAdvance;
        this.subscriptionId = subscriptionId; this.simSlotIndex = simSlotIndex;
        this.registered = registered; this.observationTimestampNanos = observationTimestampNanos;
        this.retrievalTimestampMillis = retrievalTimestampMillis;
    }
    public String getTechnology(){ return technology; }
    public String getMcc(){ return mcc; }
    public String getMnc(){ return mnc; }
    public String getCellId(){ return cellId; }
    public String getAreaCode(){ return areaCode; }
    public String getPhysicalCellId(){ return physicalCellId; }
    public String getChannelNumber(){ return channelNumber; }
    public Integer getSignalDbm(){ return signalDbm; }
    public Integer getSignalLevel(){ return signalLevel; }
    public Integer getRsrp(){ return rsrp; }
    public Integer getRsrq(){ return rsrq; }
    public Integer getRssi(){ return rssi; }
    public Integer getSinr(){ return sinr; }
    public Integer getTimingAdvance(){ return timingAdvance; }
    public Integer getSubscriptionId(){ return subscriptionId; }
    public Integer getSimSlotIndex(){ return simSlotIndex; }
    public boolean isRegistered(){ return registered; }
    public long getObservationTimestampNanos(){ return observationTimestampNanos; }
    public long getRetrievalTimestampMillis(){ return retrievalTimestampMillis; }
    /** Converts the framework elapsed-realtime timestamp to an approximate wall-clock time for this boot. */
    public long getObservationTimeMillis(){
        if(observationTimestampNanos<=0) return 0L;
        long ageNanos=android.os.SystemClock.elapsedRealtimeNanos()-observationTimestampNanos;
        if(ageNanos<0) return 0L;
        long observed=System.currentTimeMillis()-(ageNanos/1_000_000L);
        return observed>0?observed:0L;
    }
    public boolean hasLookupIdentifiers(){ return nonEmpty(mcc) && nonEmpty(mnc) && nonEmpty(areaCode) && nonEmpty(cellId); }
    public String stableKey(){ return String.join("|", safe(technology), safe(mcc), safe(mnc), safe(areaCode), safe(cellId), safe(subscriptionId == null ? null : subscriptionId.toString())); }
    public String getPrimarySignalLabel(){
        if ("LTE".equals(technology) && rsrp != null) return "RSRP";
        if ("NR".equals(technology) && rsrp != null) return "SS-RSRP";
        if ("WCDMA".equals(technology) || "TDSCDMA".equals(technology)) return "RSCP";
        if ("GSM".equals(technology) || "CDMA".equals(technology)) return "RSSI";
        return "Signal";
    }
    private static boolean nonEmpty(String s){ return s != null && !s.trim().isEmpty(); }
    private static String safe(String s){ return s == null ? "" : s; }
    @Override public boolean equals(Object o){ return o instanceof CellRecord && stableKey().equals(((CellRecord)o).stableKey()) && retrievalTimestampMillis == ((CellRecord)o).retrievalTimestampMillis; }
    @Override public int hashCode(){ return Objects.hash(stableKey(), retrievalTimestampMillis); }
}
