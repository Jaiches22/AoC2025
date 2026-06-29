package software.aoc.day11;

import software.aoc.day11.a.PathCounterPart1;
import software.aoc.day11.b.PathCounterPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

/** Composicion: parsea el grafo e inyecta cada Strategy (Parte 2 con sus nodos obligatorios). */
public class Main {
    public static void main(String[] args) {
        DeviceGraphModel graph = new DeviceGraphParser().parse(readInput("/input.txt"));

        System.out.println("Parte 1: " + new ReactorSolver(new PathCounterPart1(graph)).solve("you", "out"));
        System.out.println("Parte 2: " + new ReactorSolver(
                new PathCounterPart2(graph, Set.of("dac", "fft"))).solve("svr", "out"));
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
