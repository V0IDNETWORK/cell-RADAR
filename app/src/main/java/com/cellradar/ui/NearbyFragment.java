package com.cellradar.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.cellradar.R;
import com.cellradar.domain.model.NearbyDevice;
import com.cellradar.ui.nfc.NfcReaderFragment;
import com.cellradar.wireless.NearbyDiscoveryManager;
import com.cellradar.utils.NearbyExportManager;
import com.google.android.material.button.MaterialButton;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** User-initiated foreground discovery for Bluetooth, Wi-Fi and advertised LAN services. */
public class NearbyFragment extends BaseRadarFragment {
    private ActivityResultLauncher<String[]> permissionLauncher;
    private NearbyDiscoveryManager discoveryManager;
    private LinearLayout resultsContainer;
    private TextView statusView;
    private TextView countView;
    private Spinner filter;
    private MaterialButton scanButton;
    private MaterialButton exportCsvButton;
    private MaterialButton exportJsonButton;
    private final List<NearbyDevice> latest = new ArrayList<>();
    private String selectedFilter = "ALL";

    @Override public void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), this::onPermissionsResult);
    }

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle state) {
        discoveryManager = new NearbyDiscoveryManager(requireContext());
        LinearLayout root = column();
        root.addView(title(getString(R.string.nearby_title)));
        root.addView(text(getString(R.string.nearby_intro), 13));

        LinearLayout overview = cardContent();
        TextView heading = text(getString(R.string.nearby_scan_status), 12);
        heading.setTextColor(0xFF38BDF8);
        overview.addView(heading);
        statusView = text(getString(R.string.nearby_ready), 14);
        overview.addView(statusView);
        countView = text(getString(R.string.nearby_count_zero), 12);
        countView.setTextColor(0xFF94A3B8);
        overview.addView(countView);
        addCard(root, card(), overview);

        scanButton = button(getString(R.string.nearby_start_scan));
        scanButton.setOnClickListener(v -> requestPermissionsAndScan());
        root.addView(scanButton);

        MaterialButton nfcButton = button(getString(R.string.nearby_read_nfc));
        nfcButton.setOnClickListener(v -> openNfcReader());
        root.addView(nfcButton);

        root.addView(text(getString(R.string.nearby_hardware_title), 16));
        root.addView(text(buildHardwareSummary(), 12));
        root.addView(text(getString(R.string.nearby_technology_limits), 12));

        filter = new Spinner(requireContext());
        String[] filterLabels = {getString(R.string.filter_all), "Bluetooth / BLE", "Wi-Fi", "LAN services"};
        filter.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, filterLabels));
        filter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(AdapterView<?> parentView) { }
            @Override public void onItemSelected(AdapterView<?> parentView, View view, int position, long id) {
                selectedFilter = new String[]{"ALL", "BT", "WI-FI", "LAN"}[position];
                renderDevices();
            }
        });
        root.addView(filter);

        LinearLayout exportRow = new LinearLayout(requireContext());
        exportRow.setOrientation(LinearLayout.HORIZONTAL);
        exportCsvButton = button(getString(R.string.nearby_export_csv));
        exportJsonButton = button(getString(R.string.nearby_export_json));
        exportCsvButton.setEnabled(false);
        exportJsonButton.setEnabled(false);
        LinearLayout.LayoutParams exportParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        exportParams.setMargins(0, dp(4), dp(6), dp(8));
        exportRow.addView(exportCsvButton, exportParams);
        LinearLayout.LayoutParams jsonParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        jsonParams.setMargins(dp(6), dp(4), 0, dp(8));
        exportRow.addView(exportJsonButton, jsonParams);
        exportCsvButton.setOnClickListener(v -> exportResults(false));
        exportJsonButton.setOnClickListener(v -> exportResults(true));
        root.addView(exportRow);

        root.addView(text(getString(R.string.nearby_results), 17));
        resultsContainer = column();
        resultsContainer.setPadding(0, 0, 0, 0);
        root.addView(resultsContainer);
        return scroll(root);
    }

    private void requestPermissionsAndScan() {
        List<String> needed = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.BLUETOOTH_SCAN);
            }
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.BLUETOOTH_CONNECT);
            }
        }
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.NEARBY_WIFI_DEVICES);
        }
        if (needed.isEmpty()) startScan();
        else permissionLauncher.launch(needed.toArray(new String[0]));
    }

    private void onPermissionsResult(Map<String, Boolean> result) {
        boolean location = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        boolean bluetooth = Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                || (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED);
        boolean nearbyWifi = Build.VERSION.SDK_INT < 33
                || ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED;
        if (!location && !bluetooth && !nearbyWifi) {
            Toast.makeText(requireContext(), R.string.nearby_permissions_missing, Toast.LENGTH_LONG).show();
            return;
        }
        startScan();
    }

    private void startScan() {
        if (discoveryManager == null) discoveryManager = new NearbyDiscoveryManager(requireContext());
        latest.clear();
        if (exportCsvButton != null) exportCsvButton.setEnabled(false);
        if (exportJsonButton != null) exportJsonButton.setEnabled(false);
        renderDevices();
        statusView.setText(R.string.nearby_scanning);
        scanButton.setEnabled(false);
        scanButton.setText(R.string.nearby_scanning_button);
        discoveryManager.start((devices, status, finished) -> {
            if (!isAdded() || statusView == null) return;
            latest.clear();
            latest.addAll(devices);
            if (exportCsvButton != null) exportCsvButton.setEnabled(!latest.isEmpty());
            if (exportJsonButton != null) exportJsonButton.setEnabled(!latest.isEmpty());
            statusView.setText(status);
            countView.setText(getString(R.string.nearby_count, latest.size()));
            renderDevices();
            if (finished) {
                scanButton.setEnabled(true);
                scanButton.setText(R.string.nearby_start_scan);
            }
        });
    }

    private void renderDevices() {
        if (resultsContainer == null) return;
        resultsContainer.removeAllViews();
        int count = 0;
        for (NearbyDevice device : latest) {
            if (!matchesFilter(device)) continue;
            count++;
            LinearLayout content = cardContent();
            TextView title = text(device.getName(), 16);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            content.addView(title);
            TextView source = text(device.getSource() + (device.getRssi() == null ? "" : "  •  " + device.getRssi() + " dBm"), 12);
            source.setTextColor(0xFF38BDF8);
            content.addView(source);
            StringBuilder details = new StringBuilder();
            if (device.getAddress() != null && !device.getAddress().isEmpty()) details.append("Address: ").append(device.getAddress()).append('\n');
            details.append(device.getDetails());
            details.append("\nSeen: ").append(DateFormat.getTimeInstance().format(device.getLastSeenMillis()));
            content.addView(text(details.toString(), 12));
            addCard(resultsContainer, card(), content);
        }
        if (count == 0) resultsContainer.addView(text(getString(R.string.nearby_empty), 13));
    }

    private void exportResults(boolean json) {
        if (latest.isEmpty()) return;
        List<NearbyDevice> snapshot = new ArrayList<>(latest);
        Context appContext = requireContext().getApplicationContext();
        Toast.makeText(requireContext(), R.string.nearby_export_preparing, Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            File file = null;
            String failure = null;
            try {
                file = NearbyExportManager.write(appContext, snapshot, json);
            } catch (Exception error) {
                failure = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
            }
            File completedFile = file;
            String errorMessage = failure;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!isAdded()) return;
                if (completedFile == null) {
                    Toast.makeText(requireContext(), getString(R.string.nearby_export_failed, errorMessage), Toast.LENGTH_LONG).show();
                    return;
                }
                try {
                    Uri uri = FileProvider.getUriForFile(requireContext(),
                            requireContext().getPackageName() + ".fileprovider", completedFile);
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType(json ? "application/json" : "text/csv");
                    share.putExtra(Intent.EXTRA_STREAM, uri);
                    share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(share, getString(R.string.nearby_export_share_title)));
                } catch (Exception error) {
                    Toast.makeText(requireContext(), getString(R.string.nearby_export_failed,
                            error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage()), Toast.LENGTH_LONG).show();
                }
            });
        }, "cell-radar-nearby-export").start();
    }

    private boolean matchesFilter(NearbyDevice device) {
        if ("ALL".equals(selectedFilter)) return true;
        if ("BT".equals(selectedFilter)) return device.getSource().startsWith("BT") || "BLE".equals(device.getSource());
        if ("WI-FI".equals(selectedFilter)) return "WI-FI".equals(device.getSource());
        return "LAN SERVICE".equals(device.getSource());
    }

    private String buildHardwareSummary() {
        PackageManager pm = requireContext().getPackageManager();
        return "Bluetooth LE: " + yesNo(pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE))
                + "\nWi-Fi: " + yesNo(pm.hasSystemFeature(PackageManager.FEATURE_WIFI))
                + "\nNFC: " + yesNo(pm.hasSystemFeature(PackageManager.FEATURE_NFC))
                + "\nWi-Fi RTT: " + yesNo(pm.hasSystemFeature(PackageManager.FEATURE_WIFI_RTT))
                + "\nWi-Fi Aware: " + yesNo(pm.hasSystemFeature(PackageManager.FEATURE_WIFI_AWARE))
                + "\nUWB: " + yesNo(Build.VERSION.SDK_INT >= 31 && pm.hasSystemFeature(PackageManager.FEATURE_UWB));
    }

    private String yesNo(boolean available) { return available ? getString(R.string.available) : getString(R.string.not_available); }

    private void openNfcReader() {
        if (!requireContext().getPackageManager().hasSystemFeature(PackageManager.FEATURE_NFC)) {
            Toast.makeText(requireContext(), R.string.nfc_not_supported, Toast.LENGTH_LONG).show();
            return;
        }
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new NfcReaderFragment())
                .addToBackStack("nfc-reader")
                .commit();
    }

    @Override public void onStop() {
        if (discoveryManager != null) discoveryManager.stop();
        if (scanButton != null) {
            scanButton.setEnabled(true);
            scanButton.setText(R.string.nearby_start_scan);
        }
        if (statusView != null) statusView.setText(R.string.nearby_status_stopped);
        super.onStop();
    }

    @Override public void onDestroyView() {
        resultsContainer = null;
        statusView = null;
        countView = null;
        scanButton = null;
        exportCsvButton = null;
        exportJsonButton = null;
        filter = null;
        super.onDestroyView();
    }
}
