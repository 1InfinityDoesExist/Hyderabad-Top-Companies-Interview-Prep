package com.codivora.education.geohashsearch;

public record CellBounds(
    double minLatitude, double maxLatitude, double minLongitude, double maxLongitude) {

  public double height() {
    return maxLatitude - minLatitude;
  }

  public double width() {
    return maxLongitude - minLongitude;
  }

  public double centreLatitude() {
    return (minLatitude + maxLatitude) / 2;
  }

  public double centreLongitude() {
    return (minLongitude + maxLongitude) / 2;
  }

  public double heightKm() {
    return Geohash.haversineKm(minLatitude, centreLongitude(), maxLatitude, centreLongitude());
  }

  public double widthKm() {
    return Geohash.haversineKm(centreLatitude(), minLongitude, centreLatitude(), maxLongitude);
  }
}
