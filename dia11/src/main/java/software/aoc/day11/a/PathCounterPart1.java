package software.aoc.day11.a;

import software.aoc.day11.DeviceGraphModel;
import software.aoc.day11.PathCounterInterface;

import java.util.HashMap;
import java.util.Map;

/**
 * ConcreteStrategy Parte 1: cuenta caminos en el DAG con memoizacion. caminos(X) = suma
 * de caminos desde cada vecino de X. El memo por nodo lo hace O(V+E).
 */
public class PathCounterPart1 implements PathCounterInterface {
    private final DeviceGraphModel graph;
    private final Map<String, Long> memo = new HashMap<>();

    public PathCounterPart1(DeviceGraphModel graph) {
        this.graph = graph;
    }

    @Override
    public long countPaths(String from, String to) {
        if (from.equals(to)) return 1L;
        if (memo.containsKey(from)) return memo.get(from);
        long total = 0;
        for (String neighbor : graph.neighborsOf(from)) {
            total += countPaths(neighbor, to);
        }
        memo.put(from, total);
        return total;
    }
}
