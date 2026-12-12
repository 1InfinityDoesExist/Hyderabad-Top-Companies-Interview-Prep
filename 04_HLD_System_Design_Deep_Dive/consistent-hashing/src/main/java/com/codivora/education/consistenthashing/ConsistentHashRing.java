package com.codivora.education.consistenthashing;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class ConsistentHashRing {

  private final int virtualNodesPerNode;
  private final NavigableMap<Long, String> ring = new TreeMap<>();
  private final Set<String> physicalNodes = new LinkedHashSet<>();

  public ConsistentHashRing(int virtualNodesPerNode) {
    if (virtualNodesPerNode < 1) {
      throw new IllegalArgumentException("virtualNodesPerNode must be at least 1");
    }
    this.virtualNodesPerNode = virtualNodesPerNode;
  }

  public void addNode(String node) {
    if (!physicalNodes.add(node)) {
      return;
    }
    virtualNodePoints(node).forEach(point -> ring.put(point, node));
  }

  public void removeNode(String node) {
    if (!physicalNodes.remove(node)) {
      return;
    }
    virtualNodePoints(node).forEach(ring::remove);
  }

  public String getNode(String key) {
    if (ring.isEmpty()) {
      throw new IllegalStateException("ring has no nodes");
    }
    Long owner = ring.ceilingKey(HashRingKeys.hash(key));
    return ring.get(owner == null ? ring.firstKey() : owner);
  }

  public List<String> nodes() {
    return List.copyOf(physicalNodes);
  }

  public int virtualNodeCount() {
    return ring.size();
  }

  public int virtualNodesPerNode() {
    return virtualNodesPerNode;
  }

  private LongStream virtualNodePoints(String node) {
    return IntStream.range(0, virtualNodesPerNode)
        .mapToLong(replica -> HashRingKeys.hash(node + "#vn" + replica));
  }
}
