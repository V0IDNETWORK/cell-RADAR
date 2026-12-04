package com.cellradar.data.database.entity;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.cellradar.domain.model.CellGeolocation;
@Entity(tableName="cell_geolocations")
public class CellGeolocationEntity {
    @PrimaryKey @NonNull public String sourceCellKey="";
    public String provider,radioTechnology,attribution;
    public double latitude,longitude;
    public Integer reportedRangeMeters,sampleCount;
    public long lookupTimestamp;
    public static CellGeolocationEntity from(CellGeolocation g){ CellGeolocationEntity e=new CellGeolocationEntity(); e.sourceCellKey=g.getSourceCellKey(); e.provider=g.getProvider(); e.radioTechnology=g.getRadioTechnology(); e.attribution=g.getAttribution(); e.latitude=g.getLatitude(); e.longitude=g.getLongitude(); e.reportedRangeMeters=g.getReportedRangeMeters(); e.sampleCount=g.getSampleCount(); e.lookupTimestamp=g.getLookupTimestamp(); return e; }
    public CellGeolocation toModel(){ return new CellGeolocation(provider,sourceCellKey,radioTechnology,attribution,latitude,longitude,reportedRangeMeters,sampleCount,lookupTimestamp); }
}
