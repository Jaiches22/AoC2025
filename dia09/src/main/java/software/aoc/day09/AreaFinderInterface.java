package software.aoc.day09;

import java.util.List;

/** Strategy: contrato. Dada la lista de losetas, devuelve el area maxima (long). */
public interface AreaFinderInterface {
    long findMaxArea(List<RedTileVO> tiles);
}
