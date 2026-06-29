package software.aoc.day04.a;

import software.aoc.day04.PaperGridModel;
import software.aoc.day04.RollCounterInterface;

/** ConcreteStrategy Parte 1: cuenta los rollos accesibles en el estado actual (no muta). */
public class RollCounterPart1 implements RollCounterInterface {
    @Override
    public long count(PaperGridModel grid) {
        return grid.accessibleCells().size();
    }
}
