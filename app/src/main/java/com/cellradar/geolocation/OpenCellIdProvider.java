package com.cellradar.geolocation;

import com.cellradar.BuildConfig;
import com.cellradar.domain.model.CellGeolocation;
import com.cellradar.domain.model.CellRecord;
import com.cellradar.data.remote.OpenCellIdApi;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import retrofit2.Response;

public final class OpenCellIdProvider implements CellLocationProvider {
    public static final String ATTRIBUTION="Cell data © OpenCelliD contributors, licensed under CC BY-SA 4.0. https://opencellid.org/";
    private final OpenCellIdApi api; private final String apiKey;
    public OpenCellIdProvider(OpenCellIdApi api){ this.api=api; this.apiKey=BuildConfig.OPEN_CELL_ID_API_KEY; }
    @Override public LookupOutcome lookup(CellRecord cell) throws IOException {
        if(apiKey==null||apiKey.trim().isEmpty()) return LookupOutcome.failure("OpenCellID API key is not configured. Add it to secrets.properties.");
        if(!IdentifierValidator.isValid(cell)) return LookupOutcome.failure("Cell identifiers are incomplete or invalid; lookup was not sent.");
        String radio=toRadio(cell.getTechnology());
        Response<JsonObject> response=api.getCell(apiKey,cell.getMcc(),cell.getMnc(),cell.getAreaCode(),cell.getCellId(),radio,"json").execute();
        if(response.code()==429) return LookupOutcome.failure("OpenCellID rate limit reached. Try again later.");
        if(!response.isSuccessful()) return LookupOutcome.failure("OpenCellID HTTP error: "+response.code());
        JsonObject body=response.body();
        if(body==null) return LookupOutcome.failure("OpenCellID returned an empty response.");
        String stat=string(body,"stat"); String message=string(body,"message");
        if((stat!=null && !"ok".equalsIgnoreCase(stat)) || hasNoCoordinates(body)) return LookupOutcome.failure(message==null?"Cell was not found in the OpenCellID database.":message);
        Double lat=number(body,"lat"), lon=number(body,"lon");
        if(lat==null||lon==null||!Double.isFinite(lat)||!Double.isFinite(lon)||lat < -90||lat>90||lon < -180||lon>180)
            return LookupOutcome.failure("OpenCellID response did not contain valid coordinates.");
        if(!matchesRequestedCell(body,cell)) return LookupOutcome.failure("Returned identifiers did not match the requested cell; result rejected.");
        Integer range=integer(body,"range"), samples=integer(body,"samples");
        CellGeolocation geo=new CellGeolocation(getProviderName(),cell.stableKey(),cell.getTechnology(),ATTRIBUTION,lat,lon,range,samples,System.currentTimeMillis());
        return LookupOutcome.success(geo);
    }
    private static boolean hasNoCoordinates(JsonObject b){ return !b.has("lat")||!b.has("lon")||b.get("lat").isJsonNull()||b.get("lon").isJsonNull(); }
    private static boolean matchesRequestedCell(JsonObject b,CellRecord c){
        return matches(b,"mcc",c.getMcc()) && matches(b,"mnc",c.getMnc()) && matches(b,"cellid",c.getCellId()) && matches(b,"lac",c.getAreaCode(),"tac");
    }
    private static boolean matches(JsonObject b,String key,String expected,String... alternatives){
        JsonElement e=b.get(key); if(e==null||e.isJsonNull()){ for(String alt:alternatives){ e=b.get(alt); if(e!=null&&!e.isJsonNull()) break; } }
        if(e==null||e.isJsonNull()) return true; // Some provider responses omit an echoed identifier.
        String actual=e.getAsString();
        try { return new java.math.BigInteger(expected).equals(new java.math.BigInteger(actual)); }
        catch(NumberFormatException ignored){ return expected.equals(actual); }
    }
    private static String toRadio(String tech){
        if("GSM".equals(tech)) return "GSM";
        if("WCDMA".equals(tech) || "TDSCDMA".equals(tech)) return "UMTS";
        if("LTE".equals(tech)) return "LTE";
        if("NR".equals(tech)) return "NR";
        return null;
    }
    private static String string(JsonObject b,String k){ try { JsonElement e=b.get(k); return e==null||e.isJsonNull()?null:e.getAsString(); }catch(Exception e){return null;} }
    private static Double number(JsonObject b,String k){ try { JsonElement e=b.get(k); return e==null||e.isJsonNull()?null:e.getAsDouble(); }catch(Exception e){return null;} }
    private static Integer integer(JsonObject b,String k){ try { JsonElement e=b.get(k); return e==null||e.isJsonNull()?null:e.getAsInt(); }catch(Exception e){return null;} }
    @Override public String getProviderName(){ return "OpenCellID"; }
    @Override public String getAttributionInformation(){ return ATTRIBUTION; }
}
