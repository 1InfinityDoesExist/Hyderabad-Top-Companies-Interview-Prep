package com.codivora.education.geohashsearch;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class GeohashSearchDemo {

  private static final double QUERY_LATITUDE = 17.4435;
  private static final double QUERY_LONGITUDE = 78.3772;
  private static final int PRECISION = 5;
  private static final double RADIUS_KM = 2.0;

  private GeohashSearchDemo() {}

  public static void main(String[] args) {
    printEncodingBasics();
    printCellGeometry();
    printPrefixVersusDistance();
    NearbySearchService service = buildIndex();
    printIndexOccupancy(service);
    printBoundaryProblem(service);
    printCorrectnessAgainstFullScan(service);
    printRadiusLimit(service);
  }

  private static void printEncodingBasics() {
    System.out.println("=== 1. Geohash encoding: bits of latitude and longitude, interleaved ===");
    GeoPoint hitec = SampleLocations.byName("HITEC City");
    IntStream.rangeClosed(1, 8)
        .forEach(
            precision ->
                System.out.printf(
                    "  precision %d -> %s%n",
                    precision, Geohash.encode(hitec.latitude(), hitec.longitude(), precision)));
    System.out.println("  each extra character adds 5 bits and shrinks the cell ~32x in area.");
    System.out.println();
  }

  private static void printCellGeometry() {
    System.out.println("=== 2. How big is a cell near Hyderabad (17.44N)? ===");
    System.out.printf("  %-10s %-12s %10s %10s%n", "precision", "cell", "width km", "height km");
    IntStream.rangeClosed(3, 8)
        .forEach(
            precision -> {
              String cell = Geohash.encode(QUERY_LATITUDE, QUERY_LONGITUDE, precision);
              CellBounds bounds = Geohash.decode(cell);
              System.out.printf(
                  "  %-10d %-12s %10.3f %10.3f%n",
                  precision, cell, bounds.widthKm(), bounds.heightKm());
            });
    System.out.println("  the neighbour trick is only safe while the search radius fits");
    System.out.println("  inside one cell; beyond that you drop precision or scan more rings.");
    System.out.println();
  }

  private static void printPrefixVersusDistance() {
    System.out.println("=== 3. Shared prefix length tracks real-world proximity ===");
    GeoPoint origin = SampleLocations.byName("HITEC City");
    String originHash = Geohash.encode(origin.latitude(), origin.longitude(), 8);
    List<String> compared =
        List.of("Madhapur", "Gachibowli", "Charminar", "Shamshabad Airport", "MG Road");
    System.out.printf("  %-20s %-10s %-16s %10s%n", "place", "geohash8", "shared prefix", "km");
    System.out.printf("  %-20s %-10s %-16s %10s%n", origin.name(), originHash, "-", "0.000");
    compared.stream()
        .map(SampleLocations::byName)
        .forEach(
            point -> {
              String hash = Geohash.encode(point.latitude(), point.longitude(), 8);
              String shared = sharedPrefix(originHash, hash);
              double km =
                  Geohash.haversineKm(
                      origin.latitude(), origin.longitude(), point.latitude(), point.longitude());
              System.out.printf(
                  "  %-20s %-10s %-16s %10.3f%n",
                  point.name(), hash, shared.isEmpty() ? "(none)" : shared, km);
            });
    System.out.println(
        "  prefix length is a proximity HINT, never a distance - haversine decides.");
    System.out.println();
  }

  private static NearbySearchService buildIndex() {
    NearbySearchService service = new NearbySearchService(PRECISION);
    service.indexAll(SampleLocations.drivers());
    return service;
  }

  private static void printIndexOccupancy(NearbySearchService service) {
    System.out.printf(
        "=== 4. Index: %d drivers bucketed by geohash%d ===%n",
        service.indexedPointCount(), service.precision());
    service.occupiedCells().entrySet().stream()
        .sorted(Map.Entry.comparingByKey())
        .forEach(
            entry ->
                System.out.printf(
                    "  %-8s %d  %s%n",
                    entry.getKey(),
                    entry.getValue().size(),
                    entry.getValue().stream()
                        .map(GeoPoint::name)
                        .collect(Collectors.joining(", "))));
    System.out.println();
  }

  private static void printBoundaryProblem(NearbySearchService service) {
    String queryCell = Geohash.encode(QUERY_LATITUDE, QUERY_LONGITUDE, PRECISION);
    System.out.println("=== 5. THE BOUNDARY PROBLEM ===");
    System.out.printf(
        "  query: HITEC City (%.4f, %.4f), radius %.1f km, cell %s%n",
        QUERY_LATITUDE, QUERY_LONGITUDE, RADIUS_KM, queryCell);
    System.out.println("  neighbours: " + Geohash.neighbours(queryCell));

    SearchOutcome naive = service.searchSingleCell(QUERY_LATITUDE, QUERY_LONGITUDE, RADIUS_KM);
    SearchOutcome aware = service.searchWithNeighbours(QUERY_LATITUDE, QUERY_LONGITUDE, RADIUS_KM);
    printOutcome("naive (query cell only)", naive);
    printOutcome("neighbour-aware (9 cells)", aware);

    List<NearbyMatch> missed =
        aware.matches().stream()
            .filter(match -> !naive.matchedNames().contains(match.point().name()))
            .toList();
    if (missed.isEmpty()) {
      System.out.println("  no point was missed at this radius.");
    } else {
      System.out.println("  MISSED BY THE NAIVE QUERY:");
      missed.forEach(
          match ->
              System.out.printf(
                  "    %-16s %.3f km away, but sits in cell %s (not %s)%n",
                  match.point().name(),
                  match.distanceKm(),
                  Geohash.encode(match.point().latitude(), match.point().longitude(), PRECISION),
                  queryCell));
      System.out.println("  it is well inside the radius, yet the naive query never even looked");
      System.out.println("  at it - landing in a different cell has nothing to do with distance.");
    }
    System.out.println();
  }

  private static void printCorrectnessAgainstFullScan(NearbySearchService service) {
    System.out.println("=== 6. Neighbour-aware search is exact, and still cheap ===");
    SearchOutcome aware = service.searchWithNeighbours(QUERY_LATITUDE, QUERY_LONGITUDE, RADIUS_KM);
    SearchOutcome full = service.scanEverything(QUERY_LATITUDE, QUERY_LONGITUDE, RADIUS_KM);
    System.out.printf(
        "  neighbour-aware: %d candidates -> %s%n",
        aware.candidatesExamined(), aware.matchedNames());
    System.out.printf(
        "  full scan      : %d candidates -> %s%n", full.candidatesExamined(), full.matchedNames());
    System.out.printf(
        "  same answer? %s   candidates avoided: %d of %d%n",
        aware.matchedNames().equals(full.matchedNames()),
        full.candidatesExamined() - aware.candidatesExamined(),
        full.candidatesExamined());
    System.out.println();
  }

  private static void printRadiusLimit(NearbySearchService service) {
    System.out.println("=== 7. Where the 9-cell trick stops being enough ===");
    System.out.printf(
        "  %-10s %-14s %-14s %-10s%n", "radius km", "single cell", "9 cells", "exact");
    List.of(0.5, 1.0, 2.0, 5.0, 10.0, 25.0)
        .forEach(
            radius -> {
              SearchOutcome naive =
                  service.searchSingleCell(QUERY_LATITUDE, QUERY_LONGITUDE, radius);
              SearchOutcome aware =
                  service.searchWithNeighbours(QUERY_LATITUDE, QUERY_LONGITUDE, radius);
              SearchOutcome full = service.scanEverything(QUERY_LATITUDE, QUERY_LONGITUDE, radius);
              int exact = full.matches().size();
              System.out.printf(
                  "  %-10.1f %-14s %-14s %-10d%n",
                  radius,
                  verdict(naive.matches().size(), exact),
                  verdict(aware.matches().size(), exact),
                  exact);
            });
    CellBounds cell = Geohash.decode(Geohash.encode(QUERY_LATITUDE, QUERY_LONGITUDE, PRECISION));
    System.out.printf(
        "  cell at precision %d is %.1f x %.1f km, so the 3x3 block covers about%n",
        PRECISION, cell.widthKm(), cell.heightKm());
    System.out.printf(
        "  %.1f km around the query - past that the 9-cell answer goes wrong too.%n",
        Math.min(cell.widthKm(), cell.heightKm()));
  }

  private static void printOutcome(String label, SearchOutcome outcome) {
    System.out.printf(
        "  %-26s cells=%d candidates=%d found=%s%n",
        label, outcome.cellsScanned().size(), outcome.candidatesExamined(), outcome.matchedNames());
  }

  private static String verdict(int found, int exact) {
    return found + (found == exact ? " ok" : " MISS");
  }

  private static String sharedPrefix(String left, String right) {
    int length = 0;
    while (length < Math.min(left.length(), right.length())
        && left.charAt(length) == right.charAt(length)) {
      length++;
    }
    return left.substring(0, length);
  }
}
