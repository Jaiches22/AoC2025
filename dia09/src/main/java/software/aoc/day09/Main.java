package software.aoc.day09;

import software.aoc.day09.a.AreaFinderPart1;
import software.aoc.day09.b.AreaFinderPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos, parsea las losetas e inyecta cada Strategy. */
public class Main {
    public static void main(String[] args) {
        List<RedTileVO> tiles = new TileParser().parse(readInput("/input.txt"));

        System.out.println("Parte 1: " + new TheaterSolver(new AreaFinderPart1()).solve(tiles));
        System.out.println("Parte 2: " + new TheaterSolver(new AreaFinderPart2()).solve(tiles));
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
