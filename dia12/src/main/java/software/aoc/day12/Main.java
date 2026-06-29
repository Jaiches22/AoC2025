package software.aoc.day12;

import software.aoc.day12.a.FeasibilityCheckerPart1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos, parsea e inyecta el checker. Solo Parte 1. */
public class Main {
    public static void main(String[] args) {
        PuzzleInputVO input = new PuzzleParser().parse(readInput("/input.txt"));
        FarmSolver solver = new FarmSolver(new FeasibilityCheckerPart1());
        System.out.println("Parte 1: " + solver.countFeasibleRegions(input));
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
