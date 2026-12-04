package com.cellradar.utils;
import org.junit.Test;import static org.junit.Assert.*;
public class DistanceCalculatorTest {
 @Test public void samePointIsZero(){assertEquals(0,DistanceCalculator.haversineMeters(48.8566,2.3522,48.8566,2.3522),0.01);}
 @Test public void parisToLondonIsApproximatelyThreeHundredKilometers(){double d=DistanceCalculator.haversineMeters(48.8566,2.3522,51.5072,-0.1276);assertTrue(d>340000&&d<350000);}
 @Test public void antipodalPointsRemainFinite(){double d=DistanceCalculator.haversineMeters(0,0,0,180);assertTrue(Double.isFinite(d));assertTrue(d>20_000_000&&d<20_100_000);}
 @Test(expected=IllegalArgumentException.class) public void rejectsInvalidLatitude(){DistanceCalculator.haversineMeters(91,0,0,0);}
}
