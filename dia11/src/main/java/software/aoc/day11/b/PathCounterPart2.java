package software.aoc.day11.b;

import software.aoc.day11.DeviceGraphModel;
import software.aoc.day11.PathCounterInterface;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * ConcreteStrategy Parte 2: cuenta los caminos que pasan por TODOS los nodos
 * obligatorios. La memoizacion usa PathStateVO (nodo + obligatorios visitados), lo que
 * reduce el espacio de O(2^V) a O(V x 2^R). OCP: clase nueva, no se toca la Parte 1.
 */
public class PathCounterPart2 implements PathCounterInterface {
    private final DeviceGraphModel graph;
    private final Set<String> requiredNodes;
    private final Map<PathStateVO, Long> memo = new HashMap<>();

    public PathCounterPart2(DeviceGraphModel graph, Set<String> requiredNodes) {
        this.graph = graph;
        this.requiredNodes = Set.copyOf(requiredNodes);
    }

    @Override
    public long countPaths(String from, String to) {
        return countPaths(from, to, new HashSet<>());
    }

    private long countPaths(String current, String target, Set<String> visited) {
        if (current.equals(target)) {
            return visited.containsAll(requiredNodes) ? 1L : 0L;
        }
        PathStateVO state = new PathStateVO(current, intersectionWithRequired(visited));
        Long cached = memo.get(state);
        if (cached != null) return cached;

        Set<String> newVisited = new HashSet<>(visited);
        if (requiredNodes.contains(current)) newVisited.add(current);

        long total = 0;
        for (String neighbor : graph.neighborsOf(current)) {
            total += countPaths(neighbor, target, newVisited);
        }
        memo.put(state, total);
        return total;
    }

    private Set<String> intersectionWithRequired(Set<String> visited) {
        Set<String> relevant = new HashSet<>();
        for (String r : requiredNodes) if (visited.contains(r)) relevant.add(r);
        return relevant;
    }
}
