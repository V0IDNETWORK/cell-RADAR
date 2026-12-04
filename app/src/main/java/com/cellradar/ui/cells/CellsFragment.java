package com.cellradar.ui.cells;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.cellradar.domain.model.CellRecord;
import com.cellradar.ui.BaseRadarFragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.*;

public class CellsFragment extends BaseRadarFragment {
    private LinearLayout list;
    private EditText search;
    private String technology="ALL";
    private List<CellRecord> latest=Collections.emptyList();
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i,@Nullable ViewGroup c,@Nullable Bundle b){
        LinearLayout root=column(); root.addView(title("CELL INVENTORY")); root.addView(text("Only cells reported by Android's modem are shown.",13));
        search=new EditText(requireContext()); search.setSingleLine(true); search.setHint("Search Cell ID"); search.setTextColor(0xFFF8FAFC); search.setHintTextColor(0xFF94A3B8); root.addView(search);
        Spinner filter=new Spinner(requireContext()); String[] opts={"ALL","GSM","WCDMA","TDSCDMA","CDMA","LTE","NR"};
        filter.setAdapter(new ArrayAdapter<>(requireContext(),android.R.layout.simple_spinner_dropdown_item,opts));
        filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){technology=opts[pos];render();}
        }); root.addView(filter);
        list=column(); list.setPadding(0,dp(8),0,0); root.addView(list);
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int count,int after){}
            public void onTextChanged(CharSequence s,int st,int before,int count){render();}
            public void afterTextChanged(android.text.Editable e){}
        });
        vm().cells().observe(getViewLifecycleOwner(),cells->{latest=cells==null?Collections.emptyList():cells;render();});
        vm().lookupStatus().observe(getViewLifecycleOwner(),message->{
            if(message!=null&&!message.isEmpty()) android.widget.Toast.makeText(requireContext(),message,android.widget.Toast.LENGTH_LONG).show();
        });
        return scroll(root);
    }
    private void render(){
        if(list==null)return; list.removeAllViews(); String q=search==null?"":search.getText().toString().trim(); int shown=0;
        List<CellRecord> sorted=new ArrayList<>(latest); sorted.sort((a,b)->Integer.compare(value(b.getSignalDbm()),value(a.getSignalDbm())));
        for(CellRecord c:sorted){
            if(!"ALL".equals(technology)&&!technology.equals(c.getTechnology()))continue;
            if(!q.isEmpty()&&(c.getCellId()==null||!c.getCellId().contains(q)))continue;
            shown++; LinearLayout content=cardContent();
            TextView head=text(c.getTechnology()+(c.isRegistered()?"  •  REGISTERED":"  •  REPORTED"),13); head.setTextColor(c.isRegistered()?0xFF22C55E:0xFF38BDF8); content.addView(head);
            long observed=c.getObservationTimeMillis(); String observedText=observed==0?"Timestamp unavailable":java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(observed));
            content.addView(text("Cell ID  "+safe(c.getCellId())+"\nArea / Network ID  "+safe(c.getAreaCode())+"   Physical ID  "+safe(c.getPhysicalCellId())+
                    "\nSignal  "+(c.getSignalDbm()==null?"Unavailable":c.getSignalDbm()+" dBm")+"\nObserved  "+observedText,15));
            com.google.android.material.card.MaterialCardView card=card(); addCard(list,card,content); card.setOnClickListener(v->details(c));
        }
        if(shown==0) list.addView(text("No matching cell observations. Run a scan from the Overview screen.",14));
    }
    private void details(CellRecord c){
        String observed=c.getObservationTimeMillis()==0?"Unavailable":java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(c.getObservationTimeMillis()));
        String message="Registered: "+c.isRegistered()+"\nMCC / MNC: "+safe(c.getMcc())+" / "+safe(c.getMnc())+
                "\nArea / Network ID: "+safe(c.getAreaCode())+"\nPhysical ID / PCI: "+safe(c.getPhysicalCellId())+"\nChannel: "+safe(c.getChannelNumber())+
                "\nSignal: "+safe(c.getSignalDbm()==null?null:c.getSignalDbm()+" dBm")+
                "\nRSSI: "+safe(c.getRssi()==null?null:c.getRssi()+" dBm")+
                "\nRSRP: "+safe(c.getRsrp()==null?null:c.getRsrp().toString())+
                "\nRSRQ: "+safe(c.getRsrq()==null?null:c.getRsrq().toString())+
                "\nSINR: "+safe(c.getSinr()==null?null:c.getSinr().toString())+
                "\nTiming advance: "+safe(c.getTimingAdvance()==null?null:c.getTimingAdvance().toString())+
                "\nSubscription: "+safe(c.getSubscriptionId()==null?null:c.getSubscriptionId().toString())+"\nObserved: "+observed;
        new MaterialAlertDialogBuilder(requireContext()).setTitle(c.getTechnology()+" • "+safe(c.getCellId())).setMessage(message)
                .setPositiveButton("Close",null).setNeutralButton("Estimate location",(d,w)->vm().lookup(c)).show();
    }
    private int value(Integer n){return n==null?-999:n;}
    private String safe(String s){return s==null?"Unavailable":s;}
}
