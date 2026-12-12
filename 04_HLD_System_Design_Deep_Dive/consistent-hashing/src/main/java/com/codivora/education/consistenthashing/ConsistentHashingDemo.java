package com.codivora.education.consistenthashing;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class ConsistentHashingDemo {

  private static final int KEY_COUNT = 10_000;
  private static final int VIRTUAL_NODES = 150;
  private static final List<String> FOUR_NODES =
      List.of("cache-a", "cache-b", "cache-c", "cache-d");
  private static final List<String> FIVE_NODES =
      List.of("cache-a", "cache-b", "cache-c", "cache-d", "cache-e");

  private ConsistentHashingDemo() {}

  public static void main(String[] args) {
    List<String> keys =
        IntStream.range(0, KEY_COUNT).mapToObj(index -> "user:" + index + ":session").toList();

    ConsistentHashRing ringOfFour = ringOf(FOUR_NODES);
    Map<String, String> ownersBefore = ownersFrom(keys, ringOfFour::getNode);
    System.out.println(
        "=== Consistent hashing ring: 4 nodes, "
            + VIRTUAL_NODES
            + " virtual nodes each ("
            + ringOfFour.virtualNodeCount()
            + " points on the ring) ===");
    printDistribution(ownersBefore);

    ConsistentHashRing ringOfFive = ringOf(FIVE_NODES);
    Map<String, String> ownersAfter = ownersFrom(keys, ringOfFive::getNode);
    System.out.println();
    System.out.println("=== After adding a 5th node (cache-e) ===");
    printDistribution(ownersAfter);

    double consistentMoved = movedPercentage(keys, ownersBefore, ownersAfter);
    System.out.println();
    System.out.printf(
        "Keys that changed owner with consistent hashing : %.2f%%%n", consistentMoved);
    System.out.printf("Theoretical ideal for 4 -> 5 nodes (1/5)        : %.2f%%%n", 100.0 / 5);

    Map<String, String> moduloBefore =
        ownersFrom(keys, key -> ModuloSharding.getNode(key, FOUR_NODES));
    Map<String, String> moduloAfter =
        ownersFrom(keys, key -> ModuloSharding.getNode(key, FIVE_NODES));
    double moduloMoved = movedPercentage(keys, moduloBefore, moduloAfter);
    System.out.println();
    System.out.println("=== Contrast: naive hash(key) % N sharding ===");
    System.out.println("Distribution over 4 nodes:");
    printDistribution(moduloBefore);
    System.out.printf("Keys that changed owner with hash %% N          : %.2f%%%n", moduloMoved);
    System.out.printf(
        "Remapping amplification (modulo / consistent)   : %.1fx%n", moduloMoved / consistentMoved);

    System.out.println();
    System.out.println("=== Removing cache-b from the 5-node ring ===");
    ringOfFive.removeNode("cache-b");
    Map<String, String> afterRemoval = ownersFrom(keys, ringOfFive::getNode);
    printDistribution(afterRemoval);
    System.out.printf(
        "Keys that changed owner on removal              : %.2f%%%n",
        movedPercentage(keys, ownersAfter, afterRemoval));
    System.out.println("Remaining nodes: " + ringOfFive.nodes());

    System.out.println();
    System.out.println("=== Why virtual nodes matter (4 physical nodes) ===");
    List.of(1, 5, 50, 150, 500).forEach(ConsistentHashingDemo::printSpreadFor);
  }

  private static ConsistentHashRing ringOf(List<String> nodes) {
    ConsistentHashRing ring = new ConsistentHashRing(VIRTUAL_NODES);
    nodes.forEach(ring::addNode);
    return ring;
  }

  private static Map<String, String> ownersFrom(
      List<String> keys, Function<String, String> resolver) {
    return keys.stream()
        .collect(
            Collectors.toMap(
                Function.identity(), resolver, (first, second) -> first, LinkedHashMap::new));
  }

  private static void printDistribution(Map<String, String> owners) {
    Map<String, Long> counts =
        owners.values().stream()
            .collect(
                Collectors.groupingBy(Function.identity(), TreeMap::new, Collectors.counting()));
    counts.forEach(
        (node, count) ->
            System.out.printf(
                "  %-9s %5d keys (%5.2f%%)%n", node, count, 100.0 * count / owners.size()));
  }

  private static double movedPercentage(
      List<String> keys, Map<String, String> before, Map<String, String> after) {
    long moved = keys.stream().filter(key -> !before.get(key).equals(after.get(key))).count();
    return 100.0 * moved / keys.size();
  }

  private static void printSpreadFor(int virtualNodes) {
    ConsistentHashRing ring = new ConsistentHashRing(virtualNodes);
    FOUR_NODES.forEach(ring::addNode);
    Map<String, Long> counts =
        IntStream.range(0, KEY_COUNT)
            .mapToObj(index -> ring.getNode("user:" + index + ":session"))
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    long max = counts.values().stream().mapToLong(Long::longValue).max().orElse(0);
    long min = counts.values().stream().mapToLong(Long::longValue).min().orElse(0);
    System.out.printf(
        "  vnodes=%-4d busiest=%5d quietest=%5d imbalance=%.2fx%n",
        virtualNodes, max, min, (double) max / min);
  }
}
