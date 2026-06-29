package software.aoc.day10;

import software.aoc.day10.a.ToggleFinderPart1;
import software.aoc.day10.b.JoltageFinderPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day10Test {

    private final List<String> ejemplo = List.of(
            "[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}",
            "[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}",
            "[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}"
    );

    private final MachineParser parser = new MachineParser();
    private final MachineSolver solver = new MachineSolver(new ToggleFinderPart1(), new JoltageFinderPart2());

    @Test
    @DisplayName("Parte 1: minimo de pulsaciones para las luces (ejemplo = 7)")
    void parte1Ejemplo() {
        assertEquals(7L, solver.solveToggle(parser.parseToggleMachines(ejemplo)));
    }

    @Test
    @DisplayName("Parte 2: minimo de pulsaciones para el joltage (ejemplo = 33)")
    void parte2Ejemplo() {
        assertEquals(33L, solver.solveJoltage(parser.parseJoltageMachines(ejemplo)));
    }

    @Test
    @DisplayName("Parte 2: cada maquina del ejemplo se resuelve al optimo entero")
    void parte2PorMaquina() {
        MachineParser parser = new MachineParser();
        JoltageFinderPart2 finder = new JoltageFinderPart2();
        assertEquals(10L, finder.solve(parser.parseJoltage(ejemplo.get(0))));
        assertEquals(12L, finder.solve(parser.parseJoltage(ejemplo.get(1))));
        assertEquals(11L, finder.solve(parser.parseJoltage(ejemplo.get(2))));
    }

    @Test
    @DisplayName("ButtonVO precalcula su mascara de bits a partir de los indices")
    void mascaraDeBoton() {
        ButtonVO button = new ButtonVO(List.of(0, 2, 3));
        assertEquals(0b1101L, button.bitmask());
    }
}
