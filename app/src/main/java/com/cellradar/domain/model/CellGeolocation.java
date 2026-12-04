package com.cellradar.domain.model;

public final class CellGeolocation {
    private final String provider, sourceCellKey, radioTechnology, attribution;
    private final double latitude, longitude;
    private final Integer reportedRangeMeters, sampleCount;
    private final long lookupTimestamp;
    public CellGeolocation(String provider, String sourceCellKey, String radioTechnology, String attribution,
                           double latitude, double longitude, Integer reportedRangeMeters, Integer sampleCount, long lookupTimestamp){
        this.provider=provider; this.sourceCellKey=sourceCellKey; this.radioTechnology=radioTechnology; this.attribution=attribution;
        this.latitude=latitude; this.longitude=longitude; this.reportedRangeMeters=reportedRangeMeters; this.sampleCount=sampleCount; this.lookupTimestamp=lookupTimestamp;
    }
    public String getProvider(){ return provider; }
    public String getSourceCellKey(){ return sourceCellKey; }
    public String getRadioTechnology(){ return radioTechnology; }
    public String getAttribution(){ return attribution; }
    public double getLatitude(){ return latitude; }
    public double getLongitude(){ return longitude; }
    public Integer getReportedRangeMeters(){ return reportedRangeMeters; }
    public Integer getSampleCount(){ return sampleCount; }
    public long getLookupTimestamp(){ return lookupTimestamp; }
    public boolean hasValidCoordinates(){ return Double.isFinite(latitude) && Double.isFinite(longitude) && latitude >= -90 && latitude <= 90 && longitude >= -180 && longitude <= 180; }
}
