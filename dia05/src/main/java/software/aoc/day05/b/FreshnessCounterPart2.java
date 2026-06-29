package software.aoc.day05.b;

import software.aoc.day05.FreshnessCounterInterface;
import software.aoc.day05.PuzzleInputVO;
import software.aoc.day05.RangeVO;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * ConcreteStrategy Parte 2: cuenta los IDs distintos de la UNION de rangos mediante
 * merge intervals (ordenar por inicio + fusionar solapados o adyacentes) y sumar
 * tamanos. Ignora availableIds. OCP: clase nueva, no se toca la Parte 1.
 */
public class FreshnessCounterPart2 implements FreshnessCounterInterface {
    @Override
    public long count(PuzzleInputVO input) {
        return mergedRanges(input.ranges()).stream()
                .mapToLong(RangeVO::size)
                .sum();
    }

    private List<RangeVO> mergedRanges(List<RangeVO> ranges) {
        List<RangeVO> sorted = new ArrayList<>(ranges);
        sorted.sort(Comparator.comparingLong(RangeVO::start));

        List<RangeVO> merged = new ArrayList<>();
        for (RangeVO current : sorted) {
            if (merged.isEmpty()) {
                merged.add(current);
                continue;
            }
            RangeVO last = merged.get(merged.size() - 1);
            if (current.start() <= last.end() + 1) {            // solapado o adyacente
                merged.set(merged.size() - 1,
                        new RangeVO(last.start(), Math.max(last.end(), current.end())));
            } else {
                merged.add(current);
            }
        }
        return merged;
    }
}
