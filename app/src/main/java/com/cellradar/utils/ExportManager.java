package com.cellradar.utils;

import android.content.Context;
import com.cellradar.data.database.entity.CellObservationEntity;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public final class ExportManager {
    private ExportManager() {}
    public static File write(Context context,List<CellObservationEntity> rows,boolean json) throws Exception {
        File dir=new File(context.getCacheDir(),"exports"); if(!dir.exists()&&!dir.mkdirs()) throw new IllegalStateException("Could not create export directory");
        File file=new File(dir,"cell-radar-"+System.currentTimeMillis()+(json?".json":".csv"));
        try(FileWriter writer=new FileWriter(file,false)){
            if(json){ writer.write(new GsonBuilder().setPrettyPrinting().create().toJson(rows)); }
            else {
                writer.write("technology,mcc,mnc,cell_id,area_code,pci,channel,signal_dbm,signal_level,rsrp,rsrq,rssi,sinr,timing_advance,subscription_id,sim_slot,registered,observation_timestamp_nanos,retrieval_timestamp_millis\n");
                for(CellObservationEntity e:rows){ writer.write(csv(e.technology)+","+csv(e.mcc)+","+csv(e.mnc)+","+csv(e.cellId)+","+csv(e.areaCode)+","+csv(e.physicalCellId)+","+csv(e.channelNumber)+","+csv(e.signalDbm)+","+csv(e.signalLevel)+","+csv(e.rsrp)+","+csv(e.rsrq)+","+csv(e.rssi)+","+csv(e.sinr)+","+csv(e.timingAdvance)+","+csv(e.subscriptionId)+","+csv(e.simSlotIndex)+","+e.registered+","+e.observationTimestampNanos+","+e.retrievalTimestampMillis+"\n"); }
            }
        }
        return file;
    }
    private static String csv(Object value){ if(value==null)return ""; String s=String.valueOf(value); return "\""+s.replace("\"","\"\"")+"\""; }
}
