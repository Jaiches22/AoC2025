package software.aoc.day07.b;

import software.aoc.day07.BeamCounterInterface;
import software.aoc.day07.PositionVO;
import software.aoc.day07.TachyonManifoldModel;

import java.util.HashMap;
import java.util.Map;

/**
 * ConcreteStrategy Parte 2: cuenta TIMELINES con recursion + memoizacion. Cada splitter
 * bifurca siempre: timelines = left + right, donde una rama que sale del grid (por el
 * fondo o por un borde lateral) es 1 timeline completada. El memo (por posicion) hace
 * lineal lo que seria exponencial.
 */
public class BeamCounterPart2 implements BeamCounterInterface {
    @Override
    public long count(TachyonManifoldModel manifold) {
        return timelinesFrom(manifold, manifold.sourcePosition(), new HashMap<>());
    }

    private long timelinesFrom(TachyonManifoldModel manifold, PositionVO beamStart, Map<PositionVO, Long> memo) {
        Long cached = memo.get(beamStart);
        if (cached != null) return cached;

        PositionVO splitter = manifold.findNextSplitter(beamStart);
        long result;
        if (splitter == null) {
            result = 1L; // el rayo sale del grid: 1 timeline completada
        } else {
            long left  = manifold.hasLeft(splitter)
                    ? timelinesFrom(manifold, manifold.leftOf(splitter), memo) : 1L;
            long right = manifold.hasRight(splitter)
                    ? timelinesFrom(manifold, manifold.rightOf(splitter), memo) : 1L;
            result = left + right;
        }

        memo.put(beamStart, result);
        return result;
    }
}
