package com.cellradar.data.database.entity;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName="scan_sessions")
public class ScanSessionEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long startedAt,finishedAt;
    public Integer subscriptionId;
    public int resultCount;
    public String status;
}
