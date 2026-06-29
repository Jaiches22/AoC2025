package software.aoc.day04;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Modelo de dominio: el grid de rollos como conjunto de celdas ocupadas. Un rollo
 * es accesible si tiene menos de 4 vecinos ocupados en las 8 direcciones. El borde
 * y la esquina salen gratis: una celda fuera del grid simplemente no esta en el
 * conjunto, asi que cuenta como vacia sin comprobaciones de limites. Alta cohesion:
 * la logica vive donde estan los datos.
 */
public class PaperGridModel {

    private static final int MAX_NEIGHBORS = 4;

    private final Set<CellVO> rolls;

    public PaperGridModel(Set<CellVO> rolls) {
        this.rolls = new HashSet<>(rolls); // copia defensiva
    }

    private boolean isAccessible(CellVO cell) {
        long occupied = cell.neighbors().stream().filter(rolls::contains).count();
        return occupied < MAX_NEIGHBORS;
    }

    public List<CellVO> accessibleCells() {
        return rolls.stream().filter(this::isAccessible).toList();
    }

    public void remove(CellVO cell) {
        rolls.remove(cell);
    }

    public boolean isEmpty() {
        return rolls.isEmpty();
    }
}
