package software.aoc.day09.a;

import software.aoc.day09.AreaFinderInterface;
import software.aoc.day09.RedTileVO;

import java.util.List;

/** ConcreteStrategy Parte 1: O(n^2) sobre todos los pares; area inclusiva (|dx|+1)(|dy|+1). */
public class AreaFinderPart1 implements AreaFinderInterface {
    @Override
    public long findMaxArea(List<RedTileVO> tiles) {
        long maxArea = 0;
        int n = tiles.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long area = rectangleArea(tiles.get(i), tiles.get(j));
                if (area > maxArea) maxArea = area;
            }
        }
        return maxArea;
    }

    private long rectangleArea(RedTileVO a, RedTileVO b) {
        long dx = Math.abs(b.x() - a.x()) + 1;
        long dy = Math.abs(b.y() - a.y()) + 1;
        return dx * dy;
    }
}
