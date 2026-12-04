package com.cellradar.ui.about;

import android.os.Bundle;
import android.text.util.Linkify;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cellradar.BuildConfig;
import com.cellradar.ui.BaseRadarFragment;

public class AboutFragment extends BaseRadarFragment {
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle state) {
        LinearLayout root = column();
        root.addView(title("ABOUT CELL RADAR"));
        root.addView(text("CELL RADAR is a local-first Android radio diagnostics and wireless discovery toolkit. It uses public Android APIs and shows only information exposed by the phone, its modem and nearby devices.", 14));

        root.addView(text("CREATOR & MAINTAINER", 12));
        TextView creator = text("Iliya Yousfvand (@ilianothing)\nGitHub: https://github.com/v0idnetwork\nEmail: ilianothingg@gmail.com\nVersion: " + BuildConfig.VERSION_NAME, 14);
        Linkify.addLinks(creator, Linkify.WEB_URLS | Linkify.EMAIL_ADDRESSES);
        creator.setMovementMethod(LinkMovementMethod.getInstance());
        root.addView(creator);

        root.addView(text("DISCOVERY METHODS", 12));
        root.addView(text("• Bluetooth LE advertisements and Classic Bluetooth discovery\n• Wi-Fi access-point scan results and signal/channel details\n• DNS-SD / mDNS advertised services on the connected local network\n• Cellular serving and modem-reported neighboring cells\n• NFC tag reading while the NFC reader screen is active\n• Hardware capability checks for UWB, Wi-Fi RTT and Wi-Fi Aware", 14));

        String privacy = "PRIVACY\n" +
                "Wireless discovery results are held in memory while the screen is active. Cellular observations and scan history are stored locally in the Room database. No nearby-device inventory is uploaded.\n\n" +
                "EXTERNAL LOOKUP\n" +
                "When you explicitly enable external cell lookup and request a lookup for a specific cell, the cell identifiers needed by the configured provider are sent to OpenCellID. Device coordinates are not sent as part of this lookup.\n\n" +
                "LIMITATIONS\n" +
                "Android may redact identifiers, cache results or throttle scans. A BLE address may be randomized. A paired Bluetooth device is not proof that it is currently nearby. Wi-Fi scans need location permission and enabled Location Services. mDNS finds only services that advertise themselves on your current LAN. A neighboring cell is not necessarily a separate physical tower. Cell database coordinates are estimates.\n\n" +
                "NFC / UWB\n" +
                "NFC works at tap range. UWB ranging requires compatible hardware on both ends and a session established with an out-of-band exchange; this app does not claim to discover arbitrary UWB devices.\n\n" +
                "ATTRIBUTION\n" +
                "OpenCellID data is licensed under CC BY-SA 4.0: https://opencellid.org/";
        root.addView(text(privacy, 13));
        return scroll(root);
    }
}
