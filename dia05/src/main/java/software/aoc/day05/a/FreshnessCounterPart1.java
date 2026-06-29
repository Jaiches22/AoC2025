package software.aoc.day05.a;

import software.aoc.day05.FreshnessCounterInterface;
import software.aoc.day05.PuzzleInputVO;

/** ConcreteStrategy Parte 1: cuenta cuantos IDs disponibles caen en algun rango. */
public class FreshnessCounterPart1 implements FreshnessCounterInterface {
    @Override
    public long count(PuzzleInputVO input) {
        return input.availableIds().stream()
                .filter(id -> input.ranges().stream().anyMatch(r -> r.contains(id)))
                .count();
    }
}
