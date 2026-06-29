package software.aoc.day06.a;

import software.aoc.day06.NumberReaderInterface;
import software.aoc.day06.ProblemVO;

import java.util.ArrayList;
import java.util.List;

/** ConcreteStrategy Parte 1: cada FILA del problema (recortada a su rango) es un numero. */
public class NumberReaderPart1 implements NumberReaderInterface {
    @Override
    public List<Long> readNumbers(ProblemVO problem) {
        List<Long> numbers = new ArrayList<>();
        for (String line : problem.numberLines()) {
            String token = line.substring(problem.columnStart(), problem.columnEnd()).trim();
            if (!token.isEmpty()) numbers.add(Long.parseLong(token));
        }
        return numbers;
    }
}
