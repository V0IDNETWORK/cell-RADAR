package com.cellradar.ui.analytics;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import com.cellradar.ui.BaseRadarFragment;
import com.cellradar.data.database.entity.CellObservationEntity;
import java.util.*;

public class AnalyticsFragment extends BaseRadarFragment {
    private String selectedTechnology="LTE";
    private SignalChartView chart;
    private TextView info;
    private List<CellObservationEntity> latest=Collections.emptyList();
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i,@Nullable ViewGroup c,@Nullable Bundle b){
        LinearLayout root=column(); root.addView(title("SIGNAL ANALYTICS"));
        root.addView(text("Select one radio technology at a time. Different signal metrics are never mixed into one series.",13));
        Spinner selector=new Spinner(requireContext()); String[] technologies={"LTE • RSRP","NR • SS-RSRP","GSM • RSSI","WCDMA • RSCP","TD-SCDMA • RSCP","CDMA • RSSI"};
        selector.setAdapter(new ArrayAdapter<>(requireContext(),android.R.layout.simple_spinner_dropdown_item,technologies));
        selector.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int position,long id){selectedTechnology=new String[]{"LTE","NR","GSM","WCDMA","TDSCDMA","CDMA"}[position];render();}
        }); root.addView(selector);
        chart=new SignalChartView(requireContext()); chart.setBackgroundColor(0xFF151F32);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(230)); p.bottomMargin=dp(14); root.addView(chart,p);
        info=text("Waiting for observations…",14); root.addView(info);
        vm().history().observe(getViewLifecycleOwner(),rows->{latest=rows==null?Collections.emptyList():rows;render();});
        return scroll(root);
    }
    private void render(){
        if(chart==null||info==null)return; List<Integer> values=new ArrayList<>(); int valid=0; int total=0;
        for(CellObservationEntity e:latest){
            if(!selectedTechnology.equals(e.technology))continue; total++;
            Integer value;
            if("LTE".equals(selectedTechnology)||"NR".equals(selectedTechnology)) value=e.rsrp;
            else if("CDMA".equals(selectedTechnology)) value=e.rssi;
            else value=e.signalDbm;
            if(value!=null){values.add(value);valid++;}
        }
        Collections.reverse(values); if(values.size()>120)values=values.subList(values.size()-120,values.size());
        chart.setValues(values);
        String metric;
        if ("LTE".equals(selectedTechnology)) metric="RSRP (dBm)";
        else if ("NR".equals(selectedTechnology)) metric="SS-RSRP (dBm)";
        else if ("GSM".equals(selectedTechnology) || "CDMA".equals(selectedTechnology)) metric="RSSI / signal (dBm)";
        else metric="RSCP (dBm)";
        info.setText("Selected series: "+metric+"\nStored observations for technology: "+total+"\nObservations with this metric: "+valid+
                "\nValues are historical modem reports. Missing measurements are not interpolated.");
    }
}
