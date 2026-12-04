package com.cellradar.repository;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.LiveData;
import com.cellradar.data.database.CellRadarDatabase;
import com.cellradar.data.database.entity.*;
import com.cellradar.domain.model.*;
import com.cellradar.geolocation.CellLocationProvider;
import com.cellradar.telephony.CellParser;
import com.cellradar.telephony.CellScanner;
import com.cellradar.telephony.SimManager;
import com.cellradar.data.remote.OpenCellIdApi;
import com.cellradar.geolocation.OpenCellIdProvider;
import com.cellradar.utils.DistanceCalculator;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class CellRepository {
    private final CellRadarDatabase db; private final CellScanner scanner; private final SimManager simManager;
    private final CellLocationProvider provider; private final ExecutorService io=Executors.newFixedThreadPool(2);
    private final SharedPreferences prefs;
    public CellRepository(Context context){
        Context app=context.getApplicationContext(); db=CellRadarDatabase.get(app); scanner=new CellScanner(app,new CellParser()); simManager=new SimManager(app);
        OkHttpClient client=new OkHttpClient.Builder().connectTimeout(java.time.Duration.ofSeconds(10)).readTimeout(java.time.Duration.ofSeconds(15)).build();
        OpenCellIdApi api=new Retrofit.Builder().baseUrl("https://opencellid.org/").client(client).addConverterFactory(GsonConverterFactory.create()).build().create(OpenCellIdApi.class);
        provider=new OpenCellIdProvider(api); prefs=app.getSharedPreferences("cell_radar_preferences",Context.MODE_PRIVATE);
        io.execute(()->pruneHistory(getRetentionDays()));
    }
    private void pruneHistory(int days){ if(days<=0)return; long cutoff=System.currentTimeMillis()-days*24L*60*60*1000; db.observations().deleteBefore(cutoff); db.sessions().deleteBefore(cutoff); db.geolocations().deleteBefore(cutoff); }
    public ExecutorService executor(){ return io; }
    public List<SimInfo> getSubscriptions(){ return simManager.getActiveSubscriptions(); }
    public ScanResult scan(Integer sub,Integer slot){
        long started=System.currentTimeMillis(); ScanResult result=scanner.scan(sub,slot);
        List<CellObservationEntity> entities=new ArrayList<>(); for(CellRecord c:result.getCells()) entities.add(CellObservationEntity.from(c));
        if(!entities.isEmpty()) db.observations().insertAll(entities);
        ScanSessionEntity session=new ScanSessionEntity(); session.startedAt=started; session.finishedAt=System.currentTimeMillis(); session.subscriptionId=sub; session.resultCount=entities.size(); session.status=result.getStatusMessage(); db.sessions().insert(session);
        return result;
    }
    public LiveData<List<CellObservationEntity>> observeRecent(){ return db.observations().observeRecent(500); }
    public List<CellObservationEntity> recent(){ return db.observations().getRecent(500); }
    public CellLocationProvider.LookupOutcome lookup(CellRecord cell) throws Exception {
        CellGeolocationEntity cached=db.geolocations().find(cell.stableKey());
        if(cached!=null && System.currentTimeMillis()-cached.lookupTimestamp < 30L*24*60*60*1000) return CellLocationProvider.LookupOutcome.success(cached.toModel());
        if(!prefs.getBoolean("external_lookup_consent",false)) return CellLocationProvider.LookupOutcome.failure("No fresh local estimate is cached. Enable external geolocation explicitly in Settings before sending identifiers to OpenCellID.");
        CellLocationProvider.LookupOutcome outcome=provider.lookup(cell);
        if(outcome.isSuccess()) db.geolocations().save(CellGeolocationEntity.from(outcome.location));
        return outcome;
    }
    public void setExternalLookupConsent(boolean enabled){ prefs.edit().putBoolean("external_lookup_consent",enabled).apply(); }
    public boolean hasExternalLookupConsent(){ return prefs.getBoolean("external_lookup_consent",false); }
    public void clearHistory(){ db.observations().clear(); db.sessions().clear(); db.geolocations().clear(); }
    public int getRetentionDays(){ return prefs.getInt("retention_days",90); }
    public void applyRetentionDays(int days){
        if(days<=0)return;
        prefs.edit().putInt("retention_days",days).apply();
        pruneHistory(days);
    }
    public void shutdown(){ io.shutdown(); }
}
