package software.aoc.day09;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Construye las franjas (BandVO) del poligono mediante scanline con intervalo
 * half-open [yLo, yHi) para que cada esquina cuente una sola vez. SRP.
 */
public class PolygonBandBuilder {
    public List<BandVO> build(List<RedTileVO> tiles) {
        int n = tiles.size();
        List<long[]> verticals = new ArrayList<>();       // (x, yLo, yHi)
        Map<Long, long[]> horizontals = new HashMap<>();   // y -> [xLo, xHi]

        for (int i = 0; i < n; i++) {
            RedTileVO a = tiles.get(i);
            RedTileVO b = tiles.get((i + 1) % n);
            if (a.x() == b.x()) {
                verticals.add(new long[]{a.x(), Math.min(a.y(), b.y()), Math.max(a.y(), b.y())});
            } else {
                long xLo = Math.min(a.x(), b.x()), xHi = Math.max(a.x(), b.x());
                horizontals.merge(a.y(), new long[]{xLo, xHi},
                    (e, nv) -> new long[]{Math.min(e[0], nv[0]), Math.max(e[1], nv[1])});
            }
        }

        List<Long> ys = tiles.stream().map(RedTileVO::y).distinct().sorted().toList();
        List<BandVO> bands = new ArrayList<>();

        for (int i = 0; i < ys.size(); i++) {
            long y = ys.get(i);
            List<Long> crossings = new ArrayList<>();
            for (long[] seg : verticals) if (seg[1] <= y && y < seg[2]) crossings.add(seg[0]);
            Collections.sort(crossings);

            Long leftX  = crossings.isEmpty() ? null : crossings.get(0);
            Long rightX = crossings.isEmpty() ? null : crossings.get(crossings.size() - 1);

            if (horizontals.containsKey(y)) {
                long[] h = horizontals.get(y);
                leftX  = leftX  == null ? h[0] : Math.min(leftX,  h[0]);
                rightX = rightX == null ? h[1] : Math.max(rightX, h[1]);
            }
            if (leftX == null) continue;

            long yEnd = (i + 1 < ys.size()) ? ys.get(i + 1) - 1 : y;
            bands.add(new BandVO(y, yEnd, leftX, rightX));
        }
        return List.copyOf(bands);
    }
}
