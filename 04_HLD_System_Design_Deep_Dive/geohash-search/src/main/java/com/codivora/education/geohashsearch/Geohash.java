package com.codivora.education.geohashsearch;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class Geohash {

  private static final String BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz";

  private Geohash() {}

  public static String encode(double latitude, double longitude, int precision) {
    double[] latRange = {-90.0, 90.0};
    double[] lonRange = {-180.0, 180.0};
    StringBuilder hash = new StringBuilder();
    boolean useLongitude = true;
    int bit = 0;
    int charIndex = 0;
    while (hash.length() < precision) {
      double[] range = useLongitude ? lonRange : latRange;
      double value = useLongitude ? longitude : latitude;
      double middle = (range[0] + range[1]) / 2;
      if (value > middle) {
        charIndex = (charIndex << 1) | 1;
        range[0] = middle;
      } else {
        charIndex = charIndex << 1;
        range[1] = middle;
      }
      useLongitude = !useLongitude;
      if (++bit == 5) {
        hash.append(BASE32.charAt(charIndex));
        bit = 0;
        charIndex = 0;
      }
    }
    return hash.toString();
  }

  public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
    double earthRadiusKm = 6371.0;
    double dLat = Math.toRadians(lat2 - lat1);
    double dLon = Math.toRadians(lon2 - lon1);
    double a =
        Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);
    return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  }

  public static CellBounds decode(String hash) {
    double[] latRange = {-90.0, 90.0};
    double[] lonRange = {-180.0, 180.0};
    boolean useLongitude = true;
    for (int i = 0; i < hash.length(); i++) {
      int charIndex = BASE32.indexOf(hash.charAt(i));
      if (charIndex < 0) {
        throw new IllegalArgumentException("not a geohash character: " + hash.charAt(i));
      }
      for (int shift = 4; shift >= 0; shift--) {
        double[] range = useLongitude ? lonRange : latRange;
        double middle = (range[0] + range[1]) / 2;
        if (((charIndex >> shift) & 1) == 1) {
          range[0] = middle;
        } else {
          range[1] = middle;
        }
        useLongitude = !useLongitude;
      }
    }
    return new CellBounds(latRange[0], latRange[1], lonRange[0], lonRange[1]);
  }

  public static List<String> neighbours(String hash) {
    CellBounds cell = decode(hash);
    Set<String> around = new LinkedHashSet<>();
    int[] steps = {-1, 0, 1};
    for (int latStep : steps) {
      for (int lonStep : steps) {
        double latitude = clampLatitude(cell.centreLatitude() + latStep * cell.height());
        double longitude = wrapLongitude(cell.centreLongitude() + lonStep * cell.width());
        around.add(encode(latitude, longitude, hash.length()));
      }
    }
    around.remove(hash);
    return List.copyOf(around);
  }

  public static List<String> cellAndNeighbours(String hash) {
    return Stream.concat(Stream.of(hash), neighbours(hash).stream()).toList();
  }

  private static double clampLatitude(double latitude) {
    return Math.max(-90.0, Math.min(90.0, latitude));
  }

  private static double wrapLongitude(double longitude) {
    double wrapped = (longitude + 180.0) % 360.0;
    return (wrapped < 0 ? wrapped + 360.0 : wrapped) - 180.0;
  }
}
