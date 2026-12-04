package com.cellradar.ui;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.MaterialColors;
import com.cellradar.R;

public abstract class BaseRadarFragment extends Fragment {
    protected CellRadarViewModel vm(){ return new ViewModelProvider(requireActivity()).get(CellRadarViewModel.class); }
    protected int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
    protected LinearLayout column(){ LinearLayout l=new LinearLayout(requireContext()); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(dp(18),dp(20),dp(18),dp(24)); return l; }
    protected ScrollView scroll(LinearLayout content){ ScrollView s=new ScrollView(requireContext()); s.setFillViewport(true); s.setBackgroundColor(Color.rgb(11,17,32)); s.addView(content); return s; }
    protected TextView title(String text){ TextView t=new TextView(requireContext()); t.setText(text); t.setTextColor(Color.WHITE); t.setTextSize(24); t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); t.setPadding(0,0,0,dp(16)); return t; }
    protected TextView text(String value){ return text(value,14); }
    protected TextView text(String value,int size){ TextView t=new TextView(requireContext()); t.setText(value); t.setTextColor(Color.rgb(226,232,240)); t.setTextSize(size); t.setPadding(0,dp(4),0,dp(4)); return t; }
    protected MaterialCardView card(){ MaterialCardView c=new MaterialCardView(requireContext()); c.setCardBackgroundColor(Color.rgb(21,31,50)); c.setStrokeColor(Color.rgb(44,59,82)); c.setStrokeWidth(dp(1)); c.setRadius(dp(18)); c.setCardElevation(dp(1)); c.setUseCompatPadding(true); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(12); c.setLayoutParams(p); return c; }
    protected LinearLayout cardContent(){ LinearLayout l=column(); l.setPadding(dp(16),dp(14),dp(16),dp(14)); return l; }
    protected MaterialButton button(String value){ MaterialButton b=new MaterialButton(requireContext()); b.setText(value); b.setCornerRadius(dp(14)); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(56,189,248))); b.setTextColor(Color.rgb(7,17,32)); return b; }
    protected void addCard(LinearLayout parent,MaterialCardView card,LinearLayout content){ card.addView(content); parent.addView(card); }
}
