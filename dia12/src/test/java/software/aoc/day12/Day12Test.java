package software.aoc.day12;

import software.aoc.day12.a.FeasibilityCheckerPart1;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Day12Test {

    @Test
    @DisplayName("El parser cuenta las celdas '#' de cada forma y lee las regiones")
    void parseaFormasYRegiones() {
        List<String> input = List.of(
                "0:",
                "##",
                "#.",     // forma 0: 3 celdas
                "",
                "1:",
                "#",
                "#",      // forma 1: 2 celdas
                "",
                "3x3: 1 2"  // region 3x3, pide 1 de la forma 0 y 2 de la forma 1
        );
        PuzzleInputVO parsed = new PuzzleParser().parse(input);
        assertEquals(3, parsed.shapes().get(0).cellCount());
        assertEquals(2, parsed.shapes().get(1).cellCount());
        assertEquals(9, parsed.regions().get(0).area());
        assertEquals(List.of(1, 2), parsed.regions().get(0).shapeCounts());
    }

    @Test
    @DisplayName("Checker: viable cuando las celdas necesarias caben en el area")
    void viableSiCabe() {
        // Necesita 1*3 + 2*2 = 7 celdas; area 3x3 = 9 -> cabe.
        RegionVO region = new RegionVO(3, 3, List.of(1, 2));
        List<ShapeVO> shapes = List.of(new ShapeVO(0, 3), new ShapeVO(1, 2));
        assertTrue(new FeasibilityCheckerPart1().canFitAllPresents(region, shapes));
    }

    @Test
    @DisplayName("Checker: inviable cuando las celdas necesarias superan el area")
    void inviableSiNoCabe() {
        // Necesita 5*3 = 15 celdas; area 2x2 = 4 -> no cabe.
        RegionVO region = new RegionVO(2, 2, List.of(5, 0));
        List<ShapeVO> shapes = List.of(new ShapeVO(0, 3), new ShapeVO(1, 2));
        assertFalse(new FeasibilityCheckerPart1().canFitAllPresents(region, shapes));
    }

    @Test
    @DisplayName("El solver cuenta solo las regiones viables")
    void cuentaRegionesViables() {
        PuzzleInputVO input = new PuzzleInputVO(
                List.of(new ShapeVO(0, 3), new ShapeVO(1, 2)),
                List.of(
                        new RegionVO(3, 3, List.of(1, 2)),  // 7 <= 9  viable
                        new RegionVO(2, 2, List.of(5, 0))   // 15 > 4  no
                )
        );
        assertEquals(1L, new FarmSolver(new FeasibilityCheckerPart1()).countFeasibleRegions(input));
    }
}
