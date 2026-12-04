package com.cellradar.ui.nfc;

import android.nfc.tech.Ndef;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.FormatException;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cellradar.ui.BaseRadarFragment;

import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;
import java.io.IOException;
import java.util.Locale;

/** Reads a tag only while this screen is visible and the user deliberately holds it near the phone. */
public class NfcReaderFragment extends BaseRadarFragment implements NfcAdapter.ReaderCallback {
    private NfcAdapter adapter;
    private TextView status;

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle state) {
        LinearLayout root = column();
        root.addView(title("NFC TAG READER"));
        root.addView(text("NFC is a tap-range technology. Hold a compatible tag or card close to the back of the phone. This screen does not read tags in the background.", 13));
        status = text("Waiting for a tag…", 14);
        root.addView(status);
        adapter = NfcAdapter.getDefaultAdapter(requireContext());
        if (adapter == null) status.setText("No NFC adapter is available on this device.");
        else if (!adapter.isEnabled()) status.setText("NFC is supported but disabled. Enable it in Android Settings, then return here.");
        return scroll(root);
    }

    @Override public void onResume() {
        super.onResume();
        if (adapter == null || !adapter.isEnabled()) return;
        try {
            adapter.enableReaderMode(requireActivity(), this,
                    NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_NFC_B
                            | NfcAdapter.FLAG_READER_NFC_F | NfcAdapter.FLAG_READER_NFC_V
                            | NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
                    null);
            if (status != null) status.setText("NFC reader active. Hold one tag close to the phone.");
        } catch (SecurityException | IllegalStateException error) {
            if (status != null) status.setText("NFC reader could not start: " + error.getMessage());
        }
    }

    @Override public void onPause() {
        if (adapter != null) {
            try { adapter.disableReaderMode(requireActivity()); } catch (RuntimeException ignored) { }
        }
        super.onPause();
    }

    @Override public void onTagDiscovered(Tag tag) {
        if (tag == null || !isAdded()) return;
        StringBuilder report = new StringBuilder("Tag detected\nID: ").append(toHex(tag.getId()))
                .append("\nTechnologies: ");
        String[] technologies = tag.getTechList();
        if (technologies != null) {
            for (int i = 0; i < technologies.length; i++) {
                if (i > 0) report.append(", ");
                String[] parts = technologies[i].split("\\.");
                report.append(parts[parts.length - 1]);
            }
        }
        Ndef ndef = null;
        try {
            ndef = Ndef.get(tag);
            if (ndef != null) {
                ndef.connect();
                NdefMessage message = ndef.getNdefMessage();
                if (message != null) {
                    report.append("\nNDEF records: ").append(message.getRecords().length)
                            .append("\nNDEF type: ").append(ndef.getType())
                            .append("\nWritable: ").append(ndef.isWritable());
                    for (NdefRecord record : message.getRecords()) {
                        report.append("\nRecord type: ").append(toHex(record.getType()));
                        if (record.getTnf() == NdefRecord.TNF_WELL_KNOWN
                                && java.util.Arrays.equals(record.getType(), NdefRecord.RTD_TEXT)) {
                            byte[] payload = record.getPayload();
                            if (payload.length > 1) {
                                int statusByte = payload[0] & 0xFF;
                                int languageLength = statusByte & 0x3F;
                                Charset charset = (statusByte & 0x80) == 0
                                        ? StandardCharsets.UTF_8 : StandardCharsets.UTF_16;
                                if (payload.length > languageLength + 1) {
                                    report.append("\nText: ").append(new String(payload, languageLength + 1,
                                            payload.length - languageLength - 1, charset));
                                }
                            }
                        } else if (record.toUri() != null) {
                            report.append("\nURI: ").append(record.toUri());
                        }
                    }
                } else report.append("\nNo NDEF message is stored on this tag.");
            } else report.append("\nThis tag does not expose NDEF data.");
        } catch (IOException | FormatException | RuntimeException error) {
            report.append("\nNDEF read unavailable: ").append(error.getClass().getSimpleName());
        } finally {
            if (ndef != null) {
                try { ndef.close(); } catch (IOException ignored) { }
            }
        }
        TextView target = status;
        if (target != null) target.post(() -> target.setText(report.toString()));
    }

    @Override public void onDestroyView() {
        status = null;
        super.onDestroyView();
    }

    private String toHex(byte[] bytes) {
        if (bytes == null || bytes.length == 0) return "not exposed";
        StringBuilder value = new StringBuilder();
        for (byte b : bytes) value.append(String.format(Locale.US, "%02X", b));
        return value.toString();
    }
}
