package com.cellradar.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ScanResult {
    private final List<CellRecord> cells;
    private final long retrievedAtMillis;
    private final String statusMessage;
    private final boolean updateRequested, updateCallbackReceived;
    public ScanResult(List<CellRecord> cells, long retrievedAtMillis, String statusMessage, boolean updateRequested, boolean updateCallbackReceived){
        this.cells=Collections.unmodifiableList(new ArrayList<>(cells)); this.retrievedAtMillis=retrievedAtMillis;
        this.statusMessage=statusMessage; this.updateRequested=updateRequested; this.updateCallbackReceived=updateCallbackReceived;
    }
    public List<CellRecord> getCells(){ return cells; }
    public long getRetrievedAtMillis(){ return retrievedAtMillis; }
    public String getStatusMessage(){ return statusMessage; }
    public boolean isUpdateRequested(){ return updateRequested; }
    public boolean isUpdateCallbackReceived(){ return updateCallbackReceived; }
}
