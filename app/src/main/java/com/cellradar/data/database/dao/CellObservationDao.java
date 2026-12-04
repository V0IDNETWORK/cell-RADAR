package com.cellradar.data.database.dao;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.cellradar.data.database.entity.CellObservationEntity;
import java.util.List;
@Dao public interface CellObservationDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<CellObservationEntity> rows);
    @Query("SELECT * FROM cell_observations ORDER BY retrievalTimestampMillis DESC LIMIT :limit") LiveData<List<CellObservationEntity>> observeRecent(int limit);
    @Query("SELECT * FROM cell_observations ORDER BY retrievalTimestampMillis DESC LIMIT :limit") List<CellObservationEntity> getRecent(int limit);
    @Query("SELECT * FROM cell_observations WHERE cellId=:cellId ORDER BY retrievalTimestampMillis DESC") List<CellObservationEntity> findByCellId(String cellId);
    @Query("DELETE FROM cell_observations WHERE retrievalTimestampMillis < :cutoff") int deleteBefore(long cutoff);
    @Query("DELETE FROM cell_observations") void clear();
}
