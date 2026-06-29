package software.aoc.day07;

import software.aoc.day07.a.BeamCounterPart1;
import software.aoc.day07.b.BeamCounterPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos, parsea el manifold e inyecta cada Strategy. */
public class Main {
    public static void main(String[] args) {
        TachyonManifoldModel manifold = new ManifoldParser().parse(readInput("/input.txt"));

        System.out.println("Parte 1: " + new TachyonSolver(new BeamCounterPart1()).solve(manifold));
        System.out.println("Parte 2: " + new TachyonSolver(new BeamCounterPart2()).solve(manifold));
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
