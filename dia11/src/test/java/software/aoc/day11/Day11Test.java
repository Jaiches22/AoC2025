package software.aoc.day11;

import software.aoc.day11.a.PathCounterPart1;
import software.aoc.day11.b.PathCounterPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Day11Test {
    // you->out por dos caminos (you->a->out, you->b->out) => Parte 1 = 2.
    // svr->dac->fft->out pasa por los dos obligatorios {dac,fft} => Parte 2 = 1.
    private DeviceGraphModel graph() {
        return new DeviceGraphParser().parse(List.of(
                "you: a b", "a: out", "b: out", "svr: dac", "dac: fft", "fft: out"));
    }

    @Test @DisplayName("Parte 1: caminos you->out = 2")
    void part1() {
        assertEquals(2, new ReactorSolver(new PathCounterPart1(graph())).solve("you", "out"));
    }

    @Test @DisplayName("Parte 2: caminos svr->out pasando por dac y fft = 1")
    void part2() {
        assertEquals(1, new ReactorSolver(
                new PathCounterPart2(graph(), Set.of("dac", "fft"))).solve("svr", "out"));
    }

    @Test @DisplayName("Parte 2: si falta un nodo obligatorio, no cuenta (0)")
    void part2MissingRequired() {
        // exigir un nodo que el único camino svr->out no visita -> 0
        assertEquals(0, new ReactorSolver(
                new PathCounterPart2(graph(), Set.of("zzz"))).solve("svr", "out"));
    }
}
