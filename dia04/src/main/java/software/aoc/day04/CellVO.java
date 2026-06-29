package software.aoc.day04;

import java.util.ArrayList;
import java.util.List;

/**
 * Value Object: una posicion (fila, columna). Inmutable (record). Es la identidad
 * de cada rollo en el grid; su igualdad la da el record (equals/hashCode), lo que
 * permite usarla como clave en un Set. Conoce sus 8 vecinos.
 */
public record CellVO(int row, int col) {

    public List<CellVO> neighbors() {
        List<CellVO> result = new ArrayList<>(8);
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr != 0 || dc != 0) {
                    result.add(new CellVO(row + dr, col + dc));
                }
            }
        }
        return result;
    }
}
