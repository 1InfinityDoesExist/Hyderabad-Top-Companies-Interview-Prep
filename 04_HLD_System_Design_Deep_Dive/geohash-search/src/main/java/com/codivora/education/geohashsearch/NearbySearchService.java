package com.codivora.education.geohashsearch;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class NearbySearchService {

  private final int precision;
  private final Map<String, List<GeoPoint>> cellIndex = new TreeMap<>();

  public NearbySearchService(int precision) {
    if (precision < 1 || precision > 12) {
      throw new IllegalArgumentException("precision must be between 1 and 12");
    }
    this.precision = precision;
  }

  public int precision() {
    return precision;
  }

  public void index(GeoPoint point) {
    String cell = Geohash.encode(point.latitude(), point.longitude(), precision);
    cellIndex.computeIfAbsent(cell, key -> new ArrayList<>()).add(point);
  }

  public void indexAll(List<GeoPoint> points) {
    points.forEach(this::index);
  }

  public Map<String, List<GeoPoint>> occupiedCells() {
    return Map.copyOf(cellIndex);
  }

  public int indexedPointCount() {
    return cellIndex.values().stream().mapToInt(List::size).sum();
  }

  public SearchOutcome searchSingleCell(double latitude, double longitude, double radiusKm) {
    String cell = Geohash.encode(latitude, longitude, precision);
    return search("single-cell", List.of(cell), latitude, longitude, radiusKm);
  }

  public SearchOutcome searchWithNeighbours(double latitude, double longitude, double radiusKm) {
    String cell = Geohash.encode(latitude, longitude, precision);
    return search(
        "cell+8-neighbours", Geohash.cellAndNeighbours(cell), latitude, longitude, radiusKm);
  }

  public SearchOutcome scanEverything(double latitude, double longitude, double radiusKm) {
    return search("full-scan", List.copyOf(cellIndex.keySet()), latitude, longitude, radiusKm);
  }

  private SearchOutcome search(
      String strategy, List<String> cells, double latitude, double longitude, double radiusKm) {
    List<GeoPoint> candidates =
        cells.stream().flatMap(cell -> cellIndex.getOrDefault(cell, List.of()).stream()).toList();
    List<NearbyMatch> matches =
        candidates.stream()
            .map(
                point ->
                    new NearbyMatch(
                        point,
                        Geohash.haversineKm(
                            latitude, longitude, point.latitude(), point.longitude())))
            .filter(match -> match.distanceKm() <= radiusKm)
            .sorted(Comparator.comparingDouble(NearbyMatch::distanceKm))
            .toList();
    return new SearchOutcome(strategy, cells, candidates.size(), matches);
  }
}
