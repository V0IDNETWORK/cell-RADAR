package com.cellradar;
import android.app.Application;
import com.cellradar.repository.CellRepository;
public class CellRadarApplication extends Application {
    private CellRepository repository;
    @Override public void onCreate(){ super.onCreate(); repository=new CellRepository(this); }
    public CellRepository getRepository(){ return repository; }
}
