package com.cellradar.ui.dashboard;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.cellradar.R;
import com.cellradar.ui.BaseRadarFragment;
import com.cellradar.domain.model.CellRecord;
import com.cellradar.ui.serving.ServingCellFragment;
import com.cellradar.MainActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class DashboardFragment extends BaseRadarFragment {
    private ActivityResultLauncher<String> permissionLauncher;
    @Override public void onCreate(@Nullable Bundle b){
        super.onCreate(b);
        permissionLauncher=registerForActivityResult(new ActivityResultContracts.RequestPermission(),granted->{ if(granted) vm().scan(); });
    }
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater i,@Nullable ViewGroup c,@Nullable Bundle b){
        LinearLayout root=column(); root.addView(title("CELL RADAR  /  NETWORK OVERVIEW"));
        TextView subtitle=text("Passive cellular intelligence • Local-first diagnostics",13); subtitle.setTextColor(0xFF94A3B8); root.addView(subtitle);
        LinearLayout statusBox=cardContent(); TextView statusTitle=text("SCAN STATUS",12); statusTitle.setTextColor(0xFF38BDF8); statusBox.addView(statusTitle);
        TextView status=text("Ready"); status.setTextSize(14); statusBox.addView(status); vm().status().observe(getViewLifecycleOwner(),status::setText);
        TextView scanTime=text("No scan recorded",12); scanTime.setTextColor(0xFF94A3B8); statusBox.addView(scanTime);
        addCard(root,card(),statusBox);
        LinearLayout summary=cardContent(); summary.addView(text("SERVING CELL",12)); TextView serving=text("Awaiting modem observations",22); serving.setTypeface(null,1); summary.addView(serving);
        TextView metrics=text("Cell ID: Unavailable\nTechnology: Unavailable\nSignal: Unavailable",14); summary.addView(metrics);
        addCard(root,card(),summary);
        LinearLayout actions=column(); actions.setPadding(0,0,0,0); Button scan=button(getString(R.string.refresh)); scan.setOnClickListener(v->requestScan()); actions.addView(scan);
        ProgressBar progress=new ProgressBar(requireContext()); progress.setVisibility(View.GONE); actions.addView(progress);
        vm().scanning().observe(getViewLifecycleOwner(),busy->{progress.setVisibility(Boolean.TRUE.equals(busy)?View.VISIBLE:View.GONE);scan.setEnabled(!Boolean.TRUE.equals(busy));});
        root.addView(actions);
        Button inspect=button("Open serving-cell inspector"); inspect.setOnClickListener(v->requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,new ServingCellFragment()).addToBackStack(null).commit()); root.addView(inspect);
        vm().lastScanTime().observe(getViewLifecycleOwner(),time->{ if(time!=null&&time>0) scanTime.setText("Retrieved: "+java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(time))); });
        vm().cells().observe(getViewLifecycleOwner(),cells->{
            CellRecord servingCell=null; int registeredCount=0; int reportedNonRegistered=0;
            if(cells!=null) for(CellRecord item:cells){ if(item.isRegistered()){ registeredCount++; if(servingCell==null) servingCell=item; } else reportedNonRegistered++; }
            if(servingCell==null){ serving.setText("No registered cell reported"); metrics.setText("Cell ID: Unavailable\nTechnology: Unavailable\nSignal: Unavailable"); }
            else {
                serving.setText(servingCell.getTechnology()+"  •  "+safe(servingCell.getCellId()));
                metrics.setText("Carrier identifiers: "+safe(servingCell.getMcc())+" / "+safe(servingCell.getMnc())+
                        "\nArea code: "+safe(servingCell.getAreaCode())+
                        "\nSignal: "+(servingCell.getSignalDbm()==null?"Unavailable":servingCell.getSignalDbm()+" dBm")+
                        "\nRegistered cell observations: "+registeredCount+"\nReported non-registered cells: "+reportedNonRegistered);
            }
            if(cells==null) scanTime.setText("No scan recorded");
        });
        return scroll(root);
    }
    private void requestScan(){
        if(ContextCompat.checkSelfPermission(requireContext(),Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED) vm().scan();
        else new MaterialAlertDialogBuilder(requireContext()).setTitle(R.string.permission_title).setMessage(R.string.permission_message)
                .setPositiveButton(R.string.grant_permission,(d,w)->permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION))
                .setNegativeButton(android.R.string.cancel,null).show();
    }
    private String safe(String s){ return s==null?"Unavailable":s; }
}
