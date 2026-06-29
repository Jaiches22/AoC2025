package software.aoc.day09;

import java.util.List;

/** Context (orquestador): recibe la Strategy por constructor y le pasa las losetas. */
public class TheaterSolver {
    private final AreaFinderInterface finder;

    public TheaterSolver(AreaFinderInterface finder) {
        this.finder = finder;
    }

    public long solve(List<RedTileVO> tiles) {
        return finder.findMaxArea(tiles);
    }
}
