package software.aoc.day08;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Snapshot de los tamanos de los circuitos; ofrece el producto de los 3 mayores. */
public class CircuitState {
    private final List<Integer> sortedCircuitSizes;

    public CircuitState(UnionFind uf, int n) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int i = 0; i < n; i++) { int root = uf.find(i); freq.merge(root, 1, Integer::sum); }
        this.sortedCircuitSizes = freq.values().stream()
                .sorted(Comparator.reverseOrder()).collect(Collectors.toList());
    }

    public long topThreeProduct() {
        return (long) sortedCircuitSizes.get(0)
             * sortedCircuitSizes.get(1)
             * sortedCircuitSizes.get(2);
    }
}
