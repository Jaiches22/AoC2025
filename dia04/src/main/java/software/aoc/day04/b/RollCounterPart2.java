package software.aoc.day04.b;

import software.aoc.day04.CellVO;
import software.aoc.day04.PaperGridModel;
import software.aoc.day04.RollCounterInterface;

import java.util.List;

/**
 * ConcreteStrategy Parte 2: eliminacion iterativa por rondas. Cada ronda recolecta
 * TODAS las accesibles y luego las elimina (eliminacion simultanea), recalcula y
 * repite hasta vaciar. OCP: clase nueva, no se toca la Parte 1.
 */
public class RollCounterPart2 implements RollCounterInterface {
    @Override
    public long count(PaperGridModel grid) {
        long total = 0;
        List<CellVO> accessible = grid.accessibleCells();
        while (!accessible.isEmpty()) {
            for (CellVO cell : accessible) {
                grid.remove(cell); // eliminacion simultanea
            }
            total += accessible.size();
            accessible = grid.accessibleCells(); // recalcula tras la ronda
        }
        return total;
    }
}
