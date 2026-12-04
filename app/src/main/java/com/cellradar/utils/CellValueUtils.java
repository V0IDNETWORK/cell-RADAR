package com.cellradar.utils;

import android.telephony.CellInfo;

public final class CellValueUtils {
    private CellValueUtils() {}
    public static Integer validInt(int value){ return value == CellInfo.UNAVAILABLE ? null : value; }
    public static String validLong(long value){ return value < 0 || value == CellInfo.UNAVAILABLE_LONG ? null : Long.toString(value); }
    public static String validString(String value){ return value == null || value.trim().isEmpty() ? null : value.trim(); }
    public static String validIntString(int value){ return value == CellInfo.UNAVAILABLE || value < 0 ? null : Integer.toString(value); }
}
