package com.cellradar;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import com.cellradar.ui.dashboard.DashboardFragment;
import com.cellradar.ui.NearbyFragment;
import com.cellradar.ui.cells.CellsFragment;
import com.cellradar.ui.analytics.AnalyticsFragment;
import com.cellradar.ui.settings.SettingsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_main);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        View root=findViewById(R.id.root_content);
        ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(view.getPaddingLeft(),bars.top,view.getPaddingRight(),bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
        BottomNavigationView nav=findViewById(R.id.bottom_navigation);
        nav.setOnItemSelectedListener(item->{ show(item.getItemId()); return true; });
        if(savedInstanceState==null) nav.setSelectedItemId(R.id.nav_dashboard);
    }
    private void show(int id){
        Fragment f;
        if(id==R.id.nav_nearby) f=new NearbyFragment();
        else if(id==R.id.nav_cells) f=new CellsFragment();
        else if(id==R.id.nav_analytics) f=new AnalyticsFragment();
        else if(id==R.id.nav_settings) f=new SettingsFragment();
        else f=new DashboardFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,f).commit();
    }
}
