package software.aoc.day08;

/**
 * Estructura DSU (Union-Find) con path compression y union by size. Solo conoce indices
 * int: NO sabe nada de Point3DVO (bajo acoplamiento, reutilizable).
 */
public class UnionFind {
    private final int[] parent;
    private final int[] size;
    private int componentCount;

    public UnionFind(int n) {
        parent = new int[n];
        size = new int[n];
        componentCount = n;
        for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
    }

    public int find(int x) {
        while (parent[x] != x) { parent[x] = parent[parent[x]]; x = parent[x]; }
        return x;
    }

    public boolean union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return false;
        if (size[ra] < size[rb]) { int tmp = ra; ra = rb; rb = tmp; }
        parent[rb] = ra; size[ra] += size[rb]; componentCount--;
        return true;
    }

    public int getComponentCount() { return componentCount; }
}
