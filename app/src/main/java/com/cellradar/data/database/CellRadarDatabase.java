package com.cellradar.data.database;
import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.cellradar.data.database.dao.*;
import com.cellradar.data.database.entity.*;
@Database(entities={CellObservationEntity.class,CellGeolocationEntity.class,ScanSessionEntity.class},version=1,exportSchema=false)
public abstract class CellRadarDatabase extends RoomDatabase {
    public abstract CellObservationDao observations();
    public abstract CellGeolocationDao geolocations();
    public abstract ScanSessionDao sessions();
    private static volatile CellRadarDatabase INSTANCE;
    public static CellRadarDatabase get(Context context){
        if(INSTANCE==null) synchronized(CellRadarDatabase.class){ if(INSTANCE==null) INSTANCE=Room.databaseBuilder(context.getApplicationContext(),CellRadarDatabase.class,"cell-radar.db").build(); }
        return INSTANCE;
    }
}
