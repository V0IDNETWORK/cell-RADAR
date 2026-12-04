package com.cellradar.data.database.dao;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.cellradar.data.database.entity.CellGeolocationEntity;
@Dao public interface CellGeolocationDao {
    @Query("SELECT * FROM cell_geolocations WHERE sourceCellKey=:key LIMIT 1") CellGeolocationEntity find(String key);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void save(CellGeolocationEntity entity);
    @Query("DELETE FROM cell_geolocations WHERE lookupTimestamp < :cutoff") int deleteBefore(long cutoff);
    @Query("DELETE FROM cell_geolocations") void clear();
}
