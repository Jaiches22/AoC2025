package software.aoc.day07;

import java.util.List;

/** Parser: convierte las lineas en el modelo del manifold (char[][]). SRP. */
public class ManifoldParser {
    public TachyonManifoldModel parse(List<String> lines) {
        char[][] grid = new char[lines.size()][];
        for (int r = 0; r < lines.size(); r++) grid[r] = lines.get(r).toCharArray();
        return new TachyonManifoldModel(grid);
    }
}
