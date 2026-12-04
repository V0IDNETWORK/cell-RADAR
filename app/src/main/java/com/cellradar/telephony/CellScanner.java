package com.cellradar.telephony;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.CellInfo;
import android.telephony.TelephonyManager;
import androidx.core.content.ContextCompat;
import com.cellradar.domain.model.CellRecord;
import com.cellradar.domain.model.ScanResult;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** Passive scanner. The update callback is best-effort; Android/modem rate limits remain in force. */
public final class CellScanner {
    private final Context context; private final CellParser parser;
    public CellScanner(Context context,CellParser parser){ this.context=context.getApplicationContext(); this.parser=parser; }

    public ScanResult scan(Integer subscriptionId,Integer slotIndex){
        long now=System.currentTimeMillis();
        if(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED)
            return new ScanResult(Collections.emptyList(),now,"Fine location permission is required by Android to read cell information.",false,false);
        if(!context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY_RADIO_ACCESS))
            return new ScanResult(Collections.emptyList(),now,"This device does not expose telephony radio access.",false,false);
        TelephonyManager base=context.getSystemService(TelephonyManager.class);
        if(base==null) return new ScanResult(Collections.emptyList(),now,"Telephony service is unavailable.",false,false);
        TelephonyManager tm=subscriptionId==null?base:base.createForSubscriptionId(subscriptionId);
        List<CellInfo> cells;
        try { cells=tm.getAllCellInfo(); }
        catch(SecurityException e){ return new ScanResult(Collections.emptyList(),now,"Permission denied while reading cellular information.",false,false); }
        catch(UnsupportedOperationException e){ return new ScanResult(Collections.emptyList(),now,"Cell information is not supported on this device.",false,false); }
        catch(RuntimeException e){ return new ScanResult(Collections.emptyList(),now,"The modem did not provide cellular information: "+safeMessage(e),false,false); }
        boolean requested=false,callback=false; String status="Returned Android's latest available cell observations.";
        if(android.os.Build.VERSION.SDK_INT>=29){
            try {
                CountDownLatch latch=new CountDownLatch(1); AtomicReference<List<CellInfo>> updated=new AtomicReference<>(); AtomicReference<String> error=new AtomicReference<>();
                Handler main=new Handler(Looper.getMainLooper());
                tm.requestCellInfoUpdate(command -> main.post(command),new TelephonyManager.CellInfoCallback(){
                    @Override public void onCellInfo(List<CellInfo> info){ updated.set(info); latch.countDown(); }
                    @Override public void onError(int code,Throwable detail){ error.set("Cell update error code "+code); latch.countDown(); }
                });
                requested=true;
                if(latch.await(4,TimeUnit.SECONDS)){
                    callback=true;
                    if(updated.get()!=null) cells=updated.get();
                    if(error.get()!=null) status=error.get()+"; showing the last available observations.";
                    else status="Android returned an update callback. A callback does not guarantee a physical modem scan.";
                } else status="Update requested; no callback received within 4 seconds. Showing latest cached observations.";
            } catch(SecurityException e){ status="Update request was denied; showing cached observations."; }
              catch(UnsupportedOperationException e){ status="Update request is unsupported; showing cached observations."; }
              catch(InterruptedException e){ Thread.currentThread().interrupt(); status="Update wait interrupted; showing cached observations."; }
              catch(RuntimeException e){ status="Update request unavailable; showing cached observations."; }
        }
        List<CellRecord> parsed=parser.parse(cells,subscriptionId,slotIndex);
        boolean airplaneMode=false;
        try { airplaneMode=Settings.Global.getInt(context.getContentResolver(),Settings.Global.AIRPLANE_MODE_ON,0)==1; } catch(RuntimeException ignored) {}
        if(airplaneMode) status="Airplane mode is enabled. Any returned observations may be stale."+(parsed.isEmpty()?" No cells were reported.":"");
        else if(parsed.isEmpty() && "Returned Android's latest available cell observations.".equals(status)) status="No cells were reported. Check SIM/service availability and device modem restrictions.";
        return new ScanResult(parsed,System.currentTimeMillis(),status,requested,callback);
    }
    private static String safeMessage(Throwable e){ return e.getMessage()==null?e.getClass().getSimpleName():e.getMessage(); }
}
