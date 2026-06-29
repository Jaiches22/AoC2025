package software.aoc.day09.b;

import software.aoc.day09.AreaFinderInterface;
import software.aoc.day09.BandVO;
import software.aoc.day09.BandRangeQuery;
import software.aoc.day09.PolygonBandBuilder;
import software.aoc.day09.RedTileVO;

import java.util.Arrays;
import java.util.List;

/**
 * ConcreteStrategy Parte 2: solo cuentan rectangulos contenidos en el poligono. Se
 * descompone en bandas (PolygonBandBuilder) y se consultan rangos en O(1) (sparse
 * table). OCP: clases nuevas, no se toca la Parte 1.
 */
public class AreaFinderPart2 implements AreaFinderInterface {
    private final PolygonBandBuilder bandBuilder;

    public AreaFinderPart2() {
        this.bandBuilder = new PolygonBandBuilder();
    }

    @Override
    public long findMaxArea(List<RedTileVO> tiles) {
        List<BandVO> bands = bandBuilder.build(tiles);
        long[] bandYs      = bands.stream().mapToLong(BandVO::yStart).toArray();
        BandRangeQuery rq  = new BandRangeQuery(bands);

        long maxArea = 0;
        int n = tiles.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                RedTileVO a = tiles.get(i), b = tiles.get(j);
                if (a.x() == b.x() || a.y() == b.y()) continue;

                long xLo = Math.min(a.x(), b.x()), xHi = Math.max(a.x(), b.x());
                long yLo = Math.min(a.y(), b.y()), yHi = Math.max(a.y(), b.y());

                int bLo = bandIndexAt(bandYs, yLo), bHi = bandIndexAt(bandYs, yHi);
                if (bLo < 0 || bHi < 0) continue;

                long minRight = rq.rangeMinRight(bLo, bHi);
                long maxLeft  = rq.rangeMaxLeft(bLo, bHi);

                if (maxLeft <= xLo && minRight >= xHi) {
                    long area = (xHi - xLo + 1) * (yHi - yLo + 1);
                    if (area > maxArea) maxArea = area;
                }
            }
        }
        return maxArea;
    }

    private int bandIndexAt(long[] bandYs, long y) {
        int idx = Arrays.binarySearch(bandYs, y);
        if (idx >= 0) return idx;
        return -(idx + 1) - 1;
    }
}
