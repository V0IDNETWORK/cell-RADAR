package com.cellradar.utils;

public final class DistanceCalculator {
    private static final double EARTH_RADIUS_METERS = 6_371_000.0;
    private DistanceCalculator() {}
    public static double haversineMeters(double lat1, double lon1, double lat2, double lon2){
        checkCoordinate(lat1, lon1); checkCoordinate(lat2, lon2);
        double p1=Math.toRadians(lat1), p2=Math.toRadians(lat2);
        double dp=Math.toRadians(lat2-lat1), dl=Math.toRadians(lon2-lon1);
        double a=Math.sin(dp/2)*Math.sin(dp/2)+Math.cos(p1)*Math.cos(p2)*Math.sin(dl/2)*Math.sin(dl/2);
        // Floating-point rounding can move antipodal values marginally outside [0, 1].
        a=Math.max(0.0,Math.min(1.0,a));
        return 2*EARTH_RADIUS_METERS*Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }
    private static void checkCoordinate(double lat,double lon){
        if(!Double.isFinite(lat)||!Double.isFinite(lon)||lat < -90||lat>90||lon < -180||lon>180) throw new IllegalArgumentException("Invalid geographic coordinate");
    }
}
