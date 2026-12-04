package com.cellradar.wireless;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.wifi.WifiManager;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.core.content.ContextCompat;

import com.cellradar.domain.model.NearbyDevice;
import com.cellradar.R;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Foreground, time-bounded discovery using public Android APIs only.
 * It does not attempt monitor mode, packet injection, deauthentication or stealth tracking.
 */
public final class NearbyDiscoveryManager {
    public interface Listener {
        void onUpdate(List<NearbyDevice> devices, String status, boolean finished);
    }

    private static final long SCAN_WINDOW_MS = 14_000L;
    private static final String[] LAN_SERVICE_TYPES = {
            "_http._tcp.", "_https._tcp.", "_ipp._tcp.", "_googlecast._tcp.",
            "_airplay._tcp.", "_smb._tcp.", "_ssh._tcp."
    };

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Map<String, NearbyDevice> devices = new LinkedHashMap<>();
    private final List<NsdManager.DiscoveryListener> nsdListeners = new ArrayList<>();
    private final ArrayDeque<NsdServiceInfo> pendingResolutions = new ArrayDeque<>();
    private Listener listener;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothLeScanner bleScanner;
    private ScanCallback bleCallback;
    private BroadcastReceiver classicReceiver;
    private BroadcastReceiver wifiReceiver;
    private boolean classicReceiverRegistered;
    private boolean wifiReceiverRegistered;
    private boolean running;
    private boolean finished;
    private boolean resolvingService;
    private WifiManager.MulticastLock multicastLock;
    private WifiManager wifiManager;
    private NsdManager nsdManager;

    public NearbyDiscoveryManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public void start(Listener callback) {
        stop();
        devices.clear();
        listener = callback;
        running = true;
        finished = false;
        publish(R.string.nearby_status_preparing);
        startBluetooth();
        startWifi();
        startLocalServices();
        main.postDelayed(() -> finishScan(), SCAN_WINDOW_MS);
    }

    public void stop() {
        running = false;
        main.removeCallbacksAndMessages(null);
        stopBluetooth();
        stopWifiReceiver();
        stopLocalServices();
        listener = null;
    }

    private boolean granted(String permission) {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean bluetoothPermissionsGranted() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return granted(Manifest.permission.BLUETOOTH_SCAN)
                    && granted(Manifest.permission.BLUETOOTH_CONNECT);
        }
        return granted(Manifest.permission.ACCESS_FINE_LOCATION);
    }

    private void startBluetooth() {
        if (!bluetoothPermissionsGranted()) {
            publish(R.string.nearby_status_bluetooth_permission_missing);
            return;
        }
        try {
            BluetoothManager manager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
            bluetoothAdapter = manager == null ? null : manager.getAdapter();
            if (bluetoothAdapter == null) {
                publish(R.string.nearby_status_bt_no_adapter);
                return;
            }
            if (!bluetoothAdapter.isEnabled()) {
                publish(R.string.nearby_status_bt_off);
                return;
            }

            // Show already-paired classic devices as known endpoints, not as newly discovered nearby devices.
            for (BluetoothDevice bonded : bluetoothAdapter.getBondedDevices()) {
                String address = safeAddress(bonded);
                String name = safeName(bonded);
                if (address != null) add(new NearbyDevice("BT PAIRED", "bt-paired:" + address,
                        name, address, null, "Previously paired device; current proximity is not confirmed", System.currentTimeMillis()));
            }

            startClassicDiscovery();
            bleScanner = bluetoothAdapter.getBluetoothLeScanner();
            if (bleScanner == null) {
                publish(R.string.nearby_status_ble_unavailable);
                return;
            }
            bleCallback = new ScanCallback() {
                @Override public void onScanResult(int callbackType, ScanResult result) {
                    if (!running || result == null || result.getDevice() == null) return;
                    BluetoothDevice device = result.getDevice();
                    String address = safeAddress(device);
                    String name = result.getScanRecord() != null ? result.getScanRecord().getDeviceName() : null;
                    if (name == null || name.trim().isEmpty()) name = safeName(device);
                    String services = "";
                    if (result.getScanRecord() != null && result.getScanRecord().getServiceUuids() != null
                            && !result.getScanRecord().getServiceUuids().isEmpty()) {
                        services = "Services: " + result.getScanRecord().getServiceUuids();
                    }
                    Integer txPower = null;
                    if (result.getScanRecord() != null) {
                        int reportedTxPower = result.getScanRecord().getTxPowerLevel();
                        if (reportedTxPower >= -127 && reportedTxPower <= 20) txPower = reportedTxPower;
                    }
                    String detail = "Bluetooth Low Energy advertisement"
                            + (services.isEmpty() ? "" : "\n" + services)
                            + (txPower == null ? "" : "\nAdvertised TX power: " + txPower + " dBm");
                    add(new NearbyDevice("BLE", "ble:" + safeKey(address, name), name, address,
                            result.getRssi(), detail, System.currentTimeMillis()));
                }

                @Override public void onScanFailed(int errorCode) {
                    publishFormatted(R.string.nearby_status_ble_error, errorCode);
                }
            };
            ScanSettings settings = new ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .setReportDelay(0)
                    .build();
            bleScanner.startScan(null, settings, bleCallback);
        } catch (SecurityException e) {
            publish(R.string.nearby_status_bt_permission_denied);
        } catch (RuntimeException e) {
            publishFormatted(R.string.nearby_status_bt_error, safeMessage(e));
        }
    }

    private void startClassicDiscovery() {
        try {
            classicReceiver = new BroadcastReceiver() {
                @Override public void onReceive(Context ignored, Intent intent) {
                    if (!BluetoothDevice.ACTION_FOUND.equals(intent.getAction())) return;
                    BluetoothDevice device;
                    if (Build.VERSION.SDK_INT >= 33) {
                        device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
                    } else {
                        //noinspection deprecation
                        device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    }
                    if (device == null) return;
                    String address = safeAddress(device);
                    add(new NearbyDevice("BT CLASSIC", "bt-classic:" + safeKey(address, safeName(device)),
                            safeName(device), address, null, "Classic Bluetooth discovery result", System.currentTimeMillis()));
                }
            };
            IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
            if (Build.VERSION.SDK_INT >= 33) {
                // Bluetooth discovery broadcasts originate from a privileged Bluetooth system app.
                context.registerReceiver(classicReceiver, filter, Manifest.permission.BLUETOOTH_SCAN,
                        null, Context.RECEIVER_EXPORTED);
            } else {
                context.registerReceiver(classicReceiver, filter);
            }
            classicReceiverRegistered = true;
            bluetoothAdapter.startDiscovery();
        } catch (RuntimeException e) {
            publishFormatted(R.string.nearby_status_classic_error, safeMessage(e));
        }
    }

    private String safeName(BluetoothDevice device) {
        try { return device.getName(); } catch (RuntimeException ignored) { return null; }
    }

    private String safeAddress(BluetoothDevice device) {
        try { return device.getAddress(); } catch (RuntimeException ignored) { return null; }
    }

    private String safeKey(String address, String name) {
        if (address != null && !address.isEmpty()) return address;
        if (name != null && !name.isEmpty()) return name;
        return "anonymous-" + System.nanoTime();
    }

    private void stopBluetooth() {
        try { if (bleScanner != null && bleCallback != null) bleScanner.stopScan(bleCallback); }
        catch (RuntimeException ignored) { }
        try { if (bluetoothAdapter != null && bluetoothAdapter.isDiscovering()) bluetoothAdapter.cancelDiscovery(); }
        catch (RuntimeException ignored) { }
        if (classicReceiverRegistered && classicReceiver != null) {
            try { context.unregisterReceiver(classicReceiver); } catch (IllegalArgumentException ignored) { }
        }
        classicReceiverRegistered = false;
        classicReceiver = null;
        bleCallback = null;
        bleScanner = null;
        bluetoothAdapter = null;
    }

    private void startWifi() {
        if (!granted(Manifest.permission.ACCESS_FINE_LOCATION)) {
            publish(R.string.nearby_status_wifi_location);
            return;
        }
        try {
            wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifiManager == null || !wifiManager.isWifiEnabled()) {
                publish(R.string.nearby_status_wifi_off);
                return;
            }
            wifiReceiver = new BroadcastReceiver() {
                @Override public void onReceive(Context ignored, Intent intent) {
                    if (WifiManager.SCAN_RESULTS_AVAILABLE_ACTION.equals(intent.getAction())) {
                        readWifiResults(intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false));
                    }
                }
            };
            IntentFilter filter = new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION);
            if (Build.VERSION.SDK_INT >= 33) {
                // Wi-Fi scan results are broadcast by the platform Wi-Fi service.
                context.registerReceiver(wifiReceiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                context.registerReceiver(wifiReceiver, filter);
            }
            wifiReceiverRegistered = true;
            boolean requested = wifiManager.startScan();
            readWifiResults(false); // Cached results are useful even when Android throttles a fresh scan.
            publishOnMain(context.getString(requested ? R.string.nearby_status_wifi_requested :
                    R.string.nearby_status_wifi_cached));
        } catch (SecurityException e) {
            publish(R.string.nearby_status_wifi_permission_denied);
        } catch (RuntimeException e) {
            publishFormatted(R.string.nearby_status_wifi_error, safeMessage(e));
        }
    }

    private void readWifiResults(boolean updated) {
        if (wifiManager == null || !running) return;
        try {
            List<android.net.wifi.ScanResult> results = wifiManager.getScanResults();
            if (results == null) return;
            long nowElapsedMicros = SystemClock.elapsedRealtimeNanos() / 1000L;
            for (android.net.wifi.ScanResult result : results) {
                if (result == null) continue;
                String ssid = result.SSID == null || result.SSID.trim().isEmpty() || "<unknown ssid>".equals(result.SSID)
                        ? "Hidden / redacted network" : result.SSID;
                String bssid = result.BSSID;
                String band = result.frequency < 3000 ? "2.4 GHz"
                        : (result.frequency < 5925 ? "5 GHz"
                        : (result.frequency <= 7125 ? "6 GHz" : "60 GHz / other"));
                String capabilities = result.capabilities == null ? "Security unavailable" : securityLabel(result.capabilities);
                String detail = band + " • channel " + frequencyToChannel(result.frequency)
                        + " • " + result.frequency + " MHz\n" + capabilities
                        + (updated ? "\nFresh scan broadcast" : "\nCached platform result");
                if (result.timestamp > 0) {
                    long ageMs = Math.max(0L, (nowElapsedMicros - result.timestamp) / 1000L);
                    detail += "\nObservation age: " + (ageMs / 1000L) + " sec";
                }
                String key = bssid == null ? "ssid:" + ssid + ":" + result.frequency : "bssid:" + bssid;
                add(new NearbyDevice("WI-FI", key, ssid, bssid, result.level, detail, System.currentTimeMillis()));
            }
            publishOnMain(context.getString(updated ? R.string.nearby_status_wifi_updated :
                    R.string.nearby_status_wifi_loaded));
        } catch (SecurityException e) {
            publish(R.string.nearby_status_wifi_blocked);
        } catch (RuntimeException e) {
            publishFormatted(R.string.nearby_status_wifi_read_error, safeMessage(e));
        }
    }

    private String securityLabel(String capabilities) {
        String upper = capabilities.toUpperCase(Locale.ROOT);
        if (upper.contains("SAE") || upper.contains("WPA3")) return "WPA3 / SAE (reported)";
        if (upper.contains("OWE")) return "Enhanced Open (OWE)";
        if (upper.contains("WPA2") || upper.contains("RSN")) return "WPA2 / RSN (reported)";
        if (upper.contains("WPA")) return "WPA (reported)";
        if (upper.contains("WEP")) return "WEP (legacy; insecure)";
        return "Open / security not identified";
    }

    private int frequencyToChannel(int frequency) {
        if (frequency == 2484) return 14;
        if (frequency >= 2412 && frequency <= 2472) return (frequency - 2407) / 5;
        if (frequency >= 5000 && frequency < 5925) return (frequency - 5000) / 5;
        if (frequency == 5935) return 2;
        if (frequency >= 5955 && frequency <= 7115) return (frequency - 5950) / 5;
        return -1;
    }

    private void stopWifiReceiver() {
        if (wifiReceiverRegistered && wifiReceiver != null) {
            try { context.unregisterReceiver(wifiReceiver); } catch (IllegalArgumentException ignored) { }
        }
        wifiReceiverRegistered = false;
        wifiReceiver = null;
        wifiManager = null;
    }

    private void startLocalServices() {
        try {
            nsdManager = (NsdManager) context.getSystemService(Context.NSD_SERVICE);
            if (nsdManager == null) {
                publish(R.string.nearby_status_lan_unavailable);
                return;
            }
            WifiManager wm = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null) {
                multicastLock = wm.createMulticastLock("CELL_RADAR_MDNS");
                multicastLock.setReferenceCounted(false);
                multicastLock.acquire();
            }
            for (String serviceType : LAN_SERVICE_TYPES) startServiceType(serviceType);
        } catch (RuntimeException e) {
            publishFormatted(R.string.nearby_status_lan_error, safeMessage(e));
        }
    }

    private void startServiceType(String serviceType) {
        if (!running || nsdManager == null) return;
        NsdManager.DiscoveryListener discoveryListener = new NsdManager.DiscoveryListener() {
            @Override public void onDiscoveryStarted(String type) { }
            @Override public void onServiceFound(NsdServiceInfo service) {
                if (service == null || !running) return;
                String name = service.getServiceName();
                String type = service.getServiceType();
                String id = "mdns:" + type + ":" + name;
                add(new NearbyDevice("LAN SERVICE", id, name, null, null,
                        "Advertised local service: " + type + "\nResolving local endpoint…",
                        System.currentTimeMillis()));
                synchronized (pendingResolutions) {
                    pendingResolutions.addLast(service);
                }
                resolveNextService();
            }
            @Override public void onServiceLost(NsdServiceInfo service) {
                if (service == null) return;
                remove("mdns:" + service.getServiceType() + ":" + service.getServiceName());
            }
            @Override public void onDiscoveryStopped(String type) { }
            @Override public void onStartDiscoveryFailed(String type, int errorCode) {
                try { nsdManager.stopServiceDiscovery(this); } catch (RuntimeException ignored) { }
            }
            @Override public void onStopDiscoveryFailed(String type, int errorCode) {
                try { nsdManager.stopServiceDiscovery(this); } catch (RuntimeException ignored) { }
            }
        };
        nsdListeners.add(discoveryListener);
        try { nsdManager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, discoveryListener); }
        catch (RuntimeException ignored) { nsdListeners.remove(discoveryListener); }
    }

    /** NsdManager supports only one legacy resolveService() request at a time on many releases. */
    private void resolveNextService() {
        if (!running || nsdManager == null || resolvingService) return;
        final NsdServiceInfo next;
        synchronized (pendingResolutions) {
            next = pendingResolutions.pollFirst();
        }
        if (next == null) return;
        resolvingService = true;
        try {
            nsdManager.resolveService(next, new NsdManager.ResolveListener() {
                @Override public void onResolveFailed(NsdServiceInfo failed, int errorCode) {
                    resolvingService = false;
                    resolveNextService();
                }
                @Override public void onServiceResolved(NsdServiceInfo resolved) {
                    if (running && resolved != null) {
                        String name = resolved.getServiceName();
                        String type = resolved.getServiceType();
                        String id = "mdns:" + type + ":" + name;
                        String address = resolved.getHost() == null ? null : resolved.getHost().getHostAddress();
                        String detail = "Advertised local service: " + type
                                + "\nPort: " + resolved.getPort()
                                + "\nService endpoint resolved; identity is not independently verified";
                        add(new NearbyDevice("LAN SERVICE", id, name, address,
                                null, detail, System.currentTimeMillis()));
                    }
                    resolvingService = false;
                    resolveNextService();
                }
            });
        } catch (RuntimeException ignored) {
            resolvingService = false;
            resolveNextService();
        }
    }

    private void stopLocalServices() {
        if (nsdManager != null) {
            for (NsdManager.DiscoveryListener discoveryListener : new ArrayList<>(nsdListeners)) {
                try { nsdManager.stopServiceDiscovery(discoveryListener); } catch (RuntimeException ignored) { }
            }
        }
        nsdListeners.clear();
        synchronized (pendingResolutions) { pendingResolutions.clear(); }
        resolvingService = false;
        nsdManager = null;
        if (multicastLock != null) {
            try { if (multicastLock.isHeld()) multicastLock.release(); } catch (RuntimeException ignored) { }
        }
        multicastLock = null;
    }

    private void add(NearbyDevice device) {
        if (!running || device == null) return;
        main.post(() -> {
            if (!running) return;
            devices.put(device.getKey(), device);
            publishOnMain(context.getString(R.string.nearby_status_found, devices.size()));
        });
    }

    private void remove(String key) {
        main.post(() -> {
            devices.remove(key);
            publishOnMain(context.getString(R.string.nearby_status_service_lost));
        });
    }

    private void publish(int stringId) {
        publish(context.getString(stringId));
    }

    private void publishFormatted(int stringId, Object... args) {
        publish(context.getString(stringId, args));
    }

    private void publish(String status) {
        main.post(() -> publishOnMain(status));
    }

    private void publishOnMain(String status) {
        if (listener == null) return;
        List<NearbyDevice> snapshot = new ArrayList<>(devices.values());
        Collections.sort(snapshot, new Comparator<NearbyDevice>() {
            @Override public int compare(NearbyDevice a, NearbyDevice b) {
                Integer ar = a.getRssi(), br = b.getRssi();
                if (ar == null && br == null) return a.getName().compareToIgnoreCase(b.getName());
                if (ar == null) return 1;
                if (br == null) return -1;
                return Integer.compare(br, ar);
            }
        });
        listener.onUpdate(Collections.unmodifiableList(snapshot), status, finished);
    }

    private void finishScan() {
        if (!running || finished) return;
        finished = true;
        stopBluetooth();
        stopWifiReceiver();
        stopLocalServices();
        publishOnMain(context.getString(R.string.nearby_status_finished, devices.size()));
        running = false;
    }

    private String safeMessage(Throwable error) {
        return error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
    }
}
