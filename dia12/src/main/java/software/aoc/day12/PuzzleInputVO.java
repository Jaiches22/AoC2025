package software.aoc.day12;

import java.util.List;

/** Value Object: agrupa las formas y las regiones parseadas del input. */
public record PuzzleInputVO(List<ShapeVO> shapes, List<RegionVO> regions) {
    public PuzzleInputVO {
        shapes = List.copyOf(shapes);
        regions = List.copyOf(regions);
    }
}
