package com.cellradar.ui;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.cellradar.CellRadarApplication;
import com.cellradar.domain.model.*;
import com.cellradar.data.database.entity.CellObservationEntity;
import com.cellradar.geolocation.CellLocationProvider;
import com.cellradar.repository.CellRepository;
import com.cellradar.utils.ExportManager;
import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class CellRadarViewModel extends AndroidViewModel {
    private final CellRepository repository; private final ExecutorService io;
    private final MutableLiveData<Boolean> scanning=new MutableLiveData<>(false);
    private final MutableLiveData<String> status=new MutableLiveData<>("Ready. Grant location permission to inspect cellular observations.");
    private final MutableLiveData<List<CellRecord>> cells=new MutableLiveData<>();
    private final MutableLiveData<CellGeolocation> lastLocation=new MutableLiveData<>();
    private final MutableLiveData<String> lookupStatus=new MutableLiveData<>();
    private final MutableLiveData<Long> lastScanTime=new MutableLiveData<>(0L);
    private final MutableLiveData<File> exportFile=new MutableLiveData<>();
    private Integer selectedSubscription,selectedSlot;
    public CellRadarViewModel(@NonNull Application application){ super(application); repository=((CellRadarApplication)application).getRepository(); io=repository.executor(); }
    public LiveData<Boolean> scanning(){return scanning;} public LiveData<String> status(){return status;} public LiveData<List<CellRecord>> cells(){return cells;}
    public LiveData<CellGeolocation> lastLocation(){return lastLocation;} public LiveData<String> lookupStatus(){return lookupStatus;}
    public LiveData<Long> lastScanTime(){return lastScanTime;} public LiveData<File> exportFile(){return exportFile;}
    public LiveData<List<CellObservationEntity>> history(){return repository.observeRecent();}
    public List<SimInfo> subscriptions(){return repository.getSubscriptions();}
    public void selectSubscription(Integer id,Integer slot){ selectedSubscription=id; selectedSlot=slot; }
    public void scan(){
        if(Boolean.TRUE.equals(scanning.getValue())) return; scanning.postValue(true);
        io.execute(()->{ try { ScanResult r=repository.scan(selectedSubscription,selectedSlot); cells.postValue(r.getCells()); lastScanTime.postValue(r.getRetrievedAtMillis()); status.postValue(r.getStatusMessage()+"  •  "+r.getCells().size()+" cells"); }
            catch(Exception e){ status.postValue("Scan failed: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage())); }
            finally { scanning.postValue(false); }});
    }
    public void lookup(CellRecord cell){
        lastLocation.postValue(null); // Never leave an earlier cell's pin visible after a new lookup starts.
        lookupStatus.postValue("Looking up cell in provider database…");
        io.execute(()->{
            try {
                CellLocationProvider.LookupOutcome result=repository.lookup(cell);
                if(result.isSuccess()){
                    lastLocation.postValue(result.location);
                    lookupStatus.postValue("Estimated coordinates received from "+result.location.getProvider());
                } else {
                    lastLocation.postValue(null);
                    lookupStatus.postValue(result.error);
                }
            } catch(Exception e) {
                lastLocation.postValue(null);
                lookupStatus.postValue("Lookup failed: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage()));
            }
        });
    }
    public boolean externalConsent(){return repository.hasExternalLookupConsent();}
    public void setExternalConsent(boolean value){repository.setExternalLookupConsent(value);}
    public void clearHistory(){io.execute(repository::clearHistory);}
    public int retentionDays(){return repository.getRetentionDays();}
    public void applyRetentionDays(int days){io.execute(()->repository.applyRetentionDays(days));}
    public void clearExportFile(){exportFile.setValue(null);}
    public void export(boolean json){ io.execute(()->{ try { exportFile.postValue(ExportManager.write(getApplication(),repository.recent(),json)); } catch(Exception e){ status.postValue("Export failed: "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage())); } }); }
    public List<CellObservationEntity> recent(){return repository.recent();}
    @Override protected void onCleared(){ super.onCleared(); }
}
