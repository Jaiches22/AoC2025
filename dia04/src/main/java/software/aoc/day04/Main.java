package software.aoc.day04;

import software.aoc.day04.a.RollCounterPart1;
import software.aoc.day04.b.RollCounterPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Composicion: lee el input de recursos y parsea un grid por parte (la Parte 2 muta
 * el grid, por eso cada parte usa su propio grid fresco).
 */
public class Main {
    public static void main(String[] args) {
        List<String> lines = readInput("/input.txt");
        GridParser parser = new GridParser();

        PaperGridModel grid1 = parser.parse(lines);
        System.out.println("Parte 1: " + new PrintingDepartmentSolver(new RollCounterPart1()).solve(grid1));

        PaperGridModel grid2 = parser.parse(lines);
        System.out.println("Parte 2: " + new PrintingDepartmentSolver(new RollCounterPart2()).solve(grid2));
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
