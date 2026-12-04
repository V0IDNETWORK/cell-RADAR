package com.cellradar.geolocation;
import com.cellradar.domain.model.CellGeolocation;
import com.cellradar.domain.model.CellRecord;
public interface CellLocationProvider {
    LookupOutcome lookup(CellRecord cell) throws Exception;
    String getProviderName();
    String getAttributionInformation();
    final class LookupOutcome {
        public final CellGeolocation location; public final String error;
        private LookupOutcome(CellGeolocation location,String error){ this.location=location; this.error=error; }
        public static LookupOutcome success(CellGeolocation location){ return new LookupOutcome(location,null); }
        public static LookupOutcome failure(String error){ return new LookupOutcome(null,error); }
        public boolean isSuccess(){ return location!=null; }
    }
}
