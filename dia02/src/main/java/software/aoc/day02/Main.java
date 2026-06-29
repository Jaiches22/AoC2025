package software.aoc.day02;

import software.aoc.day02.a.IdCheckerPart1;
import software.aoc.day02.b.IdCheckerPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos, parsea los rangos e inyecta cada Strategy. */
public class Main {
    public static void main(String[] args) {
        RangeParser parser = new RangeParser();
        List<IdRangeVO> ranges = parser.parse(readInput("/input.txt"));

        System.out.println("Parte 1: " + new InvalidIdSolver(new IdCheckerPart1()).solve(ranges));
        System.out.println("Parte 2: " + new InvalidIdSolver(new IdCheckerPart2()).solve(ranges));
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
