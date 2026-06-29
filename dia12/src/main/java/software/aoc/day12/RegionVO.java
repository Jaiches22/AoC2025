package software.aoc.day12;

import java.util.List;

/** Value Object: una region (ancho, alto) y cuantos regalos de cada forma requiere. */
public record RegionVO(int width, int height, List<Integer> shapeCounts) {
    public RegionVO {
        shapeCounts = List.copyOf(shapeCounts);
    }
    public int area() { return width * height; }
}
