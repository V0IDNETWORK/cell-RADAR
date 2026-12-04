package com.cellradar.data.database.dao;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.cellradar.data.database.entity.ScanSessionEntity;
import java.util.List;
@Dao public interface ScanSessionDao {
    @Insert void insert(ScanSessionEntity session);
    @Query("SELECT * FROM scan_sessions ORDER BY startedAt DESC LIMIT :limit") List<ScanSessionEntity> recent(int limit);
    @Query("DELETE FROM scan_sessions WHERE finishedAt < :cutoff") int deleteBefore(long cutoff);
    @Query("DELETE FROM scan_sessions") void clear();
}
