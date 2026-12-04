package com.cellradar.ui.serving;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.cellradar.domain.model.CellRecord;
import com.cellradar.domain.model.SimInfo;
import com.cellradar.ui.BaseRadarFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.List;

public class ServingCellFragment extends BaseRadarFragment {
    private LinearLayout details;
    private TextView state;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle stateBundle){
        LinearLayout root=column(); root.addView(title("SERVING CELL INSPECTOR"));
        state=text("Waiting for a registered cell observation…",14); root.addView(state);
        details=column(); details.setPadding(0,dp(8),0,0); root.addView(details);
        com.google.android.material.button.MaterialButton lookup=button("Estimate serving-cell location"); lookup.setOnClickListener(v->{CellRecord serving=findServing();if(serving==null)Toast.makeText(requireContext(),"No registered cell is available.",Toast.LENGTH_SHORT).show();else vm().lookup(serving);});root.addView(lookup);
        vm().cells().observe(getViewLifecycleOwner(),cells->render(cells));
        vm().lookupStatus().observe(getViewLifecycleOwner(),message->{if(message!=null&&!message.isEmpty())Toast.makeText(requireContext(),message,Toast.LENGTH_LONG).show();});
        return scroll(root);
    }
    private CellRecord findServing(){ List<CellRecord> cells=vm().cells().getValue();if(cells!=null)for(CellRecord c:cells)if(c.isRegistered())return c;return null; }
    private void render(List<CellRecord> cells){
        details.removeAllViews(); CellRecord serving=null;
        int registeredCount=0;
        if(cells!=null)for(CellRecord c:cells)if(c.isRegistered()){registeredCount++;if(serving==null)serving=c;}
        if(serving==null){state.setText("No registered serving cell was reported by Android.");return;}
        state.setText(serving.getTechnology()+" • REGISTERED CELL OBSERVATION • "+registeredCount+" registered record(s)");
        if(registeredCount>1) addField("Additional registered observations", "Android reported multiple registered cell records. These may represent multiple serving/connected radio contexts; they are not automatically separate physical sites.");
        addField("Carrier identifiers",safe(serving.getMcc())+" / "+safe(serving.getMnc()));
        String carrier="Unavailable (SIM details may require phone-state permission)";
        try{for(SimInfo s:vm().subscriptions())if(serving.getSubscriptionId()!=null&&s.getSubscriptionId()==serving.getSubscriptionId()){carrier=s.getCarrierName();break;}}catch(Exception ignored){}
        addField("Carrier",carrier);addField("Technology",serving.getTechnology());addField("Cell ID",safe(serving.getCellId()));
        addField("Area code (TAC / LAC)",safe(serving.getAreaCode()));addField("Physical cell identifier",safe(serving.getPhysicalCellId()));
        addField("Channel number",safe(serving.getChannelNumber()));addField("Signal",serving.getSignalDbm()==null?"Unavailable":serving.getSignalDbm()+" dBm");
        addField("RSRP",format(serving.getRsrp(),"dBm"));addField("RSRQ",format(serving.getRsrq(),"dB"));addField("RSSI",format(serving.getRssi(),"dBm"));addField("SINR / RSSNR",format(serving.getSinr(),"dB"));
        addField("Signal level",serving.getSignalLevel()==null?"Unavailable":serving.getSignalLevel()+" / 4");
        addField("Timing advance",serving.getTimingAdvance()==null?"Unavailable":serving.getTimingAdvance().toString());
        addField("Subscription ID",safe(serving.getSubscriptionId()==null?null:serving.getSubscriptionId().toString()));
        addField("SIM slot",safe(serving.getSimSlotIndex()==null?null:serving.getSimSlotIndex().toString()));
        long observed=serving.getObservationTimeMillis();addField("Modem observation time",observed==0?"Unavailable":java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(observed)));
        addField("Information retrieved",java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(serving.getRetrievalTimestampMillis())));
        addField("Location model","A cell identity is not proof of a separate physical tower. One site may host multiple sectors and cells.");
    }
    private void addField(String name,String value){LinearLayout item=cardContent();TextView label=text(name.toUpperCase(java.util.Locale.ROOT),11);label.setTextColor(0xFF38BDF8);item.addView(label);item.addView(text(value,15));addCard(details,card(),item);}
    private String safe(String value){return value==null?"Unavailable":value;}
    private String format(Integer value,String unit){return value==null?"Unavailable":value+" "+unit;}
}
