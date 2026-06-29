package software.aoc.day05;

import software.aoc.day05.a.FreshnessCounterPart1;
import software.aoc.day05.b.FreshnessCounterPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos, parsea e inyecta cada Strategy. */
public class Main {
    public static void main(String[] args) {
        PuzzleInputVO input = new RangeParser().parse(readInput("/input.txt"));

        System.out.println("Parte 1: " + new CafeteriaSolver(new FreshnessCounterPart1()).solve(input));
        System.out.println("Parte 2: " + new CafeteriaSolver(new FreshnessCounterPart2()).solve(input));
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
