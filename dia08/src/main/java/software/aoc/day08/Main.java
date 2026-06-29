package software.aoc.day08;

import software.aoc.day08.a.CircuitMetricPart1;
import software.aoc.day08.b.CircuitMetricPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos, construye el connector (una vez) e inyecta cada metrica. */
public class Main {
    public static void main(String[] args) {
        List<Point3DVO> points = new PointParser().parse(readInput("/input.txt"));
        CircuitConnectorModel connector = new CircuitConnectorModel(points);

        System.out.println("Parte 1: " + new PlaygroundSolver(new CircuitMetricPart1()).solve(connector));
        System.out.println("Parte 2: " + new PlaygroundSolver(new CircuitMetricPart2()).solve(connector));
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
