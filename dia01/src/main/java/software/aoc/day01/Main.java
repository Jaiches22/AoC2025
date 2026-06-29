package software.aoc.day01;

import software.aoc.day01.a.DialCounterPart1;
import software.aoc.day01.b.DialCounterPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Composicion: lee el input desde src/main/resources (recurso del classpath),
 * parsea las rotaciones e inyecta la Strategy de cada parte (subpaquetes a y b).
 */
public class Main {
    public static void main(String[] args) {
        RotationParser parser = new RotationParser();
        List<RotationVO> rotations = readInput("/input.txt").stream()
                .filter(line -> !line.isBlank())
                .map(parser::parse)
                .toList();

        System.out.println("Parte 1: " + new SafeCombinationSolver(new DialCounterPart1()).solve(rotations));
        System.out.println("Parte 2: " + new SafeCombinationSolver(new DialCounterPart2()).solve(rotations));
    }

    private static List<String> readInput(String resource) {
        try (InputStream in = Main.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("No se encuentra el recurso " + resource
                        + " (¿está en src/main/resources?)");
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().toList();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
