package software.aoc.day03;

import software.aoc.day03.a.BatterySelectorPart1;
import software.aoc.day03.b.BatterySelectorPart2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Composicion: lee el input de recursos, parsea los bancos e inyecta cada Strategy. */
public class Main {
    public static void main(String[] args) {
        BankParser parser = new BankParser();
        List<BatteryBankModel> banks = parser.parse(readInput("/input.txt"));

        System.out.println("Parte 1: " + new JoltageSolver(new BatterySelectorPart1()).solve(banks));
        System.out.println("Parte 2: " + new JoltageSolver(new BatterySelectorPart2()).solve(banks));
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
