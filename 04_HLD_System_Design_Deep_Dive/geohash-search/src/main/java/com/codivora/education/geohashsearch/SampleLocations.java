package com.codivora.education.geohashsearch;

import java.util.List;

public final class SampleLocations {

  private static final List<GeoPoint> DRIVERS =
      List.of(
          new GeoPoint("HYD-01", "HITEC City", 17.4435, 78.3772),
          new GeoPoint("HYD-02", "Madhapur", 17.4483, 78.3915),
          new GeoPoint("HYD-03", "Raidurg Metro", 17.4300, 78.3800),
          new GeoPoint("HYD-04", "Gachibowli", 17.4401, 78.3489),
          new GeoPoint("HYD-05", "Kondapur", 17.4615, 78.3639),
          new GeoPoint("HYD-06", "Kothaguda", 17.4620, 78.3800),
          new GeoPoint("HYD-07", "Nanakramguda", 17.4200, 78.3400),
          new GeoPoint("HYD-08", "Jubilee Hills", 17.4326, 78.4071),
          new GeoPoint("HYD-09", "Banjara Hills", 17.4126, 78.4482),
          new GeoPoint("HYD-10", "Ameerpet", 17.4374, 78.4487),
          new GeoPoint("HYD-11", "Begumpet", 17.4435, 78.4645),
          new GeoPoint("HYD-12", "Hussain Sagar", 17.4239, 78.4738),
          new GeoPoint("HYD-13", "Secunderabad", 17.4399, 78.4983),
          new GeoPoint("HYD-14", "Kukatpally", 17.4849, 78.4138),
          new GeoPoint("HYD-15", "Miyapur", 17.4967, 78.3578),
          new GeoPoint("HYD-16", "Golconda Fort", 17.3833, 78.4011),
          new GeoPoint("HYD-17", "Charminar", 17.3616, 78.4747),
          new GeoPoint("HYD-18", "LB Nagar", 17.3457, 78.5522),
          new GeoPoint("HYD-19", "Uppal", 17.3980, 78.5590),
          new GeoPoint("HYD-20", "Shamshabad Airport", 17.2403, 78.4294),
          new GeoPoint("BLR-01", "MG Road", 12.9756, 77.6068),
          new GeoPoint("BLR-02", "Indiranagar", 12.9784, 77.6408),
          new GeoPoint("BLR-03", "Koramangala", 12.9352, 77.6245),
          new GeoPoint("BLR-04", "HSR Layout", 12.9121, 77.6446),
          new GeoPoint("BLR-05", "Marathahalli", 12.9591, 77.6974),
          new GeoPoint("BLR-06", "Whitefield", 12.9698, 77.7500),
          new GeoPoint("BLR-07", "Electronic City", 12.8452, 77.6602));

  private SampleLocations() {}

  public static List<GeoPoint> drivers() {
    return DRIVERS;
  }

  public static GeoPoint byName(String name) {
    return DRIVERS.stream()
        .filter(point -> point.name().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("no sample location named " + name));
  }
}
