package com.cellradar.telephony;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.SubscriptionInfo;
import android.telephony.SubscriptionManager;
import androidx.core.content.ContextCompat;
import com.cellradar.domain.model.SimInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SimManager {
    private final Context context;
    public SimManager(Context context){ this.context=context.getApplicationContext(); }
    public List<SimInfo> getActiveSubscriptions(){
        if(ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED) return Collections.emptyList();
        SubscriptionManager manager=context.getSystemService(SubscriptionManager.class);
        if(manager==null) return Collections.emptyList();
        try {
            List<SubscriptionInfo> infos=manager.getActiveSubscriptionInfoList();
            if(infos==null) return Collections.emptyList();
            List<SimInfo> result=new ArrayList<>();
            for(SubscriptionInfo info:infos){
                CharSequence name=info.getCarrierName();
                result.add(new SimInfo(info.getSubscriptionId(),info.getSimSlotIndex(),name==null?"Unknown carrier":name.toString(),info.getCountryIso(),info.getMccString()+info.getMncString()));
            }
            return result;
        } catch(SecurityException e){ return Collections.emptyList(); }
    }
}
