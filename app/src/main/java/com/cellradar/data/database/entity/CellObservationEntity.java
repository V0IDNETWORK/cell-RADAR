package com.cellradar.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import com.cellradar.domain.model.CellRecord;

@Entity(tableName="cell_observations", indices={@Index("cellId"),@Index("retrievalTimestampMillis"),@Index("subscriptionId")})
public class CellObservationEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    @NonNull public String stableKey="";
    public String technology,mcc,mnc,cellId,areaCode,physicalCellId,channelNumber;
    public Integer signalDbm,signalLevel,rsrp,rsrq,rssi,sinr,timingAdvance,subscriptionId,simSlotIndex;
    public boolean registered;
    public long observationTimestampNanos,retrievalTimestampMillis;
    public static CellObservationEntity from(CellRecord c){
        CellObservationEntity e=new CellObservationEntity(); e.stableKey=c.stableKey(); e.technology=c.getTechnology(); e.mcc=c.getMcc(); e.mnc=c.getMnc();
        e.cellId=c.getCellId(); e.areaCode=c.getAreaCode(); e.physicalCellId=c.getPhysicalCellId(); e.channelNumber=c.getChannelNumber();
        e.signalDbm=c.getSignalDbm(); e.signalLevel=c.getSignalLevel(); e.rsrp=c.getRsrp(); e.rsrq=c.getRsrq(); e.rssi=c.getRssi(); e.sinr=c.getSinr(); e.timingAdvance=c.getTimingAdvance();
        e.subscriptionId=c.getSubscriptionId(); e.simSlotIndex=c.getSimSlotIndex(); e.registered=c.isRegistered(); e.observationTimestampNanos=c.getObservationTimestampNanos(); e.retrievalTimestampMillis=c.getRetrievalTimestampMillis(); return e;
    }
}
