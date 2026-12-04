package com.cellradar.ui.history;
import android.os.Bundle;import android.view.*;import android.widget.*;import androidx.annotation.*;import com.cellradar.ui.BaseRadarFragment;import com.cellradar.data.database.entity.CellObservationEntity;
public class HistoryFragment extends BaseRadarFragment {
 @Nullable @Override public View onCreateView(@NonNull LayoutInflater i,@Nullable ViewGroup c,@Nullable Bundle b){
  LinearLayout root=column();root.addView(title("SCAN HISTORY"));LinearLayout rows=column();root.addView(rows);
  vm().history().observe(getViewLifecycleOwner(),data->{rows.removeAllViews();if(data==null||data.isEmpty())rows.addView(text("No saved scans yet.",14));else for(CellObservationEntity e:data){
   String detail=e.technology+" • "+(e.cellId==null?"Unavailable":e.cellId)+" • "+(e.signalDbm==null?"N/A":e.signalDbm+" dBm")+
    "\n"+java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(e.retrievalTimestampMillis)); rows.addView(text(detail,14));
  }});return scroll(root);
 }
}
