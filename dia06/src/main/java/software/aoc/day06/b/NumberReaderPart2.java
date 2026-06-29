package software.aoc.day06.b;

import software.aoc.day06.NumberReaderInterface;
import software.aoc.day06.ProblemVO;

import java.util.ArrayList;
import java.util.List;

/**
 * ConcreteStrategy Parte 2: cada COLUMNA es un numero, leyendo las columnas de derecha
 * a izquierda y los digitos de arriba a abajo (el de arriba, el mas significativo).
 */
public class NumberReaderPart2 implements NumberReaderInterface {
    @Override
    public List<Long> readNumbers(ProblemVO problem) {
        List<Long> numbers = new ArrayList<>();
        for (int col = problem.columnEnd() - 1; col >= problem.columnStart(); col--) {
            StringBuilder digits = new StringBuilder();
            for (String line : problem.numberLines()) {
                char ch = line.charAt(col);
                if (ch != ' ') digits.append(ch);
            }
            if (digits.length() > 0) numbers.add(Long.parseLong(digits.toString()));
        }
        return numbers;
    }
}
