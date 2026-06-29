package software.aoc.day02;

import java.util.List;
import java.util.stream.LongStream;

/** Context (orquestador): por cada rango genera sus IDs, filtra los invalidos y suma. */
public class InvalidIdSolver {
    private final IdCheckerInterface checker;

    public InvalidIdSolver(IdCheckerInterface checker) {
        this.checker = checker;
    }

    public long solve(List<IdRangeVO> ranges) {
        return ranges.stream()
                .flatMapToLong(r -> LongStream.rangeClosed(r.start(), r.end()))
                .filter(checker::isInvalid)
                .sum();
    }
}
