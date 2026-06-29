package software.aoc.day06;

import software.aoc.day06.a.NumberReaderPart1;
import software.aoc.day06.b.NumberReaderPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos e inyecta cada lector (de a y b). */
public class Main {
    public static void main(String[] args) {
        List<String> lines = readInput("/input.txt");
        WorksheetParser parser = new WorksheetParser();

        WorksheetSolver part1 = new WorksheetSolver(parser, new ProblemEvaluator(new NumberReaderPart1()));
        WorksheetSolver part2 = new WorksheetSolver(parser, new ProblemEvaluator(new NumberReaderPart2()));

        System.out.println("Parte 1: " + part1.solve(lines));
        System.out.println("Parte 2: " + part2.solve(lines));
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
