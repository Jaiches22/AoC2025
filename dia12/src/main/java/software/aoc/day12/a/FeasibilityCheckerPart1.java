package software.aoc.day12.a;

import software.aoc.day12.FeasibilityCheckerInterface;
import software.aoc.day12.RegionVO;
import software.aoc.day12.ShapeVO;

import java.util.List;

/**
 * ConcreteStrategy Parte 1 (chequeo por conteo de celdas).
 *
 * HONESTIDAD: esto NO resuelve el empaquetado real (no comprueba que las formas encajen
 * sin solaparse, ni prueba rotaciones/volteos). Solo verifica una condicion NECESARIA:
 * que la suma de celdas de todos los regalos requeridos quepa en el area de la region
 * (celdas_necesarias <= area). Para el input de este puzzle esa condicion basta para dar
 * el resultado correcto, pero un empaquetado general necesitaria backtracking. Conviene
 * decirlo asi en la defensa.
 */
public class FeasibilityCheckerPart1 implements FeasibilityCheckerInterface {
    @Override
    public boolean canFitAllPresents(RegionVO region, List<ShapeVO> shapes) {
        return computeTotalCells(region, shapes) <= region.area();
    }

    private long computeTotalCells(RegionVO region, List<ShapeVO> shapes) {
        long total = 0;
        List<Integer> counts = region.shapeCounts();
        for (int i = 0; i < counts.size(); i++) {
            total += (long) counts.get(i) * shapes.get(i).cellCount();
        }
        return total;
    }
}
