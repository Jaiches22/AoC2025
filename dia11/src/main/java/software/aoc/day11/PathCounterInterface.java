package software.aoc.day11;

/** Strategy: contrato de conteo de caminos. El orquestador depende de esta abstraccion. */
public interface PathCounterInterface {
    long countPaths(String from, String to);
}
