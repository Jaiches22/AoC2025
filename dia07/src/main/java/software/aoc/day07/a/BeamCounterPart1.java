package software.aoc.day07.a;

import software.aoc.day07.BeamCounterInterface;
import software.aoc.day07.PositionVO;
import software.aoc.day07.TachyonManifoldModel;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * ConcreteStrategy Parte 1: BFS. Cuenta cuantos splitters distintos se activan; un
 * splitter ya activado no vuelve a disparar (Set de activados).
 */
public class BeamCounterPart1 implements BeamCounterInterface {
    @Override
    public long count(TachyonManifoldModel manifold) {
        Set<PositionVO> activated = new HashSet<>();
        Deque<PositionVO> queue = new ArrayDeque<>();
        queue.add(manifold.sourcePosition());

        while (!queue.isEmpty()) {
            PositionVO beamStart = queue.poll();
            PositionVO splitter = manifold.findNextSplitter(beamStart);
            if (splitter == null) continue;
            if (activated.add(splitter)) {
                if (manifold.hasLeft(splitter))  queue.add(manifold.leftOf(splitter));
                if (manifold.hasRight(splitter)) queue.add(manifold.rightOf(splitter));
            }
        }
        return activated.size();
    }
}
