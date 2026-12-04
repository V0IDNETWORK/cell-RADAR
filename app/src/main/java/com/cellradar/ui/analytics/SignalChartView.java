package com.cellradar.ui.analytics;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.List;
public class SignalChartView extends View {
    private final Paint line=new Paint(3),grid=new Paint(3),label=new Paint(3); private List<Integer> values;
    public SignalChartView(Context c){super(c); line.setColor(Color.rgb(56,189,248)); line.setStrokeWidth(5); line.setStyle(Paint.Style.STROKE); line.setStrokeCap(Paint.Cap.ROUND); grid.setColor(Color.rgb(51,65,85)); grid.setStrokeWidth(1); label.setColor(Color.rgb(148,163,184)); label.setTextSize(28); }
    public void setValues(List<Integer> v){values=v;invalidate();}
    @Override protected void onDraw(Canvas c){super.onDraw(c); float left=70,right=getWidth()-25,top=30,bottom=getHeight()-50; for(int i=0;i<4;i++){float y=top+(bottom-top)*i/3f;c.drawLine(left,y,right,y,grid);} c.drawText("dBm",left,24,label); if(values==null||values.size()<2){c.drawText("Not enough real observations yet",left,bottom-10,label);return;} Path p=new Path(); int n=values.size(); for(int i=0;i<n;i++){int v=values.get(i); float x=left+(right-left)*i/(n-1f); float y=bottom-(Math.max(-130,Math.min(-40,v))+130)/90f*(bottom-top); if(i==0)p.moveTo(x,y);else p.lineTo(x,y);} c.drawPath(p,line); }
}
