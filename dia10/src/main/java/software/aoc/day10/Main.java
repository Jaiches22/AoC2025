package software.aoc.day10;

import software.aoc.day10.a.ToggleFinderPart1;
import software.aoc.day10.b.JoltageFinderPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos e inyecta las dos estrategias (toggle + joltage). */
public class Main {
    public static void main(String[] args) {
        List<String> lines = readInput("/input.txt");
        MachineParser parser = new MachineParser();
        MachineSolver solver = new MachineSolver(new ToggleFinderPart1(), new JoltageFinderPart2());

        System.out.println("Parte 1: " + solver.solveToggle(parser.parseToggleMachines(lines)));
        System.out.println("Parte 2: " + solver.solveJoltage(parser.parseJoltageMachines(lines)));
    }

    private static List<String> readInput(String resource) {
        try (InputStream in = Main.class.getResourceAsStream(resource)) {
            if (in == null) throw new IllegalStateException("Falta el recurso " + resource + " (src/main/resources)");
            try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return r.lines().toList();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
