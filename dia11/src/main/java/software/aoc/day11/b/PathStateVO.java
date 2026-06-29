package software.aoc.day11.b;

import java.util.Set;

/**
 * Value Object para la memoizacion con restricciones: nodo actual + nodos OBLIGATORIOS
 * ya visitados (solo esos, no el camino entero, para que la cache sirva). Inmutable.
 */
public record PathStateVO(String node, Set<String> visitedRequired) {
    public PathStateVO {
        visitedRequired = Set.copyOf(visitedRequired);
    }
}
