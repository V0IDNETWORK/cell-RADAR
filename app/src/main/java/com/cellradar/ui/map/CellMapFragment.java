package com.cellradar.ui.map;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cellradar.domain.model.CellGeolocation;
import com.cellradar.ui.BaseRadarFragment;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

/** Google-Play-services-free cell location hand-off using OpenStreetMap in the user's map app/browser. */
public class CellMapFragment extends BaseRadarFragment {
    private CellGeolocation latestLocation;
    private TextView locationDetails;
    private MaterialButton openMapButton;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle state) {
        LinearLayout root = column();
        root.addView(title("CELL LOCATION ESTIMATES"));
        root.addView(text("Coordinates are provider estimates for a logical cell/sector, not verified antenna positions. No Google Maps key or Google Play services are required.", 13));
        LinearLayout info = cardContent();
        TextView label = text("LATEST PROVIDER RESULT", 12);
        label.setTextColor(0xFF38BDF8);
        info.addView(label);
        locationDetails = text("No cell coordinates have been looked up yet. Open Cells, select an observed cell and choose Estimate location.", 14);
        info.addView(locationDetails);
        addCard(root, card(), info);

        openMapButton = button("Open in OpenStreetMap");
        openMapButton.setEnabled(false);
        openMapButton.setOnClickListener(v -> openMap());
        root.addView(openMapButton);
        MaterialButton copyButton = button("Copy coordinates");
        copyButton.setOnClickListener(v -> copyCoordinates());
        root.addView(copyButton);
        root.addView(text("Map data is fetched only when the configured cell-location provider returns coordinates. Map tiles are opened externally, so the map service can be changed independently for regional availability.", 12));

        vm().lastLocation().observe(getViewLifecycleOwner(), location -> {
            latestLocation = location;
            if (location == null) {
                locationDetails.setText("No current cell estimate. Open Cells, select an observed cell and choose Estimate location.");
                openMapButton.setEnabled(false);
                return;
            }
            locationDetails.setText(String.format(Locale.US,
                    "Provider: %s\nRadio technology: %s\nLatitude: %.6f\nLongitude: %.6f\nReported range: %s",
                    location.getProvider(), location.getRadioTechnology(), location.getLatitude(), location.getLongitude(),
                    location.getReportedRangeMeters() == null ? "not supplied" : location.getReportedRangeMeters() + " m"));
            openMapButton.setEnabled(true);
        });
        return scroll(root);
    }

    private void openMap() {
        if (latestLocation == null) return;
        double lat = latestLocation.getLatitude();
        double lon = latestLocation.getLongitude();
        String url = String.format(Locale.US, "https://www.openstreetmap.org/?mlat=%.6f&mlon=%.6f#map=16/%.6f/%.6f", lat, lon, lat, lon);
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (Exception error) { Toast.makeText(requireContext(), "No browser or map application is available.", Toast.LENGTH_LONG).show(); }
    }

    private void copyCoordinates() {
        if (latestLocation == null) return;
        String coordinates = String.format(Locale.US, "%.6f, %.6f", latestLocation.getLatitude(), latestLocation.getLongitude());
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Cell coordinates", coordinates));
            Toast.makeText(requireContext(), "Coordinates copied", Toast.LENGTH_SHORT).show();
        }
    }
}
