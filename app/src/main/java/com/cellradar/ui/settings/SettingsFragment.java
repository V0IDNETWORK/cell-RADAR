package com.cellradar.ui.settings;
import android.os.Bundle;import android.view.*;import android.widget.*;import android.content.Intent;import android.net.Uri;import java.io.File;
import androidx.annotation.*;import androidx.fragment.app.Fragment;import androidx.core.content.FileProvider;
import com.cellradar.R;import com.cellradar.ui.BaseRadarFragment;import com.cellradar.ui.history.HistoryFragment;import com.cellradar.ui.sim.SimFragment;import com.cellradar.ui.about.AboutFragment;import com.cellradar.ui.map.CellMapFragment;
import com.google.android.material.switchmaterial.SwitchMaterial;import com.google.android.material.dialog.MaterialAlertDialogBuilder;
public class SettingsFragment extends BaseRadarFragment {
 @Nullable @Override public View onCreateView(@NonNull LayoutInflater i,@Nullable ViewGroup c,@Nullable Bundle b){
  LinearLayout root=column();root.addView(title("SETTINGS & PRIVACY"));root.addView(text("External provider access is opt-in. Scan data remains on this device unless you initiate a lookup.",13));
  SwitchMaterial consent=new SwitchMaterial(requireContext());consent.setText(R.string.external_lookup);consent.setTextColor(0xFFF8FAFC);consent.setChecked(vm().externalConsent());consent.setOnCheckedChangeListener((v,checked)->vm().setExternalConsent(checked));root.addView(consent);root.addView(text(getString(R.string.external_lookup_desc),12));
  root.addView(text("Data retention",14)); Spinner retention=new Spinner(requireContext());String[] periods={"30 days","90 days","365 days"};retention.setAdapter(new android.widget.ArrayAdapter<>(requireContext(),android.R.layout.simple_spinner_dropdown_item,periods));int selected=vm().retentionDays()==30?0:(vm().retentionDays()==365?2:1);retention.setSelection(selected);retention.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){}public void onItemSelected(android.widget.AdapterView<?> p,View v,int position,long id){vm().applyRetentionDays(new int[]{30,90,365}[position]);}});root.addView(retention);
  addAction(root,"Export observations as CSV",()->vm().export(false));addAction(root,"Export observations as JSON",()->vm().export(true));
  addAction(root,"Open cell map (OpenStreetMap)",()->open(new CellMapFragment()));
  addAction(root,"SIM management",()->open(new SimFragment()));addAction(root,"Scan history",()->open(new HistoryFragment()));addAction(root,"About & privacy",()->open(new AboutFragment()));
  addAction(root,"Clear all local history",()->new MaterialAlertDialogBuilder(requireContext()).setTitle("Delete local data?").setMessage("This deletes saved cell observations, scan sessions, and cached geolocation results from this device.").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{vm().clearHistory();Toast.makeText(requireContext(),"Local history cleared",Toast.LENGTH_SHORT).show();}).show());
  vm().exportFile().observe(getViewLifecycleOwner(),file->{ if(file!=null){ shareFile(file); vm().clearExportFile(); } });
  root.addView(text("Configuration: secrets.properties\nOpenCellID key: "+(com.cellradar.BuildConfig.OPEN_CELL_ID_API_KEY.isEmpty()?"Not configured":"Configured")+"\nMaps: OpenStreetMap hand-off; no Google Maps key required.",12));
  return scroll(root);
 }
 private void shareFile(File file){
  try{ Uri uri=FileProvider.getUriForFile(requireContext(),requireContext().getPackageName()+".fileprovider",file);Intent intent=new Intent(Intent.ACTION_SEND);intent.setType(file.getName().endsWith(".json")?"application/json":"text/csv");intent.putExtra(Intent.EXTRA_STREAM,uri);intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(intent,"Share CELL RADAR export")); }
  catch(Exception e){Toast.makeText(requireContext(),"Could not share export: "+e.getMessage(),Toast.LENGTH_LONG).show();}
 }
 private void addAction(LinearLayout root,String label,Runnable action){com.google.android.material.button.MaterialButton b=button(label);b.setOnClickListener(v->action.run());root.addView(b);}
 private void open(Fragment f){getParentFragmentManager().beginTransaction().replace(R.id.fragment_container,f).addToBackStack(null).commit();}
}
