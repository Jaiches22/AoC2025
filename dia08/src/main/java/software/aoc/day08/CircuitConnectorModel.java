package software.aoc.day08;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Modelo de dominio: construye los pares ordenados por distancia (UNA sola vez) y
 * ejecuta las conexiones con Union-Find. Alta cohesion + DRY: las dos estrategias
 * reutilizan los mismos pares ordenados.
 */
public class CircuitConnectorModel {
    private final List<Point3DVO> points;
    private final List<long[]> sortedPairs; // [squaredDist, i, j]

    public CircuitConnectorModel(List<Point3DVO> points) {
        this.points = List.copyOf(points);
        this.sortedPairs = buildSortedPairs();
    }

    private List<long[]> buildSortedPairs() {
        int n = points.size();
        List<long[]> pairs = new ArrayList<>(n * (n - 1) / 2);
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                pairs.add(new long[]{points.get(i).squaredDistanceTo(points.get(j)), i, j});
        pairs.sort((a, b) -> Long.compare(a[0], b[0]));
        return Collections.unmodifiableList(pairs);
    }

    public CircuitState connectNPairs(int n) {
        UnionFind uf = new UnionFind(points.size());
        int connected = 0;
        for (long[] pair : sortedPairs) {
            if (connected == n) break;
            uf.union((int) pair[1], (int) pair[2]);
            connected++;
        }
        return new CircuitState(uf, points.size());
    }

    public ConnectionVO connectUntilUnified() {
        UnionFind uf = new UnionFind(points.size());
        ConnectionVO lastMerge = null;
        for (long[] pair : sortedPairs) {
            int i = (int) pair[1], j = (int) pair[2];
            if (uf.union(i, j)) {
                lastMerge = new ConnectionVO(points.get(i), points.get(j));
                if (uf.getComponentCount() == 1) break;
            }
        }
        return lastMerge;
    }
}
