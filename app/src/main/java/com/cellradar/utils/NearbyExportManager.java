package com.cellradar.utils;

import android.content.Context;
import com.cellradar.domain.model.NearbyDevice;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

/** Writes an explicit user-requested export of the current in-memory nearby scan. */
public final class NearbyExportManager {
    private NearbyExportManager() { }

    public static File write(Context context, List<NearbyDevice> devices, boolean json) throws Exception {
        File directory = new File(context.getCacheDir(), "exports");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Could not create export directory");
        }
        File output = new File(directory, "cell-radar-nearby-" + System.currentTimeMillis()
                + (json ? ".json" : ".csv"));
        try (FileWriter writer = new FileWriter(output, false)) {
            if (json) {
                writer.write(new GsonBuilder().setPrettyPrinting().create().toJson(devices));
            } else {
                writer.write("source,name,address,rssi_dbm,details,last_seen_epoch_ms\n");
                for (NearbyDevice device : devices) {
                    writer.write(csv(device.getSource()) + ","
                            + csv(device.getName()) + ","
                            + csv(device.getAddress()) + ","
                            + csv(device.getRssi()) + ","
                            + csv(device.getDetails()) + ","
                            + device.getLastSeenMillis() + "\n");
                }
            }
        }
        return output;
    }

    private static String csv(Object value) {
        if (value == null) return "";
        return "\"" + String.valueOf(value).replace("\"", "\"\"") + "\"";
    }
}
