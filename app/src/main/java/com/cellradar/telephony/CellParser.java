
package com.cellradar.telephony;

import android.telephony.*;

import com.cellradar.domain.model.CellRecord;
import com.cellradar.utils.CellValueUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Converts Android framework CellInfo objects into normalized CellRecord objects.
 * Unknown and unavailable values remain null.
 */
public final class CellParser {

    public List<CellRecord> parse(
            List<CellInfo> infos,
            Integer subscriptionId,
            Integer slotIndex
    ) {
        List<CellRecord> result = new ArrayList<>();

        if (infos == null) {
            return result;
        }

        long retrieved = System.currentTimeMillis();

        for (CellInfo info : infos) {
            if (info == null) {
                continue;
            }

            try {
                CellRecord record = parseOne(
                        info,
                        subscriptionId,
                        slotIndex,
                        retrieved
                );

                if (record != null) {
                    result.add(record);
                }

            } catch (RuntimeException ignored) {
                // Skip malformed or partially exposed OEM records.
            }
        }

        LinkedHashMap<String, CellRecord> unique = new LinkedHashMap<>();

        for (CellRecord record : result) {
            unique.put(record.stableKey(), record);
        }

        return new ArrayList<>(unique.values());
    }

    @SuppressWarnings("deprecation")
    private CellRecord parseOne(
            CellInfo info,
            Integer sub,
            Integer slot,
            long retrieved
    ) {
        long ts = info.getTimeStamp();

        // CDMA
        if (info instanceof CellInfoCdma) {
            CellInfoCdma c = (CellInfoCdma) info;

            CellIdentityCdma id = c.getCellIdentity();
            CellSignalStrengthCdma s = c.getCellSignalStrength();

            return make(
                    "CDMA",
                    null,
                    null,
                    CellValueUtils.validIntString(id.getBasestationId()),
                    CellValueUtils.validIntString(id.getNetworkId()),
                    CellValueUtils.validIntString(id.getSystemId()),
                    null,
                    s.getDbm(),
                    s.getLevel(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    sub,
                    slot,
                    info.isRegistered(),
                    ts,
                    retrieved
            );
        }

        // GSM
        if (info instanceof CellInfoGsm) {
            CellInfoGsm c = (CellInfoGsm) info;

            CellIdentityGsm id = c.getCellIdentity();
            CellSignalStrengthGsm s = c.getCellSignalStrength();

            return make(
                    "GSM",
                    id.getMccString(),
                    id.getMncString(),
                    CellValueUtils.validIntString(id.getCid()),
                    CellValueUtils.validIntString(id.getLac()),
                    CellValueUtils.validIntString(id.getBsic()),
                    CellValueUtils.validIntString(id.getArfcn()),
                    s.getDbm(),
                    s.getLevel(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    sub,
                    slot,
                    info.isRegistered(),
                    ts,
                    retrieved
            );
        }

        // WCDMA
        if (info instanceof CellInfoWcdma) {
            CellInfoWcdma c = (CellInfoWcdma) info;

            CellIdentityWcdma id = c.getCellIdentity();
            CellSignalStrengthWcdma s = c.getCellSignalStrength();

            return make(
                    "WCDMA",
                    id.getMccString(),
                    id.getMncString(),
                    CellValueUtils.validIntString(id.getCid()),
                    CellValueUtils.validIntString(id.getLac()),
                    CellValueUtils.validIntString(id.getPsc()),
                    CellValueUtils.validIntString(id.getUarfcn()),
                    s.getDbm(),
                    s.getLevel(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    sub,
                    slot,
                    info.isRegistered(),
                    ts,
                    retrieved
            );
        }

        // LTE
        if (info instanceof CellInfoLte) {
            CellInfoLte c = (CellInfoLte) info;

            CellIdentityLte id = c.getCellIdentity();
            CellSignalStrengthLte s = c.getCellSignalStrength();

            return make(
                    "LTE",
                    id.getMccString(),
                    id.getMncString(),
                    CellValueUtils.validIntString(id.getCi()),
                    CellValueUtils.validIntString(id.getTac()),
                    CellValueUtils.validIntString(id.getPci()),
                    CellValueUtils.validIntString(id.getEarfcn()),
                    s.getDbm(),
                    s.getLevel(),
                    s.getRsrp(),
                    s.getRsrq(),
                    s.getRssi(),
                    s.getRssnr(),
                    s.getTimingAdvance(),
                    sub,
                    slot,
                    info.isRegistered(),
                    ts,
                    retrieved
            );
        }

        // 5G NR
        if (android.os.Build.VERSION.SDK_INT >= 29
                && info instanceof CellInfoNr) {

            CellInfoNr c = (CellInfoNr) info;

            CellIdentityNr id = (CellIdentityNr) c.getCellIdentity();
            CellSignalStrengthNr s =
                    (CellSignalStrengthNr) c.getCellSignalStrength();

            Integer dbm = CellValueUtils.validInt(s.getDbm());

            return make(
                    "NR",
                    id.getMccString(),
                    id.getMncString(),
                    CellValueUtils.validLong(id.getNci()),
                    CellValueUtils.validIntString(id.getTac()),
                    CellValueUtils.validIntString(id.getPci()),
                    CellValueUtils.validIntString(id.getNrarfcn()),
                    dbm,
                    s.getLevel(),
                    s.getSsRsrp(),
                    s.getSsRsrq(),
                    null,
                    s.getSsSinr(),
                    null,
                    sub,
                    slot,
                    info.isRegistered(),
                    ts,
                    retrieved
            );
        }

        // TD-SCDMA
        if (android.os.Build.VERSION.SDK_INT >= 29
                && info instanceof CellInfoTdscdma) {

            CellInfoTdscdma c = (CellInfoTdscdma) info;

            CellIdentityTdscdma id = c.getCellIdentity();
            CellSignalStrengthTdscdma s = c.getCellSignalStrength();

            return make(
                    "TDSCDMA",
                    id.getMccString(),
                    id.getMncString(),
                    CellValueUtils.validIntString(id.getCid()),
                    CellValueUtils.validIntString(id.getLac()),
                    CellValueUtils.validIntString(id.getCpid()),
                    CellValueUtils.validIntString(id.getUarfcn()),
                    s.getDbm(),
                    s.getLevel(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    sub,
                    slot,
                    info.isRegistered(),
                    ts,
                    retrieved
            );
        }

        return null;
    }

    private CellRecord make(
            String tech,
            String mcc,
            String mnc,
            String cid,
            String area,
            String pci,
            String channel,
            Integer dbm,
            Integer level,
            Integer rsrp,
            Integer rsrq,
            Integer rssi,
            Integer sinr,
            Integer ta,
            Integer sub,
            Integer slot,
            boolean registered,
            long ts,
            long retrieved
    ) {
        return new CellRecord(
                tech,
                CellValueUtils.validString(mcc),
                CellValueUtils.validString(mnc),
                cid,
                area,
                pci,
                channel,
                clean(dbm),
                clean(level),
                clean(rsrp),
                clean(rsrq),
                clean(rssi),
                clean(sinr),
                clean(ta),
                sub,
                slot,
                registered,
                ts,
                retrieved
        );
    }

    private static Integer clean(Integer value) {
        return value == null
                ? null
                : CellValueUtils.validInt(value);
    }
}
