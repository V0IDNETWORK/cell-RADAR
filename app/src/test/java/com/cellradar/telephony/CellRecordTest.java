package com.cellradar.telephony;
import com.cellradar.domain.model.CellRecord;import org.junit.Test;import static org.junit.Assert.*;
public class CellRecordTest {
 @Test public void stableKeyIncludesTechnologyAndSubscription(){CellRecord a=new CellRecord("LTE","310","260","10","20","1","2",-90,3,null,null,null,null,null,1,0,true,1,2);CellRecord b=new CellRecord("LTE","310","260","10","20","1","2",-90,3,null,null,null,null,null,2,1,true,1,2);assertNotEquals(a.stableKey(),b.stableKey());}
 @Test public void missingMetricsStayNull(){CellRecord a=new CellRecord("NR","001","01","100","20",null,null,null,null,null,null,null,null,null,1,0,true,1,2);assertNull(a.getSignalDbm());assertNull(a.getRsrp());}
 @Test public void negativeDbmIsAValidMeasurement(){CellRecord a=new CellRecord("LTE","001","01","100","20",null,null,-97,2,-101,-12,-80,15,null,1,0,true,1,2);assertEquals(Integer.valueOf(-97),a.getSignalDbm());assertEquals(Integer.valueOf(-101),a.getRsrp());}
 @Test public void legacyCdmaUsesRssiAsItsPrimarySignalLabel(){CellRecord a=new CellRecord("CDMA",null,null,"20","5","3",null,-90,3,null,null,null,null,null,1,0,true,1,2);assertEquals("RSSI",a.getPrimarySignalLabel());}
}
